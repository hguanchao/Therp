<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { erpApi } from '@/api/erp'

const question = ref('昨天哪些门店销售额下降超过 10%？')
const sourceId = ref<number | undefined>()
const purchaseOrderId = ref<number | undefined>()
const storeId = ref<number | undefined>()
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
</script>

<template>
  <div class="page">
    <div class="page-header"><h3>AI 辅助</h3></div>
    <div class="toolbar">
      <el-input-number v-model="storeId" :min="1" placeholder="门店 ID" />
      <el-button v-permission="'ai:replenishment:suggest'" :loading="loading" @click="call('ai/replenishments/suggest', { storeId })">补货建议</el-button>
      <el-input v-model="question" style="width: 320px" />
      <el-button v-permission="'ai:report:query'" :loading="loading" @click="call('ai/reports/query', { question })">报表问数</el-button>
      <el-input-number v-model="sourceId" :min="1" placeholder="来源单据 ID" />
      <el-button v-permission="'ai:voucher:suggest'" :loading="loading" @click="call('ai/vouchers/suggest', { sourceType: 1, sourceId })">凭证建议</el-button>
      <el-input-number v-model="purchaseOrderId" :min="1" placeholder="采购订单 ID" />
      <el-button v-permission="'ai:receipt:extract'" :loading="loading" @click="call('ai/receipts/extract', { purchaseOrderId })">收货单识别</el-button>
    </div>
    <pre class="result">{{ JSON.stringify(result, null, 2) }}</pre>
  </div>
</template>

<style scoped>
.result { background: #fff; padding: 12px; min-height: 240px; overflow: auto; }
</style>
