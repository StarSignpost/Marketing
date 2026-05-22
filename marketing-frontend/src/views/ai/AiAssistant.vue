<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { MagicStick } from '@element-plus/icons-vue'
import { generateConfig } from '@/api/ai'

const userInput = ref('')
const loading = ref(false)
const configResult = ref('')

async function handleGenerate() {
  if (!userInput.value.trim()) {
    ElMessage.warning('请输入活动描述')
    return
  }
  loading.value = true
  configResult.value = ''
  try {
    const { data } = await generateConfig(userInput.value)
    configResult.value = typeof data.data === 'string' ? data.data : JSON.stringify(data.data, null, 2)
  } finally {
    loading.value = false
  }
}

function handleApply() {
  ElMessage.info('一键应用配置功能待活动创建接口扩展后完善')
}
</script>

<template>
  <div class="ai-assistant">
    <h2><el-icon><MagicStick /></el-icon> AI 配置助手</h2>
    <p class="desc">用自然语言描述你想要的营销活动，AI 自动生成配置。</p>

    <el-input
      v-model="userInput"
      type="textarea"
      :rows="3"
      placeholder="例如：创建一个双十一大转盘抽奖活动，包含一等奖iPhone、二等奖耳机、三等奖优惠券"
      style="margin-top: 16px;"
    />

    <div style="margin-top: 16px;">
      <el-button type="primary" :loading="loading" @click="handleGenerate">生成配置</el-button>
    </div>

    <template v-if="configResult">
      <el-divider />
      <h3>生成的配置</h3>
      <el-input
        v-model="configResult"
        type="textarea"
        :rows="12"
        readonly
        class="config-output"
      />
      <el-button type="success" style="margin-top: 12px;" @click="handleApply">一键应用</el-button>
    </template>
  </div>
</template>

<style scoped>
.ai-assistant {
  background: #fff;
  padding: 24px;
  border-radius: 4px;
}

.desc {
  color: #909399;
  margin-top: 8px;
}

.config-output :deep(textarea) {
  font-family: 'Courier New', monospace;
  font-size: 13px;
}
</style>
