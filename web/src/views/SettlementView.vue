<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { erpApi, systemApi } from '@/api/erp'
import type { PageResult } from '@/types/api'

type Row = Record<string, any> & { id: number }
const statusText: Record<number, string> = {
  1: '待对账', 2: '对账中', 3: '差异待审批', 4: '已确认', 5: '已过账', 6: '已反结账',
}
const paymentName = ref<Record<number, string>>({ 1: '现金', 2: '微信', 3: '支付宝' })
const stores = ref<Row[]>([])
const rows = ref<Row[]>([])
const total = ref(0)
const query = reactive({
  current: 1, size: 20, storeId: undefined as number | undefined,
  status: undefined as number | undefined, startDate: '', endDate: '',
})
const detail = ref<Row | null>(null)
const detailVisible = ref(false)
const reconcilePayments = ref<Record<string, any>[]>([])
const reconcileForm = reactive({ actualCash: 0, differenceReason: '' })
const statements = ref<Row[]>([])
const importFile = ref<File | null>(null)
const createVisible = ref(false)
const createForm = reactive({
  storeId: undefined as number | undefined,
  bizDate: new Date().toISOString().slice(0, 10),
})

function params() {
  return {
    current: query.current, size: query.size,
    ...(query.storeId ? { storeId: query.storeId } : {}),
    ...(query.status !== undefined ? { status: query.status } : {}),
    ...(query.startDate ? { startDate: query.startDate } : {}),
    ...(query.endDate ? { endDate: query.endDate } : {}),
  }
}

async function load() {
  try {
    const page = await erpApi.page<Row>('settlements', params()) as PageResult<Row>
    rows.value = page.records ?? []
    total.value = page.total ?? 0
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '查询失败')
  }
}

async function loadStores() {
  try {
    const page = await erpApi.page<Row>('stores', { current: 1, size: 10_000, status: 1 })
    stores.value = page.records ?? []
    createForm.storeId ??= stores.value[0]?.id
  } catch {
    stores.value = []
  }
  try {
    const options = await systemApi.get<{ label: string; value: string }[]>('dict', 'options/ERP_PAYMENT_METHOD')
    if (options.length) {
      paymentName.value = {
        ...paymentName.value,
        ...Object.fromEntries(options.map((item) => [Number(item.value), item.label])),
      }
    }
  } catch {
    // 使用内置支付方式兜底
  }
}

function openCreate() {
  createForm.storeId = stores.value[0]?.id
  createForm.bizDate = new Date().toISOString().slice(0, 10)
  createVisible.value = true
}

async function createSettlement() {
  if (!createForm.storeId) {
    ElMessage.warning('请选择门店')
    return
  }
  try {
    const value = await erpApi.post<Row>('settlements', { ...createForm })
    createVisible.value = false
    await openDetail(value.id)
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '创建失败')
  }
}

async function openDetail(id: number) {
  try {
    detail.value = await erpApi.detail<Row>('settlements', id)
    statements.value = await erpApi.action<Row[]>('settlements', id, 'statements')
    reconcilePayments.value = (detail.value.payments ?? []).map((payment: Record<string, any>) => ({
      method: payment.paymentMethod,
      actualAmount: Number(payment.actualAmount ?? 0)
        || statements.value.filter((row) => row.paymentMethod === payment.paymentMethod)
          .reduce((sum, row) => sum + Number(row.amount ?? 0), 0),
      remark: payment.remark ?? '',
    }))
    reconcileForm.actualCash = Number(detail.value.actualCash ?? 0)
    reconcileForm.differenceReason = detail.value.diffs?.[0]?.reason ?? ''
    detailVisible.value = true
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '详情加载失败')
  }
}

async function reconcile() {
  if (!detail.value) return
  try {
    await erpApi.action('settlements', detail.value.id, 'reconcile', {
      actualCash: reconcileForm.actualCash,
      differenceReason: reconcileForm.differenceReason,
      payments: reconcilePayments.value
        .filter((payment) => payment.method !== 1)
        .map((payment) => ({
          method: payment.method,
          actualAmount: Number(payment.actualAmount),
          remark: payment.remark,
        })),
    })
    ElMessage.success('对账已保存')
    await openDetail(detail.value.id)
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '对账失败')
  }
}

async function approveDiff(approved: boolean) {
  if (!detail.value) return
  let remark = ''
  if (!approved) {
    const input = await ElMessageBox.prompt('请输入拒绝原因', '拒绝差异', {
      inputPattern: /\S+/, inputErrorMessage: '原因不能为空',
    })
    remark = input.value
  }
  try {
    await erpApi.action('settlements', detail.value.id, 'diff/approve', { approved, remark })
    ElMessage.success(approved ? '差异已审批通过' : '差异已驳回')
    await openDetail(detail.value.id)
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '审批失败')
  }
}

async function confirm() {
  if (!detail.value) return
  await ElMessageBox.confirm('确认后销售数据将锁定并生成凭证，是否继续？', '确认日结', { type: 'warning' })
  try {
    await erpApi.action('settlements', detail.value.id, 'confirm')
    ElMessage.success('日结已确认')
    await openDetail(detail.value.id)
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '确认失败')
  }
}

async function reopen() {
  if (!detail.value) return
  const result = await ElMessageBox.prompt('请输入反结账原因', '反结账', {
    inputPattern: /\S+/, inputErrorMessage: '原因不能为空',
  })
  try {
    await erpApi.action('settlements', detail.value.id, 'reopen', { reason: result.value })
    ElMessage.success('已反结账，原凭证已红冲')
    await openDetail(detail.value.id)
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '反结账失败')
  }
}

async function importStatements() {
  if (!importFile.value || !detail.value) {
    ElMessage.warning('请选择 CSV 文件')
    return
  }
  try {
    const result = await erpApi.upload<Record<string, any>>(
      `settlements/${detail.value.id}/statements/import`, importFile.value)
    ElMessage.success(`导入 ${result.imported} 条，重复 ${result.duplicated} 条`)
    importFile.value = null
    await openDetail(detail.value.id)
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '导入失败')
  }
}

function onFile(event: Event) {
  importFile.value = (event.target as HTMLInputElement).files?.[0] ?? null
}

const editable = () => !!detail.value && ![4, 5, 6].includes(detail.value.status)
void Promise.all([loadStores(), load()])
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>日结对账</h3>
      <el-button v-permission="'settlement:create'" type="primary" @click="openCreate">创建/获取日结</el-button>
    </div>
    <div class="toolbar">
      <el-select v-model="query.storeId" placeholder="门店" clearable filterable style="width: 190px">
        <el-option v-for="item in stores" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px">
        <el-option v-for="(text, value) in statusText" :key="value" :label="text" :value="Number(value)" />
      </el-select>
      <el-date-picker v-model="query.startDate" type="date" value-format="YYYY-MM-DD" placeholder="开始日期" />
      <el-date-picker v-model="query.endDate" type="date" value-format="YYYY-MM-DD" placeholder="结束日期" />
      <el-button @click="query.current = 1; load()">查询</el-button>
    </div>
    <el-table :data="rows" border stripe>
      <el-table-column prop="bizDate" label="业务日期"><template #default="{ row }">{{ String(row.bizDate ?? '').slice(0, 10) }}</template></el-table-column>
      <el-table-column label="门店"><template #default="{ row }">{{ stores.find((store) => store.id === row.storeId)?.name ?? row.storeId }}</template></el-table-column>
      <el-table-column label="状态"><template #default="{ row }">{{ statusText[row.status] ?? row.status }}</template></el-table-column>
      <el-table-column prop="grossSales" label="含税销售" />
      <el-table-column prop="returnAmount" label="退货" />
      <el-table-column prop="netSales" label="净销售" />
      <el-table-column prop="totalDiff" label="总差异" />
      <el-table-column prop="voucherNo" label="凭证号" />
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }"><el-button link type="primary" @click="openDetail(row.id)">详情/对账</el-button></template>
      </el-table-column>
    </el-table>
    <el-pagination class="pagination" layout="total, prev, pager, next" :total="total" :page-size="query.size"
                   :current-page="query.current" @current-change="query.current = $event; load()" />

    <el-dialog v-model="createVisible" title="创建/获取日结" width="480px">
      <el-form label-width="90px">
        <el-form-item label="门店" required>
          <el-select v-model="createForm.storeId" filterable style="width: 100%">
            <el-option v-for="item in stores" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="业务日期" required><el-date-picker v-model="createForm.bizDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="createSettlement">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="日结详情与对账" width="1060px">
      <template v-if="detail">
        <el-descriptions :column="4" border>
          <el-descriptions-item label="状态">{{ statusText[detail.status] }}</el-descriptions-item>
          <el-descriptions-item label="含税销售">{{ detail.grossSales }}</el-descriptions-item>
          <el-descriptions-item label="净销售">{{ detail.netSales }}</el-descriptions-item>
          <el-descriptions-item label="税额">{{ detail.taxAmount }}</el-descriptions-item>
          <el-descriptions-item label="成本">{{ detail.costAmount }}</el-descriptions-item>
          <el-descriptions-item label="现金差异">{{ detail.cashDiff }}</el-descriptions-item>
          <el-descriptions-item label="总差异">{{ detail.totalDiff }}</el-descriptions-item>
          <el-descriptions-item label="凭证号">{{ detail.voucherNo ?? '-' }}</el-descriptions-item>
        </el-descriptions>

        <h4>支付方式对账</h4>
        <el-table :data="reconcilePayments" border>
          <el-table-column label="方式"><template #default="{ row }">{{ paymentName[row.method] }}</template></el-table-column>
          <el-table-column label="系统应收">
            <template #default="{ row }">{{ detail.payments?.find((item: any) => item.paymentMethod === row.method)?.expectedAmount }}</template>
          </el-table-column>
          <el-table-column label="实际到账/盘点" width="200">
            <template #default="{ row }">
              <el-input-number v-if="row.method === 1" v-model="reconcileForm.actualCash" :disabled="!editable()" :min="0" :precision="2" :controls="false" />
              <el-input-number v-else v-model="row.actualAmount" :disabled="!editable()" :min="0" :precision="2" :controls="false" />
            </template>
          </el-table-column>
          <el-table-column label="备注"><template #default="{ row }"><el-input v-model="row.remark" :disabled="!editable()" /></template></el-table-column>
        </el-table>
        <div v-if="editable()" class="toolbar" style="margin-top: 12px">
          <el-input v-model="reconcileForm.differenceReason" placeholder="差异原因（存在差异时必填）" style="width: 360px" />
          <el-button type="primary" @click="reconcile">保存对账</el-button>
          <el-button v-if="detail.status === 3" type="success" @click="approveDiff(true)">通过差异</el-button>
          <el-button v-if="detail.status === 3" type="danger" @click="approveDiff(false)">拒绝差异</el-button>
        </div>

        <h4>支付流水</h4>
        <div v-if="editable()" class="toolbar">
          <input type="file" accept=".csv,text/csv" @change="onFile" />
          <el-button @click="importStatements">导入 CSV</el-button>
        </div>
        <el-table :data="statements" border max-height="220">
          <el-table-column label="方式"><template #default="{ row }">{{ paymentName[row.paymentMethod] }}</template></el-table-column>
          <el-table-column prop="transactionNo" label="交易号" />
          <el-table-column prop="amount" label="金额" />
          <el-table-column prop="sourceFile" label="来源文件" />
        </el-table>

        <h4 v-if="detail.diffs?.length">差异记录</h4>
        <el-table v-if="detail.diffs?.length" :data="detail.diffs" border>
          <el-table-column label="方式"><template #default="{ row }">{{ paymentName[row.paymentMethod] }}</template></el-table-column>
          <el-table-column prop="difference" label="差异金额" />
          <el-table-column prop="reason" label="原因" />
          <el-table-column label="状态"><template #default="{ row }">{{ ({ 1: '待审批', 2: '已通过', 3: '已拒绝' } as any)[row.status] }}</template></el-table-column>
        </el-table>
      </template>
      <template #footer>
        <el-button v-if="detail?.status === 2" v-permission="'settlement:confirm'" type="primary" @click="confirm">确认日结</el-button>
        <el-button v-if="[4, 5].includes(detail?.status ?? 0)" type="warning" @click="reopen">反结账</el-button>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
