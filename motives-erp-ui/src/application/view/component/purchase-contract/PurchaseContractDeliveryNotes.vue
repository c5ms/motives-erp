<template>
  <app-panel title="送货通知" :icon="Truck">
    <template #buttons>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plus" @click="handleAdd()">新建送货通知</el-button>
    </template>

    <el-table :data="editableItems" border empty-text="暂无送货通知单" :row-class-name="getRowClass" native-scrollbar row-key="item.id" show-overflow-tooltip >
      <el-table-column type="expand" width="50" v-slot="{row: parentRow}">
        <div class="p-4 pl-12">
          <el-table :data="parentRow.item.items || []" border size="small" empty-text="暂无合同项目">
            <el-table-column label="款号" width="100" v-slot="{row: item}">
              <span>{{ getStyleNo(item) || '-' }}</span>
            </el-table-column>
            <el-table-column label="采购项目" min-width="150" v-slot="{row: item}">
              <span>{{ getMaterialNameOnly(item) || '-' }}</span>
            </el-table-column>
            <el-table-column label="供应商物料" prop="supplierMaterial.name" min-width="180" show-overflow-tooltip/>
            <el-table-column label="品名" prop="supplierProductNo" width="100"/>
            <el-table-column label="颜色" prop="color" width="80"/>
            <el-table-column label="规格" prop="specification" width="100" show-overflow-tooltip/>
            <el-table-column label="成份" prop="composition" width="100" show-overflow-tooltip/>
            <el-table-column label="基本数量" width="110" align="right" v-slot="{row: item}">
              <div class="flex items-center justify-end gap-2">
                <span>{{ formatNumber(item.baseQty) }}</span>
                <app-dict-render v-if="getMaterialUnit(item)" :dictionary="bizDictionary.MaterialUnit" :value="getMaterialUnit(item)" plain class="text-gray-500 whitespace-nowrap"/>
              </div>
            </el-table-column>
            <el-table-column label="发货数量" width="110" align="right" v-slot="{row: item}">
              <div class="flex items-center justify-end gap-2">
                <span>{{ formatNumber(item.qty) }}</span>
                <app-dict-render v-if="getSupplierMaterialUnit(item)" :dictionary="bizDictionary.MaterialUnit" :value="getSupplierMaterialUnit(item)" plain class="text-gray-500 whitespace-nowrap"/>
              </div>
            </el-table-column>
            <el-table-column label="转换比率" prop="conversionRate" width="80" align="right" :formatter="appGridFormatter.number(2)"/>
            <el-table-column label="备注" prop="remark" min-width="150" show-overflow-tooltip/>
          </el-table>
        </div>
      </el-table-column>
      <el-table-column label="送货单号" prop="item.no" width="120"/>
      <el-table-column label="状态" prop="item.status" width="80" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialDeliveryNotesStatus)"/>
      <el-table-column label="目的地类型" prop="item.destinationType" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialDeliveryDestinationType)"/>
      <el-table-column label="收货方" prop="item.consignee" min-width="120"/>
      <el-table-column label="到货日期" prop="item.deliveryDate" width="100" :formatter="appGridFormatter.date(SystemFormats.date)"/>
      <el-table-column label="地址" prop="item.address" min-width="150" show-overflow-tooltip/>
      <el-table-column label="电话" prop="item.tel" width="100"/>
      <el-table-column label="联系人" prop="item.contact" width="80"/>
      <el-table-column label="送货进展" prop="item.deliveryProgress" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialDeliveryProgress)"/>
      <el-table-column label="操作" width="280" align="center" fixed="right" v-slot="{row}">
        <el-button-group>
          <el-button type="primary" :icon="Edit" @click="handleEdit(row)" :disabled="row.isEditing || !purchaseDeliveryNotesService.canEdit(row.item)" size="small" v-if="purchaseDeliveryNotesService.canEdit(row.item)"/>
          <el-button type="success" :icon="Check" @click="handleSubmit(row)" :disabled="row.isEditing || !purchaseDeliveryNotesService.canSubmit(row.item)" size="small" v-if="purchaseDeliveryNotesService.canSubmit(row.item)">提交</el-button>
          <el-button type="primary" :icon="Send" @click="handleMarkSent(row)" :disabled="row.isEditing || !purchaseDeliveryNotesService.canMarkSent(row.item)" size="small" v-if="purchaseDeliveryNotesService.canMarkSent(row.item)">发出</el-button>
          <el-button type="success" :icon="Check" @click="handleMarkReceived(row)" :disabled="row.isEditing || !purchaseDeliveryNotesService.canMarkReceived(row.item)" size="small" v-if="purchaseDeliveryNotesService.canMarkReceived(row.item)">收货</el-button>
          <el-button type="warning" :icon="Delete" @click="handleDelete(row)" :disabled="row.isEditing || !purchaseDeliveryNotesService.canDelete(row.item)" size="small" v-if="purchaseDeliveryNotesService.canDelete(row.item)"/>
        </el-button-group>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showEditDialog" :title="editingNote?.id ? '编辑送货通知单' : '新建送货通知单'" width="1400px" :close-on-click-modal="false" :close-on-press-escape="false" >
      <el-form ref="noteForm" :model="editingNote" label-width="8em" v-if="editingNote">
        <div class="grid grid-cols-3 gap-4 mb-4">
          <el-form-item label="送货单号" prop="no">
            <el-input v-model.trim="editingNote.no" maxlength="50" clearable :placeholder="editingNote?.id ? '请输入送货单号' : '系统生成送货单号'" :disabled="!editingNote?.id"/>
          </el-form-item>
          <el-form-item label="目的地类型" prop="destinationType">
            <app-dict-select v-model="editingNote.destinationType" :dictionary="SysDictionary.MaterialDeliveryDestinationType" placeholder="请选择目的地类型" @change="handleDestinationTypeChange"/>
          </el-form-item>
          <el-form-item label="工厂" prop="factoryId" :rules="[{required:true,message:'工厂必填'}]">
            <el-select v-model="editingNote.factoryId" filterable placeholder="请选择工厂" style="width: 100%" @focus="loadFactories" @change="handleFactoryChange">
              <el-option v-for="factory in factories" :key="factory.id" :value="factory.id" :label="factory.shortName"/>
            </el-select>
          </el-form-item>
          <el-form-item label="收货方" prop="consignee">
            <el-input v-model.trim="editingNote.consignee" maxlength="100" clearable placeholder="请输入收货方" disabled/>
          </el-form-item>
          <el-form-item label="到货日期" prop="deliveryDate" :rules="[{required:true,message:'到货日期必填'}]">
            <el-date-picker v-model="editingNote.deliveryDate" type="date" value-format="YYYY-MM-DD" placeholder="请选择到货日期" style="width: 100%"/>
          </el-form-item>
          <el-form-item label="电话" prop="tel">
            <el-input v-model.trim="editingNote.tel" maxlength="30" clearable placeholder="请输入电话"/>
          </el-form-item>
          <el-form-item label="联系人" prop="contact">
            <el-input v-model.trim="editingNote.contact" maxlength="50" clearable placeholder="请输入联系人"/>
          </el-form-item>
          <el-form-item label="地址" prop="address" class="col-span-3">
            <el-input v-model.trim="editingNote.address" maxlength="200" clearable placeholder="请输入地址" disabled/>
          </el-form-item>
          <el-form-item label="备注" prop="remark" class="col-span-3">
            <el-input v-model.trim="editingNote.remark" type="textarea" :rows="3" maxlength="500" clearable placeholder="请输入备注"/>
          </el-form-item>
        </div>
        <div class="mb-4">
          <div class="flex justify-between items-center mb-2">
            <span class="font-semibold">合同项目</span>
            <div class="flex gap-2">
              <el-button type="success" size="small" @click="handleAddAllItems()">一键添加</el-button>
              <el-button type="primary" size="small" :icon="Plus" @click="handleAddItem()">添加合同项目</el-button>
            </div>
          </div>
          <div class="pr-2">
            <el-table :data="editingNote.items || []" border size="small" empty-text="请添加合同项目" native-scrollbar>
            <el-table-column label="款号" width="100" v-slot="{row: item}">
              <span>{{ getStyleNo(item) || '-' }}</span>
            </el-table-column>
            <el-table-column label="合同项目" min-width="150" v-slot="{row: item, $index}">
              <el-select v-model="item.purchaseContractItemId" filterable placeholder="请选择合同项目" style="width: 100%" @change="handleItemChange(item, $index)">
                <el-option v-for="pi in contractItems" :key="pi.id" :value="pi.id" :label="getContractItemName(pi)"/>
              </el-select>
            </el-table-column>
            <el-table-column label="供应商物料" min-width="180" v-slot="{row: item}">
              <el-select v-model="item.supplierMaterialId" filterable clearable placeholder="请选择供应商物料" style="width: 100%" disabled>
                <el-option v-for="sm in supplierMaterials" :key="sm.id" :value="sm.id" :label="sm.name"/>
              </el-select>
            </el-table-column>
            <el-table-column label="品名" width="100" v-slot="{row: item}">
              <el-input v-model.trim="item.supplierProductNo" maxlength="100" clearable placeholder="请输入品名" disabled/>
            </el-table-column>
            <el-table-column label="颜色" width="80" v-slot="{row: item}">
              <el-input v-model.trim="item.color" maxlength="50" clearable placeholder="请输入颜色"/>
            </el-table-column>
            <el-table-column label="规格" width="100" v-slot="{row: item}">
              <el-input v-model.trim="item.specification" maxlength="100" clearable placeholder="请输入规格"/>
            </el-table-column>
            <el-table-column label="成份" width="100" v-slot="{row: item}">
              <el-input v-model.trim="item.composition" maxlength="100" clearable placeholder="请输入成份"/>
            </el-table-column>
            <el-table-column label="基本数量" width="110" fixed="right" v-slot="{row: item}">
              <div class="flex items-center gap-2">
                <el-input-number v-model="item.baseQty" :precision="2" :min="0" :controls="false" style="flex: 1" placeholder="请输入基本数量"/>
                <app-dict-render v-if="getMaterialUnit(item)" :dictionary="bizDictionary.MaterialUnit" :value="getMaterialUnit(item)" plain class="text-gray-500 whitespace-nowrap"/>
              </div>
            </el-table-column>
            <el-table-column label="发货数量" width="110" fixed="right" v-slot="{row: item}">
              <div class="flex items-center gap-2">
                <el-input-number v-model="item.qty" :precision="2" :min="0" :controls="false" style="flex: 1" placeholder="请输入发货数量"/>
                <app-dict-render v-if="getSupplierMaterialUnit(item)" :dictionary="bizDictionary.MaterialUnit" :value="getSupplierMaterialUnit(item)" plain class="text-gray-500 whitespace-nowrap"/>
              </div>
            </el-table-column>
            <el-table-column label="转换比率" width="80" v-slot="{row: item}">
              <el-input-number v-model="item.conversionRate" :precision="2" :min="0" :controls="false" style="width: 100%" placeholder="请输入转换比率" disabled/>
            </el-table-column>
            <el-table-column label="备注" width="120" v-slot="{row: item}">
              <el-input v-model.trim="item.remark" maxlength="500" clearable placeholder="请输入备注"/>
            </el-table-column>
            <el-table-column label="操作" width="80" align="center" fixed="right" v-slot="{row: item, $index}">
              <el-button type="danger" :icon="Delete" size="small" @click="handleRemoveItem($index)"/>
            </el-table-column>
          </el-table>
          </div>
        </div>
      </el-form>
      <template #footer>
        <div class="flex justify-end gap-2">
          <el-button @click="showEditDialog = false">取消</el-button>
          <el-button type="primary" @click="handleSaveNote()" :loading="loading.isLoading">保存</el-button>
        </div>
      </template>
    </el-dialog>
  </app-panel>
</template>

<script setup lang="ts">
import {ref, toRefs, watch} from "vue";
import {Check, Delete, Edit, Plus, Send, Truck} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {PurchaseContractDto} from "@/application/model/dto/PurchaseContractDto.ts";
import type {PurchaseContractItemDto} from "@/application/model/dto/PurchaseContractItemDto.ts";
import type PurchaseDeliveryNotesDto from "@/application/model/dto/PurchaseDeliveryNotesDto.ts";
import type PurchaseDeliveryNotesItemDto from "@/application/model/dto/PurchaseDeliveryNotesItemDto.ts";
import purchaseDeliveryNotesApi from "@/application/api/purchaseDeliveryNotesApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import {SystemFormats} from "@/application/common/const.ts";
import MaterialDeliveryNotesStatus from "@/application/model/enums/MaterialDeliveryNotesStatus.ts";
import MaterialDeliveryProgress from "@/application/model/enums/MaterialDeliveryProgress.ts";
import MaterialDeliveryDestinationType from "@/application/model/enums/MaterialDeliveryDestinationType.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import factoryApi from "@/application/api/factoryApi.ts";
import type FactoryDto from "@/application/model/dto/FactoryDto.ts";
import supplierMaterialApi from "@/application/api/supplierMaterialApi.ts";
import type SupplierMaterialDto from "@/application/model/dto/SupplierMaterialDto.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import purchaseDeliveryNotesService from "@/application/service/PurchaseDeliveryNotesService.ts";

const props = defineProps<{
  contract: PurchaseContractDto;
}>()

const loading = useLoading()
const emits = defineEmits(['saved'])
const {contract} = toRefs(props)
const showEditDialog = ref(false)
const noteForm = ref<FormInstance>()
const editingNote = ref<PurchaseDeliveryNotesDto | null>(null)
const contractItems = ref<PurchaseContractItemDto[]>([])
const factories = ref<FactoryDto[]>([])
const supplierMaterials = ref<SupplierMaterialDto[]>([])
const factoryDetails = ref<Map<number, FactoryDto>>(new Map())

const {
  markChanged,
  markDeleted,
  startEdit,
  addItem,
  getChangedItems,
  merge,
  restore,
  initial,
  editableItems,
  isAnyEditing,
  isAnyChange
} = useArrayEditor<PurchaseDeliveryNotesDto>([])

const loadItems = async () => {
  if (!contract.value?.id) return
  try {
    loading.startLoading();
    const items = await purchaseDeliveryNotesApi.listByContractId(contract.value.id);
    initial(items);
    await loadContractItems();
  } finally {
    loading.finishLoading();
  }
};

const loadContractItems = async () => {
  if (!contract.value?.items) {
    contractItems.value = []
    return
  }
  contractItems.value = contract.value.items || []
}

const loadFactories = async () => {
  if (factories.value.length > 0) return
  try {
    const result = await factoryApi.query({status: 'ENABLED'} as any, {page: 0, size: 200});
    factories.value = result.items || [];
  } catch (e) {
    console.error('加载工厂失败:', e)
  }
}

const loadFactoryDetail = async (factoryId: number) => {
  if (factoryDetails.value.has(factoryId)) return
  try {
    const detail = await factoryApi.getById(factoryId)
    factoryDetails.value.set(factoryId, detail)
  } catch (e) {
    console.error('加载工厂详情失败:', e)
  }
}

const handleDestinationTypeChange = () => {
  if (!editingNote.value) return
  editingNote.value.factoryId = undefined
  editingNote.value.consignee = ''
  editingNote.value.address = ''
  editingNote.value.tel = ''
  editingNote.value.contact = ''
}

const handleFactoryChange = async (factoryId: number | null) => {
  if (!factoryId || !editingNote.value) return
  await loadFactoryDetail(factoryId)
  const factory = factoryDetails.value.get(factoryId)
  if (factory) {
    editingNote.value.consignee = factory.shortName || ''
    editingNote.value.address = factory.address || ''
    editingNote.value.tel = factory.phone || ''
    if (factory.contacts && factory.contacts.length > 0) {
      const firstContact = factory.contacts[0]
      editingNote.value.contact = firstContact.contactName || ''
      if (!editingNote.value.tel && firstContact.contactPhone) {
        editingNote.value.tel = firstContact.contactPhone
      }
    }
  }
}

const loadSupplierMaterials = async () => {
  if (!contract.value?.supplierId || !contract.value?.items) {
    supplierMaterials.value = []
    return
  }
  try {
    const categories = new Set<string>();
    const subcategories = new Set<string>();
    contract.value.items.forEach(item => {
      if (item.supplierMaterial?.category) categories.add(item.supplierMaterial.category);
      if (item.supplierMaterial?.subCategory) subcategories.add(item.supplierMaterial.subCategory);
    });

    const result = await supplierMaterialApi.list({
      supplierId: contract.value.supplierId,
      category: categories.size > 0 ? Array.from(categories).join(',') : undefined,
      subCategory: subcategories.size > 0 ? Array.from(subcategories).join(',') : undefined,
      status: 'ENABLED'
    })
    supplierMaterials.value = result || []
  } catch (e) {
    console.error('加载供应商物料失败:', e)
  }
}

watch(() => contract.value?.id, (newId) => {
  if (newId) {
    loadItems()
  } else {
    initial([])
  }
}, {immediate: true})

watch(() => contract.value?.items, () => {
  loadContractItems()
}, {immediate: true})

const getRowClass = ({row}: { row: EditableItem<PurchaseDeliveryNotesDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}

const getContractItemName = (item: PurchaseContractItemDto | undefined): string => {
  if (!item) return ''
  const orderNo = item.salesOrder?.no || ''
  const supplierMaterialName = item.supplierMaterial?.name || ''
  if (orderNo && supplierMaterialName) {
    return `${orderNo} - ${supplierMaterialName}`
  }
  return orderNo || supplierMaterialName || '-'
}

const getStyleNo = (item: PurchaseDeliveryNotesItemDto): string => {
  if (!item.purchaseContractItemId) return ''
  const contractItem = contractItems.value.find(ci => ci.id === item.purchaseContractItemId)
  return contractItem?.salesOrder?.styleNo || ''
}

const getMaterialUnit = (item: PurchaseDeliveryNotesItemDto): string => {
  if (!item.purchaseContractItemId) return ''
  const contractItem = contractItems.value.find(ci => ci.id === item.purchaseContractItemId)
  return contractItem?.supplierMaterial?.unit || ''
}

const getSupplierMaterialUnit = (item: PurchaseDeliveryNotesItemDto): string => {
  return item.supplierMaterial?.unit || ''
}

const formatNumber = (value: number | null | undefined): string => {
  if (value == null) return '-'
  return utils.formatter.number(value, {digits: 2})
}

const getMaterialNameOnly = (item: PurchaseDeliveryNotesItemDto): string => {
  if (!item.purchaseContractItemId) return ''
  const contractItem = contractItems.value.find(ci => ci.id === item.purchaseContractItemId)
  return getContractItemName(contractItem)
}

const handleAdd = () => {
  if (!contract.value?.id) {
    Notifier.messageWarning('请先保存采购合同')
    return
  }
  editingNote.value = {
    purchaseContractId: contract.value.id,
    destinationType: MaterialDeliveryDestinationType.FACTORY.name,
    deliveryProgress: MaterialDeliveryProgress.NOT_SENT.name,
    status: MaterialDeliveryNotesStatus.DRAFT.name,
    items: []
  }
  showEditDialog.value = true
}

const handleSubmit = async (row: EditableItem<PurchaseDeliveryNotesDto>) => {
  if (!row.item.id) return
  try {
    await Notifier.messageConfirm('确认提交该送货通知单吗？提交后将生效。')
    loading.startLoading()
    await purchaseDeliveryNotesApi.submit(row.item.id)
    Notifier.messageSuccess('提交成功')
    await loadItems()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('提交失败:', e)
      Notifier.messageError('提交失败: ' + (e as Error).message)
    }
  } finally {
    loading.finishLoading()
  }
}

const handleMarkSent = async (row: EditableItem<PurchaseDeliveryNotesDto>) => {
  if (!row.item.id) return
  try {
    await Notifier.messageConfirm('确认货物已发出吗？')
    loading.startLoading()
    await purchaseDeliveryNotesApi.markSent(row.item.id)
    Notifier.messageSuccess('已标记为发出')
    await loadItems()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('标记失败:', e)
      Notifier.messageError('标记失败: ' + (e as Error).message)
    }
  } finally {
    loading.finishLoading()
  }
}

const handleMarkReceived = async (row: EditableItem<PurchaseDeliveryNotesDto>) => {
  if (!row.item.id) return
  try {
    await Notifier.messageConfirm('确认货物已收货吗？')
    loading.startLoading()
    await purchaseDeliveryNotesApi.markReceived(row.item.id)
    Notifier.messageSuccess('已标记为收货')
    await loadItems()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('标记失败:', e)
      Notifier.messageError('标记失败: ' + (e as Error).message)
    }
  } finally {
    loading.finishLoading()
  }
}

const handleDelete = async (row: EditableItem<PurchaseDeliveryNotesDto>) => {
  if (!row.item.id) return
  if (row.item.status === MaterialDeliveryNotesStatus.DRAFT.name) {
    try {
      await Notifier.messageConfirm('当前状态为草稿，删除后将直接物理删除并无法恢复，是否确认？')
      loading.startLoading()
      await purchaseDeliveryNotesApi.delete(row.item.id)
      Notifier.messageSuccess('删除成功')
      await loadItems()
    } catch (e) {
      if (e !== 'cancel') {
        console.error('删除失败:', e)
        Notifier.messageError('删除失败: ' + (e as Error).message)
      }
    } finally {
      loading.finishLoading()
    }
  } else if (purchaseDeliveryNotesService.canCancel(row.item)) {
    try {
      await Notifier.messageConfirm('确认作废该送货通知单吗？')
      loading.startLoading()
      await purchaseDeliveryNotesApi.cancel(row.item.id)
      Notifier.messageSuccess('已作废')
      await loadItems()
    } catch (e) {
      if (e !== 'cancel') {
        console.error('作废失败:', e)
        Notifier.messageError('作废失败: ' + (e as Error).message)
      }
    } finally {
      loading.finishLoading()
    }
  }
}

const handleEdit = (row: EditableItem<PurchaseDeliveryNotesDto>) => {
  editingNote.value = {...row.item, items: row.item.items ? [...row.item.items] : []}
  showEditDialog.value = true
}

const handleAddAllItems = () => {
  if (!editingNote.value) return
  if (!editingNote.value.items) {
    editingNote.value.items = []
  }
  const existingItemIds = new Set(editingNote.value.items.map(item => item.purchaseContractItemId).filter(id => id != null))
  contractItems.value.forEach(contractItem => {
    if (contractItem.id && !existingItemIds.has(contractItem.id)) {
      const newItem: PurchaseDeliveryNotesItemDto = {
        purchaseContractItemId: contractItem.id,
        baseQty: 0,
        qty: 0,
        conversionRate: 1
      }
      editingNote.value!.items!.push(newItem)
      handleItemChange(newItem, editingNote.value!.items!.length - 1)
    }
  })
}

const handleAddItem = () => {
  if (!editingNote.value) return
  if (!editingNote.value.items) {
    editingNote.value.items = []
  }
  editingNote.value.items.push({
    baseQty: 0,
    qty: 0,
    conversionRate: 1
  } as PurchaseDeliveryNotesItemDto)
}

const handleRemoveItem = (index: number) => {
  if (!editingNote.value?.items) return
  editingNote.value.items.splice(index, 1)
}

const handleItemChange = (item: PurchaseDeliveryNotesItemDto, index: number) => {
  if (!item.purchaseContractItemId) return
  const contractItem = contractItems.value.find(ci => ci.id === item.purchaseContractItemId)
  if (contractItem) {
    item.supplierMaterialId = contractItem.supplierMaterialId
    item.supplierMaterial = contractItem.supplierMaterial
    item.supplierProductNo = contractItem.supplierMaterial?.supplierProductNo
    item.color = contractItem.salesOrder?.color
    item.specification = contractItem.supplierMaterial?.specification
    item.composition = contractItem.supplierMaterial?.composition
    item.conversionRate = contractItem.supplierMaterial?.conversionRate || 1
    item.baseQty = contractItem.quantity || 0
    item.qty = contractItem.quantity || 0
  }
}

const handleSaveNote = async () => {
  if (!editingNote.value) return
  try {
    await get(noteForm)?.validate();
    if (!editingNote.value.purchaseContractId) {
      Notifier.messageError('采购合同ID必填')
      return
    }
    if (!editingNote.value.factoryId) {
      Notifier.messageError('工厂必填')
      return
    }
    if (!editingNote.value.deliveryDate) {
      Notifier.messageError('到货日期必填')
      return
    }
    if (!editingNote.value.items || editingNote.value.items.length === 0) {
      Notifier.messageError('至少需要添加一个合同项目')
      return
    }
    for (const item of editingNote.value.items) {
      if (!item.purchaseContractItemId) {
        Notifier.messageError('合同项目必填')
        return
      }
      if (item.qty == null || item.qty < 0) {
        Notifier.messageError('发货数量必填且必须大于等于0')
        return
      }
    }
    loading.startLoading();
    const noteToSave = {...editingNote.value}
    if (!noteToSave.id) {
      delete noteToSave.no
    }
    const saved = await purchaseDeliveryNotesApi.save(noteToSave);
    await loadItems()
    showEditDialog.value = false
    Notifier.messageSuccess("送货通知单已保存");
    emits('saved')
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存送货通知单失败:', e);
      const errorMessage = e instanceof Error ? (e.message || '保存失败') : (typeof e === 'string' ? e : '保存失败')
      Notifier.messageError(errorMessage);
    }
  } finally {
    loading.finishLoading();
  }
}

watch(() => showEditDialog.value, (newVal) => {
  if (newVal) {
    loadFactories()
    loadSupplierMaterials()
  }
})
</script>

