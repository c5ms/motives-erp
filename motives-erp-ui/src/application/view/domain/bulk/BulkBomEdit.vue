<template>
  <app-page :is-ready="planDetail.isReady" use-scrollbar>
    <hero-header :title="planDetail.data!.no ?? '物料清单'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ planDetail.data!.customer?.shortName }}</span>
          <span>·</span>
          <span>{{ planDetail.data!.style?.bulkStyleNo ?? '-' }}</span>
          <span>·</span>
          <span>{{ planDetail.data!.style?.styleName ?? '-' }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.BulkBomStatus" :value="planDetail.data!.status" />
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
          <style-card :style="planDetail.data?.style" />
        </app-panel>
        <app-panel :icon="Odometer" title="物料清单信息" class="grow">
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
                <el-input v-model.trim="planDetail.data.remark" :rows="3" clearable maxlength="500" type="textarea" />
              </el-form-item>
            </el-form>
          </template>
        </app-panel>
        <app-panel v-if="planDetail.data?.id" :icon="Picture" title="图片集" class="w-70 shrink-0 hidden">
          <template #buttons>
            <el-button v-if="planDetail.isEditing" size="small" type="primary" @click="selectAndUploadBomImage">上传图片</el-button>
          </template>
          <template #default>
            <div class="grid grid-cols-2 gap-2">
              <div v-for="img in planDetail.data?.images" :key="img.id" class="relative group">
                <el-image :src="bomImageUrl(img)" class="w-30 h-30 rounded border border-gray-200 object-cover" fit="cover" />
                <el-button v-if="planDetail.isEditing" :icon="Delete" class="absolute -top-1 -right-1 opacity-90 group-hover:opacity-100" circle size="small" type="danger" @click="handleRemoveBomImage(img)" />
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

      <bulk-bom-orders v-model:orders="state.orders" :plan="planDetail.data!" @orders-changed="loadPlan" />

      <bulk-bom-group v-for="(group, index) in planDetail.data!.groups" :key="group.id || index" :group="group" :plan="planDetail.data!" @created="loadPlan()" @deleted="loadPlan()" @saved="loadPlan()" />

      <app-panel :icon="List">
        <template #title>
          <div class="flex items-center w-full justify-between space-x-2">
            <span>物料需求</span>
            <el-button :loading="materialPlansLoading.isLoading" type="primary" @click="handleCalculateMaterialRequest()">计算物料需求</el-button>
          </div>
        </template>
        <el-table v-loading="materialPlansLoading.isLoading" :data="state.mrpPlans" border empty-text="暂无物料需求（点击上方计算物料需求生成）" row-key="id" show-overflow-tooltip>
          <el-table-column v-slot="{ row }" type="expand" width="50">
            <div class="p-4 pl-12 bg-sky-100">
              <el-table :data="row.items || []" border empty-text="该物料需求为空">
                <el-table-column v-slot="{ row: item }" label="订单项" width="300">
                  <div v-if="item.bulkOrderItem" class="space-x-1 flex flex-wrap">
                    <span class="text-blue-600">{{ item.bulkOrderItem.color || '-' }}</span>
                    <span>/</span>
                    <span class="text-green-600">{{ item.bulkOrderItem.size || '-' }}</span>
                    <span class="text-gray-400">×</span>
                    <span class="font-semibold">{{ item.bulkOrderItem.totalQuantity || 0 }}</span>
                  </div>
                </el-table-column>
                <el-table-column :formatter="appGridFormatter.number()" align="right" label="订单数量" prop="bulkOrderItem.totalQuantity" width="110" />
                <el-table-column :formatter="appGridFormatter.number()" align="right" label="采购单耗" prop="purchaseConsumption" width="110" />
                <el-table-column :formatter="appGridFormatter.number()" align="right" label="需求数量" prop="demandQty" width="100" />
              </el-table>
            </div>
          </el-table-column>
          <el-table-column label="订单编号" width="120">
            <template #default="{ row }">
              <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no" />
            </template>
          </el-table-column>
          <el-table-column label="PO号" width="150">
            <template #default="{ row }">
              {{ row.bulkOrder?.po }}{{ row.bulkOrder?.poItem ? '-' + row.bulkOrder.poItem : '' }}
            </template>
          </el-table-column>
          <el-table-column label="订单数量" width="100" align="right">
            <template #default="{ row }">
              {{ utils.formatter.number(row.bulkOrder?.totalOrderQuantity || 0, { digits: 0 }) }}
            </template>
          </el-table-column>
          <el-table-column label="订单颜色" prop="bulkOrder.color" width="80" />
          <el-table-column label="物料类别" width="90" align="center">
            <template #default="{ row }">
              <app-dict-render v-if="row.material?.category" :dictionary="SysDictionary.MaterialCategory" :value="row.material.category" />
            </template>
          </el-table-column>
          <el-table-column label="开票品名" prop="material.invoiceName" width="150" show-overflow-tooltip />
          <el-table-column label="供应商品号" prop="material.supplierArticle" width="120" show-overflow-tooltip />
          <el-table-column label="物料颜色" prop="material.color" width="80" />
          <el-table-column label="规格" prop="material.specification" width="100" show-overflow-tooltip />
          <el-table-column label="成分" prop="material.composition" width="100" show-overflow-tooltip />
          <el-table-column label="供应商简称" prop="supplier.shortName" width="120" />
          <el-table-column label="供应商编码" prop="supplier.code" width="100" />
          <el-table-column label="采购岗位" width="120">
            <template #default="{ row }">
              {{ row.purchasePosition?.name || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="用途" prop="bulkMaterial.purpose" width="100" />
          <el-table-column label="客户指定" width="80" align="center">
            <template #default="{ row }">
              {{ row.bulkMaterial?.isCustomerSpecified ? '是' : '否' }}
            </template>
          </el-table-column>
          <el-table-column label="采购单耗" width="80" align="right">
            <template #default="{ row }">
              {{ row.bulkMaterial?.purchaseConsumption }}
            </template>
          </el-table-column>
          <el-table-column label="采购需求量" width="90" align="right">
            <template #default="{ row }">
              {{ utils.formatter.number(row.demandQty || 0, { digits: 2 }) }}
            </template>
          </el-table-column>
          <el-table-column label="采购量" width="80" align="right">
            <template #default="{ row }">
              <span class="text-orange-600">{{ utils.formatter.number(row.purchaseQty || 0, { digits: 2 }) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="调拨量" width="80" align="right">
            <template #default="{ row }">
              <span class="text-blue-600">{{ utils.formatter.number(row.transferQty || 0, { digits: 2 }) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="待采购量" width="80" align="right">
            <template #default="{ row }">
              <span :class="getPendingQtyClass(row)">{{ utils.formatter.number(row.pendingQty || 0, { digits: 2 }) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="采购状态" width="80" align="center">
            <template #default="{ row }">
              <app-tag v-if="row.isPurchased" type="success" size="small">已采购</app-tag>
              <app-tag v-else type="warning" size="small">待采购</app-tag>
            </template>
          </el-table-column>
          <el-table-column label="采购进度" width="150">
            <template #default="{ row }">
              <progress-line :total="row.demandQty || 0" :value="(row.purchaseQty || 0) + (row.transferQty || 0)" percentage-mode warning-if-overflow />
            </template>
          </el-table-column>
          <el-table-column label="工厂简称" width="120">
            <template #default="{ row }">
              <span v-if="row.factory?.shortName">{{ row.factory.shortName }}</span>
              <el-tag v-else type="info" size="small">待排产</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="排产地域" width="80" align="center">
            <template #default="{ row }">
              <app-dict-render v-if="row.factory?.region" :dictionary="SysDictionary.Region" :value="row.factory.region" />
              <span v-else class="text-gray-400">-</span>
            </template>
          </el-table-column>
          <el-table-column label="生产需求量" width="90" align="right">
            <template #default="{ row }">
              <span v-if="row.productionDemandQty" class="text-blue-600">{{ utils.formatter.number(row.productionDemandQty || 0, { digits: 2 }) }}</span>
              <span v-else class="text-gray-400">待排产</span>
            </template>
          </el-table-column>
          <el-table-column label="到料数量" width="90" align="right">
            <template #default="{ row }">
              <span v-if="row.receivedQty" class="text-blue-600">{{ utils.formatter.number(row.receivedQty || 0, { digits: 2 }) }}</span>
              <span v-else class="text-gray-400">0</span>
            </template>
          </el-table-column>
          <el-table-column label="料差数量" width="90" align="right">
            <template #default="{ row }">
              <span v-if="getMaterialDiff(row) > 0" class="text-green-500 font-semibold">+{{ utils.formatter.number(Math.abs(getMaterialDiff(row)), { digits: 2 }) }}</span>
              <span v-else-if="getMaterialDiff(row) < 0" class="text-red-500 font-semibold">-{{ utils.formatter.number(Math.abs(getMaterialDiff(row)), { digits: 2 }) }}</span>
              <span v-else class="text-gray-400">-</span>
            </template>
          </el-table-column>
          <el-table-column label="齐料状态" width="80" align="center">
            <template #default="{ row }">
              <app-tag v-if="row.isReady" type="success" size="small">已齐料</app-tag>
              <span v-else class="text-gray-400">-</span>
            </template>
          </el-table-column>
        </el-table>
      </app-panel>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { reactive, useTemplateRef } from 'vue';
import { Check, CircleClose, Delete, Document, Edit, InfoFilled, List, Odometer, Picture } from '@element-plus/icons-vue';
import AppPage from '@/framework/layout/AppPage.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import type { BulkBomDto } from '@/application/model/dto/BulkBomDto';
import bulkBomApi from '@/application/api/bulkBomApi.ts';
import sysFileApi from '@/application/api/sysFileApi.ts';
import utils from '@/framework/util/Utils.ts';
import notifier from '@/framework/util/Notifier.ts';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import BulkBomOrders from '@/application/view/domain/bulk/BulkBomOrders.vue';
import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto';
import BulkBomGroup from '@/application/view/domain/bulk/BulkBomGroup.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import AppTag from '@/framework/component/AppTag.vue';
import type { FormInstance } from 'element-plus';
import { get } from '@vueuse/core';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import BulkPlanService from '@/application/service/BulkBomService.ts';
import type { MaterialRequestDto } from '@/application/model/dto/MaterialRequestDto';
import { useLoading } from '@/framework/util/UseLoading.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import ProgressLine from '@/application/view/common/ProgressLine.vue';
import BulkOrderLink from '@/application/view/support/link/BulkOrderLink.vue';
import StyleCard from '@/application/view/domain/style/StyleCard.vue';
import { SystemConsts } from '@/application/common/SystemConsts';

const props = defineProps<{
  id: number;
}>();

const emits = defineEmits(['saved', 'submit', 'deleted']);

const planDetail = useDataDetail<BulkBomDto>();
const planForm = useTemplateRef<FormInstance>('planForm');

const state = reactive({
  orders: [] as BulkOrderDto[],
  mrpPlans: [] as MaterialRequestDto[],
});

const materialPlansLoading = useLoading();

const BOM_IMAGE_DIRECTORY = '/bulkBom';

const getPendingQtyClass = (row: MaterialRequestDto): string => {
  const pending = row.pendingQty ?? 0;
  if (pending > 0) return 'text-orange-500 font-bold';
  return 'text-gray-800';
};

const getMaterialDiff = (row: MaterialRequestDto): number => {
  const demand = row.productionDemandQty ?? 0;
  const received = row.receivedQty ?? 0;
  return received - demand;
};

const bomImageUrl = (img: { id?: number }) => {
  const id = img?.id;
  return id ? sysFileApi.getPreviewUrl(id) : '';
};

const selectAndUploadBomImage = async () => {
  if (!planDetail.data?.id) return;
  try {
    const files = await utils.files.select({ accept: 'image/*' });
    const file = files[0];
    if (!file) return;
    const result = await sysFileApi.upload(BOM_IMAGE_DIRECTORY, undefined, file).await();
    if (result?.id != null) {
      const added = await bulkBomApi.addImage(planDetail.data.id, result.id);
      if (!planDetail.data.images) planDetail.data.images = [];
      planDetail.data.images.push(added);
      notifier.messageSuccess('图片已添加');
    }
  } catch (e) {
    if ((e as Error)?.message !== '未选择文件') {
      notifier.messageError('上传失败: ' + (e as Error).message);
    }
  }
};

const handleRemoveBomImage = async (img: { id?: number }) => {
  if (img?.id == null || !planDetail.data?.id) return;
  try {
    await notifier.messageConfirm('确定删除该图片吗？');
    await bulkBomApi.removeImage(planDetail.data.id, img.id);
    if (planDetail.data?.images) {
      planDetail.data.images = planDetail.data.images.filter(i => i.id !== img.id);
    }
    notifier.messageSuccess('已删除');
  } catch (e) {
    if (e !== 'cancel') notifier.messageError('删除失败');
  }
};

const loadMaterialPlans = async () => {
  if (!planDetail.data?.id) return;
  try {
    materialPlansLoading.startLoading();
    state.mrpPlans = await bulkBomApi.listMaterialPlan(planDetail.data.id);
  } catch (e) {
    console.error('加载物料需求失败:', e);
  } finally {
    materialPlansLoading.finishLoading();
  }
};

const handleCalculateMaterialRequest = async () => {
  if (!planDetail.data?.id) {
    notifier.messageWarning('物料清单尚未保存，无法计算物料需求');
    return;
  }
  await notifier.messageConfirm('将根据当前订单与BOM配置重新计算物料需求，是否继续？');
  try {
    materialPlansLoading.startLoading();
    state.mrpPlans = await bulkBomApi.calculateMaterialRequest(planDetail.data.id);
    const updatedPlan = await bulkBomApi.getById(planDetail.data.id);
    planDetail.load(updatedPlan);
    notifier.messageSuccess('物料需求已计算完成');
  } catch (e) {
    notifier.messageError('计算物料需求失败: ' + (e as Error).message);
  } finally {
    materialPlansLoading.finishLoading();
  }
};

const loadPlan = async () => {
  try {
    planDetail.startLoading();
    const plan = await bulkBomApi.getById(props.id);
    planDetail.load(plan);
    await loadMaterialPlans();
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
    planDetail.endEdit();
    notifier.messageSuccess('物料清单信息已保存');
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存物料清单失败:', e);
      notifier.messageError('保存失败: ' + (e as Error).message);
    }
  } finally {
    planDetail.finishWriting();
  }
};

const handleSubmit = async () => {
  try {
    await notifier.messageConfirm('确认提交该物料清单吗？');
    planDetail.startWriting();
    const resp = await bulkBomApi.submit(planDetail.data!.id!);
    planDetail.merge(resp);
    planDetail.endEdit();
    notifier.messageSuccess('物料清单提交成功');
    emits('submit');
    await loadPlan();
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

loadPlan();
</script>
