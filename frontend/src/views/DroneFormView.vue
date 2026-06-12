<template>
  <!-- 无人机表单页 —— 新增/编辑共用，通过路由名区分模式 -->
  <div class="form-container">
    <h2>{{ isEdit ? '编辑无人机' : '新增无人机' }}</h2>

    <!-- 成功提示条：AI 属性生成完成时显示 -->
    <div v-if="message" class="alert alert-success alert-dismissible">
      {{ message }}
      <button type="button" class="close" @click="message = ''"><span>&times;</span></button>
    </div>

    <!-- AI 属性生成卡片 —— 仅在新增模式下显示，编辑模式下已有数据无需 AI 生成 -->
    <div v-if="!isEdit" class="card mb-3">
      <div class="card-header"><strong>AI 属性生成</strong></div>
      <div class="card-body">
        <div class="form-row">
          <div class="col"><input v-model="aiForm.droneCode" class="form-control" placeholder="编号" /></div>
          <div class="col"><input v-model="aiForm.droneName" class="form-control" placeholder="名称" /></div>
          <div class="col"><input v-model="aiForm.droneType" class="form-control" placeholder="类型" /></div>
          <div class="col-auto"><button class="btn btn-info" @click="handleAiGenerate">AI 自动生成属性</button></div>
        </div>
      </div>
    </div>

    <!--
      无人机属性表单 —— 所有字段均为必填，使用 Bootstrap 表单样式。
      编辑模式下会通过 onMounted 从后端加载已有数据填充表单。
    -->
    <form @submit.prevent="handleSave">
      <!-- 第一行：编号、名称、类型 -->
      <div class="form-row">
        <div class="form-group col-md-4">
          <label>编号</label>
          <input v-model="form.droneCode" type="text" class="form-control" required />
        </div>
        <div class="form-group col-md-4">
          <label>名称</label>
          <input v-model="form.droneName" type="text" class="form-control" required />
        </div>
        <div class="form-group col-md-4">
          <label>类型</label>
          <input v-model="form.droneType" type="text" class="form-control" required />
        </div>
      </div>

      <!-- 第二行：最大载重、最大航程、电池容量（数字输入） -->
      <div class="form-row">
        <div class="form-group col-md-4">
          <label>最大载重(kg)</label>
          <input v-model.number="form.maxPayload" type="number" step="0.1" min="0.1" class="form-control" required />
        </div>
        <div class="form-group col-md-4">
          <label>最大航程(km)</label>
          <input v-model.number="form.maxRange" type="number" step="0.1" min="0.1" class="form-control" required />
        </div>
        <div class="form-group col-md-4">
          <label>电池容量(mAh)</label>
          <input v-model.number="form.batteryCapacity" type="number" step="100" min="1" class="form-control" required />
        </div>
      </div>

      <!-- 第三行：状态下拉选择 -->
      <div class="form-row">
        <div class="form-group col-md-4">
          <label>状态</label>
          <select v-model="form.status" class="form-control" required>
            <option value="IDLE">IDLE</option>
            <option value="RUNNING">RUNNING</option>
            <option value="MAINTAINING">MAINTAINING</option>
          </select>
        </div>
      </div>

      <!-- 操作按钮 -->
      <button type="submit" class="btn btn-primary mr-2" :disabled="saving">
        <span v-if="saving" class="spinner-border spinner-border-sm mr-1"></span>
        保存
      </button>
      <button type="button" class="btn btn-secondary" @click="$router.push('/drones')">返回列表</button>
    </form>
  </div>
</template>

<script setup>
/**
 * 无人机表单页 —— 新增与编辑共用同一个组件。
 *
 * 模式区分：
 *   - 新增：路由名为 DroneCreate，isEdit=false，表单初始为空，显示 AI 生成区域
 *   - 编辑：路由名为 DroneEdit，isEdit=true，onMounted 时从后端加载数据填充表单
 *
 * AI 属性生成：
 *   输入编号/名称/类型其中之一，调用 POST /api/drones/ai-generate 获取建议值，
 *   自动填充到表单中，用户确认后可保存。generatedByAi 标记会随表单提交。
 */
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getDrone, createDrone, updateDrone, aiGenerate } from '../api/drone'

const route = useRoute()
const router = useRouter()

/** 保存按钮 loading 状态 */
const saving = ref(false)
/** 提示信息（AI 生成完成时显示） */
const message = ref('')
/** 是否由 AI 生成属性，随表单一起提交 */
const generatedByAi = ref(false)

/** 根据路由名判断当前是否为编辑模式 */
const isEdit = computed(() => route.name === 'DroneEdit')
/** 编辑模式下从路由参数中提取无人机 ID */
const droneId = computed(() => route.params.id ? Number(route.params.id) : null)

/** 无人机属性表单数据（双向绑定） */
const form = reactive({
  droneCode: '',
  droneName: '',
  droneType: '',
  maxPayload: undefined,
  maxRange: undefined,
  batteryCapacity: undefined,
  status: 'IDLE'            // 默认状态
})

/** AI 生成区域的输入数据（独立于主表单） */
const aiForm = reactive({ droneCode: '', droneName: '', droneType: '' })

/**
 * 表单校验 —— 检查所有必填字段是否已填写。
 * @returns {boolean} true=校验通过，false=有未填字段
 */
function validateForm() {
  if (!form.droneCode || !form.droneName || !form.droneType) {
    alert('请填写编号、名称和类型')
    return false
  }
  if (form.maxPayload == null || form.maxRange == null || form.batteryCapacity == null) {
    alert('请填写载重、航程和电池容量')
    return false
  }
  return true
}

/**
 * AI 属性生成 —— 调用后端算法接口，将返回的建议值填入主表单。
 * 生成成功后设置 generatedByAi=true，保存时传给后端记录。
 */
async function handleAiGenerate() {
  try {
    const res = await aiGenerate(aiForm.droneCode, aiForm.droneName, aiForm.droneType)
    const data = res.data
    form.droneCode = data.droneCode
    form.droneName = data.droneName
    form.droneType = data.droneType
    form.maxPayload = data.maxPayload
    form.maxRange = data.maxRange
    form.batteryCapacity = data.batteryCapacity
    form.status = data.status
    generatedByAi.value = true
    message.value = 'AI 属性生成完成，请确认后保存'
  } catch (e) {
    // 错误已在请求拦截器中处理
  }
}

/**
 * 保存表单 —— 新增或编辑。
 * 先触发表单校验，校验通过后根据 isEdit 调用对应 API。
 * 保存成功后跳回列表页。
 */
async function handleSave() {
  if (!validateForm()) return

  saving.value = true
  try {
    if (isEdit.value) {
      await updateDrone(droneId.value, { ...form }, generatedByAi.value)
    } else {
      await createDrone({ ...form }, generatedByAi.value)
    }
    router.push('/drones')
  } catch (e) {
    // 错误已在拦截器中处理
  } finally {
    saving.value = false
  }
}

/**
 * 组件挂载时 —— 编辑模式下从后端加载已有数据填充表单。
 * 新增模式下不执行任何操作（表单保持空白）。
 */
onMounted(async () => {
  if (isEdit.value) {
    const res = await getDrone(droneId.value)
    const d = res.data
    form.droneCode = d.droneCode
    form.droneName = d.droneName
    form.droneType = d.droneType
    form.maxPayload = d.maxPayload
    form.maxRange = d.maxRange
    form.batteryCapacity = d.batteryCapacity
    form.status = d.status
  }
})
</script>

<style scoped>
.form-container { max-width: 960px; margin: 0 auto; padding: 24px; }
</style>
