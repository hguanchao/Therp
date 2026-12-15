<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { erpApi } from '@/api/erp'
import type { PageResult } from '@/types/api'

type Row = Record<string, any>
const rows = ref<Row[]>([])
const total = ref(0)
const query = reactive({
  current: 1, size: 20, userId: undefined as number | undefined,
  bizType: undefined as number | undefined, bizId: undefined as number | undefined,
  bizNo: '', action: undefined as number | undefined, startTime: '', endTime: '',
})
const bizNames: Record<number, string> = {
  1: '公司', 2: '门店', 3: '商品', 4: '供应商', 5: '仓库', 6: '门店商品',
  7: '采购订单', 8: '采购收货', 9: '补货申请', 10: '调拨', 11: '门店收货',
  12: 'POS 销售', 13: 'POS 班次', 14: '日结', 15: '凭证', 16: '销售价格',
}
const actionNames: Record<number, string> = {
  1: '新增', 2: '修改', 3: '删除', 4: '提交', 5: '审批', 6: '过账', 7: '取消',
  8: '红冲', 9: '确认', 10: '登录', 11: '登出', 12: '登录失败', 13: '驳回', 14: '打印',
}

async function load() {
  const page = await erpApi.page<Row>('audit-logs', {
    current: query.current, size: query.size,
    ...(query.userId ? { userId: query.userId } : {}),
    ...(query.bizType !== undefined ? { bizType: query.bizType } : {}),
    ...(query.bizId ? { bizId: query.bizId } : {}),
    ...(query.bizNo ? { bizNo: query.bizNo } : {}),
    ...(query.action !== undefined ? { action: query.action } : {}),
    ...(query.startTime ? { startTime: query.startTime } : {}),
    ...(query.endTime ? { endTime: query.endTime } : {}),
  }) as PageResult<Row>
  rows.value = page.records ?? []
  total.value = page.total ?? 0
}

void load().catch((error) => ElMessage.error(error instanceof Error ? error.message : '查询失败'))
</script>

<template>
  <div class="page">
    <div class="page-header"><h3>ERP 审计日志</h3></div>
    <div class="toolbar">
      <el-input-number v-model="query.userId" :min="1" placeholder="用户 ID" />
      <el-select v-model="query.bizType" placeholder="业务类型" clearable style="width: 150px">
        <el-option v-for="(name, value) in bizNames" :key="value" :label="name" :value="Number(value)" />
      </el-select>
      <el-input-number v-model="query.bizId" :min="1" placeholder="业务单据 ID" />
      <el-input v-model="query.bizNo" placeholder="业务单据号" clearable style="width: 180px" />
      <el-select v-model="query.action" placeholder="操作" clearable style="width: 130px">
        <el-option v-for="(name, value) in actionNames" :key="value" :label="name" :value="Number(value)" />
      </el-select>
      <el-date-picker v-model="query.startTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="开始时间" />
      <el-date-picker v-model="query.endTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="结束时间" />
      <el-button @click="query.current = 1; load()">查询</el-button>
    </div>
    <el-table :data="rows" border stripe>
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="companyId" label="公司" width="90" />
      <el-table-column prop="storeId" label="门店" width="90" />
      <el-table-column prop="userId" label="用户" width="90" />
      <el-table-column label="业务类型" width="130"><template #default="{ row }">{{ bizNames[row.bizType] ?? row.bizType }}</template></el-table-column>
      <el-table-column prop="bizId" label="单据 ID" width="100" />
      <el-table-column label="操作" width="100"><template #default="{ row }">{{ actionNames[row.action] ?? row.action }}</template></el-table-column>
      <el-table-column prop="requestId" label="请求链路 ID" min-width="180" />
      <el-table-column prop="createTime" label="时间" min-width="180" />
      <el-table-column prop="afterJson" label="变更内容" min-width="320" show-overflow-tooltip />
    </el-table>
    <el-pagination class="pagination" layout="total, prev, pager, next" :total="total" :page-size="query.size"
                   :current-page="query.current" @current-change="query.current = $event; load()" />
  </div>
</template>

<style scoped>
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
