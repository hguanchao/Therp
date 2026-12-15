<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { erpApi } from '@/api/erp'
import { request } from '@/api/http'

const active = ref('assistant')
const question = ref('昨天哪些门店销售额下降超过 10%？')
const sourceId = ref<number | undefined>()
const purchaseOrderId = ref<number | undefined>()
const storeId = ref<number | undefined>()
const file = ref<File | null>(null)
const result = ref<unknown>(null)
const loading = ref(false)

async function call(url: string, body: Record<string, unknown>) {
  loading.value = true
  try {
    result.value = await erpApi.post(url, body)
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : 'AI 调用失败')
  } finally {
    loading.value = false
  }
}

async function get(url: string, params?: Record<string, unknown>) {
  loading.value = true
  try {
    result.value = await erpApi.get(url, params)
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : 'AI 查询失败')
  } finally {
    loading.value = false
  }
}

async function extractReceipt() {
  if (!file.value || !purchaseOrderId.value) {
    ElMessage.warning('请选择采购订单和收货单文件')
    return
  }
  loading.value = true
  try {
    const form = new FormData()
    form.append('file', file.value)
    form.append('purchaseOrderId', String(purchaseOrderId.value))
    result.value = await request({ url: '/therp-erp/ai/receipts/extract/file', method: 'post', data: form,
      headers: { 'Content-Type': 'multipart/form-data' } })
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '识别失败')
  } finally {
    loading.value = false
  }
}

async function loadAdmin() {
  await get('ai/feedback/stats')
}
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>AI 中心</h3>
      <el-radio-group v-model="active">
        <el-radio-button value="assistant">AI 辅助</el-radio-button>
        <el-radio-button value="admin">AI 管理</el-radio-button>
      </el-radio-group>
    </div>

    <div v-if="active === 'assistant'" class="toolbar">
      <el-input-number v-model="storeId" :min="1" placeholder="门店 ID" />
      <el-button v-permission="'ai:replenishment:suggest'" :loading="loading" @click="call('ai/replenishments/suggest', { storeId })">补货建议</el-button>
      <el-input v-model="question" style="width: 320px" />
      <el-button v-permission="'ai:report:query'" :loading="loading" @click="call('ai/reports/query', { question })">报表问数</el-button>
      <el-input-number v-model="sourceId" :min="1" placeholder="来源单据 ID" />
      <el-button v-permission="'ai:voucher:suggest'" :loading="loading" @click="call('ai/vouchers/suggest', { sourceType: 1, sourceId })">凭证建议</el-button>
      <el-input-number v-model="purchaseOrderId" :min="1" placeholder="采购订单 ID" />
      <el-upload :auto-upload="false" :limit="1" accept=".png,.jpg,.jpeg,.pdf" @change="(uploadFile: any) => file = uploadFile.raw">
        <el-button>选择收货单文件</el-button>
      </el-upload>
      <el-button v-permission="'ai:receipt:extract'" :loading="loading" @click="extractReceipt">收货单识别</el-button>
    </div>

    <div v-else class="toolbar">
      <el-button v-permission="'ai:call-log:pageList'" :loading="loading" @click="loadAdmin">反馈统计</el-button>
      <el-button v-permission="'ai:call-log:pageList'" :loading="loading" @click="get('ai/call-logs', { current: 1, size: 20 })">调用日志</el-button>
      <div>场景开关与提示词版本由运维脚本维护，不在业务页面开放。</div>
    </div>

    <pre class="result">{{ JSON.stringify(result, null, 2) }}</pre>
  </div>
</template>

<style scoped>
.result { background: #fff; padding: 12px; min-height: 240px; overflow: auto; }
.toolbar { flex-wrap: wrap; }
</style>
