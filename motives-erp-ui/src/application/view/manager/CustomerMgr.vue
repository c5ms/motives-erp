<template>
  <app-page>
    <app-grid-view :grid="customerGrid" pagination query-form-label-width="5em" show-query-form @query="queryCustomer">
      <template #form>
        <app-grid-param label="客户编码">
          <el-input v-model="customerGridParams.query.code" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="客户名称">
          <el-input v-model="customerGridParams.query.name" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="客户简称">
          <el-input v-model="customerGridParams.query.shortName" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="customerGridParams.query.status" :dictionary="SysDictionary.PartnerStatus" placeholder="全部" />
        </app-grid-param>
      </template>
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreateCustomer()">新建</el-button>
      </template>
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryCustomer()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryCustomer(true)">重置</el-button>
      </template>
      <template #data>
        <el-table :data="customerGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="#" prop="id" width="80" />
          <el-table-column label="编码" prop="code" width="130" />
          <el-table-column label="名称" prop="name" width="200" :formatter="appGridFormatter.link(handleEditCustomer)" />
          <el-table-column label="简称" prop="shortName" width="150" />
          <el-table-column label="国家" prop="country" width="100" :formatter="appGridFormatter.dict(bizDictionary.Country)" />
          <el-table-column label="电话" prop="phone" width="130" />
          <el-table-column label="自营品牌" prop="hasOwnBrand" align="center" width="80" :formatter="appGridFormatter.onTrue('有', 'success')" />
          <el-table-column label="公司类型" prop="companyType" width="100" />
          <el-table-column label="价格条款" prop="incoterms" width="100" :formatter="appGridFormatter.dict(SysDictionary.Incoterms)" />
          <el-table-column label="付款方式" prop="paymentMethod" width="100" :formatter="appGridFormatter.dict(bizDictionary.PaymentMethod)" />
          <el-table-column label="账期天数" prop="creditDays" width="100" />
          <el-table-column label="结算币种" prop="settlementCurrency" width="100" :formatter="appGridFormatter.dict(bizDictionary.Currency)" />
          <el-table-column label="收款银行" prop="bank" width="150" show-overflow-tooltip />
          <el-table-column label="帐号" prop="bankAccount" width="130" show-overflow-tooltip />
          <el-table-column label="Swift Code" prop="swiftCode" width="100" show-overflow-tooltip />
          <el-table-column label="是否投保" prop="isInsured" align="center" width="80" :formatter="appGridFormatter.onTrue('是', 'success')" />
          <el-table-column label="备注" prop="remark" min-width="200" show-overflow-tooltip />
          <el-table-column label="状态" prop="status" align="center" fixed="right" width="90" :formatter="appGridFormatter.dict(SysDictionary.PartnerStatus)"></el-table-column>
          <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="130">
            <el-button-group>
              <el-button v-if="CustomerService.canSubmit(row)" :icon="CircleCheck" @click="handleSubmit(row)"></el-button>
              <el-button v-if="CustomerService.canEnable(row)" :icon="CircleCheck" @click="handleEnable(row)"></el-button>
              <el-button v-if="CustomerService.canDisable(row)" :icon="CircleClose" @click="handleDisable(row)"></el-button>
              <el-button :icon="CopyDocument" @click="handleCopyCustomer(row)"></el-button>
              <el-button :disabled="!CustomerService.canDelete(row)" :icon="Delete" @click="deleteCustomer(row)"></el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
    <app-editor-window :editor="customerEditor" height="900px" title="客户管理" width="1400px">
      <app-editor-view :editor="customerEditor" show-logs @save="saveCustomer">
        <template #buttons>
          <el-button-group>
            <el-button :disabled="!CustomerService.canEdit(customerEditor.data)" :icon="Check" :loading="customerEditor.isLoading" @click="saveCustomer">保存</el-button>
            <el-button :disabled="!CustomerService.canSubmit(customerEditor.data)" :icon="CircleCheck" :loading="customerEditor.isLoading" @click="handleSubmit(customerEditor.data)">提交</el-button>
            <el-button :disabled="!CustomerService.canEnable(customerEditor.data)" :icon="CircleCheck" :loading="customerEditor.isLoading" @click="handleEnable(customerEditor.data)">启用</el-button>
            <el-button :disabled="!CustomerService.canDisable(customerEditor.data)" :icon="CircleClose" :loading="customerEditor.isLoading" @click="handleDisable(customerEditor.data)">停用</el-button>
            <el-button :disabled="!CustomerService.canDelete(customerEditor.data)" :icon="Delete" :loading="customerEditor.isLoading" @click="deleteCustomer(customerEditor.data)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <div class="px-1">
            <el-form ref="customerForm" :model="customerEditor.data" label-width="12em" @submit.prevent>
              <div class="space-y-1 pr-24">
                <el-divider content-position="left">基本信息</el-divider>
                <div class="grid grid-cols-2">
                  <el-form-item :rules="[{ required: true, message: '客户编码必填' }]" label="编码" prop="code">
                    <el-input v-model.trim="customerEditor.data.code" clearable maxlength="64" />
                  </el-form-item>
                  <el-form-item :rules="[{ required: true, message: '客户全称必填' }]" label="全称" prop="name">
                    <el-input v-model.trim="customerEditor.data.name" clearable maxlength="200" />
                  </el-form-item>
                  <el-form-item label="英文全称" prop="nameEn">
                    <el-input v-model.trim="customerEditor.data.nameEn" clearable maxlength="200" />
                  </el-form-item>
                  <el-form-item :rules="[{ required: true, message: '客户简称必填' }]" label="简称" prop="shortName">
                    <el-input v-model.trim="customerEditor.data.shortName" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item :rules="[{ required: true, message: '国家必填' }]" label="国家" prop="country">
                    <app-dict-select v-model="customerEditor.data.country" :dictionary="bizDictionary.Country" clearable placeholder="请选择" />
                  </el-form-item>
                  <el-form-item label="电话" prop="phone">
                    <el-input v-model.trim="customerEditor.data.phone" clearable maxlength="50" />
                  </el-form-item>
                  <el-form-item label="公司类型" prop="companyType">
                    <el-input v-model.trim="customerEditor.data.companyType" clearable maxlength="100" />
                  </el-form-item>
                </div>
                <el-form-item label="地址" prop="address">
                  <el-input v-model.trim="customerEditor.data.address" clearable maxlength="500" />
                </el-form-item>
                <el-form-item label="英文地址" prop="addressEn">
                  <el-input v-model.trim="customerEditor.data.addressEn" clearable maxlength="500" />
                </el-form-item>
                <el-divider content-position="left">开发渠道</el-divider>
                <div class="grid grid-cols-2">
                  <el-form-item label="开发渠道" prop="developmentChannel">
                    <el-input v-model.trim="customerEditor.data.developmentChannel" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="其他开发渠道信息说明" prop="developmentChannelRemark">
                    <el-input v-model.trim="customerEditor.data.developmentChannelRemark" clearable maxlength="500" />
                  </el-form-item>
                </div>
                <el-divider content-position="left">业务信息</el-divider>
                <div class="grid grid-cols-2">
                  <el-form-item label="自营品牌" prop="hasOwnBrand" class="col-span-2">
                    <el-checkbox v-model="customerEditor.data.hasOwnBrand" />
                  </el-form-item>
                  <el-form-item label="验货要求" prop="inspectionRequirement">
                    <el-input v-model.trim="customerEditor.data.inspectionRequirement" clearable maxlength="200" />
                  </el-form-item>
                  <el-form-item label="验厂要求" prop="auditRequirement">
                    <el-input v-model.trim="customerEditor.data.auditRequirement" clearable maxlength="200" />
                  </el-form-item>
                </div>
                <el-form-item label="自营品牌列举" prop="ownBrands">
                  <el-input v-model.trim="customerEditor.data.ownBrands" clearable maxlength="500" />
                </el-form-item>
                <el-form-item label="具体验厂要求" prop="auditRequirementDetail">
                  <el-input v-model.trim="customerEditor.data.auditRequirementDetail" :rows="2" clearable maxlength="500" type="textarea" />
                </el-form-item>
                <el-divider content-position="left">联系人信息</el-divider>
                <div class="grid grid-cols-2">
                  <el-form-item label="联系人" prop="contactName">
                    <el-input v-model.trim="customerEditor.data.contactName" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="联系电话" prop="contactPhone">
                    <el-input v-model.trim="customerEditor.data.contactPhone" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="联系人邮箱" prop="contactEmail">
                    <el-input v-model.trim="customerEditor.data.contactEmail" clearable maxlength="100" />
                  </el-form-item>
                </div>
                <el-divider content-position="left">付款信息</el-divider>
                <div class="grid grid-cols-2">
                  <el-form-item label="价格条款" prop="incoterms">
                    <app-dict-select v-model="customerEditor.data.incoterms" :dictionary="SysDictionary.Incoterms" clearable placeholder="请选择" />
                  </el-form-item>
                  <el-form-item label="付款方式" prop="paymentMethod">
                    <app-dict-select v-model="customerEditor.data.paymentMethod" :dictionary="bizDictionary.PaymentMethod" clearable placeholder="请选择" />
                  </el-form-item>
                  <el-form-item label="账期天数" prop="creditDays">
                    <el-input-number v-model="customerEditor.data.creditDays" :min="0" :controls="false" />
                  </el-form-item>
                  <el-form-item label="结算币种" prop="settlementCurrency">
                    <app-dict-select v-model="customerEditor.data.settlementCurrency" :dictionary="bizDictionary.Currency" clearable placeholder="请选择" />
                  </el-form-item>
                  <el-form-item label="收款银行" prop="bank">
                    <el-input v-model.trim="customerEditor.data.bank" clearable maxlength="200" />
                  </el-form-item>
                  <el-form-item label="帐号" prop="bankAccount">
                    <el-input v-model.trim="customerEditor.data.bankAccount" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="Swift Code" prop="swiftCode">
                    <el-input v-model.trim="customerEditor.data.swiftCode" clearable maxlength="50" />
                  </el-form-item>
                </div>
                <el-form-item label="银行地址" prop="bankAddress">
                  <el-input v-model.trim="customerEditor.data.bankAddress" clearable maxlength="500" />
                </el-form-item>
                <el-divider content-position="left">保险信息</el-divider>
                <div class="grid grid-cols-2">
                  <el-form-item label="是否投保" prop="isInsured">
                    <el-checkbox v-model="customerEditor.data.isInsured" />
                  </el-form-item>
                  <el-form-item label="买方代码" prop="insuranceBuyerCode">
                    <el-input v-model.trim="customerEditor.data.insuranceBuyerCode" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="投保比例" prop="insuranceRatio">
                    <el-input type="number" v-model="customerEditor.data.insuranceRatio" :controls="false" :min="0" :max="100" :precision="2" align="left">
                      <template #suffix>%</template>
                    </el-input>
                  </el-form-item>
                  <el-form-item label="生效额度" prop="insuranceLimit">
                    <el-input type="number" v-model="customerEditor.data.insuranceLimit" :controls="false" :min="0" :precision="2" align="left">
                      <template #suffix>元</template>
                    </el-input>
                  </el-form-item>
                </div>
                <el-divider content-position="left">其他信息</el-divider>
                <el-form-item label="备注" prop="remark">
                  <el-input v-model.trim="customerEditor.data.remark" :rows="4" clearable maxlength="2000" type="textarea" />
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
import customerApi from '@/application/api/customerApi.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto';
import type { CustomerQuery } from '@/application/model/query/CustomerQuery';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import Notifier from '@/framework/util/Notifier.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import XEUtils from 'xe-utils/ctor';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import CustomerService from '@/application/service/CustomerService.ts';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import PartnerStatus from '@/application/model/enums/PartnerStatus.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';

const customerForm = useTemplateRef<FormInstance>('customerForm');
const customerEditor = useDataEditor<CustomerDto>();
const customerGrid = useDataGrid<CustomerDto>();
const customerGridParams = useDataGridParams<CustomerQuery>({});

const queryCustomer = async (reset: boolean = false) => {
  try {
    reset && customerGridParams.reset();
    customerGrid.startLoading();
    const result = await customerApi.query(customerGridParams.query, customerGrid.pagination);
    customerGrid.updatePage(result);
  } finally {
    customerGrid.finishLoading();
  }
};

const deleteCustomer = async (customer: CustomerDto) => {
  await Notifier.messageConfirm('您确定要删除该客户吗？');
  try {
    customerEditor.startWriting();
    await customerApi.delete(customer.id!);
    await queryCustomer();
    customerEditor.addWarning('客户已删除');
    customerEditor.close();
  } catch (e) {
    customerEditor.addError(e as Error);
  } finally {
    customerEditor.finishWriting();
  }
};

const handleCreateCustomer = async () => {
  customerEditor.edit({ status: PartnerStatus.DRAFT.name });
};

const handleEditCustomer = async (customer: CustomerDto) => {
  customerEditor.open();
  try {
    const detail = await customerApi.getById(customer.id!);
    customerEditor.edit(detail);
  } catch (e) {
    customerEditor.addError(e as Error);
    customerEditor.close();
  }
};

const handleDisable = async (customer: CustomerDto) => {
  if (!customer?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要停用该客户吗？');
  try {
    customerEditor.startWriting();
    const resp = await customerApi.disable(customer.id!);
    customerEditor.addSuccess('已停用');
    customerEditor.merge(resp);
    Notifier.messageSuccess('已停用');
    await queryCustomer();
  } finally {
    customerEditor.finishWriting();
  }
};

const handleSubmit = async (customer: CustomerDto) => {
  if (!customer?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要提交该客户吗？');
  try {
    customerEditor.startWriting();
    const resp = await customerApi.submit(customer.id!);
    customerEditor.addSuccess('已提交');
    customerEditor.merge(resp);
    Notifier.messageSuccess('已提交');
    await queryCustomer();
  } catch (e) {
    customerEditor.addError(e as Error);
  } finally {
    customerEditor.finishWriting();
  }
};

const handleEnable = async (customer: CustomerDto) => {
  if (!customer?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要启用该客户吗？');
  try {
    customerEditor.startWriting();
    const resp = await customerApi.enable(customer.id!);
    customerEditor.addSuccess('已启用');
    customerEditor.merge(resp);
    Notifier.messageSuccess('已启用');
    await queryCustomer();
  } finally {
    customerEditor.finishWriting();
  }
};

const handleCopyCustomer = async (customer: CustomerDto) => {
  try {
    const cloned = XEUtils.clone(customer, true) as CustomerDto;
    delete cloned.id;
    cloned.status = PartnerStatus.DRAFT.name;
    customerEditor.edit(cloned);
  } catch (e) {
    customerEditor.addError(e as Error);
  }
};

const saveCustomer = async () => {
  await customerForm.value?.validate();
  if (!customerEditor.data.id && !customerEditor.data.status) {
    customerEditor.data.status = PartnerStatus.DRAFT.name;
  }
  try {
    customerEditor.startWriting();
    const response = await customerApi.save(customerEditor.data);
    customerEditor.merge(response);
    customerEditor.addSuccess('客户已保存');
    await queryCustomer();
  } catch (e) {
    customerEditor.addError(e as Error);
  } finally {
    customerEditor.finishWriting();
  }
};

onMounted(queryCustomer);
</script>
