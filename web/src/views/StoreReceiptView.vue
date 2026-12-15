<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { erpApi, systemApi } from '@/api/erp'
import { saveBlob } from '@/utils/download'
import type { PageResult } from '@/types/api'

type Row = Record<string, any> & { id: number }
type Option = Record<string, any> & { id: number }
type Line = { transferLineId: number; productId: number; qty: number; diffReason?: number }

const statusText: Record<number, string> = {
  1: '草稿', 2: '已确认', 3: '已取消', 4: '差异待审批',
}
const diffReasons = ref([
  { label: '运输短少', value: 1 },
  { label: '破损', value: 2 },
  { label: '其他', value: 3 },
])
const rows = ref<Row[]>([])
const total = ref(0)
const transfers = ref<Option[]>([])
const products = ref<Option[]>([])
const query = reactive({
  current: 1, size: 20, receiptNo: '', transferId: undefined as number | undefined,
  status: undefined as number | undefined, startDate: '', endDate: '',
})
const dialogVisible = ref(false)
const editable = ref(false)
const saving = ref(false)
const form = reactive({
  id: undefined as number | undefined,
  companyId: undefined as number | undefined,
  transferId: undefined as number | undefined,
  receiptDate: new Date().toISOString().slice(0, 10),
  remark: '',
  lines: [] as Line[],
})
const detail = ref<Row | null>(null)

function params() {
  return {
    current: query.current, size: query.size,
    ...(query.receiptNo ? { receiptNo: query.receiptNo } : {}),
    ...(query.transferId ? { transferId: query.transferId } : {}),
    ...(query.status !== undefined ? { status: query.status } : {}),
    ...(query.startDate ? { startDate: query.startDate } : {}),
    ...(query.endDate ? { endDate: query.endDate } : {}),
  }
}

async function load() {
  const page = await erpApi.page<Row>('store-receipts', params()) as PageResult<Row>
  rows.value = page.records ?? []
  total.value = page.total ?? 0
}

async function loadOptions() {
  const [transferPage, productPage] = await Promise.all([
    erpApi.page<Option>('transfers', { current: 1, size: 10_000 }),
    erpApi.page<Option>('products', { current: 1, size: 10_000 }),
  ])
  transfers.value = (transferPage.records ?? []).filter((item) => [2, 3].includes(item.status))
  products.value = productPage.records ?? []
  try {
    const options = await systemApi.get<{ label: string; value: string }[]>('dict', 'options/ERP_DIFF_REASON')
    if (options.length) {
      diffReasons.value = options.map((item) => ({ label: item.label, value: Number(item.value) }))
    }
  } catch {
    // 使用内置差异原因兜底
  }
}

function name(options: Option[], id?: number) {
  return options.find((item) => item.id === id)?.name ?? id ?? '-'
}

async function selectTransfer(transferId?: number) {
  if (!transferId) {
    form.lines = []
    return
  }
  const value = await erpApi.detail<Record<string, any>>('transfers', transferId)
  form.companyId = value.companyId
  form.lines = (value.lines ?? [])
    .map((line: Record<string, any>) => ({
      transferLineId: line.id,
      productId: line.productId,
      qty: Math.max(0, Number(line.qty) - Number(line.receivedQty ?? 0)),
      diffReason: undefined,
    }))
    .filter((line: Line) => line.qty > 0)
}

function openCreate() {
  form.id = undefined
  form.companyId = undefined
  form.transferId = undefined
  form.receiptDate = new Date().toISOString().slice(0, 10)
  form.remark = ''
  form.lines = []
  detail.value = null
  editable.value = true
  dialogVisible.value = true
}

async function openDetail(row: Row, edit = false) {
  detail.value = await erpApi.detail<Row>('store-receipts', row.id)
  form.id = detail.value.id
  form.companyId = detail.value.companyId
  form.transferId = detail.value.transferId
  form.receiptDate = String(detail.value.receiptDate ?? '').slice(0, 10)
  form.remark = detail.value.remark ?? ''
  form.lines = (detail.value.lines ?? []).map((line: Record<string, any>) => ({
    transferLineId: line.transferLineId,
    productId: line.productId,
    qty: Number(line.qty),
    diffReason: line.diffReason ?? undefined,
  }))
  editable.value = edit
  dialogVisible.value = true
}

async function save() {
  saving.value = true
  try {
    await erpApi.save('store-receipts', {
      ...form,
      lines: form.lines.map((line) => ({
        transferLineId: line.transferLineId,
        qty: Number(line.qty),
        diffReason: line.diffReason ?? null,
      })),
    })
    dialogVisible.value = false
    ElMessage.success('门店收货草稿已保存')
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '保存失败')
  } finally {
    saving.value = false
  }
}

async function confirm(row: Row) {
  await ElMessageBox.confirm(`确认门店收货单 ${row.receiptNo}？`, '提示', { type: 'warning' })
  try {
    const result = await erpApi.action<Row>('store-receipts', row.id, 'confirm')
    if (result.status === 4) {
      ElMessage.warning('差异超过阈值，已提交差异审批')
    } else {
      ElMessage.success('收货确认成功')
    }
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '确认失败')
  }
}

async function approve(row: Row, approved: boolean) {
  const result = await ElMessageBox.prompt(
    approved ? '请输入审批意见（可选）' : '请输入拒绝原因',
    approved ? '通过差异审批' : '拒绝差异',
    { inputPattern: approved ? undefined : /\S+/, inputErrorMessage: '原因不能为空' },
  )
  try {
    await erpApi.action('store-receipts', row.id, 'diff/approve', {
      approved, remark: result.value || '',
    })
    ElMessage.success(approved ? '审批通过并完成收货' : '已退回修改')
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '审批失败')
  }
}

async function exportExcel() {
  saveBlob(await erpApi.export('store-receipts/export', params()), 'store-receipts.xlsx')
}

const title = computed(() => form.id ? (editable.value ? '编辑门店收货' : '门店收货详情') : '新增门店收货')
void Promise.all([load(), loadOptions()])
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>门店收货</h3>
      <el-button @click="exportExcel">导出 xlsx</el-button>
      <el-button v-permission="'replenishment:receipt:save'" type="primary" @click="openCreate">新增收货单</el-button>
    </div>
    <div class="toolbar">
      <el-input v-model="query.receiptNo" placeholder="收货单号" clearable style="width: 180px" />
      <el-select v-model="query.transferId" placeholder="调拨单" clearable filterable style="width: 210px">
        <el-option v-for="item in transfers" :key="item.id" :label="item.transferNo" :value="item.id" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 130px">
        <el-option v-for="(text, value) in statusText" :key="value" :label="text" :value="Number(value)" />
      </el-select>
      <el-date-picker v-model="query.startDate" type="date" value-format="YYYY-MM-DD" placeholder="开始日期" />
      <el-date-picker v-model="query.endDate" type="date" value-format="YYYY-MM-DD" placeholder="结束日期" />
      <el-button @click="query.current = 1; load()">查询</el-button>
    </div>
    <el-table :data="rows" border stripe>
      <el-table-column prop="receiptNo" label="收货单号" min-width="170" />
      <el-table-column label="调拨单"><template #default="{ row }">{{ transfers.find((item) => item.id === row.transferId)?.transferNo ?? row.transferId }}</template></el-table-column>
      <el-table-column prop="receiptDate" label="收货日期"><template #default="{ row }">{{ String(row.receiptDate ?? '').slice(0, 10) }}</template></el-table-column>
      <el-table-column label="状态"><template #default="{ row }">{{ statusText[row.status] ?? row.status }}</template></el-table-column>
      <el-table-column label="操作" width="320" fixed="right">
        <template #default="{ row }">
          <el-button link @click="openDetail(row)">详情</el-button>
          <el-button v-if="row.status === 1" link type="primary" @click="openDetail(row, true)">编辑</el-button>
          <el-button v-if="row.status === 1" v-permission="'replenishment:receipt:confirm'" link type="success" @click="confirm(row)">确认收货</el-button>
          <template v-if="row.status === 4">
            <el-button v-permission="'replenishment:receipt:approve'" link type="success" @click="approve(row, true)">通过差异</el-button>
            <el-button v-permission="'replenishment:receipt:approve'" link type="danger" @click="approve(row, false)">拒绝差异</el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="pagination" layout="total, prev, pager, next" :total="total" :page-size="query.size"
                   :current-page="query.current" @current-change="query.current = $event; load()" />

    <el-dialog v-model="dialogVisible" :title="title" width="980px">
      <el-form :model="form" label-width="100px" :disabled="!editable">
        <div class="form-grid">
          <el-form-item label="调拨单" required>
            <el-select v-model="form.transferId" filterable style="width: 100%" :disabled="!!form.id" @change="selectTransfer">
              <el-option v-for="item in transfers" :key="item.id" :label="item.transferNo" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="收货日期" required><el-date-picker v-model="form.receiptDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
          <el-form-item label="备注"><el-input v-model="form.remark" /></el-form-item>
        </div>
      </el-form>
      <el-table :data="form.lines" border>
        <el-table-column label="商品" min-width="220"><template #default="{ row }">{{ name(products, row.productId) }}</template></el-table-column>
        <el-table-column label="实收数量" width="150">
          <template #default="{ row }"><el-input-number v-model="row.qty" :disabled="!editable" :min="0" :precision="4" :controls="false" /></template>
        </el-table-column>
        <el-table-column label="差异原因" width="180">
          <template #default="{ row }">
            <el-select v-model="row.diffReason" :disabled="!editable" clearable placeholder="无差异可不选">
              <el-option v-for="item in diffReasons" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="dialogVisible = false">关闭</el-button>
        <el-button v-if="editable" type="primary" :loading="saving" @click="save">保存草稿</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
