<script setup lang="ts">
import { computed, onBeforeUnmount, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { erpApi } from '@/api/erp'
import { request } from '@/api/http'

type Row = Record<string, any>
const router = useRouter()
const topTab = ref<'assist' | 'admin'>('assist')
const scene = ref<'receipt' | 'replenishment' | 'anomaly' | 'query' | 'voucher'>('query')
const loading = ref(false)

const orders = ref<Row[]>([])
const stores = ref<Row[]>([])
const settlements = ref<Row[]>([])
const products = ref<Row[]>([])
const orderDetail = ref<Row | null>(null)
const purchaseOrderId = ref<number | undefined>()
const receiptFile = ref<File | null>(null)
const previewUrl = ref('')
const receiptResult = ref<Row | null>(null)

const storeId = ref<number | undefined>()
const replenishmentResult = ref<Row | null>(null)
const settlementId = ref<number | undefined>()
const anomalyResult = ref<Row | null>(null)
const selectedSettlement = computed(() =>
  settlements.value.find((item) => item.id === settlementId.value))
const question = ref('昨天哪些门店销售额下降超过 10%？')
const queryResult = ref<Row | null>(null)
let queryAbortController: AbortController | null = null
const voucherSourceType = ref(1)
const voucherSourceId = ref<number | undefined>()
const voucherResult = ref<Row | null>(null)

const logQuery = reactive({
  current: 1, size: 20, scene: undefined as number | undefined, status: undefined as number | undefined,
  bizType: undefined as number | undefined, bizId: undefined as number | undefined, userId: undefined as number | undefined,
})
const logs = ref<Row[]>([])
const logTotal = ref(0)
const stats = ref<Row | null>(null)

const orderLines = computed(() => orderDetail.value?.lines ?? [])
const canSaveReceipt = computed(() => receiptResult.value?.draft?.lines?.length
  && receiptResult.value.draft.lines.every((line: Row) => line.productId))

function errorMessage(error: unknown, fallback: string) {
  return error instanceof Error ? error.message : fallback
}

function lowConfidenceRow({ row }: { row: Row }) {
  return Number(row.confidence ?? 1) < 0.75 ? 'low-confidence-row' : ''
}

async function loadBaseOptions() {
  const [orderPage, storePage, settlementPage, productPage] = await Promise.all([
    erpApi.page<Row>('purchase-orders', { current: 1, size: 10_000 }),
    erpApi.page<Row>('stores', { current: 1, size: 10_000 }),
    erpApi.page<Row>('settlements', { current: 1, size: 10_000 }),
    erpApi.page<Row>('products', { current: 1, size: 10_000 }),
  ])
  orders.value = (orderPage.records ?? []).filter((item) => [3, 4].includes(item.status))
  stores.value = storePage.records ?? []
  settlements.value = settlementPage.records ?? []
  products.value = productPage.records ?? []
}

async function selectOrder() {
  orderDetail.value = purchaseOrderId.value
    ? await erpApi.detail<Row>('purchase-orders', purchaseOrderId.value)
    : null
}

function onFile(file: { raw: File }) {
  const value = file.raw
  if (!/\.(png|jpe?g|pdf)$/i.test(value.name)) {
    ElMessage.warning('仅支持 PNG、JPG、PDF')
    return
  }
  if (value.size > 10 * 1024 * 1024) {
    ElMessage.warning('文件不能超过 10MB')
    return
  }
  if (previewUrl.value) URL.revokeObjectURL(previewUrl.value)
  receiptFile.value = value
  previewUrl.value = URL.createObjectURL(value)
}

async function extractReceipt() {
  if (!purchaseOrderId.value || !receiptFile.value) {
    ElMessage.warning('请选择采购订单和收货单文件')
    return
  }
  loading.value = true
  try {
    const form = new FormData()
    form.append('file', receiptFile.value)
    form.append('purchaseOrderId', String(purchaseOrderId.value))
    receiptResult.value = await request({
      url: '/therp-erp/ai/receipts/extract/file', method: 'post', data: form,
      headers: { 'Content-Type': 'multipart/form-data' },
    }) as Row
    for (const line of receiptResult.value?.draft?.lines ?? []) {
      const match = products.value.find((product) =>
        product.code === line.productCode || product.name === line.productName)
      line.productId = match?.id
    }
  } catch (error) {
    ElMessage.error(`${errorMessage(error, '识别失败')}，可继续手工创建收货单`)
  } finally {
    loading.value = false
  }
}

async function acceptReceiptDraft() {
  if (!receiptResult.value || !canSaveReceipt.value || !orderDetail.value) {
    ElMessage.warning('请先为每个商品选择匹配的订单商品')
    return
  }
  const lines = receiptResult.value.draft.lines.map((line: Row) => ({
    orderLineId: orderLines.value.find((orderLine: Row) => orderLine.productId === line.productId)?.id,
    productId: line.productId,
    qty: Number(line.qty),
    batchNo: line.batchNo ?? '',
    productionDate: line.productionDate ?? null,
    expiryDate: line.expiryDate ?? null,
    acceptanceResult: 1,
  }))
  if (lines.some((line: Row) => !line.orderLineId)) {
    ElMessage.warning('识别商品与采购订单不匹配，请手工调整')
    return
  }
  try {
    await erpApi.action('ai/suggestions', receiptResult.value.suggestionId, 'accept')
    await erpApi.save('purchase-receipts', {
      companyId: orderDetail.value.companyId,
      orderId: orderDetail.value.id,
      receiptDate: new Date().toISOString().slice(0, 10),
      remark: 'AI 识别后人工确认生成',
      lines,
    })
    ElMessage.success('已生成采购收货草稿，请在采购收货页面核对并过账')
    receiptResult.value = null
  } catch (error) {
    ElMessage.error(errorMessage(error, '生成草稿失败'))
  }
}

async function suggestReplenishment() {
  if (!storeId.value) {
    ElMessage.warning('请选择门店')
    return
  }
  loading.value = true
  try {
    replenishmentResult.value = await erpApi.post<Row>('ai/replenishments/suggest', { storeId: storeId.value })
  } catch (error) {
    ElMessage.error(errorMessage(error, '生成建议失败'))
  } finally {
    loading.value = false
  }
}

async function detectAnomalies() {
  if (!settlementId.value) {
    ElMessage.warning('请选择日结单')
    return
  }
  loading.value = true
  try {
    anomalyResult.value = await erpApi.action<Row>('ai/settlements', settlementId.value, 'anomalies')
  } catch (error) {
    ElMessage.error(errorMessage(error, '检测失败'))
  } finally {
    loading.value = false
  }
}

async function askReport() {
  if (!question.value.trim()) return
  queryAbortController?.abort()
  const controller = new AbortController()
  queryAbortController = controller
  loading.value = true
  try {
    queryResult.value = await request<Row>({
      url: '/therp-erp/ai/reports/query',
      method: 'post',
      data: { question: question.value },
      signal: controller.signal,
    })
  } catch (error) {
    if (!(error instanceof Error && (error.name === 'CanceledError' || error.name === 'AbortError'))) {
      ElMessage.error(`${errorMessage(error, '问数失败')}，可改用手工报表`)
    }
  } finally {
    if (queryAbortController === controller) {
      queryAbortController = null
      loading.value = false
    }
  }
}

function cancelReportQuery() {
  queryAbortController?.abort()
  queryAbortController = null
  loading.value = false
  ElMessage.info('已取消问数')
}

async function suggestVoucher() {
  if (!voucherSourceId.value) {
    ElMessage.warning('请输入来源单据 ID')
    return
  }
  loading.value = true
  try {
    voucherResult.value = await erpApi.post<Row>('ai/vouchers/suggest', {
      sourceType: voucherSourceType.value, sourceId: voucherSourceId.value,
    })
  } catch (error) {
    ElMessage.error(`${errorMessage(error, '生成建议失败')}，可手工维护凭证`)
  } finally {
    loading.value = false
  }
}

async function acceptSuggestion(result: Row | null, queryIdKey = 'suggestionId') {
  const id = result?.[queryIdKey]
  if (!id) return
  try {
    await erpApi.action('ai/suggestions', id, 'accept')
    ElMessage.success('已采纳，仅完成建议确认，不会自动写业务表或过账')
  } catch (error) {
    ElMessage.error(errorMessage(error, '采纳失败'))
  }
}

async function rejectSuggestion(result: Row | null, queryIdKey = 'suggestionId') {
  const id = result?.[queryIdKey]
  if (!id) return
  const input = await ElMessageBox.prompt('请选择或填写拒绝原因', '拒绝 AI 建议', {
    inputPattern: /\S+/, inputErrorMessage: '原因不能为空',
  })
  try {
    await erpApi.action('ai/suggestions', id, 'reject', { reason: input.value })
    ElMessage.success('已拒绝并记录原因')
  } catch (error) {
    ElMessage.error(errorMessage(error, '拒绝失败'))
  }
}

async function submitFeedback(result: Row | null, action: number, reason?: string) {
  const id = result?.suggestionId ?? result?.queryId
  if (!id) return
  try {
    await erpApi.post('ai/feedback', { suggestionId: id, action, reason })
    ElMessage.success('反馈已提交')
  } catch (error) {
    ElMessage.error(errorMessage(error, '反馈失败'))
  }
}

async function loadLogs() {
  try {
    const page = await erpApi.get<Row>('ai/call-logs', {
      current: logQuery.current, size: logQuery.size,
      ...(logQuery.scene !== undefined ? { scene: logQuery.scene } : {}),
      ...(logQuery.status !== undefined ? { status: logQuery.status } : {}),
      ...(logQuery.bizType !== undefined ? { bizType: logQuery.bizType } : {}),
      ...(logQuery.bizId !== undefined ? { bizId: logQuery.bizId } : {}),
      ...(logQuery.userId !== undefined ? { userId: logQuery.userId } : {}),
    })
    logs.value = page.records ?? []
    logTotal.value = page.total ?? 0
  } catch (error) {
    ElMessage.error(errorMessage(error, '日志查询失败'))
  }
}

async function loadStats() {
  try {
    stats.value = await erpApi.get<Row>('ai/feedback/stats')
  } catch (error) {
    ElMessage.error(errorMessage(error, '统计加载失败'))
  }
}

function switchTop(value: string | number | boolean | undefined) {
  if (value === 'admin') void Promise.all([loadLogs(), loadStats()])
}

void loadBaseOptions()
onBeforeUnmount(() => {
  if (previewUrl.value) URL.revokeObjectURL(previewUrl.value)
})
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>AI 中心</h3>
      <el-radio-group v-model="topTab" @change="switchTop">
        <el-radio-button value="assist">AI 辅助</el-radio-button>
        <el-radio-button value="admin">AI 管理</el-radio-button>
      </el-radio-group>
    </div>

    <template v-if="topTab === 'assist'">
      <el-tabs v-model="scene">
        <el-tab-pane label="采购收货单识别" name="receipt">
          <div class="toolbar">
            <el-select v-model="purchaseOrderId" placeholder="选择已审批采购订单" filterable style="width: 250px" @change="selectOrder">
              <el-option v-for="item in orders" :key="item.id" :label="item.orderNo" :value="item.id" />
            </el-select>
            <el-upload :auto-upload="false" :show-file-list="false" accept=".png,.jpg,.jpeg,.pdf" @change="onFile">
              <el-button>选择图片/PDF</el-button>
            </el-upload>
            <el-button v-permission="'ai:receipt:extract'" type="primary" :loading="loading" @click="extractReceipt">识别</el-button>
          </div>
          <div v-if="receiptFile" class="preview-grid">
            <div class="preview">
              <img v-if="receiptFile.type.startsWith('image/')" :src="previewUrl" alt="原始单据" />
              <iframe v-else :src="previewUrl" title="原始 PDF" />
            </div>
            <div>
              <el-alert v-if="receiptResult?.warnings?.length" type="warning" :closable="false">
                <div v-for="warning in receiptResult.warnings" :key="warning.code + warning.field">{{ warning.message }}</div>
              </el-alert>
              <template v-if="receiptResult">
                <p>整体置信度：{{ receiptResult.confidence }}，低置信度字段已标出，请人工核对。</p>
                <el-form label-width="100px">
                  <el-form-item label="供应商"><el-input v-model="receiptResult.draft.supplierName" /></el-form-item>
                  <el-form-item label="随货单号"><el-input v-model="receiptResult.draft.deliveryNoteNo" /></el-form-item>
                </el-form>
                <el-table :data="receiptResult.draft.lines" border :row-class-name="lowConfidenceRow">
                  <el-table-column label="匹配商品" min-width="220">
                    <template #default="{ row }">
                      <el-select v-model="row.productId" filterable style="width: 100%">
                        <el-option v-for="item in products.filter((item) => orderLines.some((line: any) => line.productId === item.id))"
                                   :key="item.id" :label="`${item.code} - ${item.name}`" :value="item.id" />
                      </el-select>
                    </template>
                  </el-table-column>
                  <el-table-column label="数量" width="110"><template #default="{ row }"><el-input-number v-model="row.qty" :min="0.0001" :controls="false" /></template></el-table-column>
                  <el-table-column label="批号" width="130"><template #default="{ row }"><el-input v-model="row.batchNo" /></template></el-table-column>
                  <el-table-column label="生产日期" width="150"><template #default="{ row }"><el-date-picker v-model="row.productionDate" type="date" value-format="YYYY-MM-DD" /></template></el-table-column>
                  <el-table-column label="到期日期" width="150"><template #default="{ row }"><el-date-picker v-model="row.expiryDate" type="date" value-format="YYYY-MM-DD" /></template></el-table-column>
                  <el-table-column label="置信度" width="90"><template #default="{ row }">{{ row.confidence ?? '-' }}</template></el-table-column>
                </el-table>
                <div class="actions">
                  <el-button @click="rejectSuggestion(receiptResult)">拒绝</el-button>
                  <el-button type="primary" :disabled="!canSaveReceipt" @click="acceptReceiptDraft">采纳并生成收货草稿</el-button>
                </div>
              </template>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="补货建议" name="replenishment">
          <div class="toolbar">
            <el-select v-model="storeId" placeholder="门店" filterable style="width: 230px">
              <el-option v-for="item in stores" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
            <el-button v-permission="'ai:replenishment:suggest'" type="primary" :loading="loading" @click="suggestReplenishment">生成建议</el-button>
          </div>
          <el-alert v-if="replenishmentResult" :title="replenishmentResult.fallback ? '当前为公式降级建议' : 'AI 已结合销售趋势给出建议，采纳后仍可调整'"
                    :type="replenishmentResult.fallback ? 'warning' : 'success'" :closable="false" />
          <el-table v-if="replenishmentResult" :data="replenishmentResult.items" border style="margin-top: 10px">
            <el-table-column label="商品"><template #default="{ row }">{{ row.productCode }} - {{ row.productName }}</template></el-table-column>
            <el-table-column prop="currentQty" label="当前库存" />
            <el-table-column prop="inTransitQty" label="在途" />
            <el-table-column prop="avgDailySales" label="日均销量" />
            <el-table-column prop="expiryRiskQty" label="临期库存" />
            <el-table-column prop="formulaQty" label="公式基线" />
            <el-table-column prop="suggestedQty" label="建议量" />
            <el-table-column prop="reason" label="依据" min-width="260" />
          </el-table>
          <div v-if="replenishmentResult" class="actions">
            <el-button @click="rejectSuggestion(replenishmentResult)">拒绝</el-button>
            <el-button type="primary" @click="acceptSuggestion(replenishmentResult)">采纳回填（在补货申请页编辑）</el-button>
          </div>
        </el-tab-pane>

        <el-tab-pane label="日结异常检测" name="anomaly">
          <div class="toolbar">
            <el-select v-model="settlementId" placeholder="选择日结单" filterable style="width: 300px">
              <el-option v-for="item in settlements" :key="item.id"
                         :label="`${item.bizDate?.slice(0, 10) ?? item.bizDate} / 门店 ${item.storeId} / 单号 ${item.id}`" :value="item.id" />
            </el-select>
            <el-button v-permission="'ai:settlement:detect'" type="primary" :loading="loading" @click="detectAnomalies">检测异常</el-button>
          </div>
          <el-table v-if="anomalyResult" :data="anomalyResult.risks" border>
            <el-table-column prop="level" label="风险等级" width="100" />
            <el-table-column prop="type" label="类型" width="180" />
            <el-table-column prop="message" label="风险提示" />
            <el-table-column prop="suggestion" label="建议核查项" />
            <el-table-column label="核查" width="130">
              <template #default>
                <el-button link type="primary" @click="router.push({
                  name: 'pos-sales',
                  query: {
                    storeId: selectedSettlement?.storeId,
                    startDate: String(selectedSettlement?.bizDate ?? '').slice(0, 10),
                    endDate: String(selectedSettlement?.bizDate ?? '').slice(0, 10),
                  },
                })">销售明细</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div v-if="anomalyResult" class="actions">
            <el-button type="primary" @click="acceptSuggestion(anomalyResult)">标记已处理</el-button>
            <el-button @click="rejectSuggestion(anomalyResult)">标记无需处理并填写原因</el-button>
          </div>
        </el-tab-pane>

        <el-tab-pane label="报表问数" name="query">
          <div class="toolbar">
            <el-input v-model="question" type="textarea" :rows="2" style="width: 620px" placeholder="请输入只读查询问题" />
            <el-button v-permission="'ai:report:query'" type="primary" :loading="loading" @click="askReport">提问</el-button>
            <el-button v-if="loading" @click="cancelReportQuery">取消</el-button>
          </div>
          <template v-if="queryResult">
            <p>{{ queryResult.summary }}</p>
            <el-descriptions :column="2" border>
              <el-descriptions-item label="查询条件">{{ JSON.stringify(queryResult.queryPlan) }}</el-descriptions-item>
              <el-descriptions-item label="数据范围">{{ queryResult.scopeNote }}</el-descriptions-item>
              <el-descriptions-item label="结果截断">{{ queryResult.truncated ? '仅展示前 100 行' : '否' }}</el-descriptions-item>
              <el-descriptions-item label="置信度">{{ queryResult.confidence }}</el-descriptions-item>
            </el-descriptions>
            <el-table :data="queryResult.rows" border style="margin-top: 10px">
              <el-table-column prop="name" label="对象" />
              <el-table-column prop="value" label="值" />
            </el-table>
            <div class="actions">
              <el-button @click="submitFeedback(queryResult, 3, '需要改进')">反馈不准确</el-button>
              <el-button @click="submitFeedback(queryResult, 3, '有帮助')">反馈有帮助</el-button>
            </div>
          </template>
        </el-tab-pane>

        <el-tab-pane label="凭证科目建议" name="voucher">
          <div class="toolbar">
            <el-select v-model="voucherSourceType" style="width: 170px">
              <el-option label="采购收货单" :value="1" /><el-option label="日结单" :value="2" />
            </el-select>
            <el-input-number v-model="voucherSourceId" :min="1" placeholder="来源单据 ID" />
            <el-button v-permission="'ai:voucher:suggest'" type="primary" :loading="loading" @click="suggestVoucher">生成建议</el-button>
          </div>
          <template v-if="voucherResult">
            <el-alert v-if="voucherResult.warnings?.length" type="warning" :closable="false"
                      :title="voucherResult.warnings.map((item: any) => item.message).join('；')" />
            <el-table :data="voucherResult.lines" border style="margin-top: 10px">
              <el-table-column prop="accountCode" label="科目编码" />
              <el-table-column prop="accountName" label="科目名称" />
              <el-table-column label="方向"><template #default="{ row }">{{ row.direction === 1 ? '借' : '贷' }}</template></el-table-column>
              <el-table-column prop="amount" label="金额" />
              <el-table-column prop="summary" label="摘要" />
            </el-table>
            <div class="actions">
              <el-button @click="rejectSuggestion(voucherResult)">拒绝</el-button>
              <el-button type="primary" @click="acceptSuggestion(voucherResult)">财务确认采纳</el-button>
            </div>
            <p class="hint">采纳仅记录建议状态，不会自动生成或过账凭证。</p>
          </template>
        </el-tab-pane>
      </el-tabs>
    </template>

    <template v-else>
      <div class="metric-row" v-if="stats">
        <el-card><span>待确认</span><strong>{{ stats.pending }}</strong></el-card>
        <el-card><span>已采纳</span><strong>{{ stats.accepted }}</strong></el-card>
        <el-card><span>已拒绝</span><strong>{{ stats.rejected }}</strong></el-card>
        <el-card><span>采纳率</span><strong>{{ (Number(stats.acceptedRate) * 100).toFixed(1) }}%</strong></el-card>
        <el-card><span>失败率</span><strong>{{ (Number(stats.failureRate) * 100).toFixed(1) }}%</strong></el-card>
        <el-card><span>低置信度比例</span><strong>{{ (Number(stats.lowConfidenceRate) * 100).toFixed(1) }}%</strong></el-card>
        <el-card><span>平均耗时</span><strong>{{ stats.averageLatencyMs }} ms</strong></el-card>
      </div>
      <h4 v-if="stats">拒绝原因分布</h4>
      <el-tag v-for="(count, reason) in stats?.rejectReasons" :key="reason" style="margin-right: 8px">
        {{ reason }}：{{ count }}
      </el-tag>
      <div class="toolbar" style="margin-top: 16px">
        <el-select v-model="logQuery.scene" placeholder="场景" clearable style="width: 140px">
          <el-option label="收货识别" :value="1" /><el-option label="补货建议" :value="2" />
          <el-option label="日结异常" :value="3" /><el-option label="报表问数" :value="4" /><el-option label="凭证建议" :value="5" />
        </el-select>
        <el-select v-model="logQuery.status" placeholder="状态" clearable style="width: 120px">
          <el-option label="成功" :value="1" /><el-option label="失败" :value="2" />
        </el-select>
        <el-input-number v-model="logQuery.userId" :min="1" placeholder="用户 ID" />
        <el-input-number v-model="logQuery.bizId" :min="1" placeholder="业务单据 ID" />
        <el-button @click="logQuery.current = 1; loadLogs()">查询日志</el-button>
      </div>
      <el-table :data="logs" border>
        <el-table-column prop="id" label="ID" width="90" />
        <el-table-column prop="scene" label="场景" />
        <el-table-column prop="modelCode" label="模型" />
        <el-table-column prop="promptVersion" label="提示词版本" />
        <el-table-column prop="userId" label="用户" />
        <el-table-column prop="bizType" label="业务类型" />
        <el-table-column prop="bizId" label="业务单据" />
        <el-table-column label="状态"><template #default="{ row }">{{ row.status === 1 ? '成功' : '失败' }}</template></el-table-column>
        <el-table-column prop="latencyMs" label="耗时(ms)" />
        <el-table-column prop="errorCode" label="错误码" />
        <el-table-column prop="createTime" label="时间" min-width="170" />
      </el-table>
      <el-pagination class="pagination" layout="total, prev, pager, next" :total="logTotal" :page-size="logQuery.size"
                     :current-page="logQuery.current" @current-change="logQuery.current = $event; loadLogs()" />
    </template>
  </div>
</template>

<style scoped>
.preview-grid { display: grid; grid-template-columns: 360px 1fr; gap: 18px; }
.preview { background: #fff; min-height: 360px; display: grid; place-items: center; }
.preview img { max-width: 100%; max-height: 520px; }
.preview iframe { width: 100%; height: 520px; }
.actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 12px; }
.hint { color: #667085; }
.metric-row { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12px; }
.metric-row .el-card span { color: #667085; }
.metric-row .el-card strong { display: block; font-size: 24px; margin-top: 8px; }
.pagination { margin-top: 16px; justify-content: flex-end; }
:deep(.low-confidence-row) { background: #fef3f2; }
</style>
