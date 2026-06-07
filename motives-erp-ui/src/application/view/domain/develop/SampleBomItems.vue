<template>
  <app-panel :icon="List">
    <template #title>
      <span>物料组成</span>
    </template>
    <template #buttons>
      <div class="space-x-1 inline-block">
        <el-button-group>
          <el-button v-if="isAnyEditing" :disabled="!canEdit || !hasItems" :icon="Check" :loading="loading.isLoading" type="primary" @click="saveAll()">保存全部</el-button>
          <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit()">取消修改</el-button>
        </el-button-group>
        <el-button-group>
          <el-button :disabled="!canEdit || !hasItems" :icon="Plus" :loading="loading.isLoading" type="primary" @click="addFabric()">添加面料</el-button>
          <el-button :disabled="!canEdit || !hasItems" :icon="Plus" :loading="loading.isLoading" type="primary" @click="addAccessory()">添加辅料</el-button>
        </el-button-group>
        <el-tag v-if="!hasItems" type="warning" size="small">需先添加打样条目</el-tag>
      </div>
    </template>
    <el-table :data="editableItems" :row-class-name="getRowClass" border cell-class-name="rich-cell" empty-text="暂无物料" height="100%" @row-dblclick="(row: EditableItem<SampleBomDto>) => handleStartEdit(row)">
      <el-table-column v-slot="{ row }" fixed="left" label="ID" width="80">
        <div class="rich-cell-box h-22">
          <div class="space-y-1 divide-y divide-gray-100">
            <div class="text-xs space-x-1 pb-0.5 divide-x divide-gray-100">
              <span>编号</span>
              <span>{{ row.item.id || '-' }}</span>
            </div>
            <div class="text-xs space-x-1 pb-0.5 divide-x divide-gray-100">
              <span>类型</span>
              <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="row.item.category" plain />
            </div>
          </div>
        </div>
      </el-table-column>
      <el-table-column v-slot="{ row }" fixed="left" label="条目" width="100">
        <div class="rich-cell-box h-22">
          <div class="space-y-0.5 divide-y divide-gray-100">
            <div class="grid grid-cols-2">
              <div class="text-xs space-x-1 pb-0.5 divide-x divide-gray-100">
                <span>操作</span>
                <app-array-editor-state :item="row" />
              </div>
            </div>
            <div class="text-xs space-x-1 flex items-center pb-0.5 divide-x divide-gray-100">
              <span>齐备</span>
              <div class="space-x-1 grow">
                <el-tag v-if="row.item.isReady" type="success" size="small">
                  {{ row.item.readySource === 'PURCHASED' ? '已采购' : '手动标记' }}
                </el-tag>
                <el-tag v-else-if="row.item.hasMaterialRequests" type="warning" size="small">
                  {{ row.item.completedRequestCount }}/{{ row.item.totalRequestCount }} 已采购
                </el-tag>
                <el-tag v-else type="info" size="small">未申请</el-tag>
              </div>
            </div>
          </div>
          <div v-if="canEdit && !row.isEditing && !row.item.isReady" class="border-gray-200 justify-between">
            <el-button v-if="!row.item.id || row.item.id < 0" :disabled="isAnyEditing" type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </div>
          <div v-if="canHandle && !row.isEditing" class="space-x-1">
            <el-button v-if="!row.item.isReady" type="success" size="small" @click="handleMarkBomReady(row)">手动齐备</el-button>
            <el-button v-if="row.item.isReady && row.item.readySource === 'MANUAL'" type="warning" size="small" @click="handleCancelBomReady(row)">取消齐备</el-button>
          </div>
        </div>
      </el-table-column>
      <el-table-column v-slot="{ row }" fixed="left" label="物料字典" width="250">
        <div class="rich-cell-box h-22">
          <material-cell v-if="row.item.materialId && !row.isEditing && !row.item.isSkuBased" :material="row.item.material" :border="true" :show-id="true" :show-main="true" class="bg-sky-50!" />
          <material-select v-if="row.isEditing && !row.item.isSkuBased" v-model="row.item.materialId" @change="handleMaterialChange(row)" />
          <div v-if="row.item.isSkuBased && row.isEditing" class="text-gray-500 text-xs">分用料模式下在条目列配置</div>
          <div v-if="row.item.isSkuBased && !row.isEditing" class="text-gray-500 text-xs">分用料模式</div>
        </div>
      </el-table-column>
      <el-table-column v-slot="{ row }" label="采购单耗" width="120">
        <div class="rich-cell-box h-22">
          <div class="flex space-x-1">
            <rich-cell-editor v-model="row.item.purchaseConsumption" :is-editing="row.isEditing" type="number" :precision="2" @change="markChanged(row)" />
          </div>
          <div v-if="isSubmitted" class="flex space-x-1 mt-1">
            <div class="w-12 text-gray-500 text-xs">需求</div>
            <span class="text-primary font-semibold text-xs">{{ row.item.totalDemandQty ?? '-' }}</span>
          </div>
        </div>
      </el-table-column>
      <el-table-column v-slot="{ row }" label="来源" width="100" align="center">
        <div class="rich-cell-box h-22">
          <el-select v-if="row.isEditing" v-model="row.item.acquireType" class="w-full" size="small" @change="markChanged(row)">
            <el-option v-for="(value, key) in SampleBomAcquireType" :key="key" :label="value.label" :value="value.name" />
          </el-select>
          <app-dict-render v-else :dictionary="SysDictionary.SampleBomAcquireType" :value="row.item.acquireType" />
          <div class="mt-1">
            <el-checkbox v-if="row.isEditing" v-model="row.item.isSkuBased" @change="handleSkuBasedChange(row)">分用料</el-checkbox>
            <el-tag v-if="!row.isEditing && row.item.isSkuBased" type="warning" size="small">分用料</el-tag>
            <span v-if="!row.isEditing && !row.item.isSkuBased" class="text-gray-400 text-xs">统一物料</span>
          </div>
        </div>
      </el-table-column>
      <el-table-column v-for="item in sampleOrderItems" :key="item.id" :label="item.color + '-' + item.size" width="200">
        <template #header>
          <div class="text-xs rounded border border-gray-200 bg-sky-100 p-1">
            <div v-if="item.color">颜色：{{ item.color }}</div>
            <div v-if="item.size">尺码：{{ item.size }}</div>
            <div v-if="item.quantity">数量：{{ item.quantity }}</div>
          </div>
        </template>
        <template #default="{ row }">
          <div v-if="row.item.isSkuBased" class="rich-cell-box h-auto bg-sky-50">
            <material-cell
              v-if="getSkuConfig(row, item)?.materialId && !row.isEditing"
              :material="getSkuConfig(row, item)?.material"
              :border="true"
              :show-id="true"
              :show-main="true"
            />
            <material-select
              v-if="row.isEditing"
              v-model="getSkuConfig(row, item).materialId"
              @change="markChanged(row)"
            />
            <div v-if="isSubmitted" class="flex space-x-1 mt-1">
              <div class="w-12 text-gray-500 text-xs">需求</div>
              <span class="text-xs">{{ getSkuConfig(row, item)?.demandQty ?? '-' }}</span>
            </div>
          </div>
          <div v-if="!row.item.isSkuBased" class="rich-cell-box h-22 text-gray-400 text-xs">
            统一物料模式
          </div>
        </template>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, watch } from 'vue';
import { Back, Check, List, Plus } from '@element-plus/icons-vue';
import type { SampleBomDto } from '@/application/model/dto/SampleBomDto';
import type { SampleBomSkuConfigDto } from '@/application/model/dto/SampleBomSkuConfigDto';
import type { SampleOrderDto } from '@/application/model/dto/SampleOrderDto';
import type { SampleOrderItemDto } from '@/application/model/dto/SampleOrderItemDto';
import sampleOrderApi from '@/application/api/sampleOrderApi';
import materialApi from '@/application/api/materialApi';
import Notifier from '@/framework/util/Notifier';
import { useLoading } from '@/framework/util/UseLoading';
import { EditableItem, useArrayEditor } from '@/framework/util/useArrayEditor';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppArrayEditorState from '@/framework/component/AppArrayEditorState.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import RichCellEditor from '@/application/view/common/RichCellEditor.vue';
import MaterialCell from '@/application/view/support/cell/MaterialCell.vue';
import MaterialSelect from '@/application/view/domain/material/select/MaterialSelectV2.vue';
import SysDictionary from '@/application/dictionary/SysDictionary';
import SampleBomAcquireType from '@/application/model/enums/SampleBomAcquireType';
import XEUtils from 'xe-utils/ctor';

const props = defineProps<{
  sampleOrder?: SampleOrderDto;
}>();

const emits = defineEmits<{
  saved: [];
}>();

const loading = useLoading();

const canEdit = computed(() => props.sampleOrder?.status === 'DRAFT');

const canHandle = computed(() => props.sampleOrder?.status === 'ONGOING');

const isSubmitted = computed(() => props.sampleOrder?.status !== 'DRAFT');

const hasItems = computed(() => (props.sampleOrder?.items?.length ?? 0) > 0);

const sampleOrderItems = computed(() => props.sampleOrder?.items || []);

const { markChanged, startEdit, addItem, deleteItem, getChangedItems, merge, restore, initial, editableItems, isAnyEditing, isAnyChange } = useArrayEditor<SampleBomDto>([]);

const load = async () => {
  if (!props.sampleOrder?.id) return;
  try {
    loading.startLoading();
    const boms = await sampleOrderApi.listBoms(props.sampleOrder.id);
    initial(boms);
  } catch (error) {
    Notifier.messageError((error as Error).message || '加载BOM失败');
  } finally {
    loading.finishLoading();
  }
};

watch(() => props.sampleOrder?.id, load, { immediate: true });

const handleStartEdit = (row: EditableItem<SampleBomDto>) => {
  if (!canEdit.value) return;
  startEdit(row);
};

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对物料有更改未保存，确认要取消编辑吗？');
  }
  restore();
};

const saveAll = async () => {
  if (!props.sampleOrder?.id) return;
  try {
    loading.startLoading();
    const { deleted, changed } = getChangedItems();
    if (deleted.length > 0) {
      const ids = deleted.map(item => item!.id!).filter(id => id != null && id > 0);
      if (ids.length > 0) {
        await sampleOrderApi.deleteBoms(props.sampleOrder.id, ids);
      }
    }
    if (changed.length > 0) {
      const saved = await sampleOrderApi.saveBoms(props.sampleOrder.id, changed);
      XEUtils.merge(changed, saved);
    }
    emits('saved');
    merge();
    Notifier.messageSuccess('物料已保存');
  } catch (error) {
    Notifier.messageError((error as Error).message || '保存失败');
  } finally {
    loading.finishLoading();
  }
};

const addFabric = () => {
  addItem({
    sampleOrderId: props.sampleOrder?.id,
    category: 'FABRIC',
    materialId: undefined,
    purchaseConsumption: 0,
    acquireType: 'SELF_PURCHASE',
    isSkuBased: false,
    skuConfigs: [],
    totalDemandQty: 0,
    isReady: false,
  } as SampleBomDto);
};

const addAccessory = () => {
  addItem({
    sampleOrderId: props.sampleOrder?.id,
    category: 'ACCESSORY',
    materialId: undefined,
    purchaseConsumption: 0,
    acquireType: 'SELF_PURCHASE',
    isSkuBased: false,
    skuConfigs: [],
    totalDemandQty: 0,
    isReady: false,
  } as SampleBomDto);
};

const getSkuConfig = (row: EditableItem<SampleBomDto>, item: SampleOrderItemDto): SampleBomSkuConfigDto => {
  if (!row.item.skuConfigs) {
    row.item.skuConfigs = [];
  }
  let config = row.item.skuConfigs.find(c => c.sampleOrderItemId === item.id);
  if (!config) {
    config = {
      sampleOrderItemId: item.id,
      color: item.color,
      size: item.size,
      quantity: item.quantity,
    };
    row.item.skuConfigs.push(config);
  }
  return config;
};

const handleSkuBasedChange = (row: EditableItem<SampleBomDto>) => {
  markChanged(row);
  if (row.item.isSkuBased) {
    row.item.skuConfigs = sampleOrderItems.value.map(item => ({
      sampleOrderItemId: item.id,
      color: item.color,
      size: item.size,
      quantity: item.quantity,
    }));
  } else {
    row.item.skuConfigs = [];
  }
};

const handleMaterialChange = async (row: EditableItem<SampleBomDto>) => {
  markChanged(row);
  if (row.item.materialId) {
    try {
      const material = await materialApi.getById(row.item.materialId);
      if (material?.category) {
        row.item.category = material.category as SampleBomDto['category'];
      }
    } catch (error) {
      // ignore
    }
  }
};

const handleDelete = async (row: EditableItem<SampleBomDto>) => {
  if (!row.item.id || row.item.id < 0) {
    deleteItem(row);
    return;
  }
  try {
    await Notifier.messageConfirm('确认删除该物料吗？');
    loading.startLoading();
    await sampleOrderApi.deleteBoms(props.sampleOrder!.id!, [row.item.id]);
    deleteItem(row);
    emits('saved');
    Notifier.messageSuccess('删除成功');
  } catch (error) {
    Notifier.messageError((error as Error).message || '删除失败');
  } finally {
    loading.finishLoading();
  }
};

const handleMarkBomReady = async (row: EditableItem<SampleBomDto>) => {
  if (!row.item.id || row.item.id < 0) {
    Notifier.messageError('请先保存物料后再标记齐备');
    return;
  }
  try {
    loading.startLoading();
    await sampleOrderApi.markBomReady(props.sampleOrder!.id!, row.item.id);
    row.item.isReady = true;
    row.item.readySource = 'MANUAL';
    emits('saved');
    Notifier.messageSuccess('已标记为齐备');
  } catch (error) {
    Notifier.messageError((error as Error).message || '标记失败');
  } finally {
    loading.finishLoading();
  }
};

const handleCancelBomReady = async (row: EditableItem<SampleBomDto>) => {
  if (!row.item.id) return;
  try {
    await Notifier.messageConfirm('确认取消齐备标记吗？');
    loading.startLoading();
    await sampleOrderApi.cancelBomReady(props.sampleOrder!.id!, row.item.id);
    row.item.isReady = false;
    row.item.readySource = undefined;
    emits('saved');
    Notifier.messageSuccess('已取消齐备');
  } catch (error) {
    Notifier.messageError((error as Error).message || '取消失败');
  } finally {
    loading.finishLoading();
  }
};

const getRowClass = ({ row }: { row: EditableItem<SampleBomDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : '';
};
</script>