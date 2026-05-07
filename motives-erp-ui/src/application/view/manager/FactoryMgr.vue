<template>
  <app-page>
    <app-grid-view :grid="factoryGrid" pagination query-form-label-width="5em" show-query-form @query="queryFactory">
      <template #form>
        <app-grid-param label="加工厂编码">
          <el-input v-model="factoryGridParams.query.code" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="名称">
          <el-input v-model="factoryGridParams.query.name" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="简称">
          <el-input v-model="factoryGridParams.query.shortName" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="factoryGridParams.query.status" :dictionary="SysDictionary.PartnerStatus" placeholder="全部" />
        </app-grid-param>
      </template>
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreateFactory()">新建</el-button>
      </template>
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryFactory()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryFactory(true)">重置</el-button>
      </template>
      <template #data>
        <el-table :data="factoryGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="名称" prop="name" width="200" :formatter="appGridFormatter.link(handleEditFactory)" />
          <el-table-column label="简称" prop="shortName" width="150" />
          <el-table-column label="代码" prop="code" width="100" />
          <el-table-column label="国家" prop="country" width="100" :formatter="appGridFormatter.dict(bizDictionary.Country)" />
          <el-table-column label="电话" prop="phone" width="130" />
          <el-table-column label="人数" prop="employeeNumber" align="right" width="80" />
          <el-table-column label="地域" prop="region" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.Region)" />
          <el-table-column label="进出口权" prop="hasImportExportRight" align="center" width="80" :formatter="appGridFormatter.onTrue('有', 'success')" />
          <el-table-column label="加贸手册" prop="canProcessTradeManual" align="center" width="80" :formatter="appGridFormatter.onTrue('可办', 'success')" />
          <el-table-column label="样品" prop="isSampleFactory" align="center" width="70" :formatter="appGridFormatter.onTrue('可做', 'success')" />
          <el-table-column label="全额发票" prop="canAcceptFullGarmentInvoice" align="center" width="80" :formatter="appGridFormatter.onTrue('接受', 'success')" />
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
              <el-button v-if="FactoryService.canSubmit(row)" :icon="CircleCheck" @click="handleSubmit(row)"></el-button>
              <el-button v-if="FactoryService.canEnable(row)" :icon="CircleCheck" @click="handleEnable(row)"></el-button>
              <el-button v-if="FactoryService.canDisable(row)" :icon="CircleClose" @click="handleDisable(row)"></el-button>
              <el-button :icon="CopyDocument" @click="handleCopyFactory(row)"></el-button>
              <el-button :disabled="!FactoryService.canDelete(row)" :icon="Delete" @click="deleteFactory(row)"></el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
    <app-editor-window :editor="factoryEditor" height="900px" title="加工厂管理" width="1400px">
      <app-editor-view :editor="factoryEditor" show-logs @save="saveFactory">
        <template #buttons>
          <el-button-group>
            <el-button :disabled="!FactoryService.canEdit(factoryEditor.data)" :icon="Check" :loading="factoryEditor.isLoading" @click="saveFactory">保存</el-button>
            <el-button :disabled="!FactoryService.canSubmit(factoryEditor.data)" :icon="CircleCheck" :loading="factoryEditor.isLoading" @click="handleSubmit(factoryEditor.data)">提交</el-button>
            <el-button :disabled="!FactoryService.canEnable(factoryEditor.data)" :icon="CircleCheck" :loading="factoryEditor.isLoading" @click="handleEnable(factoryEditor.data)">启用</el-button>
            <el-button :disabled="!FactoryService.canDisable(factoryEditor.data)" :icon="CircleClose" :loading="factoryEditor.isLoading" @click="handleDisable(factoryEditor.data)">停用</el-button>
            <el-button :disabled="!FactoryService.canDelete(factoryEditor.data)" :icon="Delete" :loading="factoryEditor.isLoading" @click="deleteFactory(factoryEditor.data)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <div class="px-1">
            <el-form ref="factoryForm" :model="factoryEditor.data" label-width="12em" @submit.prevent>
              <div class="space-y-1 pr-24">
                <el-divider content-position="left">基本信息</el-divider>
                <div class="grid grid-cols-2">
                  <el-form-item :rules="[{ required: true, message: '工厂全称必填' }]" label="全称" prop="name">
                    <el-input v-model.trim="factoryEditor.data.name" clearable maxlength="200" />
                  </el-form-item>
                  <el-form-item label="英文全称" prop="nameEn">
                    <el-input v-model.trim="factoryEditor.data.nameEn" clearable maxlength="200" />
                  </el-form-item>
                  <el-form-item :rules="[{ required: true, message: '工厂简称必填' }]" label="简称" prop="shortName">
                    <el-input v-model.trim="factoryEditor.data.shortName" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item :rules="[{ required: true, message: '工厂代码必填' }]" label="代码" prop="code">
                    <el-input v-model.trim="factoryEditor.data.code" clearable maxlength="50" />
                  </el-form-item>
                </div>
                <div class="grid grid-cols-2">
                  <div class="grid grid-cols-2">
                    <el-form-item :rules="[{ required: true, message: '国家必填' }]" label="国家" prop="country">
                      <app-dict-select v-model="factoryEditor.data.country" :dictionary="bizDictionary.Country" clearable placeholder="请选择" />
                    </el-form-item>
                    <el-form-item :rules="[{ required: true, message: '地域必填' }]" label="地域" prop="region">
                      <app-dict-select v-model="factoryEditor.data.region" :dictionary="SysDictionary.Region" clearable placeholder="请选择" />
                    </el-form-item>
                  </div>
                  <el-form-item label="电话" prop="phone">
                    <el-input v-model.trim="factoryEditor.data.phone" clearable maxlength="50" />
                  </el-form-item>
                </div>
                <el-form-item label="地址" prop="address">
                  <el-input v-model.trim="factoryEditor.data.address" clearable maxlength="500" />
                </el-form-item>
                <el-form-item label="英文地址" prop="addressEn">
                  <el-input v-model.trim="factoryEditor.data.addressEn" clearable maxlength="500" />
                </el-form-item>
                <div class="grid grid-cols-2">
                  <el-form-item label="每月产能" prop="monthlyCapacity">
                    <el-input v-model.trim="factoryEditor.data.monthlyCapacity" clearable maxlength="100">
                      <template #append>件</template>
                    </el-input>
                  </el-form-item>
                  <el-form-item label="员工人数" prop="employeeNumber">
                    <el-input type="number" v-model="factoryEditor.data.employeeNumber" :controls="false" :min="0" align="left">
                      <template #suffix>人</template>
                    </el-input>
                  </el-form-item>
                  <el-form-item label="厂房" prop="factoryType">
                    <el-input v-model.trim="factoryEditor.data.factoryType" clearable maxlength="50" />
                  </el-form-item>
                  <el-form-item label="面积" prop="factoryArea">
                    <el-input type="number" v-model="factoryEditor.data.factoryArea" :controls="false" :min="0" :precision="2" align="left">
                      <template #suffix>平方米</template>
                    </el-input>
                  </el-form-item>
                </div>
                <div class="grid grid-cols-4">
                  <el-form-item label="进出口权" prop="hasImportExportRight">
                    <el-checkbox v-model="factoryEditor.data.hasImportExportRight" />
                  </el-form-item>
                  <el-form-item label="加工贸易手册" prop="canProcessTradeManual">
                    <el-checkbox v-model="factoryEditor.data.canProcessTradeManual" />
                  </el-form-item>
                  <el-form-item label="样品工厂" prop="isSampleFactory">
                    <el-checkbox v-model="factoryEditor.data.isSampleFactory" />
                  </el-form-item>
                  <el-form-item label="接受全额发票" prop="canAcceptFullGarmentInvoice">
                    <el-checkbox v-model="factoryEditor.data.canAcceptFullGarmentInvoice" />
                  </el-form-item>
                </div>
                <el-form-item label="验厂资格有效期" prop="auditQualificationExpiry">
                  <el-input v-model.trim="factoryEditor.data.auditQualificationExpiry" clearable maxlength="200" />
                </el-form-item>
                <el-form-item label="全额发票说明" prop="fullGarmentInvoiceRemark">
                  <el-input v-model.trim="factoryEditor.data.fullGarmentInvoiceRemark" :rows="2" clearable maxlength="500" type="textarea" />
                </el-form-item>
                <el-divider content-position="left">业务信息</el-divider>
                <el-form-item label="主要客户" prop="majorCustomers">
                  <el-input v-model.trim="factoryEditor.data.majorCustomers" clearable maxlength="500" />
                </el-form-item>
                <el-form-item label="主要产品" prop="mainProductTypes">
                  <el-input v-model.trim="factoryEditor.data.mainProductTypes" clearable maxlength="500" />
                </el-form-item>
                <el-form-item label="评估结果" prop="evaluationResult">
                  <el-input v-model.trim="factoryEditor.data.evaluationResult" clearable maxlength="200" />
                </el-form-item>
                <el-divider content-position="left">法人信息</el-divider>
                <div class="grid grid-cols-2">
                  <el-form-item label="法人代表" prop="legalRepresentative">
                    <el-input v-model.trim="factoryEditor.data.legalRepresentative" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="手机号" prop="legalRepresentativePhone">
                    <el-input v-model.trim="factoryEditor.data.legalRepresentativePhone" clearable maxlength="50" />
                  </el-form-item>
                  <el-form-item label="税号" prop="taxNumber">
                    <el-input v-model.trim="factoryEditor.data.taxNumber" clearable maxlength="100" />
                  </el-form-item>
                </div>
                <el-divider content-position="left">联系人</el-divider>
                <div class="grid grid-cols-2">
                  <el-form-item label="生产联系人" prop="productionContact">
                    <el-input v-model.trim="factoryEditor.data.productionContact" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="手机号" prop="productionContactPhone">
                    <el-input v-model.trim="factoryEditor.data.productionContactPhone" clearable maxlength="50" />
                  </el-form-item>
                  <el-form-item label="邮箱" prop="productionContactEmail">
                    <el-input v-model.trim="factoryEditor.data.productionContactEmail" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="仓库联系人" prop="warehouseContact">
                    <el-input v-model.trim="factoryEditor.data.warehouseContact" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="手机号" prop="warehouseContactPhone">
                    <el-input v-model.trim="factoryEditor.data.warehouseContactPhone" clearable maxlength="50" />
                  </el-form-item>
                  <el-form-item label="邮箱" prop="warehouseContactEmail">
                    <el-input v-model.trim="factoryEditor.data.warehouseContactEmail" clearable maxlength="100" />
                  </el-form-item>
                </div>
                <el-divider content-position="left">付款信息</el-divider>
                <div class="grid grid-cols-2">
                  <el-form-item label="付款方式" prop="paymentMethod">
                    <app-dict-select v-model="factoryEditor.data.paymentMethod" :dictionary="bizDictionary.PaymentMethod" clearable placeholder="请选择" />
                  </el-form-item>
                  <el-form-item label="付款账期" prop="paymentTerm">
                    <el-input v-model.trim="factoryEditor.data.paymentTerm" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="结算币种" prop="settlementCurrency">
                    <app-dict-select v-model="factoryEditor.data.settlementCurrency" :dictionary="bizDictionary.Currency" clearable placeholder="请选择" />
                  </el-form-item>
                  <el-form-item label="收款银行" prop="bank">
                    <el-input v-model.trim="factoryEditor.data.bank" clearable maxlength="200" />
                  </el-form-item>
                  <el-form-item label="帐号" prop="bankAccount">
                    <el-input v-model.trim="factoryEditor.data.bankAccount" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="Swift Code" prop="swiftCode">
                    <el-input v-model.trim="factoryEditor.data.swiftCode" clearable maxlength="50" />
                  </el-form-item>
                </div>
                <el-form-item label="银行地址" prop="bankAddress">
                  <el-input v-model.trim="factoryEditor.data.bankAddress" clearable maxlength="500" />
                </el-form-item>
                <el-divider content-position="left">其他信息</el-divider>
                <el-form-item label="备注" prop="remark">
                  <el-input v-model.trim="factoryEditor.data.remark" :rows="4" clearable maxlength="2000" type="textarea" />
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
import factoryApi from '@/application/api/factoryApi.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto';
import type { FactoryQuery } from '@/application/model/query/FactoryQuery';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import Notifier from '@/framework/util/Notifier.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import XEUtils from 'xe-utils/ctor';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import FactoryService from '@/application/service/FactoryService.ts';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import PartnerStatus from '@/application/model/enums/PartnerStatus.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';

const factoryForm = useTemplateRef<FormInstance>('factoryForm');
const factoryEditor = useDataEditor<FactoryDto>();
const factoryGrid = useDataGrid<FactoryDto>();
const factoryGridParams = useDataGridParams<FactoryQuery>({});

const queryFactory = async (reset: boolean = false) => {
  try {
    reset && factoryGridParams.reset();
    factoryGrid.startLoading();
    const result = await factoryApi.query(factoryGridParams.query, factoryGrid.pagination);
    factoryGrid.updatePage(result);
  } finally {
    factoryGrid.finishLoading();
  }
};

const deleteFactory = async (factory: FactoryDto) => {
  await Notifier.messageConfirm('您确定要删除该加工厂吗？');
  try {
    factoryEditor.startWriting();
    await factoryApi.delete(factory.id!);
    await queryFactory();
    factoryEditor.addWarning('加工厂已删除');
    factoryEditor.close();
  } catch (e) {
    factoryEditor.addError(e as Error);
  } finally {
    factoryEditor.finishWriting();
  }
};

const handleCreateFactory = async () => {
  factoryEditor.edit({ status: PartnerStatus.DRAFT.name });
};

const handleEditFactory = async (factory: FactoryDto) => {
  factoryEditor.open();
  try {
    const detail = await factoryApi.getById(factory.id!);
    factoryEditor.edit(detail);
  } catch (e) {
    factoryEditor.addError(e as Error);
    factoryEditor.close();
  }
};

const handleDisable = async (factory: FactoryDto) => {
  if (!factory?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要停用该加工厂吗？');
  try {
    factoryEditor.startWriting();
    const resp = await factoryApi.disable(factory.id!);
    factoryEditor.addSuccess('已停用');
    factoryEditor.merge(resp);
    Notifier.messageSuccess('已停用');
    await queryFactory();
  } finally {
    factoryEditor.finishWriting();
  }
};

const handleSubmit = async (factory: FactoryDto) => {
  if (!factory?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要提交该加工厂吗？');
  try {
    factoryEditor.startWriting();
    const resp = await factoryApi.submit(factory.id!);
    factoryEditor.addSuccess('已提交');
    factoryEditor.merge(resp);
    Notifier.messageSuccess('已提交');
    await queryFactory();
  } catch (e) {
    factoryEditor.addError(e as Error);
  } finally {
    factoryEditor.finishWriting();
  }
};

const handleEnable = async (factory: FactoryDto) => {
  if (!factory?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要启用该加工厂吗？');
  try {
    factoryEditor.startWriting();
    const resp = await factoryApi.enable(factory.id!);
    factoryEditor.addSuccess('已启用');
    factoryEditor.merge(resp);
    Notifier.messageSuccess('已启用');
    await queryFactory();
  } finally {
    factoryEditor.finishWriting();
  }
};

const handleCopyFactory = async (factory: FactoryDto) => {
  try {
    const cloned = XEUtils.clone(factory, true) as FactoryDto;
    delete cloned.id;
    cloned.status = PartnerStatus.DRAFT.name;
    factoryEditor.edit(cloned);
  } catch (e) {
    factoryEditor.addError(e as Error);
  }
};

const saveFactory = async () => {
  await factoryForm.value?.validate();
  if (!factoryEditor.data.id && !factoryEditor.data.status) {
    factoryEditor.data.status = PartnerStatus.DRAFT.name;
  }
  try {
    factoryEditor.startWriting();
    const response = await factoryApi.save(factoryEditor.data);
    factoryEditor.merge(response);
    factoryEditor.addSuccess('加工厂已保存');
    await queryFactory();
  } catch (e) {
    factoryEditor.addError(e as Error);
  } finally {
    factoryEditor.finishWriting();
  }
};

onMounted(queryFactory);
</script>
