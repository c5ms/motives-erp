<template>
  <div class="p-1 h-full flex flex-col space-y-2">
    <app-panel :icon="Truck" :isLoading="isLoading" class="flex-1" title="送货单">
      <template #buttons>
        <el-button :icon="Plus" :loading="isLoading" type="primary" @click="handleAddNew">新增送货单</el-button>
        <el-button :icon="Refresh" :loading="isLoading" link @click="queryShipments()"/>
      </template>
      <el-table :data="editableShipments" border highlight-current-row row-key="id" show-overflow-tooltip>
        <el-table-column v-slot="{row}" type="expand" width="50">
          <div class="p-4">
            <purchase-shipment-items :disabled="!row.isEditing"
                                     :is-saving="savingShipmentId === row.id"
                                     :items="row.item.items"
                                     @change="handleItemsChange(row)"/>
          </div>
        </el-table-column>
        <el-table-column v-slot="{row}" align="center" label="#" prop="item.id" width="60">
          <span v-if="row.item.id">{{ row.item.id }}</span>
          <app-tag v-else type="info">新建</app-tag>
        </el-table-column>
        <el-table-column v-slot="{row}" label="送货单号" prop="item.no" width="140">
          <span v-if="row.item.no">{{ row.item.no }}</span>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="收货工厂" min-width="150">
          <factory-select v-if="row.isEditing" v-model="row.item.factoryId" placeholder="请选择收货工厂" @change="(factory) => handleFactoryChange(row, factory)"/>
          <span v-else class="font-semibold text-blue-500">{{ row.item.factory?.name || '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="收货人" width="100">
          <el-input v-if="row.isEditing" v-model.trim="row.item.consignee" maxlength="100" placeholder="收货人" @change="handleShipmentChange(row)"/>
          <span v-else>{{ row.item.consignee || '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="联系电话" width="120">
          <el-input v-if="row.isEditing" v-model.trim="row.item.tel" maxlength="30" placeholder="联系电话" @change="handleShipmentChange(row)"/>
          <span v-else>{{ row.item.tel || '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="联系人" width="100">
          <el-input v-if="row.isEditing" v-model.trim="row.item.contact" maxlength="50" placeholder="联系人" @change="handleShipmentChange(row)"/>
          <span v-else>{{ row.item.contact || '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="收货地址" min-width="200">
          <el-input v-if="row.isEditing" v-model.trim="row.item.address" maxlength="200" placeholder="收货地址" @change="handleShipmentChange(row)"/>
          <span v-else>{{ row.item.address || '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="发货日期" width="120">
          <el-date-picker v-if="row.isEditing" v-model="row.item.shipmentDate" format="YYYY-MM-DD" placeholder="选择发货日期" type="date" value-format="YYYY-MM-DD" @change="handleShipmentChange(row)"/>
          <span v-else>{{ row.item.shipmentDate ? utils.formatter.date(row.item.shipmentDate, SystemFormats.date) : '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="center" label="交付进度" width="100">
          <app-dict-render :dictionary="SysDictionary.PurchaseShipmentProgress" :value="row.item.progress"/>
        </el-table-column>
        <el-table-column v-slot="{row}" label="备注" min-width="150">
          <el-input v-if="row.isEditing" v-model.trim="row.item.remark" :rows="1" maxlength="500" placeholder="备注" type="textarea" @change="handleShipmentChange(row)"/>
          <span v-else>{{ row.item.remark || '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="center" fixed="right" label="操作" width="100">
          <el-button-group>
            <el-button v-if="!row.isEditing" :disabled="row.isEditing" :icon="Edit" type="primary" @click="handleEdit(row)"></el-button>
            <el-button v-if="row.isEditing" :disabled="!row.isEditing" :icon="Check" :loading="savingShipmentId === row.id" type="success" @click="handleSave(row)"/>
            <el-button v-if="row.isEditing" :disabled="savingShipmentId === row.item.id" :icon="Close" type="warning" @click="handleCancel(row)"></el-button>
            <el-button v-if="!row.isEditing && row.item.id" :disabled="row.isEditing" :icon="Delete" type="danger" @click="handleDelete(row.item)"></el-button>
          </el-button-group>
        </el-table-column>
      </el-table>
    </app-panel>
  </div>
</template>

<script lang="ts" setup>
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

