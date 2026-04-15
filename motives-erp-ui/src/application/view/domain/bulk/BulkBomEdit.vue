<template>
  <app-page :is-ready="planDetail.isReady" use-scrollbar>
    <hero-header :title="planDetail.data!.no ?? '物料清单'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ planDetail.data!.customer?.name ?? '-' }}</span>
          <span>·</span>
          <span>{{ planDetail.data!.style?.styleNo ?? '-' }}</span>
          <span>·</span>
          <span>{{ planDetail.data!.style?.styleName ?? '-' }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.BulkBomStatus" :value="planDetail.data!.status" text/>
        </hero-stat>
        <hero-stat label="物料需求">
            <app-tag v-if="planDetail.data?.mrpDirty" type="warning" text>需重新计算</app-tag>
            <app-tag v-else type="success" text>已计算</app-tag>
        </hero-stat>
      </template>
    </hero-header>
      <template #buttons>
        <el-button-group>
        <el-button v-if="BulkPlanService.canSubmit(planDetail.data!)" :icon="Check" :loading="planDetail.isWriting" type="success" @click="handleSubmit()">提交</el-button>
        <el-button v-if="BulkPlanService.canDelete(planDetail.data!)" :icon="Delete" :loading="planDetail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
      </el-button-group>
    </template>
    <div class="space-y-1">
      <div class="flex gap-1 mt-1">
        <app-panel :icon="InfoFilled" title="款式" class="w-55">
          <style-card :style="planDetail.data?.style"/>
        </app-panel>
        <app-panel :icon="Odometer"  title="物料清单信息" class="grow">
          <template #buttons>
            <el-button v-if="planDetail.isEditing" :icon="Document" :loading="planDetail.isWriting" type="success" @click="handleSavePlan()">保存</el-button>
            <el-button v-if="!planDetail.isEditing && BulkPlanService.canEdit(planDetail.data!)" :icon="Edit" :loading="planDetail.isWriting" type="primary" @click="planDetail.startEdit()">修改</el-button>
            <el-button v-if="planDetail.isEditing" :icon="CircleClose" :loading="planDetail.isWriting" type="primary" @click="planDetail.cancelEdit()">取消</el-button>
          </template>
          <template #default>
            <el-form ref="planForm" :disabled="!planDetail.isEditing" :model="planDetail.data" class="pr-8" label-width="6em">
              <el-form-item label="客户订单号">
                <div class="flex flex-wrap gap-1">
                  <app-tag v-for="(no, index) in planDetail.data!.pos" :key="index" plain>{{ no.po }}</app-tag>
                  <span v-if="!planDetail.data!.pos?.length" class="text-gray-400">-</span>
                </div>
              </el-form-item>
              <el-form-item label="成衣颜色">
                <div class="flex flex-wrap gap-1">
                  <app-tag v-for="(color, index) in planDetail.data?.colors" :key="index" plain>{{ color.color }}</app-tag>
                  <span v-if="!planDetail.data?.colors?.length" class="text-gray-400">-</span>
                </div>
              </el-form-item>
              <el-form-item class="col-span-2" label="成衣尺码">
                <div class="flex flex-wrap gap-1">
                  <app-tag v-for="(size, index) in planDetail.data?.sizes" :key="index" plain>{{ size.size }}</app-tag>
                  <span v-if="!planDetail.data?.sizes?.length" class="text-gray-400">-</span>
                </div>
              </el-form-item>
              <el-form-item class="col-span-4" label="清单备注" prop="remark">
                <el-input v-model.trim="planDetail.data.remark" :rows="3" clearable maxlength="500" type="textarea"/>
              </el-form-item>
            </el-form>
          </template>
        </app-panel>
        <app-panel v-if="planDetail.data?.id" :icon="Picture" title="图片集" class="w-70 shrink-0 hidden" >
          <template #buttons>
            <el-button v-if="planDetail.isEditing" size="small" type="primary" @click="selectAndUploadBomImage">上传图片</el-button>
          </template>
          <template #default>
            <div class="grid grid-cols-2 gap-2">
              <div v-for="img in planDetail.data?.images" :key="img.id" class="relative group ">
                <el-image  :src="bomImageUrl(img)"
                  class="w-30 h-30 rounded border border-gray-200 object-cover"
                  fit="cover"  />
                <el-button v-if="planDetail.isEditing"
                  :icon="Delete"
                  class="absolute -top-1 -right-1 opacity-90 group-hover:opacity-100"
                  circle
                  size="small"
                  type="danger"
                  @click="handleRemoveBomImage(img)"  />
              </div>
            </div>
            <el-empty v-if="!planDetail.data?.images?.length" class="h-50">
              <template #description>
                <div class="text-center text-xs">暂无图片，在编辑状态下可上传</div>
              </template>
            </el-empty>
          </template>
        </app-panel>
      </div>

      <bulk-bom-orders v-model:orders="state.orders" :plan="planDetail.data!" @orders-changed="loadPlan"/>

      <bulk-bom-group v-for="(group, index) in planDetail.data!.groups"
                      :key="group.id || index"
                      :group="group"
                      :plan="planDetail.data!"
                      @created="loadPlan()"
                      @deleted="loadPlan()"
                      @saved="loadPlan()"/>

<app-panel :icon="List">
        <template #title>
          <div class="flex items-center w-full justify-between space-x-2">
            <span>采购需求</span>
            <el-button :loading="materialPlansLoading.isLoading" type="primary" @click="handleCalculateMaterialRequest()">
              计算物料需求
            </el-button>
          </div>
        </template>
        <el-table v-loading="materialPlansLoading.isLoading"
                  :data="state.mrpPlans"
                  border
                  empty-text="暂无物料需求（点击上方计算物料需求生成）"
                  row-key="id"
                  show-overflow-tooltip>
          <el-table-column v-slot="{row}" type="expand" width="50">
            <div class="p-4 pl-12 bg-sky-100">
              <el-table :data="row.items || []" border empty-text="该物料需求为空">
                <el-table-column v-slot="{row: item}" label="订单项" width="300">
                  <div v-if="item.bulkOrderItem" class="space-x-1 flex flex-wrap">
                    <span class="text-blue-600">{{ item.bulkOrderItem.color || '-' }}</span>
                    <span>/</span>
                    <span class="text-green-600">{{ item.bulkOrderItem.size || '-' }}</span>
                    <span class="text-gray-400">×</span>
                    <span class="font-semibold">{{ item.bulkOrderItem.totalQuantity || 0 }}</span>
                  </div>
                </el-table-column>
                <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="订单数量" prop="bulkOrderItem.totalQuantity" width="110"/>
                <el-table-column :formatter="appGridFormatter.number(4)" align="right" label="采购单耗" prop="purchaseConsumption" width="110"/>
                <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="需求数量" prop="demandQty" width="100"/>
              </el-table>
            </div>
          </el-table-column>
          <el-table-column label="#" prop="id" width="60"/>
          <el-table-column v-slot="{row}" label="订单" width="120">
            <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="用途" width="80">
            <span>{{ row.bulkMaterial?.purpose || '-' }}</span>
          </el-table-column>
          <el-table-column v-slot="{row}" label="物料" min-width="300">
            <material-cell :material="row.material" :columns="2" show-main border/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="供应商" width="120">
            <span>{{ row.supplier?.shortName || row.supplier?.name || '-' }}</span>
          </el-table-column>
          <el-table-column v-slot="{row}" label="客户指定" width="80">
            <app-tag v-if="row.isCustomerSpecified" type="warning" size="small">客户指定</app-tag>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="需求数量" prop="demandQty" width="100"/>
          <el-table-column v-slot="{row}" :formatter="appGridFormatter.number(2)" align="right" label="已采购" width="100">
            <span>{{ (row.transferQty || 0) + (row.purchaseQty || 0) }}</span>
          </el-table-column>
          <el-table-column v-slot="{row}" align="center" label="进度" width="160">
            <progress-line :total="row.demandQty" :value="(row.transferQty||0)+(row.purchaseQty||0)" warning-if-overflow/>
          </el-table-column>
          <el-table-column :formatter="appGridFormatter.dict(bizDictionary.MaterialUnit)" align="center" label="采购单位" prop="material.purchaseUnit" width="80"/>
          <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="转换比率" prop="material.conversionRate" width="80"/>
          <el-table-column v-slot="{row}" align="center" label="采购完成" width="80">
            <app-tag v-if="row.isCompleted" type="success" size="small">已完成</app-tag>
            <app-tag v-else type="info" size="small">未完成</app-tag>
          </el-table-column>
        </el-table>
      </app-panel>

      <app-panel :icon="OfficeBuilding" class="mt-2">
        <template #title>
          <span>发料需求</span>
        </template>
        <el-table v-loading="materialPlansLoading.isLoading"
                  :data="state.productionRequests"
                  border
                  empty-text="暂无发料需求（需先计算物料需求，且有排产计划）"
                  row-key="id"
                  show-overflow-tooltip>
          <el-table-column label="#" prop="id" width="60"/>
          <el-table-column v-slot="{row}" label="工厂" width="120">
            <span>{{ row.factory?.shortName || row.factory?.name || '-' }}</span>
          </el-table-column>
          <el-table-column v-slot="{row}" label="订单" width="120">
            <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="用途" width="80">
            <span>{{ row.bulkMaterial?.purpose || '-' }}</span>
          </el-table-column>
          <el-table-column v-slot="{row}" label="物料" min-width="300">
            <material-cell :material="row.material" :columns="2" show-main border/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="供应商" width="120">
            <span>{{ row.supplier?.shortName || row.supplier?.name || '-' }}</span>
          </el-table-column>
          <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="需求数量" prop="productionDemandQty" width="100"/>
          <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="已收数量" prop="receivedQty" width="100"/>
          <el-table-column v-slot="{row}" align="center" label="收料进度" width="160">
            <progress-line :total="row.productionDemandQty" :value="row.receivedQty" warning-if-overflow/>
          </el-table-column>
          <el-table-column v-slot="{row}" align="center" label="齐料状态" width="80">
            <app-tag v-if="row.isReady" type="success" size="small">已齐料</app-tag>
            <app-tag v-else type="info" size="small">待收料</app-tag>
          </el-table-column>
        </el-table>
      </app-panel>

    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {reactive, useTemplateRef} from "vue";
import {Check, CircleClose, Delete, Document, Edit, InfoFilled, List, Odometer, OfficeBuilding, Picture} from "@element-plus/icons-vue";
import AppPage from "@/framework/layout/AppPage.vue";
import HeroHeader from "@/application/view/common/HeroHeader.vue";
import HeroStat from "@/application/view/common/HeroStat.vue";
import type {BulkBomDto} from "@/application/model/dto/BulkBomDto"
import bulkBomApi from "@/application/api/bulkBomApi.ts";
import sysFileApi from "@/application/api/sysFileApi.ts";
import utils from "@/framework/util/Utils.ts";
import notifier from "@/framework/util/Notifier.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import BulkBomOrders from "@/application/view/domain/bulk/BulkBomOrders.vue";
import type {BulkOrderDto} from "@/application/model/dto/BulkOrderDto"
import BulkBomGroup from "@/application/view/domain/bulk/BulkBomGroup.vue";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import AppTag from "@/framework/component/AppTag.vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import BulkPlanService from "@/application/service/BulkBomService.ts";
import type {MaterialRequestDto} from "@/application/model/dto/MaterialRequestDto"
import type {ProductionMaterialRequestDto} from "@/application/model/dto/ProductionMaterialRequestDto"
import {useLoading} from "@/framework/util/UseLoading.ts";
import bizDictionary from "@/application/dictionary/BizDictionary.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import ProgressLine from "@/application/view/common/ProgressLine.vue";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import StyleCard from "@/application/view/domain/style/StyleCard.vue";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'submit', 'deleted'])

const planDetail = useDataDetail<BulkBomDto>()
const planForm = useTemplateRef<FormInstance>('planForm')

const state = reactive({
  orders: [] as BulkOrderDto[],
  mrpPlans: [] as MaterialRequestDto[],
  productionRequests: [] as ProductionMaterialRequestDto[],
})

const materialPlansLoading = useLoading()

const BOM_IMAGE_DIRECTORY = '/bulkBom'

const bomImageUrl = (img: { id?: number }) => {
  const id = img?.id
  return id ? sysFileApi.getPreviewUrl(id) : ''
}

const selectAndUploadBomImage = async () => {
  if (!planDetail.data?.id) return
  try {
    const files = await utils.files.select({ accept: 'image/*' })
    const file = files[0]
    if (!file) return
    const result = await sysFileApi.upload(BOM_IMAGE_DIRECTORY, file).await()
    if (result?.id != null) {
      const added = await bulkBomApi.addImage(planDetail.data.id, result.id)
      if (!planDetail.data.images) planDetail.data.images = []
      planDetail.data.images.push(added)
      notifier.messageSuccess('图片已添加')
    }
  } catch (e) {
    if ((e as Error)?.message !== '未选择文件') {
      notifier.messageError('上传失败: ' + (e as Error).message)
    }
  }
}

const handleRemoveBomImage = async (img: { id?: number }) => {
  if (img?.id == null || !planDetail.data?.id) return
  try {
    await notifier.messageConfirm('确定删除该图片吗？')
    await bulkBomApi.removeImage(planDetail.data.id, img.id)
    if (planDetail.data?.images) {
      planDetail.data.images = planDetail.data.images.filter((i) => i.id !== img.id)
    }
    notifier.messageSuccess('已删除')
  } catch (e) {
    if (e !== 'cancel') notifier.messageError('删除失败')
  }
}

const loadMaterialPlans = async () => {
  if (!planDetail.data?.id) return
  try {
    materialPlansLoading.startLoading()
    state.mrpPlans = await bulkBomApi.listMaterialPlan(planDetail.data.id)
    state.productionRequests = await bulkBomApi.listProductionMaterialRequests(planDetail.data.id)
  } catch (e) {
    console.error('加载物料需求失败:', e)
  } finally {
    materialPlansLoading.finishLoading()
  }
}

const handleCalculateMaterialRequest = async () => {
  if (!planDetail.data?.id) {
    notifier.messageWarning('物料清单尚未保存，无法计算物料需求')
    return
  }
  await notifier.messageConfirm('将根据当前订单与BOM配置重新计算物料需求，是否继续？')
  try {
    materialPlansLoading.startLoading()
    state.mrpPlans = await bulkBomApi.calculateMaterialRequest(planDetail.data.id)
    const updatedPlan = await bulkBomApi.getById(planDetail.data.id)
    planDetail.load(updatedPlan)
    notifier.messageSuccess('物料需求已计算完成')
  } catch (e) {
    notifier.messageError('计算物料需求失败: ' + (e as Error).message)
  } finally {
    materialPlansLoading.finishLoading()
  }
}

const loadPlan = async () => {
  try {
    planDetail.startLoading();
    const plan = await bulkBomApi.getById(props.id);
    planDetail.load(plan)
    await loadMaterialPlans()
  } finally {
    planDetail.finishLoading();
  }
};

const handleSavePlan = async () => {
  try {
    await get(planForm)?.validate();
    planDetail.startWriting();
    const savedPlan = await bulkBomApi.save(planDetail.data);
    planDetail.load(savedPlan);
    planDetail.endEdit()
    notifier.messageSuccess("物料清单信息已保存");
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存物料清单失败:', e);
      notifier.messageError("保存失败: " + (e as Error).message);
    }
  } finally {
    planDetail.finishWriting();
  }
}

const handleSubmit = async () => {
  try {
    await notifier.messageConfirm('确认提交该物料清单吗？');
    planDetail.startWriting();
    const resp = await bulkBomApi.submit(planDetail.data!.id!);
    planDetail.merge(resp);
    planDetail.endEdit()
    notifier.messageSuccess('物料清单提交成功');
    emits('submit');
    await loadPlan()
  } finally {
    planDetail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await notifier.messageConfirm('确认删除该物料清单吗？');
    planDetail.startWriting();
    await bulkBomApi.delete(planDetail.data!.id!);
    notifier.messageSuccess('物料清单删除成功');
    emits('deleted');
  } catch (error) {
    console.error('删除物料清单失败:', error);
  } finally {
    planDetail.finishWriting();
  }
};


loadPlan()
</script>
