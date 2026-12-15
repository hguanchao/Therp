<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { erpApi } from '@/api/erp'
import type { PageResult } from '@/types/api'

type Row = Record<string, any> & { id: number }
type Option = Record<string, any> & { id: number }
const route = useRoute()
const resource = computed(() => String(route.meta.resource ?? ''))
const rows = ref<Row[]>([])
const total = ref(0)
const companies = ref<Option[]>([])
const accounts = ref<Option[]>([])
const query = reactive<Record<string, any>>({
  current: 1, size: 20, companyId: undefined, code: '', name: '', voucherNo: '',
  period: '', bizType: undefined, status: undefined, startDate: '', endDate: '',
  sourceType: undefined, sourceId: undefined, accountId: undefined,
})
const dialogVisible = ref(false)
const form = reactive<Record<string, any>>({})
const detail = ref<Row | null>(null)
const detailVisible = ref(false)

const accountCategories = [
  { label: '资产', value: 1 }, { label: '负债', value: 2 }, { label: '权益', value: 3 },
  { label: '成本', value: 4 }, { label: '损益', value: 5 },
]
const ruleTypes = [
  { label: '采购入库', value: 1 }, { label: '销售收入', value: 2 }, { label: '销售成本', value: 3 },
  { label: '现金差异', value: 4 }, { label: '支付渠道差异', value: 5 },
]

function params() {
  const result: Record<string, any> = { current: query.current, size: query.size }
  for (const key of ['companyId', 'code', 'name', 'voucherNo', 'period', 'bizType', 'status',
    'startDate', 'endDate', 'sourceType', 'sourceId', 'accountId']) {
    if (query[key] !== '' && query[key] !== undefined && query[key] !== null) result[key] = query[key]
  }
  return result
}

async function load() {
  try {
    const page = await erpApi.page<Row>(resource.value, params()) as PageResult<Row>
    rows.value = page.records ?? []
    total.value = page.total ?? 0
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '查询失败')
  }
}

async function loadOptions() {
  const [companyPage, accountPage] = await Promise.all([
    erpApi.page<Option>('companies', { current: 1, size: 10_000 }),
    erpApi.page<Option>('finance/accounts', { current: 1, size: 10_000, status: 1 }),
  ])
  companies.value = companyPage.records ?? []
  accounts.value = accountPage.records ?? []
}

function cleanForm() {
  for (const key of Object.keys(form)) {
    if (form[key] === '') form[key] = null
  }
}

function openCreate() {
  for (const key of Object.keys(form)) delete form[key]
  if (resource.value === 'finance/accounts') {
    Object.assign(form, {
      companyId: companies.value[0]?.id, code: '', name: '', category: 1,
      direction: 1, isLeaf: 1, status: 1,
    })
  } else {
    Object.assign(form, {
      companyId: companies.value[0]?.id, bizType: 1, debitAccountId: undefined,
      creditAccountId: undefined, status: 1, remark: '',
    })
  }
  dialogVisible.value = true
}

function openEdit(row: Row) {
  for (const key of Object.keys(form)) delete form[key]
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

async function save() {
  cleanForm()
  try {
    const payload = resource.value === 'finance/accounts'
      ? {
          id: form.id,
          companyId: form.companyId,
          code: form.code,
          name: form.name,
          category: form.category,
          direction: form.direction,
          isLeaf: form.isLeaf,
          status: form.status,
        }
      : {
          id: form.id,
          companyId: form.companyId,
          bizType: form.bizType,
          debitAccountId: form.debitAccountId,
          creditAccountId: form.creditAccountId,
          status: form.status,
          remark: form.remark,
        }
    await erpApi.save(resource.value, payload)
    dialogVisible.value = false
    ElMessage.success('保存成功')
    await Promise.all([load(), loadOptions()])
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '保存失败')
  }
}

async function remove(row: Row) {
  await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' })
  try {
    await erpApi.remove(resource.value, [row.id])
    ElMessage.success('删除成功')
    await Promise.all([load(), loadOptions()])
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '删除失败')
  }
}

async function initAccounts() {
  const companyId = query.companyId ?? companies.value[0]?.id
  if (!companyId) return
  try {
    await erpApi.post(`${resource.value}/init`, companyId)
    ElMessage.success('默认科目及记账规则已初始化')
    await Promise.all([load(), loadOptions()])
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '初始化失败')
  }
}

async function openDetail(row: Row) {
  if (resource.value !== 'finance/vouchers') return
  detail.value = await erpApi.detail<Row>(resource.value, row.id)
  detailVisible.value = true
}

async function voucherAction(row: Row, actionName: 'post' | 'reverse') {
  try {
    if (actionName === 'reverse') {
      const input = await ElMessageBox.prompt('请输入红冲原因', '凭证红冲', {
        inputPattern: /\S+/, inputErrorMessage: '原因不能为空',
      })
      await erpApi.action(resource.value, row.id, 'reverse', { reason: input.value })
    } else {
      await erpApi.action(resource.value, row.id, 'post')
    }
    ElMessage.success('操作成功')
    await load()
  } catch (error) {
    if (error instanceof Error) ElMessage.error(error.message)
  }
}

const periodVisible = ref(false)
const periodAction = ref<'open' | 'close'>('open')
const periodForm = reactive({ companyId: undefined as number | undefined, period: new Date().toISOString().slice(0, 7) })

function openPeriod(actionName: 'open' | 'close') {
  periodAction.value = actionName
  periodForm.companyId = query.companyId ?? companies.value[0]?.id
  periodForm.period = new Date().toISOString().slice(0, 7)
  periodVisible.value = true
}

async function submitPeriod() {
  try {
    await erpApi.post(`${resource.value}/${periodAction.value}`, { ...periodForm })
    periodVisible.value = false
    ElMessage.success(periodAction.value === 'open' ? '期间已开启' : '期间已关闭')
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '操作失败')
  }
}

const isLedger = computed(() => ['finance/accounts', 'finance/rules'].includes(resource.value))
void Promise.all([loadOptions(), load()])
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>{{ route.meta.title }}</h3>
      <el-button v-if="resource === 'finance/accounts'" v-permission="'finance:account:save'" @click="initAccounts">初始化默认科目/规则</el-button>
      <el-button v-if="isLedger" v-permission="resource === 'finance/accounts' ? 'finance:account:save' : 'finance:rule:save'" type="primary" @click="openCreate">新增</el-button>
      <template v-if="resource === 'finance/periods'">
        <el-button type="primary" @click="openPeriod('open')">开启期间</el-button>
        <el-button type="warning" @click="openPeriod('close')">关闭期间</el-button>
      </template>
    </div>
    <div class="toolbar">
      <el-select v-model="query.companyId" placeholder="公司" clearable filterable style="width: 180px">
        <el-option v-for="item in companies" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <template v-if="resource === 'finance/accounts'">
        <el-input v-model="query.code" placeholder="科目编码" clearable style="width: 150px" />
        <el-input v-model="query.name" placeholder="科目名称" clearable style="width: 170px" />
      </template>
      <template v-if="resource === 'finance/rules'">
        <el-select v-model="query.bizType" placeholder="业务类型" clearable style="width: 150px">
          <el-option v-for="item in ruleTypes" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </template>
      <template v-if="resource === 'finance/vouchers'">
        <el-input v-model="query.voucherNo" placeholder="凭证号" clearable style="width: 170px" />
        <el-select v-model="query.sourceType" placeholder="来源类型" clearable style="width: 130px">
          <el-option label="采购收货" :value="1" /><el-option label="日结" :value="2" /><el-option label="红冲" :value="3" />
        </el-select>
        <el-input-number v-model="query.sourceId" :min="1" placeholder="来源单据 ID" />
        <el-select v-model="query.accountId" placeholder="科目" clearable filterable style="width: 180px">
          <el-option v-for="item in accounts.filter((item) => !query.companyId || item.companyId === query.companyId)"
                     :key="item.id" :label="`${item.code} - ${item.name}`" :value="item.id" />
        </el-select>
        <el-date-picker v-model="query.startDate" type="date" value-format="YYYY-MM-DD" placeholder="开始日期" />
        <el-date-picker v-model="query.endDate" type="date" value-format="YYYY-MM-DD" placeholder="结束日期" />
      </template>
      <template v-if="resource === 'finance/periods'">
        <el-input v-model="query.period" placeholder="期间 YYYY-MM" clearable style="width: 150px" />
      </template>
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px">
        <template v-if="resource === 'finance/periods'">
          <el-option label="开启" :value="1" /><el-option label="关闭" :value="2" />
        </template>
        <template v-else-if="resource === 'finance/vouchers'">
          <el-option label="草稿" :value="1" /><el-option label="已过账" :value="2" /><el-option label="已红冲" :value="3" />
        </template>
        <template v-else>
          <el-option label="停用" :value="0" /><el-option label="启用" :value="1" />
        </template>
      </el-select>
      <el-button @click="query.current = 1; load()">查询</el-button>
    </div>

    <el-table :data="rows" border stripe @row-click="openDetail">
      <template v-if="resource === 'finance/accounts'">
        <el-table-column prop="code" label="科目编码" />
        <el-table-column prop="name" label="科目名称" />
        <el-table-column label="类别"><template #default="{ row }">{{ accountCategories.find((item) => item.value === row.category)?.label }}</template></el-table-column>
        <el-table-column label="方向"><template #default="{ row }">{{ row.direction === 1 ? '借方' : '贷方' }}</template></el-table-column>
        <el-table-column label="末级"><template #default="{ row }">{{ row.isLeaf === 1 ? '是' : '否' }}</template></el-table-column>
        <el-table-column label="状态"><template #default="{ row }">{{ row.status === 1 ? '启用' : '停用' }}</template></el-table-column>
      </template>
      <template v-else-if="resource === 'finance/rules'">
        <el-table-column label="业务类型"><template #default="{ row }">{{ ruleTypes.find((item) => item.value === row.bizType)?.label }}</template></el-table-column>
        <el-table-column label="借方科目"><template #default="{ row }">{{ accounts.find((item) => item.id === row.debitAccountId)?.name ?? row.debitAccountId }}</template></el-table-column>
        <el-table-column label="贷方科目"><template #default="{ row }">{{ accounts.find((item) => item.id === row.creditAccountId)?.name ?? row.creditAccountId }}</template></el-table-column>
        <el-table-column prop="remark" label="说明" />
        <el-table-column label="状态"><template #default="{ row }">{{ row.status === 1 ? '启用' : '停用' }}</template></el-table-column>
      </template>
      <template v-else-if="resource === 'finance/vouchers'">
        <el-table-column prop="voucherNo" label="凭证号" />
        <el-table-column prop="voucherDate" label="日期"><template #default="{ row }">{{ String(row.voucherDate ?? '').slice(0, 10) }}</template></el-table-column>
        <el-table-column prop="period" label="期间" />
        <el-table-column prop="totalDebit" label="借方合计" />
        <el-table-column prop="totalCredit" label="贷方合计" />
        <el-table-column label="状态"><template #default="{ row }">{{ ({ 1: '草稿', 2: '已过账', 3: '已红冲' } as any)[row.status] }}</template></el-table-column>
      </template>
      <template v-else>
        <el-table-column prop="period" label="会计期间" />
        <el-table-column label="状态"><template #default="{ row }">{{ row.status === 1 ? '开启' : '关闭' }}</template></el-table-column>
        <el-table-column prop="closedAt" label="关闭时间" />
      </template>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <template v-if="isLedger">
            <el-button link type="primary" @click.stop="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click.stop="remove(row)">删除</el-button>
          </template>
          <template v-if="resource === 'finance/vouchers'">
            <el-button v-if="row.status === 1" link type="primary" @click.stop="voucherAction(row, 'post')">过账</el-button>
            <el-button v-if="row.status === 2" link type="warning" @click.stop="voucherAction(row, 'reverse')">红冲</el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="pagination" layout="total, prev, pager, next" :total="total" :page-size="query.size"
                   :current-page="query.current" @current-change="query.current = $event; load()" />

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑' : '新增'" width="620px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="所属公司" required>
          <el-select v-model="form.companyId" style="width: 100%">
            <el-option v-for="item in companies" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <template v-if="resource === 'finance/accounts'">
          <el-form-item label="科目编码" required><el-input v-model="form.code" /></el-form-item>
          <el-form-item label="科目名称" required><el-input v-model="form.name" /></el-form-item>
          <el-form-item label="科目类别">
            <el-select v-model="form.category" style="width: 100%">
              <el-option v-for="item in accountCategories" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="余额方向">
            <el-select v-model="form.direction" style="width: 100%">
              <el-option label="借方" :value="1" /><el-option label="贷方" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item label="是否末级"><el-switch v-model="form.isLeaf" :active-value="1" :inactive-value="0" /></el-form-item>
          <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
        </template>
        <template v-else>
          <el-form-item label="业务类型">
            <el-select v-model="form.bizType" style="width: 100%">
              <el-option v-for="item in ruleTypes" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="借方科目" required>
            <el-select v-model="form.debitAccountId" filterable style="width: 100%">
              <el-option v-for="item in accounts.filter((item) => item.companyId === form.companyId && item.isLeaf === 1)" :key="item.id"
                         :label="`${item.code} - ${item.name}`" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="贷方科目" required>
            <el-select v-model="form.creditAccountId" filterable style="width: 100%">
              <el-option v-for="item in accounts.filter((item) => item.companyId === form.companyId && item.isLeaf === 1)" :key="item.id"
                         :label="`${item.code} - ${item.name}`" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
          <el-form-item label="说明"><el-input v-model="form.remark" /></el-form-item>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="periodVisible" :title="periodAction === 'open' ? '开启会计期间' : '关闭会计期间'" width="480px">
      <el-form label-width="90px">
        <el-form-item label="公司">
          <el-select v-model="periodForm.companyId" style="width: 100%">
            <el-option v-for="item in companies" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="期间"><el-input v-model="periodForm.period" placeholder="YYYY-MM" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="periodVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPeriod">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="凭证详情" width="980px">
      <el-descriptions v-if="detail" :column="3" border>
        <el-descriptions-item label="凭证号">{{ detail.voucherNo }}</el-descriptions-item>
        <el-descriptions-item label="日期">{{ String(detail.voucherDate ?? '').slice(0, 10) }}</el-descriptions-item>
        <el-descriptions-item label="来源">{{ detail.sourceType }} / {{ detail.sourceId }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="detail?.lines ?? []" border style="margin-top: 12px">
        <el-table-column prop="lineNo" label="行号" width="70" />
        <el-table-column prop="accountCode" label="科目编码" />
        <el-table-column prop="accountName" label="科目名称" />
        <el-table-column prop="summary" label="摘要" />
        <el-table-column prop="debit" label="借方" />
        <el-table-column prop="credit" label="贷方" />
      </el-table>
    </el-dialog>
  </div>
</template>

<style scoped>
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
