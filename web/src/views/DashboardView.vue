<script setup lang="ts">
import { ref } from 'vue'
import { erpApi } from '@/api/erp'

const settlements = ref(0)
const pendingSales = ref(0)

erpApi.page<unknown>('settlements', { current: 1, size: 1 }).then((page) => {
  settlements.value = page.total
}).catch(() => {})
erpApi.page<unknown>('pos/sales', { current: 1, size: 1, syncStatus: 3 }).then((page) => {
  pendingSales.value = page.total
}).catch(() => {})
</script>

<template>
  <div class="page">
    <el-row :gutter="12">
      <el-col :span="8">
        <el-card><div class="metric">日结单总数</div><strong class="value">{{ settlements }}</strong></el-card>
      </el-col>
      <el-col :span="8">
        <el-card><div class="metric">离线冲突待处理</div><strong class="value">{{ pendingSales }}</strong></el-card>
      </el-col>
      <el-col :span="8">
        <el-card><div class="metric">当前后端</div><strong class="value">therp-erp</strong></el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.metric { color: #667085; }
.value { font-size: 28px; }
</style>
