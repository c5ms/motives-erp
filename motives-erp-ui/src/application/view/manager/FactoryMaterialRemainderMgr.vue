<template>
  <app-page>
    <app-grid-view :grid="remainderGrid" query-form-label-width="8em" show-query-form @query="queryRemainder">

      <template #form>
        <app-grid-params-field label="工厂">
          <factory-select v-model="remainderGridParams.query.factoryId" clearable placeholder="请选择工厂"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model.trim="remainderGridParams.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
        <app-grid-params-field label="订单号">
          <el-input v-model.trim="remainderGridParams.query.orderNo" clearable placeholder="请输入订单号"/>
        </app-grid-params-field>
        <app-grid-params-field label="客户订单号">
          <el-input v-model.trim="remainderGridParams.query.customerOrderNo" clearable placeholder="请输入客户订单号"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="remainderGridParams.query.status" :dictionary="SysDictionary.FactoryMaterialRemainderStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryRemainder()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryRemainder(true)">重置</el-button>
        <el-button v-if="!isEditing" :icon="Edit" type="primary" @click="handleEdit">编辑</el-button>
        <el-button v-if="isEditing" :icon="Save" type="success" @click="handleSave">保存</el-button>
        <el-button v-if="isEditing" :icon="Close" type="warning" @click="handleCancel">取消</el-button>
        <el-button :icon="CheckOne" type="success" :disabled="isEditing || remainderGrid.rows.length === 0" @click="handleSubmit">提交</el-button>
      </template>

      <template #data>
        <el-table :data="remainderGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="工厂" prop="factory.shortName" width="150"/>
          <el-table-column label="物料" prop="material.name" v-slot="{row}">
            <material-cell :material="row.material" show-main/>
          </el-table-column>
          <el-table-column label="当前库存数量" prop="receiveQty" width="150" align="right" v-slot="{row}">
            <span v-if="row.receiveQty != null">
              {{ utils.formatter.number(row.receiveQty, {digits: 2}) }}{{ row.material?.baseUnit ? ' ' + BizDictionary.MaterialUnit.findLabel(row.material.baseUnit) : '' }}
            </span>
            <span v-else>-</span>
          </el-table-column>
          <el-table-column label="生产使用数量" prop="consumeQty" width="150" align="right" v-slot="{row}">
            <span v-if="row.consumeQty != null">
              {{ utils.formatter.number(row.consumeQty, {digits: 2}) }}{{ row.material?.baseUnit ? ' ' + BizDictionary.MaterialUnit.findLabel(row.material.baseUnit) : '' }}
            </span>
            <span v-else>-</span>
          </el-table-column>
          <el-table-column label="余料数量" prop="remainQty" width="150" align="right" v-slot="{row}">
            <span v-if="row.remainQty != null">
              {{ utils.formatter.number(row.remainQty, {digits: 2}) }}{{ row.material?.baseUnit ? ' ' + BizDictionary.MaterialUnit.findLabel(row.material.baseUnit) : '' }}
            </span>
            <span v-else>-</span>
          </el-table-column>
          <el-table-column label="实际库存数量" width="250" align="right" v-slot="{row}">
            <template v-if="isEditing">
              <div class="space-y-1">
                <div class="flex items-center justify-end gap-1">
                  <span class="text-gray-500 text-sm">基本单位:</span>
                  <rich-cell-editor v-model="row.actualBaseUnitQty" type="number" :precision="4" :is-editing="isEditing" @change="handleActualBaseUnitQtyChange(row)"/>
                  <span v-if="row.material?.baseUnit">{{ BizDictionary.MaterialUnit.findLabel(row.material.baseUnit) }}</span>
                </div>
                <div class="flex items-center justify-end gap-1">
                  <span class="text-gray-500 text-sm">采购单位:</span>
                  <rich-cell-editor v-model="row.actualPurchaseUnitQty" type="number" :precision="4" :is-editing="isEditing" @change="handleActualPurchaseUnitQtyChange(row)"/>
                  <span v-if="row.material?.purchaseUnit">{{ BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) }}</span>
                </div>
              </div>
            </template>
            <div v-else class="space-y-1 text-right">
              <div v-if="row.actualBaseUnitQty != null">
                <span class="text-gray-500 text-sm">基本单位: </span>
                {{ utils.formatter.number(row.actualBaseUnitQty, {digits: 4}) }}{{ row.material?.baseUnit ? ' ' + BizDictionary.MaterialUnit.findLabel(row.material.baseUnit) : '' }}
              </div>
              <div v-if="row.actualPurchaseUnitQty != null">
                <span class="text-gray-500 text-sm">采购单位: </span>
                {{ utils.formatter.number(row.actualPurchaseUnitQty, {digits: 4}) }}{{ row.material?.purchaseUnit ? ' ' + BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) : '' }}
              </div>
              <span v-if="row.actualBaseUnitQty == null && row.actualPurchaseUnitQty == null">-</span>
            </div>
          </el-table-column>
          <el-table-column label="业务情况说明" min-width="200" v-slot="{row}">
            <template v-if="isEditing">
              <rich-cell-editor v-model="row.businessDescription" type="textarea" :is-editing="isEditing" :rows="2" @change="markChanged(row)"/>
            </template>
            <span v-else>{{ row.businessDescription || '-' }}</span>
          </el-table-column>
          <el-table-column label="工厂情况说明" min-width="200" v-slot="{row}">
            <template v-if="isEditing">
              <rich-cell-editor v-model="row.factoryDescription" type="textarea" :is-editing="isEditing" :rows="2" @change="markChanged(row)"/>
            </template>
            <span v-else>{{ row.factoryDescription || '-' }}</span>
          </el-table-column>
          <el-table-column label="状态" prop="status" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.FactoryMaterialRemainderStatus)"/>
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="更新时间" prop="updateAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script lang="ts" setup>
import {ref} from "vue";
import {CheckOne, Close, Edit, Save, Search, Undo} from "@icon-park/vue-next";
import factoryMaterialRemainderApi from '@/application/api/factoryMaterialRemainderApi.ts';
import type FactoryMaterialRemainderDto from '@/application/model/dto/FactoryMaterialRemainderDto';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import {SystemFormats} from "@/application/common/const.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import FactorySelect from "@/application/view/support/select/FactorySelect.vue";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import Notifier from "@/framework/util/Notifier.ts";
import type FactoryMaterialRemainderQuery from "@/application/model/query/FactoryMaterialRemainderQuery.ts";
import utils from "@/framework/util/Utils.ts";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import RichCellEditor from "@/application/view/common/RichCellEditor.vue";

const remainderGrid = useDataGrid<FactoryMaterialRemainderDto>();
const remainderGridParams = useDataGridParams<FactoryMaterialRemainderQuery>({})
const isEditing = ref(false);
const originalData = ref<FactoryMaterialRemainderDto[]>([]);
const changedRows = ref<Set<number>>(new Set());

const queryRemainder = async (reset: boolean = false) => {
  try {
    reset && remainderGridParams.reset();
    if (!remainderGridParams.query.factoryId) {
      Notifier.messageWarning('请选择工厂');
      return;
    }
    if (!remainderGridParams.query.styleNo && !remainderGridParams.query.orderNo && !remainderGridParams.query.customerOrderNo) {
      Notifier.messageWarning('请至少输入款号、订单号或客户订单号中的一个');
      return;
    }
    remainderGrid.startLoading();
    const result = await factoryMaterialRemainderApi.queryAll(remainderGridParams.query);
    remainderGrid.updateRows(result);
    originalData.value = result.map(item => ({...item}));
    changedRows.value.clear();
    isEditing.value = false;
  } finally {
    remainderGrid.finishLoading();
  }
};

const handleEdit = () => {
  isEditing.value = true;
  changedRows.value.clear();
};

const handleCancel = () => {
  isEditing.value = false;
  remainderGrid.updateRows(originalData.value.map(item => ({...item})));
  changedRows.value.clear();
};

const handleSave = async () => {
  try {
    const changedData = remainderGrid.rows.filter(row => row.id && changedRows.value.has(row.id));
    if (changedData.length === 0) {
      Notifier.messageWarning('没有需要保存的数据');
      return;
    }
    await Notifier.messageConfirm('确认保存当前编辑的数据吗？');
    remainderGrid.startLoading();
    const result = await factoryMaterialRemainderApi.batchUpdate(changedData);
    const resultMap = new Map(result.map(item => [item.id!, item]));
    const updatedRows = remainderGrid.rows.map(row => {
      const updated = resultMap.get(row.id!);
      return updated || row;
    });
    remainderGrid.updateRows(updatedRows);
    originalData.value = updatedRows.map(item => ({...item}));
    changedRows.value.clear();
    isEditing.value = false;
    Notifier.messageSuccess('保存成功');
  } catch (error) {
    Notifier.messageError((error as Error).message || '保存失败');
  } finally {
    remainderGrid.finishLoading();
  }
};

const handleSubmit = async () => {
  try {
    if (remainderGrid.rows.length === 0) {
      Notifier.messageWarning('没有需要提交的数据');
      return;
    }
    await Notifier.messageConfirm('确认提交当前筛选条件下的所有核料数据吗？');
    remainderGrid.startLoading();
    const ids = remainderGrid.rows.map(row => row.id!).filter(id => id != null);
    await factoryMaterialRemainderApi.batchSubmit(ids);
    await queryRemainder();
    Notifier.messageSuccess('提交成功');
  } catch (error) {
    Notifier.messageError((error as Error).message || '提交失败');
  } finally {
    remainderGrid.finishLoading();
  }
};

const markChanged = (row: FactoryMaterialRemainderDto) => {
  if (row.id) {
    changedRows.value.add(row.id);
  }
};

const handleActualBaseUnitQtyChange = (row: FactoryMaterialRemainderDto) => {
  markChanged(row);
  if (row.actualBaseUnitQty != null && row.material?.conversionRate && row.material.conversionRate > 0) {
    const purchaseQty = row.actualBaseUnitQty / row.material.conversionRate;
    row.actualPurchaseUnitQty = Number(purchaseQty.toFixed(4));
  }
};

const handleActualPurchaseUnitQtyChange = (row: FactoryMaterialRemainderDto) => {
  markChanged(row);
  if (row.actualPurchaseUnitQty != null && row.material?.conversionRate && row.material.conversionRate > 0) {
    const baseQty = row.actualPurchaseUnitQty * row.material.conversionRate;
    row.actualBaseUnitQty = Number(baseQty.toFixed(4));
  }
};
</script>
