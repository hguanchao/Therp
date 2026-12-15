<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { request, download } from '@/api/http'
import { saveBlob } from '@/utils/download'

const errors = ref<{ row: number; message: string }[]>([])
const result = ref<{ total: number; success: number; failed: number } | null>(null)

async function downloadTemplate() {
  const blob = await download({ url: '/therp-erp/masterdata/import/templates/initial-stock', method: 'get' })
  saveBlob(blob, 'initial-stock-template.xlsx')
}

async function upload(options: { raw: File }) {
  if (!options.raw.name.toLowerCase().endsWith('.xlsx')) {
    ElMessage.warning('请选择 xlsx 文件')
    return
  }
  const form = new FormData()
  form.append('file', options.raw)
  try {
    const data = await request<{ total: number; success: number; failed: number; errors: { row: number; message: string }[] }>({
      url: '/therp-erp/masterdata/import/initial-stock', method: 'post', data: form,
      headers: { 'Content-Type': 'multipart/form-data' },
    })
    result.value = data
    errors.value = data.errors ?? []
    ElMessage.success(`导入完成：成功 ${data.success}，失败 ${data.failed}`)
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '导入失败')
  }
}
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>期初库存导入</h3>
      <el-button @click="downloadTemplate">下载模板</el-button>
      <el-upload :auto-upload="false" :show-file-list="false" accept=".xlsx" @change="upload">
        <el-button v-permission="'masterdata:storeProduct:save'" type="primary">导入 xlsx</el-button>
      </el-upload>
    </div>
    <el-alert title="模板字段：公司ID、仓库ID、商品ID、批号、生产日期、到期日期、数量、单位成本。批次商品必须填写批号和效期。"
              type="info" :closable="false" />
    <el-descriptions v-if="result" :column="3" border style="margin-top: 16px">
      <el-descriptions-item label="总行数">{{ result.total }}</el-descriptions-item>
      <el-descriptions-item label="成功">{{ result.success }}</el-descriptions-item>
      <el-descriptions-item label="失败">{{ result.failed }}</el-descriptions-item>
    </el-descriptions>
    <el-table v-if="errors.length" :data="errors" border style="margin-top: 16px">
      <el-table-column prop="row" label="Excel 行号" width="120" />
      <el-table-column prop="message" label="错误原因" />
    </el-table>
  </div>
</template>
