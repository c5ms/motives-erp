<template>
  <app-page :is-ready="detail.isReady" use-scrollbar>
    <template #buttons>
      <el-button-group>
        <el-button :disabled="!detail.data?.$action?.submit" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSubmit()">提交</el-button>
        <el-button :disabled="!detail.data?.$action?.delete" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
      </el-button-group>
    </template>
    <hero-header :title="detail.data?.no ?? 'VAS物料清单'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data?.customer?.name }}</span>
          <span>·</span>
          <span>{{ detail.data?.style?.styleNo }}</span>
          <span>·</span>
          <span>{{ detail.data?.style?.styleName }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态"><app-dict-render :dictionary="SysDictionary.VasBomStatus" :value="detail.data?.status" text/></hero-stat>
        <hero-stat label="物料需求">
          <app-tag v-if="detail.data?.mrpDirty" type="warning" text>需重新计算</app-tag>
          <app-tag v-else type="success" text>已计算</app-tag>
        </hero-stat>
      </template>
    </hero-header>

    <div class="space-y-1">
      <app-panel :icon="InfoFilled" title="基本信息">
        <template #buttons>
          <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSave()">保存</el-button>
          <el-button v-if="!detail.isEditing && detail.data?.$action?.edit" :icon="Edit" :loading="detail.isWriting" type="primary" @click="detail.startEdit()">修改</el-button>
          <el-button v-if="detail.isEditing" :icon="CircleClose" :loading="detail.isWriting" type="primary" @click="detail.cancelEdit()">取消</el-button>
        </template>
        <el-form ref="formRef" :disabled="!detail.isEditing" :model="detail.data" class="pr-8" label-width="8em">
          <el-form-item label="SKU维度">
            <el-checkbox v-model="detail.data!.configByOrder" :disabled="(detail.data?.items?.length || 0) > 0">按订单</el-checkbox>
            <el-checkbox v-model="detail.data!.configByColor" :disabled="(detail.data?.items?.length || 0) > 0">按颜色</el-checkbox>
            <el-checkbox v-model="detail.data!.configBySize" :disabled="(detail.data?.items?.length || 0) > 0">按尺码</el-checkbox>
            <div v-if="detail.data?.items?.length" class="text-amber-600 pl-2">已有物料配置，无法修改SKU维度</div>
          </el-form-item>
          <el-form-item label="备注" prop="remark"><el-input v-model.trim="detail.data!.remark" :rows="3" clearable maxlength="500" type="textarea"/></el-form-item>
        </el-form>
      </app-panel>

      <vas-bom-orders v-if="detail.data?.id" :vas-bom="detail.data!" @orders-changed="loadDetail"/>
      <vas-bom-sku-list v-if="detail.data?.id" :vas-bom="detail.data!" @saved="handleSkuSaved"/>

      <app-panel :icon="Odometer">
        <template #title>
          <div class="flex items-center w-full justify-between space-x-2">
            <span>物料需求</span>
            <el-button 
              :loading="mrpLoading.isLoading" 
              :disabled="!detail.data?.items?.length"
              type="primary" 
              @click="handleCalculateMrp()"
            >
              计算物料需求
            </el-button>
          </div>
        </template>
        <el-table v-loading="mrpLoading.isLoading" :data="state.mrpRequests" border empty-text="暂无物料需求（请先配置SKU物料，然后点击上方「计算物料需求」）" row-key="id" show-overflow-tooltip>
          <el-table-column v-slot="{row}" type="expand" width="50">
            <div class="p-4 pl-12 bg-sky-100">
              <el-table :data="row.items || []" border empty-text="该物料需求为空">
                <el-table-column v-slot="{row: item}" label="SKU编码" width="200">
                  <span>{{ item.vasBomItem?.skuCode || '-' }}</span>
                </el-table-column>
                <el-table-column v-slot="{row: item}" label="用料名称" width="150">
                  <span>{{ item.vasBomItem?.usageName || '-' }}</span>
                </el-table-column>
                <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="需求数量" prop="demandQty" width="120"/>
              </el-table>
            </div>
          </el-table-column>
          <el-table-column label="#" prop="id" width="60"/>
          <el-table-column v-slot="{row}" label="物料" min-width="280">
            <div class="space-y-0.5">
              <div class="flex items-center gap-2">
                <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="row.material?.category" plain/>
                <span class="font-semibold">{{ row.material?.invoiceName }}</span>
              </div>
              <div class="text-xs text-gray-500 flex flex-wrap gap-x-3 gap-y-0.5">
                <span v-if="row.material?.code">编号：{{ row.material.code }}</span>
                <span v-if="row.material?.supplierArticle">供应商品号：{{ row.material.supplierArticle }}</span>
                <span v-if="row.material?.color">颜色：{{ row.material.color }}</span>
                <span v-if="row.material?.specification">规格：{{ row.material.specification }}</span>
                <span v-if="row.material?.composition">成分：{{ row.material.composition }}</span>
              </div>
            </div>
          </el-table-column>
          <el-table-column v-slot="{row}" label="供应商" width="120">
            <span>{{ row.supplier?.name || '-' }}</span>
          </el-table-column>
          <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="需求数量" prop="demandQty" width="100"/>
          <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="已采购" width="100">
            <template #default="{row}">
              <span>{{ (row.purchaseQty || 0) + (row.transferQty || 0) }}</span>
            </template>
          </el-table-column>
          <el-table-column v-slot="{row}" align="center" label="采购进度" width="160">
            <progress-line :total="row.demandQty" :value="(row.purchaseQty||0)+(row.transferQty||0)" warning-if-overflow/>
          </el-table-column>
          <el-table-column v-slot="{row}" align="center" label="采购单位" width="80">
            <span>{{ row.material?.purchaseUnit || '-' }}</span>
          </el-table-column>
          <el-table-column v-slot="{row}" align="center" label="采购完成" width="100">
            <app-tag v-if="row.isCompleted" type="success">已完成</app-tag>
            <app-tag v-else type="info">未完成</app-tag>
          </el-table-column>
        </el-table>
      </app-panel>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {reactive, useTemplateRef, watch} from "vue";
import {Check, CircleClose, Delete, Edit, InfoFilled, Odometer} from "@element-plus/icons-vue";
import AppPage from "@/framework/layout/AppPage.vue";
import HeroHeader from "@/application/view/common/HeroHeader.vue";
import HeroStat from "@/application/view/common/HeroStat.vue";
import ProgressLine from "@/application/view/common/ProgressLine.vue";
import type {VasBomDto} from "@/application/model/dto/VasBomDto"
import type {MaterialRequestDto} from "@/application/model/dto/MaterialRequestDto"
import vasBomApi from "@/application/api/vasBomApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import AppTag from "@/framework/component/AppTag.vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import VasBomOrders from "@/application/view/domain/vas/VasBomOrders.vue";
import VasBomSkuList from "@/application/view/domain/vas/VasBomSkuList.vue";

const props = defineProps<{ id: number }>()
const emits = defineEmits(['deleted'])

const detail = useDataDetail<VasBomDto>()
const formRef = useTemplateRef<FormInstance>('formRef')
const mrpLoading = useLoading()

const state = reactive({mrpRequests: [] as MaterialRequestDto[]})

const loadDetail = async () => {
  try {
    detail.startLoading()
    const data = await vasBomApi.getById(props.id)
    detail.load(data)
    if (data.items?.length) {
      await loadMrpRequests()
    }
  } finally {
    detail.finishLoading()
  }
}

const loadMrpRequests = async () => {
  if (!props.id) return
  try {
    mrpLoading.startLoading()
    state.mrpRequests = await vasBomApi.listMaterialRequests(props.id)
  } finally {
    mrpLoading.finishLoading()
  }
}

const handleSave = async () => {
  try {
    await get(formRef)?.validate()
    detail.startWriting()
    const saved = await vasBomApi.update(detail.data!)
    detail.load(saved)
    detail.endEdit()
    Notifier.messageSuccess("已保存")
  } catch (e) {
    if (e !== 'cancel') {
      Notifier.messageError("保存失败: " + (e as Error).message)
    }
  } finally {
    detail.finishWriting()
  }
}

const handleSubmit = async () => {
  try {
    await Notifier.messageConfirm('确认提交该VAS清单吗？提交后将不可修改物料行。')
    detail.startWriting()
    const resp = await vasBomApi.submit(detail.data!.id!)
    detail.merge(resp)
    detail.endEdit()
    Notifier.messageSuccess('已提交')
    await loadDetail()
  } finally {
    detail.finishWriting()
  }
}

const handleDelete = async () => {
  try {
    await Notifier.messageConfirm('确认删除该VAS清单吗？')
    detail.startWriting()
    await vasBomApi.delete(detail.data!.id!)
    Notifier.messageSuccess('已删除')
    emits('deleted')
  } finally {
    detail.finishWriting()
  }
}

const handleSkuSaved = (vasBom: VasBomDto) => {
  detail.merge(vasBom)
}

const handleCalculateMrp = async () => {
  await Notifier.messageConfirm('将根据当前SKU物料配置计算物料需求，是否继续？')
  try {
    mrpLoading.startLoading()
    const result = await vasBomApi.calculateMaterialRequest(props.id)
    detail.merge(result.vasBom)
    state.mrpRequests = result.materialRequests
    Notifier.messageSuccess('物料需求已计算')
  } finally {
    mrpLoading.finishLoading()
  }
}

watch(() => props.id, loadDetail, {immediate: true})
</script>
