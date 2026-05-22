<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { createActivity } from '@/api/activity'
import type { ActivityCreateDTO, ActivityType } from '@/types/activity'

const router = useRouter()
const formRef = ref<FormInstance>()
const submitting = ref(false)

const form = reactive<ActivityCreateDTO>({
  name: '',
  type: 'LOTTERY',
  startTime: '',
  endTime: '',
})

const rules: FormRules = {
  name: [
    { required: true, message: '请输入活动名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' },
  ],
  type: [{ required: true, message: '请选择活动类型', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
}

const typeOptions: { label: string; value: ActivityType }[] = [
  { label: '抽奖', value: 'LOTTERY' },
  { label: '促销', value: 'PROMOTION' },
  { label: '签到', value: 'CHECK_IN' },
  { label: '互动', value: 'INTERACTIVE' },
]

async function handleSubmit() {
  await formRef.value?.validate()
  submitting.value = true
  try {
    await createActivity(form)
    ElMessage.success('活动创建成功')
    router.push('/activity')
  } finally {
    submitting.value = false
  }
}

function handleCancel() {
  router.push('/activity')
}
</script>

<template>
  <div class="activity-create">
    <el-page-header @back="handleCancel" title="返回活动列表">
      <template #content>
        <span class="page-title">创建活动</span>
      </template>
    </el-page-header>

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="100px"
      style="max-width: 600px; margin-top: 24px;"
    >
      <el-form-item label="活动名称" prop="name">
        <el-input v-model="form.name" placeholder="请输入活动名称" />
      </el-form-item>

      <el-form-item label="活动类型" prop="type">
        <el-select v-model="form.type" placeholder="请选择活动类型" style="width: 100%;">
          <el-option
            v-for="opt in typeOptions"
            :key="opt.value"
            :label="opt.label"
            :value="opt.value"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="开始时间" prop="startTime">
        <el-date-picker
          v-model="form.startTime"
          type="datetime"
          placeholder="选择开始时间"
          style="width: 100%;"
        />
      </el-form-item>

      <el-form-item label="结束时间" prop="endTime">
        <el-date-picker
          v-model="form.endTime"
          type="datetime"
          placeholder="选择结束时间"
          style="width: 100%;"
        />
      </el-form-item>

      <el-form-item>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">创建</el-button>
        <el-button @click="handleCancel">取消</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<style scoped>
.activity-create {
  background: #fff;
  padding: 24px;
  border-radius: 4px;
}

.page-title {
  font-size: 16px;
  font-weight: 500;
}
</style>
