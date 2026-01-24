<template>
  <app-panel :icon="List">
    <template #title>
      <div class="space-x-4">
        <span>物料清单</span>
        <span v-if="props.group.isDefault" class="text-xs text-gray-500">(默认BOM)</span>
        <div class="inline-flex items-center space-x-4 text-sm">
          <el-checkbox v-model="props.group.configByOrder" :disabled="BulkPlanService.isClosed(props.plan)" @change="handleSaveBomConfig">分订单</el-checkbox>
          <el-checkbox v-model="props.group.configByColor" :disabled="BulkPlanService.isClosed(props.plan)" @change="handleSaveBomConfig">分颜色</el-checkbox>
          <el-checkbox v-model="props.group.configBySize" :disabled="BulkPlanService.isClosed(props.plan)" @change="handleSaveBomConfig">分尺码</el-checkbox>
          <el-checkbox v-model="props.group.isConsumptionSeparated" :disabled="BulkPlanService.isClosed(props.plan)" @change="handleSaveBomConfig">分用量</el-checkbox>
        </div>
      </div>
    </template>
    <template #buttons>
      <div class="space-x-1 inline-block">
        <el-button-group>
          <el-button v-if="isAnyEditing" :disabled="BulkPlanService.isClosed(props.plan)" :icon="Save" :loading="loading.isLoading" type="primary" @click="saveAll()">保存全部</el-button>
          <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit()">取消修改</el-button>
        </el-button-group>
        <el-button-group>
          <el-button :disabled="BulkPlanService.isClosed(props.plan)" :icon="Plus" :loading="loading.isLoading" type="primary" @click="addFabric()">添加面料</el-button>
          <el-button :disabled="BulkPlanService.isClosed(props.plan)" :icon="Plus" :loading="loading.isLoading" type="primary" @click="addAccessory()">添加辅料</el-button>
        </el-button-group>
        <el-button-group>
          <el-button v-if="props.group.isDefault" :disabled="BulkPlanService.isClosed(props.plan)" :icon="Plus" :loading="loading.isLoading" type="primary" @click="handleCreateBom()">新建BOM</el-button>
          <el-button v-if="!props.group.isDefault" :disabled="BulkPlanService.isClosed(props.plan) || !props.group.id" :icon="Delete" :loading="loading.isLoading" type="danger" @click="handleDeleteBom()">删除</el-button>
        </el-button-group>
      </div>
    </template>
    <el-table key="item.id"
              :data="editableItems"
              :row-class-name="getRowClass"
              border
              cell-class-name="rich-cell"
              empty-text="暂无物料项目"
              height="100%"
              @row-dblclick="(row:EditableItem<BulkMaterialDto>)=>{ handleStartEdit(row)}">
      <el-table-column v-slot="{row}" fixed="left" label="条目" width="150">
        <div class="rich-cell-box h-32">
          <div class="space-y-1 divide-y divide-gray-100">
            <div class="text-xs space-x-1 pb-0.5 divide-x divide-gray-100">
              <span>编号 </span>
              <span>{{ row.item.id }}</span>
            </div>
            <div class="grid grid-cols-2">
              <div class="text-xs space-x-1 pb-0.5  divide-x divide-gray-100">
                <span>类型</span>
                <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="row.item.category" plain/>
              </div>
              <div class="text-xs space-x-1 pb-0.5  divide-x divide-gray-100">
                <span>操作</span>
                <app-array-editor-state :item="row"/>
              </div>
            </div>
            <div class="text-xs space-x-1 flex items-center pb-0.5  divide-x divide-gray-100">
              <span>状态</span>
              <div class="space-x-1 grow">
                <app-dict-render :dictionary="SysDictionary.BulkMaterialStatus" :value="row.item.status"/>
                <app-dict-render :dictionary="SysDictionary.BulkMaterialProgress" :value="row.item.progress"/>
              </div>
            </div>
            <div v-if="!BulkPlanService.isClosed(plan)" class="border-gray-200 justify-between">
              <el-button-group>
                <el-button :disabled="!BulkMaterialService.canSubmit(row.item) || isAnyEditing" type="success" @click="handleConfirmMaterial(row)">确认</el-button>
                <el-button :disabled="!BulkMaterialService.canRevoke(row.item) || isAnyEditing" type="warning" @click="handleRevokeMaterial(row)">撤销</el-button>
                <el-button :disabled="!BulkMaterialService.canDelete(row.item) || isAnyEditing" type="danger" @click="handleDeleteMaterial(row)">删除</el-button>
              </el-button-group>
            </div>
          </div>
        </div>
      </el-table-column>
      <el-table-column v-slot="{row}" fixed="left" label="部位" width="240">
        <div class="rich-cell-box h-32">
          <rich-cell-editor type="textarea" v-model="row.item.part" :is-editing="row.isEditing" @change="markChanged(row)"/>
        </div>
      </el-table-column>
      <el-table-column v-slot="{row}" fixed="left" label="描述" width="240">
        <div class="rich-cell-box h-32 space-y-0.5 divide-y divide-gray-100">
          <div class="flex space-x-1">
            <div class="w-12 text-gray-500">描述</div>
            <div class="grow">
              <rich-cell-editor v-model="row.item.name" :is-editing="row.isEditing" @change="markChanged(row)"/>
            </div>
          </div>
          <div class="flex space-x-1">
            <div class="w-12 text-gray-500">获取</div>
            <div class="grow">
              <el-select v-if="row.isEditing" v-model="row.item.acquireType" size="small" class="w-full" @change="markChanged(row)">
                <el-option v-for="(value, key) in BulkMaterialAcquireType" :key="key" :label="value.label" :value="value.name"/>
              </el-select>
              <app-dict-render v-else :dictionary="SysDictionary.BulkMaterialAcquireType" :value="row.item.acquireType" plain/>
            </div>
          </div>
          <div class="flex space-x-1">
            <div class="w-12 text-gray-500">配置</div>
            <div class="grow grid grid-cols-2">
              <el-checkbox v-model="row.item.isSkuBased" :disabled="!row.isEditing" @change="markChanged(row)">分用料</el-checkbox>
              <el-checkbox v-if="props.group.isConsumptionSeparated" v-model="row.item.isConsumptionSeparated" :disabled="!row.isEditing" @change="markChanged(row)">分用量</el-checkbox>
            </div>
          </div>
          <div class="grid grid-cols-2 space-x-1 ">
            <div class="flex space-x-1">
              <div class="w-16 text-gray-500">报价单耗</div>
              <div class="grow">
                <rich-cell-editor v-model="row.item.quotationConsumption"
                                  :is-editing="row.isEditing "
                                  :suffix="BizDictionary.MaterialUnit.findLabel(row.item.material?.baseUnit)!"
                                  type="number"
                                  @change="markChanged(row)"/>
              </div>
            </div>
            <div class="flex space-x-1">
              <div class="w-16 text-gray-500">订料单耗</div>
              <div class="grow">
                <rich-cell-editor v-model="row.item.orderConsumption"
                                  :is-editing="row.isEditing "
                                  :suffix="BizDictionary.MaterialUnit.findLabel(row.item.material?.baseUnit)!"
                                  type="number"
                                  @change="markChanged(row)"/>
              </div>
            </div>
          </div>
        </div>
      </el-table-column>
      <el-table-column v-slot="{row}" fixed="left" label="客户物料" width="200">
        <div class="rich-cell-box h-32 space-y-0.5 divide-y divide-gray-100">
          <div class="flex space-x-1">
            <div class="w-20 text-gray-500">客户品号</div>
            <div class="grow">
              <rich-cell-editor v-model="row.item.customerMaterialCode" :is-editing="row.isEditing" @change="markChanged(row)"/>
            </div>
          </div>
          <div class="flex space-x-1">
            <div class="w-20 text-gray-500">客户指定</div>
            <div class="grow">
              <el-checkbox v-model="row.item.isCustomerSpecified" :disabled="!row.isEditing" @change="markChanged(row)"/>
            </div>
          </div>
        </div>
      </el-table-column>
      <el-table-column v-slot="{row}" label="通用物料" width="200">
        <material-cell v-if="!row.item.isSkuBased"
                       v-model:material="row.item.material"
                       :editable="row.isEditing "
                       :filterCategory="row.item.category"
                       :use-quick-select="row.isEditing"
                       border
                       class="h-32 bg-sky-50!"
                       show-main
                       show-id
                       @select="(mat: MaterialDto|null)=>handleSelectMat( row,mat)"/>
      </el-table-column>
      <el-table-column v-for="(sku) in props.group.skus" :key="sku.code" :label="sku.code" width="180">
        <template #header>
          <div class="text-xs rounded border border-gray-200 bg-sky-100 p-1">
            <div v-if="sku.customerOrderNo">订单：{{ sku.customerOrderNo }}</div>
            <div v-if="sku.garmentColor">颜色：{{ sku.garmentColor }}</div>
            <div v-if="sku.garmentSize">尺码：{{ sku.garmentSize }}</div>
            <div v-if="sku.totalQuantity">件数：{{ sku.totalQuantity }}</div>
          </div>
        </template>
        <template #default="{row}">
          <material-cell v-if="row.item.isSkuBased"
                         :editable="row.item.isSkuBased && row.isEditing"
                         :filterCategory="row.item.category"
                         :material="getSkuConfig(row,sku)?.material"
                         :use-quick-select="row.item.isSkuBased &&  row.isEditing"
                         border
                         class="h-32 bg-sky-50!"
                         show-main
                         show-id
                         @select="(mat: MaterialDto|null)=>handleSkuConfigChange( row,sku,mat)"/>
        </template>
      </el-table-column>
      <el-table-column v-for="(size) in planSizes" v-if="props.group.isConsumptionSeparated" :key="size.size" :label="size.size" width="140">
        <template #header>
          <div class="text-xs rounded border border-gray-200 bg-cyan-50 p-1">
            <div>尺码：{{ size.size }}</div>
            <div>件数：{{ size.quantity }}</div>
          </div>
        </template>
        <template #default="{row}">
          <div class="rich-cell-box h-32 space-y-1 divide-y divide-gray-100">
            <div class="flex space-x-1">
              <div class="w-16  text-gray-500">报价单耗</div>
              <div class="grow"> {{ row.item.quotationConsumption}}</div>
            </div>
            <div class="flex space-x-1">
              <div class="w-16  text-gray-500">订料单耗</div>
              <div class="grow">
                <rich-cell-editor :display="readConfigConsumption(row, size.size)"
                               :is-editing="row.isEditing && row.item.isConsumptionSeparated && props.group.isConsumptionSeparated"
                               :precision="2"
                               border
                               class="bg-sky-100 p-1 border border-gray-200"
                               type="number"
                               @input="(value)=>handleConfigConsumption(row,value as number,size.size)"/>
              </div>
            </div>
          </div>
        </template>
      </el-table-column>

    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import {computed, watch} from "vue";
import {Back, CheckOne, Delete, ImportAndExport, List, Plus, Save} from "@icon-park/vue-next";
import type BulkBomDto from "@/application/model/dto/BulkBomDto.ts";
import type BulkBomGroupDto from "@/application/model/dto/BulkBomGroupDto.ts";
import type BulkMaterialDto from "@/application/model/dto/BulkMaterialDto.ts";
import bulkMaterialApi from "@/application/api/bulkMaterialApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import XEUtils from "xe-utils/ctor";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import type MaterialDto from "@/application/model/dto/MaterialDto.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import RichCellEditor from "@/application/view/common/RichCellEditor.vue";
import BulkMaterialService from "@/application/service/BulkMaterialService.ts";
import BulkMaterialAcquireType from "@/application/model/enums/BulkMaterialAcquireType.ts";
import BulkMaterialProgress from "@/application/model/enums/BulkMaterialProgress.ts";
import BulkMaterialStatus from "@/application/model/enums/BulkMaterialStatus.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import BulkPlanService from "@/application/service/BulkBomService.ts";
import bulkBomApi from "@/application/api/bulkBomApi.ts";
import type BulkBomSkuDto from "@/application/model/dto/BulkBomSkuDto.ts";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import type MaterialVo from "@/application/model/vo/MaterialVo.ts";

const props = defineProps<{
  group: BulkBomGroupDto;
  plan: BulkBomDto;
}>()

const loading = useLoading()
const emits = defineEmits(['saved', 'deleted', 'created'])

const planSizes = computed(() => props.plan.sizes || [])

const {
  markChanged,
  markDeleted,
  startEdit,
  endEdit,
  startEditAll,
  addItem,
  deleteItem,
  getChangedItems,
  merge,
  restore,
  initial,
  editableItems,
  isAnyEditing,
  isAnyChange
} = useArrayEditor<BulkMaterialDto>(props.group.materials || [])

watch(() => props.group.materials, (newMaterials) => {
  initial(newMaterials || [])
}, {deep: true})

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对物料项目有更改未保存，您确认要取消编辑吗？')
  }
  restore()
}

const saveAll = async () => {
  try {
    loading.startLoading()

    const {deleted, changed} = getChangedItems()

    if (deleted.length > 0) {
      const ids = deleted.map(item => item!.id!).filter(id => id != null);
      await bulkMaterialApi.deleteMaterials(ids)
    }

    if (changed.length > 0) {
      if (!props.group.id) {
        Notifier.messageError('无法确定BOM ID，请先保存BOM后再操作物料');
        return;
      }
      const savedMaterials = await bulkMaterialApi.saveMaterials(props.group.id, changed);
      XEUtils.merge(changed!, savedMaterials)
    }

    emits('saved')
    merge()
    Notifier.messageSuccess("条目已保存")
  } finally {
    loading.finishLoading();
  }
}

const handleConfirmMaterial = async (row: EditableItem<BulkMaterialDto>) => {
  if (!row.item.id) {
    Notifier.messageWarning('请先保存物料后再提交')
    return
  }
  try {
    await Notifier.messageConfirm('确认提交该物料吗？')
    loading.startLoading()
    const submittedMaterial = await bulkMaterialApi.confirmMaterial(row.item.id!)
    row.merge(submittedMaterial)
    Notifier.messageSuccess('物料提交成功')
    emits('saved')
  } finally {
    loading.finishLoading()
  }
}

const handleRevokeMaterial = async (row: EditableItem<BulkMaterialDto>) => {
  if (!row.item.id) {
    Notifier.messageWarning('物料ID不存在')
    return
  }
  try {
    await Notifier.messageConfirm('确认撤销该物料吗？')
    loading.startLoading()
    const revokedMaterial = await bulkMaterialApi.revokeMaterial(row.item.id!)
    row.merge(revokedMaterial)
    Notifier.messageSuccess('物料撤销成功')
    emits('saved')
  } finally {
    loading.finishLoading()
  }
}

const handleStartEdit = (row: EditableItem<BulkMaterialDto>) => {
  if (BulkPlanService.isClosed(props.plan)) {
    return;
  }
  if (!BulkMaterialService.canEdit(row.item)) {
    Notifier.messageWarning('只有草稿和撤销状态的物料可以编辑')
    return
  }
  startEdit(row)
}

const handleDeleteMaterial = async (row: EditableItem<BulkMaterialDto>) => {
  if (!row.item.id) {
    deleteItem(row)
    return
  }
  try {
    await Notifier.messageConfirm('确认删除该物料吗？')
    loading.startLoading()
    await bulkMaterialApi.deleteMaterials([row.item.id])
    deleteItem(row)
    Notifier.messageSuccess('物料删除成功')
    emits('saved')
  } finally {
    loading.finishLoading()
  }
}

const addFabric = () => {
  addItem({
    category: MaterialCategory.FABRIC.name,
    lossRate: 3,
    isSkuBased: false,
    skuConfigs: [],
    consumptions: [],
    status: BulkMaterialStatus.DRAFT.name,
    acquireType: BulkMaterialAcquireType.SELF_PURCHASE.name,
    progress: BulkMaterialProgress.PENDING.name
  } as BulkMaterialDto);
}

const addAccessory = () => {
  addItem({
    category: MaterialCategory.ACCESSORY.name,
    lossRate: 3,
    isSkuBased: false,
    skuConfigs: [],
    consumptions: [],
    status: BulkMaterialStatus.DRAFT.name,
    acquireType: BulkMaterialAcquireType.SELF_PURCHASE.name,
    progress: BulkMaterialProgress.PENDING.name
  } as BulkMaterialDto);
}

const handleSubmitMaterials = async () => {
  try {
    await Notifier.messageConfirm('确认提交物料需求吗？')
    loading.startLoading()
    await bulkBomApi.submitMaterials(props.plan.id!)
    Notifier.messageSuccess('物料需求计算完成')
    emits('submitted')
  } finally {
    loading.finishLoading()
  }
}

const getSkuConfig = (row: EditableItem<BulkMaterialDto>, sku: BulkBomSkuDto) => {
  if (!sku.code) return undefined
  if (!row.item.skuConfigs) {
    row.item.skuConfigs = []
  }
  let config = row.item.skuConfigs.find(c => c.skuCode === sku.code)
  if (!config) {
    config = {
      skuCode: sku.code,
      materialId: undefined
    }
    row.item.skuConfigs.push(config)
  }
  return config
}

const handleSelectMat = (row: EditableItem<BulkMaterialDto>, mat: MaterialDto | null) => {
  if (null == mat) {
    row.item.material = undefined
    row.item.materialId = undefined
    markChanged(row)
    return
  }
  row.item.material = mat as MaterialVo
  row.item.materialId = mat.id
  markChanged(row)
}

const handleSkuConfigChange = (row: EditableItem<BulkMaterialDto>, sku: BulkBomSkuDto, mat: MaterialDto | null) => {
  const config = getSkuConfig(row, sku)!

  if (null == mat) {
    config.material = undefined
    config.materialId = undefined
    markChanged(row)
    return
  }

  config.material = mat as MaterialVo
  config.materialId = mat.id
  markChanged(row)
}

const handleConfigConsumption = (row: EditableItem<BulkMaterialDto>, value: number, garmentSize: string) => {
  markChanged(row)
  if (!row.item.consumptions) {
    row.item.consumptions = []
  }
  const cfg = row.item.consumptions.filter(item => item.garmentSize === garmentSize)[0]
  if (!cfg) {
    row.item.consumptions.push({
      garmentSize,
      orderConsumption: value
    })
    return
  }
  cfg.orderConsumption = value
}

const readConfigConsumption = (row: EditableItem<BulkMaterialDto>, garmentSize: string) => {
  if (!row.item.isConsumptionSeparated) {
    return row.item.orderConsumption
  }
  if (!row.item.consumptions) {
    row.item.consumptions = []
  }
  const cfg = row.item.consumptions.filter(item => item.garmentSize === garmentSize)[0]
  if (!cfg) {
    row.item.consumptions.push({
      garmentSize,
      orderConsumption: undefined
    })
    return ''
  }
  return cfg.orderConsumption || ''
}

const getRowClass = ({row}: { row: EditableItem<BulkMaterialDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}

const handleSaveBomConfig = async () => {
  if (!props.group.id) {
    Notifier.messageWarning('BOM尚未保存，无法更新配置')
    return
  }
  try {
    loading.startLoading()
    const savedBom = await bulkBomApi.saveBom(props.group)
    Object.assign(props.group, savedBom)
    Notifier.messageSuccess('BOM配置已保存')
  } catch (e) {
    Notifier.messageError('保存BOM配置失败: ' + (e as Error).message)
  } finally {
    loading.finishLoading()
  }
}

const handleDeleteBom = async () => {
  if (!props.group.id) {
    Notifier.messageWarning('BOM尚未保存，无法删除')
    return
  }
  try {
    await Notifier.messageConfirm('确认删除该BOM吗？删除后将同时删除该BOM下的所有物料。')
    loading.startLoading()
    await bulkBomApi.deleteBom(props.group.id)
    Notifier.messageSuccess('BOM删除成功')
    emits('deleted')
  } catch (e) {
    Notifier.messageError('删除BOM失败: ' + (e as Error).message)
  } finally {
    loading.finishLoading()
  }
}

const handleCreateBom = async () => {
  try {
    loading.startLoading()
    await bulkBomApi.createBom(props.plan.id!)
    Notifier.messageSuccess('BOM创建成功')
    emits('created')
  } catch (e) {
    Notifier.messageError('创建BOM失败: ' + (e as Error).message)
  } finally {
    loading.finishLoading()
  }
}
</script>
