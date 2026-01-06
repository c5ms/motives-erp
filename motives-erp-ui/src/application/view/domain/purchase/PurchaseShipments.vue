<template>
  <div class="p-1 h-full flex flex-col space-y-2">
    <app-panel title="送货单" :icon="Truck" :isLoading="isLoading" class="flex-1">
      <template #buttons>
        <el-button type="primary" :icon="Plus" :loading="isLoading" @click="handleAddNew">新增送货单</el-button>
        <el-button :icon="Refresh" :loading="isLoading" @click="queryShipments()" link/>
      </template>
      <el-table row-key="id" border :data="editableShipments" highlight-current-row show-overflow-tooltip native-scrollbar>
        <el-table-column type="expand" width="50" v-slot="{row}">
          <div class="p-4">
            <purchase-shipment-items :items="row.item.items"
                                     :disabled="!row.isEditing"
                                     :is-saving="savingShipmentId === row.id"
                                     @change="handleItemsChange(row)"/>
          </div>
        </el-table-column>
        <el-table-column label="#" prop="item.id" width="60" align="center" v-slot="{row}">
          <span v-if="row.item.id">{{ row.item.id }}</span>
          <app-tag type="info" v-else>新建</app-tag>
        </el-table-column>
        <el-table-column label="送货单号" prop="item.no" width="140" v-slot="{row}">
          <span v-if="row.item.no" >{{ row.item.no }}</span>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column label="收货工厂" min-width="150" v-slot="{row}">
          <factory-select v-if="row.isEditing" v-model="row.item.factoryId" placeholder="请选择收货工厂" @change="(factory) => handleFactoryChange(row, factory)"/>
          <span v-else class="font-semibold text-blue-500">{{ row.item.factory?.name || '-' }}</span>
        </el-table-column>
        <el-table-column label="收货人" width="100" v-slot="{row}">
          <el-input v-if="row.isEditing" v-model.trim="row.item.consignee" placeholder="收货人" maxlength="100" @change="handleShipmentChange(row)"/>
          <span v-else>{{ row.item.consignee || '-' }}</span>
        </el-table-column>
        <el-table-column label="联系电话" width="120" v-slot="{row}">
          <el-input v-if="row.isEditing" v-model.trim="row.item.tel" placeholder="联系电话" maxlength="30" @change="handleShipmentChange(row)"/>
          <span v-else>{{ row.item.tel || '-' }}</span>
        </el-table-column>
        <el-table-column label="联系人" width="100" v-slot="{row}">
          <el-input v-if="row.isEditing" v-model.trim="row.item.contact" placeholder="联系人" maxlength="50" @change="handleShipmentChange(row)"/>
          <span v-else>{{ row.item.contact || '-' }}</span>
        </el-table-column>
        <el-table-column label="收货地址" min-width="200" v-slot="{row}">
          <el-input v-if="row.isEditing" v-model.trim="row.item.address" placeholder="收货地址" maxlength="200" @change="handleShipmentChange(row)"/>
          <span v-else>{{ row.item.address || '-' }}</span>
        </el-table-column>
        <el-table-column label="发货日期" width="120" v-slot="{row}">
          <el-date-picker v-if="row.isEditing" v-model="row.item.shipmentDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择发货日期" @change="handleShipmentChange(row)"/>
          <span v-else>{{ row.item.shipmentDate ? utils.formatter.date(row.item.shipmentDate, SystemFormats.date) : '-' }}</span>
        </el-table-column>
        <el-table-column label="交付进度" width="100" align="center" v-slot="{row}">
          <app-dict-render :dictionary="SysDictionary.PurchaseShipmentProgress" :value="row.item.progress"/>
        </el-table-column>
        <el-table-column label="备注" min-width="150" v-slot="{row}">
          <el-input v-if="row.isEditing" v-model.trim="row.item.remark" placeholder="备注" maxlength="500" type="textarea" :rows="1" @change="handleShipmentChange(row)"/>
          <span v-else>{{ row.item.remark || '-' }}</span>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center" fixed="right" v-slot="{row}">
          <el-button-group>
            <el-button type="primary" :icon="Edit" @click="handleEdit(row)" :disabled="row.isEditing" v-if="!row.isEditing"></el-button>
            <el-button type="success" :icon="Check" @click="handleSave(row)" :disabled="!row.isEditing" v-if="row.isEditing" :loading="savingShipmentId === row.id"/>
            <el-button type="warning" :icon="Close" @click="handleCancel(row)" :disabled="savingShipmentId === row.item.id" v-if="row.isEditing"></el-button>
            <el-button type="danger" :icon="Delete" @click="handleDelete(row.item)" :disabled="row.isEditing" v-if="!row.isEditing && row.item.id"></el-button>
          </el-button-group>
        </el-table-column>
      </el-table>
    </app-panel>
  </div>
</template>

<script setup lang="ts">
import {Check, Close, Delete, Edit, Plus, Refresh, Truck} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import purchaseShipmentApi from "@/application/api/purchaseShipmentApi.ts";
import type {PurchaseShipmentDto} from "@/application/model/dto/PurchaseShipmentDto.ts";
import {onMounted, ref} from "vue";
import Notifier from "@/framework/util/Notifier.ts";
import FactorySelect from "@/application/view/support/select/FactorySelect.vue";
import AppTag from "@/framework/component/AppTag.vue";
import utils from "@/framework/util/Utils.ts";
import {SystemFormats} from "@/application/common/const.ts";
import PurchaseShipmentItems from "./PurchaseShipmentItems.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import XEUtils from "xe-utils/ctor";
import type {PurchaseShipmentItemDto} from "@/application/model/dto/PurchaseShipmentItemDto.ts";
import PurchaseShipmentDestination from "@/application/model/enums/PurchaseShipmentDestination.ts";
import PurchaseShipmentProgress from "@/application/model/enums/PurchaseShipmentProgress.ts";
import type {PurchaseContractItemDto} from "@/application/model/dto/PurchaseContractItemDto.ts";

const props = defineProps<{
  contractId: number;
  contractItems: PurchaseContractItemDto[];
}>()

const emits = defineEmits<{
  changed: [];
}>()

interface EditableShipment {
  id?: number;
  item: PurchaseShipmentDto;
  isEditing: boolean;
  originalItem?: PurchaseShipmentDto;
}

const shipments = ref<PurchaseShipmentDto[]>([]);
const editableShipments = ref<EditableShipment[]>([]);
const isLoading = ref(false);
const savingShipmentId = ref<number | undefined>();
let nextNewId = 0;

const queryShipments = async () => {
  try {
    isLoading.value = true;
    shipments.value = await purchaseShipmentApi.listByContractId(props.contractId);
    editableShipments.value = shipments.value.map(shipment => ({
      id: shipment.id,
      item: {...shipment},
      isEditing: false
    }));
  } finally {
    isLoading.value = false;
  }
};

const handleAddNew = () => {
  // 根据合同项自动初始化明细项
  const items: PurchaseShipmentItemDto[] = (props.contractItems || []).map(contractItem => ({
    purchaseContractItemId: contractItem.id,
    purchaseContractItem: contractItem,
    supplierMaterialId: contractItem.supplierMaterialId,
    supplierMaterial: contractItem.supplierMaterial,
    qty: 0,
    remark: undefined
  }));

  const newShipment: PurchaseShipmentDto = {
    purchaseContractId: props.contractId,
    destinationType: PurchaseShipmentDestination.FACTORY.name,
    items: items,
    progress: PurchaseShipmentProgress.NOT_SENT.name
  };

  editableShipments.value.unshift({
    id: nextNewId--,
    item: newShipment,
    isEditing: true,
    originalItem: undefined
  });
  savingShipmentId.value = -1
};

const handleEdit = (row: EditableShipment) => {
  row.originalItem = {...row.item};
  row.isEditing = true;
  row.item = XEUtils.clone(row.item, true)
};

const handleCancel = (row: EditableShipment) => {
  if (row.originalItem) {
    row.item = {...row.originalItem};
  } else {
    const index = editableShipments.value.findIndex(s => s === row);
    if (index !== -1) {
      editableShipments.value.splice(index, 1);
    }
  }
  row.isEditing = false;
  row.originalItem = undefined;
};

const handleFactoryChange = (row: EditableShipment, factory?: any) => {
  if (factory) {
    // 自动填充收货信息
    if (factory.address && !row.item.address) {
      row.item.address = factory.address;
    }
    if (factory.phone && !row.item.tel) {
      row.item.tel = factory.phone;
    }
    // 使用第一个联系人作为联系人
    if (factory.contacts && factory.contacts.length > 0) {
      const firstContact = factory.contacts[0];
      if (firstContact.contactName && !row.item.contact) {
        row.item.contact = firstContact.contactName;
      }
      // 如果联系电话为空，也可以使用联系人的电话
      if (firstContact.contactPhone && !row.item.tel) {
        row.item.tel = firstContact.contactPhone;
      }
    }
    // 使用法定代表人作为收货人
    if (factory.legalRepresentative && !row.item.consignee) {
      row.item.consignee = factory.legalRepresentative;
    }
    // 更新 factory 对象
    row.item.factory = factory;
  }
  handleShipmentChange(row);
};

const handleShipmentChange = (row: EditableShipment) => {
  // 可以在这里添加变更逻辑
};

const handleItemsChange = (row: EditableShipment) => {
  // 明细项变更处理
};

const handleSave = async (row: EditableShipment) => {
  if (!row.item.factoryId) {
    Notifier.messageWarning('请选择收货工厂');
    return;
  }
  if (!row.item.shipmentDate) {
    Notifier.messageWarning('请选择发货日期');
    return;
  }
  if (!row.item.items || row.item.items.length === 0) {
    Notifier.messageWarning('请至少添加一条明细项');
    return;
  }
  const hasQty = row.item.items.some(item => (Number(item.qty) || 0) > 0);
  if (!hasQty) {
    Notifier.messageWarning('请至少设置一条数量大于0的明细');
    return;
  }
  if (!props.contractId) {
    Notifier.messageError('采购合同ID不存在');
    return;
  }

  try {
    savingShipmentId.value = row.item.id;
    const saved = await purchaseShipmentApi.save(row.item);
    row.item = {...saved};
    row.isEditing = false;
    row.originalItem = undefined;
    Notifier.messageSuccess(row.item.id ? '送货单已更新' : '送货单已创建');
    await queryShipments();
    emits('changed');
  } catch (e) {
    console.error('保存送货单失败:', e);
  } finally {
    savingShipmentId.value = undefined;
  }
};

const handleDelete = async (shipment: PurchaseShipmentDto) => {
  if (!shipment.id) {
    return;
  }
  try {
    await Notifier.messageConfirm('确认删除该送货单吗？');
    isLoading.value = true;
    await purchaseShipmentApi.delete(shipment.id);
    Notifier.messageSuccess('删除成功');
    await queryShipments();
    emits('changed');
  } finally {
    isLoading.value = false;
  }
};

onMounted(async () => {
  await queryShipments();
});

</script>

