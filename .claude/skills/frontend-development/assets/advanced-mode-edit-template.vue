<!--
  高级模式模板：详情页
  适用：BulkOrderEdit、MaterialPurchaseContractEdit 等
  参考：BulkOrderEdit.vue
  子组件 props 规范：优先传聚合根 DTO；子组件若有本地编辑态/缓存，需 watch 聚合根变化刷新（见 references/dto-props-and-refresh.md）
-->
<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">
    <!-- 流程控制按钮：放 app-page #buttons -->
    <template #buttons>
      <el-button-group>
        <el-button :disabled="!detail.data?.$action?.submit" :icon="Upload" :loading="detail.isWriting" type="success" @click="handleSubmit">提交</el-button>
        <el-button :disabled="!detail.data?.$action?.revoke" :icon="RefreshLeft" :loading="detail.isWriting" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button :disabled="!detail.data?.$action?.delete" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>
    
    <!-- 单据头：hero-header -->
    <hero-header :title="detail.data!.no ?? 'XXX 单'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data!.customer?.shortName ?? '-' }}</span>
          <span>·</span>
          <span>{{ detail.data!.style?.styleNo ?? '-' }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.XxxStatus" :value="detail.data!.status" text/>
        </hero-stat>
        <hero-stat label="总金额">
          {{ utils.formatter.money(detail.data!.totalAmount, {currency: detail.data!.currency}) }}
        </hero-stat>
      </template>
    </hero-header>
    
    <!-- 多区块：app-panel -->
    <div class="space-y-1">
      <!-- 基本信息 -->
      <app-panel :icon="InfoFilled" title="基本信息">
        <!-- 编辑控制：放 app-panel #buttons -->
        <template #buttons>
          <el-button-group>
            <el-button v-if="!detail.isEditing" :disabled="!detail.data?.$action?.edit" :icon="Edit" :loading="detail.isWriting" type="primary" @click="detail.startEdit()">编辑</el-button>
            <el-button v-if="detail.isEditing" :disabled="!detail.data?.$action?.edit" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSave">保存</el-button>
            <el-button v-if="detail.isEditing" :disabled="!detail.data?.$action?.edit" :icon="Back" :loading="detail.isWriting" type="primary" @click="handleCancelEdit">取消</el-button>
          </el-button-group>
        </template>
        
        <el-form ref="formRef" :disabled="!detail.isEditing" :model="detail.data" class="grid grid-cols-4" label-width="7em">
          <el-form-item label="客户订单号" prop="po">
            <el-input v-model.trim="detail.data.po" clearable/>
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <app-dict-render :dictionary="SysDictionary.XxxStatus" :value="detail.data!.status"/>
          </el-form-item>
        </el-form>
      </app-panel>
      
      <!-- 子面板 -->
      <!-- 子组件优先只接收聚合根 DTO（避免散装 props），保存后通过事件通知父组件决定是否 reload -->
      <xxx-items :xxx="detail.data!" @saved="load"/>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { useTemplateRef, onMounted } from "vue"
import { Upload, RefreshLeft, Delete, Check, Edit, Back } from "@icon-park/vue-next"
import type { FormInstance } from "element-plus"
import AppPage from "@/framework/component/AppPage.vue"
import AppPanel from "@/framework/component/AppPanel.vue"
import HeroHeader from "@/framework/component/HeroHeader.vue"
import HeroStat from "@/framework/component/HeroStat.vue"
import AppDictRender from "@/framework/component/AppDictRender.vue"
import useDataDetail from "@/framework/util/useDataDetail"
import Notifier from "@/framework/util/Notifier"
import SysDictionary from "@/application/dictionary/SysDictionary"
import xxxApi from "@/application/api/xxxApi"
import type { XxxDto } from "@/application/model/dto/XxxDto"
import XxxItems from './XxxItems.vue'

const props = defineProps<{ id: number }>()
const emits = defineEmits(['deleted', 'saved'])
const detail = useDataDetail<XxxDto>()
const formRef = useTemplateRef<FormInstance>('formRef')

const load = async () => {
  try {
    detail.startLoading()
    const data = await xxxApi.getById(props.id)
    detail.load(data)
  } finally {
    detail.finishLoading()
  }
}

const handleSave = async () => {
  await get(formRef)?.validate()
  try {
    detail.startWriting()
    const saved = await xxxApi.save(detail.data!)
    detail.merge(saved)
    detail.endEdit()
    get(formRef)?.clearValidate()
    Notifier.messageSuccess("已保存")
    emits('saved')
  } finally {
    detail.finishWriting()
  }
}

const handleCancelEdit = () => {
  detail.cancelEdit()
  get(formRef)?.clearValidate()
}

const handleSubmit = async () => {
  await Notifier.messageConfirm('确定提交？')
  try {
    detail.startWriting()
    await xxxApi.submit(props.id)
    detail.merge(await xxxApi.getById(props.id))
    detail.endEdit()
    Notifier.messageSuccess("已提交")
    emits('saved')
  } finally {
    detail.finishWriting()
  }
}

const handleRevoke = async () => {
  await Notifier.messageConfirm('确定撤销？')
  try {
    detail.startWriting()
    await xxxApi.revoke(props.id)
    detail.merge(await xxxApi.getById(props.id))
    Notifier.messageSuccess("已撤销")
    emits('saved')
  } finally {
    detail.finishWriting()
  }
}

const handleDelete = async () => {
  await Notifier.messageConfirm('确定删除？')
  try {
    detail.startWriting()
    await xxxApi.delete(props.id)
    emits('deleted')
  } finally {
    detail.finishWriting()
  }
}

onMounted(load)
</script>
