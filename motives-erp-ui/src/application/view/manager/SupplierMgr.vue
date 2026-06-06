<template>
  <app-page>
    <app-grid-view :grid="supplierGrid" pagination show-query-form @query="querySupplier">
      <template #form>
        <app-grid-param label="编码">
          <el-input v-model="supplierGridParams.query.code" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="名称">
          <el-input v-model="supplierGridParams.query.name" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="简称">
          <el-input v-model="supplierGridParams.query.shortName" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="supplierGridParams.query.status" :dictionary="SysDictionary.PartnerStatus" placeholder="全部" />
        </app-grid-param>
      </template>
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreateSupplier()">新建</el-button>
      </template>
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="querySupplier()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="querySupplier(true)">重置</el-button>
      </template>
      <template #data>
        <el-table :data="supplierGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="名称" prop="name" width="200" :formatter="appGridFormatter.link(handleEditSupplier)" />
          <el-table-column label="简称" prop="shortName" width="150" />
          <el-table-column label="代码" prop="code" width="100" />
          <el-table-column label="国家" prop="country" width="100" :formatter="appGridFormatter.dict(bizDictionary.Country)" />
          <el-table-column label="电话" prop="phone" width="130" />
          <el-table-column label="大货" prop="isBulk" align="center" width="70" :formatter="appGridFormatter.onTrue('是', 'success')" />
          <el-table-column label="样品" prop="isSample" align="center" width="70" :formatter="appGridFormatter.onTrue('是', 'success')" />
          <el-table-column label="地域" prop="region" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.Region)" />
          <el-table-column label="面料" prop="isFabric" align="center" width="70" :formatter="appGridFormatter.onTrue('是', 'success')" />
          <el-table-column label="辅料" prop="isAccessory" align="center" width="70" :formatter="appGridFormatter.onTrue('是', 'success')" />
          <el-table-column label="预付定金" prop="requiresAdvancePayment" align="center" width="80" :formatter="appGridFormatter.onTrue('需要', 'success')" />
          <el-table-column label="预付比例" prop="advancePaymentRatio" align="center" width="90">
            <template #default="{ row }">
              {{ row.advancePaymentRatio != null ? row.advancePaymentRatio.toFixed(2) + '%' : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="GRS" prop="isGrsCertification" align="center" width="70" :formatter="appGridFormatter.onTrue('有', 'success')" />
          <el-table-column label="付款方式" prop="paymentMethod" width="100" :formatter="appGridFormatter.dict(bizDictionary.PaymentMethod)" />
          <el-table-column label="付款账期" prop="paymentTerm" width="100" show-overflow-tooltip />
          <el-table-column label="结算币种" prop="settlementCurrency" width="100" :formatter="appGridFormatter.dict(bizDictionary.Currency)" />
          <el-table-column label="收款银行" prop="bank" width="150" show-overflow-tooltip />
          <el-table-column label="帐号" prop="bankAccount" width="130" show-overflow-tooltip />
          <el-table-column label="Swift Code" prop="swiftCode" width="100" show-overflow-tooltip />
          <el-table-column label="备注" prop="remark" min-width="200" show-overflow-tooltip />
          <el-table-column label="状态" prop="status" align="center" fixed="right" width="90" :formatter="appGridFormatter.dict(SysDictionary.PartnerStatus)"></el-table-column>
          <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="130">
            <el-button-group>
              <el-button v-if="SupplierService.canSubmit(row)" :icon="CircleCheck" @click="handleSubmit(row)"></el-button>
              <el-button v-if="SupplierService.canEnable(row)" :icon="CircleCheck" @click="handleEnable(row)"></el-button>
              <el-button v-if="SupplierService.canDisable(row)" :icon="CircleClose" @click="handleDisable(row)"></el-button>
              <el-button :icon="CopyDocument" @click="handleCopySupplier(row)"></el-button>
              <el-button :disabled="!SupplierService.canDelete(row)" :icon="Delete" @click="deleteSupplier(row)"></el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
    <app-editor-window :editor="supplierEditor" height="900px" title="供应商管理" width="1400px">
      <app-editor-view :editor="supplierEditor" show-logs @save="saveSupplier">
        <template #buttons>
          <el-button-group>
            <el-button :disabled="!SupplierService.canEdit(supplierEditor.data)" :icon="Check" :loading="supplierEditor.isLoading" @click="saveSupplier">保存</el-button>
            <el-button :disabled="!SupplierService.canSubmit(supplierEditor.data)" :icon="CircleCheck" :loading="supplierEditor.isLoading" @click="handleSubmit(supplierEditor.data)">提交</el-button>
            <el-button :disabled="!SupplierService.canEnable(supplierEditor.data)" :icon="CircleCheck" :loading="supplierEditor.isLoading" @click="handleEnable(supplierEditor.data)">启用</el-button>
            <el-button :disabled="!SupplierService.canDisable(supplierEditor.data)" :icon="CircleClose" :loading="supplierEditor.isLoading" @click="handleDisable(supplierEditor.data)">停用</el-button>
            <el-button :disabled="!SupplierService.canDelete(supplierEditor.data)" :icon="Delete" :loading="supplierEditor.isLoading" @click="deleteSupplier(supplierEditor.data)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <div class="px-1">
            <el-form ref="supplierForm" :model="supplierEditor.data" label-width="12em" @submit.prevent>
              <div class="space-y-1 pr-24">
                <el-divider content-position="left">基本信息</el-divider>
                <div class="grid grid-cols-2">
                  <el-form-item :rules="[{ required: true, message: '供应商全称必填' }]" label="全称" prop="name">
                    <el-input v-model.trim="supplierEditor.data.name" clearable maxlength="200" />
                  </el-form-item>
                  <el-form-item :rules="[{ required: true, message: '供应商代码必填' }]" label="代码" prop="code">
                    <el-input v-model.trim="supplierEditor.data.code" clearable maxlength="50" />
                  </el-form-item>
                  <el-form-item label="英文全称" prop="nameEn">
                    <el-input v-model.trim="supplierEditor.data.nameEn" clearable maxlength="200" />
                  </el-form-item>
                  <el-form-item :rules="[{ required: true, message: '供应商简称必填' }]" label="简称" prop="shortName">
                    <el-input v-model.trim="supplierEditor.data.shortName" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="类型" prop="type">
                    <el-checkbox v-model="supplierEditor.data.isFabric">面料</el-checkbox>
                    <el-checkbox v-model="supplierEditor.data.isAccessory">辅料</el-checkbox>
                  </el-form-item>
                  <el-form-item label="类别" prop="category">
                    <el-checkbox v-model="supplierEditor.data.isBulk">大货</el-checkbox>
                    <el-checkbox v-model="supplierEditor.data.isSample">样品</el-checkbox>
                  </el-form-item>
                  <el-form-item label="性质" prop="nature">
                    <app-dict-select v-model="supplierEditor.data.nature" :dictionary="bizDictionary.SupplierNature" clearable placeholder="请选择" />
                  </el-form-item>
                  <el-form-item :rules="[{ required: true, message: '国家必填' }]" label="国家" prop="country">
                    <app-dict-select v-model="supplierEditor.data.country" :dictionary="bizDictionary.Country" clearable placeholder="请选择" />
                  </el-form-item>
                  <el-form-item label="电话" prop="phone">
                    <el-input v-model.trim="supplierEditor.data.phone" clearable maxlength="50" />
                  </el-form-item>
                  <el-form-item :rules="[{ required: true, message: '地域必填' }]" label="地域" prop="region">
                    <app-dict-select v-model="supplierEditor.data.region" :dictionary="SysDictionary.Region" clearable placeholder="请选择" />
                  </el-form-item>
                  <el-form-item label="GRS认证" prop="isGrsCertification">
                    <el-checkbox v-model="supplierEditor.data.isGrsCertification" />
                  </el-form-item>
                </div>
                <el-form-item label="地址" prop="address">
                  <el-input v-model.trim="supplierEditor.data.address" clearable maxlength="500" />
                </el-form-item>
                <el-form-item label="英文地址" prop="addressEn">
                  <el-input v-model.trim="supplierEditor.data.addressEn" clearable maxlength="500" />
                </el-form-item>
                <el-form-item label="开发渠道" prop="developmentChannel">
                  <el-input v-model.trim="supplierEditor.data.developmentChannel" clearable maxlength="500" />
                </el-form-item>
                <el-divider content-position="left">公司信息</el-divider>
                <div class="grid grid-cols-2">
                  <el-form-item label="法人代表" prop="legalRepresentative">
                    <el-input v-model.trim="supplierEditor.data.legalRepresentative" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="税号" prop="taxNumber">
                    <el-input v-model.trim="supplierEditor.data.taxNumber" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="注册日期" prop="registerDate">
                    <el-date-picker v-model="supplierEditor.data.registerDate" class="w-full" clearable type="date" value-format="YYYY-MM-DD" />
                  </el-form-item>
                  <el-form-item label="注册资本" prop="registeredCapital">
                    <el-input type="number" v-model="supplierEditor.data.registeredCapital" :controls="false" :min="0" :precision="2" align="left">
                      <template #suffix>万元</template>
                    </el-input>
                  </el-form-item>
                  <el-form-item label="年销售额" prop="annualSales">
                    <el-input type="number" v-model="supplierEditor.data.annualSales" :controls="false" :min="0" :precision="2" align="left">
                      <template #suffix>万元</template>
                    </el-input>
                  </el-form-item>
                  <el-form-item label="公司人数" prop="employeeNumber">
                    <el-input type="number" v-model="supplierEditor.data.employeeNumber" :controls="false" :min="0" align="left">
                      <template #suffix>人</template>
                    </el-input>
                  </el-form-item>
                </div>
                <el-divider content-position="left">业务信息</el-divider>
                <el-form-item label="主要合作客户" prop="majorCustomers">
                  <el-input v-model.trim="supplierEditor.data.majorCustomers" clearable maxlength="500" />
                </el-form-item>
                <el-form-item label="简介" prop="companyProfile">
                  <el-input v-model.trim="supplierEditor.data.companyProfile" :rows="3" clearable maxlength="2000" type="textarea" />
                </el-form-item>
                <el-divider content-position="left">联系人信息</el-divider>
                <div class="grid grid-cols-2">
                  <el-form-item label="联系人" prop="contactName">
                    <el-input v-model.trim="supplierEditor.data.contactName" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="联系电话" prop="contactPhone">
                    <el-input v-model.trim="supplierEditor.data.contactPhone" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="联系人邮箱" prop="contactEmail">
                    <el-input v-model.trim="supplierEditor.data.contactEmail" clearable maxlength="100" />
                  </el-form-item>
                </div>
                <el-divider content-position="left">付款信息</el-divider>
                <div class="grid grid-cols-2">
                  <el-form-item label="付款方式" prop="paymentMethod">
                    <app-dict-select v-model="supplierEditor.data.paymentMethod" :dictionary="bizDictionary.PaymentMethod" clearable placeholder="请选择" />
                  </el-form-item>
                  <el-form-item label="付款账期" prop="paymentTerm">
                    <el-input v-model.trim="supplierEditor.data.paymentTerm" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="结算币种" prop="settlementCurrency">
                    <app-dict-select v-model="supplierEditor.data.settlementCurrency" :dictionary="bizDictionary.Currency" clearable placeholder="请选择" />
                  </el-form-item>
                  <el-form-item label="需要预付定金" prop="requiresAdvancePayment">
                    <el-checkbox v-model="supplierEditor.data.requiresAdvancePayment" @change="handleRequiresAdvancePaymentChange" />
                  </el-form-item>
                  <el-form-item label="预付比例" prop="advancePaymentRatio">
                    <el-input-number 
                      v-model="supplierEditor.data.advancePaymentRatio"
                      :disabled="!supplierEditor.data.requiresAdvancePayment"
                      :min="0"
                      :max="100"
                      :precision="2"
                      :step="1"
                      style="width: 200px"
                      placeholder="百分比（如30表示30%）"
                    />
                  </el-form-item>
                  <el-form-item label="收款银行" prop="bank">
                    <el-input v-model.trim="supplierEditor.data.bank" clearable maxlength="200" />
                  </el-form-item>
                  <el-form-item label="帐号" prop="bankAccount">
                    <el-input v-model.trim="supplierEditor.data.bankAccount" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="Swift Code" prop="swiftCode">
                    <el-input v-model.trim="supplierEditor.data.swiftCode" clearable maxlength="50" />
                  </el-form-item>
                </div>
                <el-form-item label="银行地址" prop="bankAddress">
                  <el-input v-model.trim="supplierEditor.data.bankAddress" clearable maxlength="500" />
                </el-form-item>
                <el-divider content-position="left">其他信息</el-divider>
                <el-form-item label="备注" prop="remark">
                  <el-input v-model.trim="supplierEditor.data.remark" :rows="4" clearable maxlength="2000" type="textarea" />
                </el-form-item>
              </div>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, useTemplateRef } from 'vue';
import { Check, CircleCheck, CircleClose, CopyDocument, Delete, Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import supplierApi from '@/application/api/supplierApi.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto';
import type { SupplierQuery } from '@/application/model/query/SupplierQuery';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import Notifier from '@/framework/util/Notifier.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import XEUtils from 'xe-utils/ctor';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import SupplierService from '@/application/service/SupplierService.ts';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import PartnerStatus from '@/application/model/enums/PartnerStatus.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';

const supplierForm = useTemplateRef<FormInstance>('supplierForm');
const supplierEditor = useDataEditor<SupplierDto>();
const supplierGrid = useDataGrid<SupplierDto>();
const supplierGridParams = useDataGridParams<SupplierQuery>({});

const querySupplier = async (reset: boolean = false) => {
  try {
    reset && supplierGridParams.reset();
    supplierGrid.startLoading();
    const result = await supplierApi.query(supplierGridParams.query, supplierGrid.pagination);
    supplierGrid.updatePage(result);
  } finally {
    supplierGrid.finishLoading();
  }
};

const deleteSupplier = async (supplier: SupplierDto) => {
  await Notifier.messageConfirm('您确定要删除该供应商吗？');
  try {
    supplierEditor.startWriting();
    await supplierApi.delete(supplier.id!);
    await querySupplier();
    supplierEditor.addWarning('供应商已删除');
    supplierEditor.close();
  } catch (e) {
    supplierEditor.addError(e as Error);
  } finally {
    supplierEditor.finishWriting();
  }
};

const handleCreateSupplier = async () => {
  supplierEditor.edit({ status: PartnerStatus.DRAFT.name });
};

const handleEditSupplier = async (supplier: SupplierDto) => {
  supplierEditor.open();
  try {
    const detail = await supplierApi.getById(supplier.id!);
    supplierEditor.edit(detail);
  } catch (e) {
    supplierEditor.addError(e as Error);
    supplierEditor.close();
  }
};

const handleRequiresAdvancePaymentChange = (value: boolean) => {
  if (!value) {
    supplierEditor.data.advancePaymentRatio = undefined;
  }
};

const handleDisable = async (supplier: SupplierDto) => {
  if (!supplier?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要停用该供应商吗？');
  try {
    supplierEditor.startWriting();
    const resp = await supplierApi.disable(supplier.id!);
    supplierEditor.addSuccess('已停用');
    supplierEditor.merge(resp);
    Notifier.messageSuccess('已停用');
    await querySupplier();
  } finally {
    supplierEditor.finishWriting();
  }
};

const handleSubmit = async (supplier: SupplierDto) => {
  if (!supplier?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要提交该供应商吗？');
  try {
    supplierEditor.startWriting();
    const resp = await supplierApi.submit(supplier.id!);
    supplierEditor.addSuccess('已提交');
    supplierEditor.merge(resp);
    Notifier.messageSuccess('已提交');
    await querySupplier();
  } catch (e) {
    supplierEditor.addError(e as Error);
  } finally {
    supplierEditor.finishWriting();
  }
};

const handleEnable = async (supplier: SupplierDto) => {
  if (!supplier?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要启用该供应商吗？');
  try {
    supplierEditor.startWriting();
    const resp = await supplierApi.enable(supplier.id!);
    supplierEditor.addSuccess('已启用');
    supplierEditor.merge(resp);
    Notifier.messageSuccess('已启用');
    await querySupplier();
  } finally {
    supplierEditor.finishWriting();
  }
};

const handleCopySupplier = async (supplier: SupplierDto) => {
  try {
    const cloned = XEUtils.clone(supplier, true) as SupplierDto;
    delete cloned.id;
    cloned.status = PartnerStatus.DRAFT.name;
    supplierEditor.edit(cloned);
  } catch (e) {
    supplierEditor.addError(e as Error);
  }
};

const saveSupplier = async () => {
  await supplierForm.value?.validate();
  if (!supplierEditor.data.id && !supplierEditor.data.status) {
    supplierEditor.data.status = PartnerStatus.DRAFT.name;
  }
  try {
    supplierEditor.startWriting();
    const response = await supplierApi.save(supplierEditor.data);
    supplierEditor.merge(response);
    supplierEditor.addSuccess('供应商已保存');
    await querySupplier();
  } catch (e) {
    supplierEditor.addError(e as Error);
  } finally {
    supplierEditor.finishWriting();
  }
};

onMounted(querySupplier);
</script>
