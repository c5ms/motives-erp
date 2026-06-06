<template>
  <app-page v-show="!id">
    <app-grid-view :grid="contractGrid" pagination query-form-label-width="5em" show-query-form @query="queryContract">
      <template #form>
        <app-grid-param label="生产工厂">
          <factory-select-v2 v-model="contractGridParams.query.factoryId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="contractGridParams.query.customerId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="contractGridParams.query.status" :dictionary="SysDictionary.ProductionContractStatus" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="合同编号">
          <el-input v-model.trim="contractGridParams.query.no" clearable placeholder="请输入合同编号" />
        </app-grid-param>
        <app-grid-param label="大货单号">
          <el-input v-model.trim="contractGridParams.query.bulkOrderNo" clearable placeholder="请输入大货单号" />
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="contractGridParams.query.styleId" clearable placeholder="全部" />
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreateContract()">新建合同</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryContract()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryContract(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="contractGrid.rows" border show-overflow-tooltip>
          <el-table-column label="合同编号" prop="no" width="140" :formatter="appGridFormatter.link(handleOpenContract)" />
          <el-table-column label="状态" width="90" align="center">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.ProductionContractStatus" :value="row.status" />
            </template>
          </el-table-column>
          <el-table-column label="生产工厂" prop="productionFactory.shortName" width="130" />
          <el-table-column label="生产区域" width="100" align="center">
            <template #default="{ row }">
              <app-tag v-if="row.productionFactory?.country && row.productionFactory.country !== '中国'" type="warning" text class="font-bold">国外生产</app-tag>
              <app-tag v-else type="success" text>国内生产</app-tag>
            </template>
          </el-table-column>
          <el-table-column label="客户" prop="customer.shortName" width="130" />
          <el-table-column label="加工数量" width="100" align="right">
            <template #default="{ row }">
              {{ row.totalQuantity != null ? utils.formatter.number(row.totalQuantity, { digits: 0 }) : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="金额" width="120" align="right">
            <template #default="{ row }">
              <div class="flex justify-end items-center gap-1">
                <span class="text-orange-600 font-bold">
                  {{ utils.formatter.money(row.totalAmountWithTax || row.totalAmount, { currency: row.paymentCurrency }) || '-' }}
                </span>
                <app-dict-render :dictionary="BizDictionary.Currency" :value="row.paymentCurrency" />
              </div>
            </template>
          </el-table-column>
          <el-table-column label="收款工厂" prop="paymentFactory.shortName" width="120" />
          <el-table-column label="付款方式" width="90" align="center">
            <template #default="{ row }">
              <app-dict-render :dictionary="BizDictionary.PaymentMethod" :value="row.paymentMethod" />
            </template>
          </el-table-column>
          <el-table-column label="往来账户" width="120">
            <template #default="{ row }">
              {{ row.company?.shortName }}
            </template>
          </el-table-column>
          <el-table-column label="签订日期" prop="signingDate" width="100" />
          <el-table-column label="创建时间" width="100">
            <template #default="{ row }">
              {{ row.createAt ? utils.formatter.date(row.createAt, 'YYYY-MM-DD') : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="90" fixed="right" align="center">
            <template #default="{ row }">
              <el-button-group size="small">
                <el-tooltip content="复制合同信息创建新单" placement="top">
                  <el-button :icon="CopyDocument" type="primary" @click="handleCopyContract(row)" />
                </el-tooltip>
                <el-button :disabled="!row.$action?.delete" :icon="Delete" type="danger" @click="handleDeleteContract(row)" />
              </el-button-group>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="contractCreator" height="700px" title="创建加工合同" width="600px">
    <app-editor-view :editor="contractCreator" show-logs @save="saveContract">
      <el-form ref="ContractCreateForm" :model="contractCreator.data" label-width="8em" @submit.prevent>
        <div class="p-4 pr-8">
          <div class="text-gray-600 text-sm font-medium mb-3 border-b border-gray-200 pb-1">主体信息</div>
          <el-form-item :rules="[{ required: true, message: '往来帐户必填' }]" label="往来帐户" prop="companyId">
            <company-select v-model="contractCreator.data.companyId" :disabled="contractCreator.isEdit" placeholder="请选择往来帐户" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '收款工厂必填' }]" label="收款工厂" prop="paymentFactoryId">
            <factory-select-v2 v-model="contractCreator.data.paymentFactoryId" :disabled="contractCreator.isEdit" placeholder="请选择收款工厂（自动填充生产工厂）" @select="handlePaymentFactorySelect" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '生产工厂必填' }]" label="生产工厂" prop="productionFactoryId">
            <factory-select-v2 v-model="contractCreator.data.productionFactoryId" :disabled="contractCreator.isEdit" placeholder="请选择生产工厂" @select="handleProductionFactorySelect" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '客户必填' }]" label="客户" prop="customerId">
            <customer-select-v2 v-model="contractCreator.data.customerId" :disabled="contractCreator.isEdit" placeholder="请选择客户" />
          </el-form-item>

          <div class="text-gray-600 text-sm font-medium mb-3 mt-4 border-b border-gray-200 pb-1">付款条款</div>
          <el-form-item label="付款方式" prop="paymentMethod">
            <app-dict-select v-model="contractCreator.data.paymentMethod" :dictionary="BizDictionary.PaymentMethod" :disabled="contractCreator.isEdit" clearable placeholder="请选择付款方式" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '付款币种必填' }]" label="付款币种" prop="paymentCurrency">
            <app-dict-select v-model="contractCreator.data.paymentCurrency" :dictionary="BizDictionary.Currency" :disabled="contractCreator.isEdit" clearable placeholder="请选择付款币种" @change="handlePaymentCurrencyChange" />
          </el-form-item>
          <el-form-item label="付款账期" prop="paymentTerm">
            <el-input v-model.trim="contractCreator.data.paymentTerm" :disabled="contractCreator.isEdit" clearable maxlength="100" style="width: 200px" placeholder="如：月结30天" />
          </el-form-item>

          <div class="text-gray-600 text-sm font-medium mb-3 mt-4 border-b border-gray-200 pb-1">其他信息</div>
          <el-form-item label="签约地点" prop="signingPlace">
            <el-input v-model.trim="contractCreator.data.signingPlace" :disabled="contractCreator.isEdit" clearable maxlength="50" style="width: 200px" placeholder="请输入签约地点" />
          </el-form-item>
          <el-form-item label="签订日期" prop="signingDate">
            <el-date-picker v-model="contractCreator.data.signingDate" :disabled="contractCreator.isEdit" format="YYYY-MM-DD" placeholder="请选择签订日期" type="date" value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="合同条款" prop="clauseId">
            <clause-select v-model="contractCreator.data.clauseId" :disabled="contractCreator.isEdit" :type="ClauseType.PRODUCTION_CONTRACT.name" placeholder="请选择合同条款" @change="handleClauseChange" />
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Check" :loading="contractCreator.isLoading" size="default" type="primary" @click="saveContract">创建</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <production-contract-edit v-if="!!id" :id="id" @deleted="backToList" />
</template>

<script lang="ts" setup>
import { useTemplateRef } from 'vue';
import type { FormInstance } from 'element-plus';
import { Check, CopyDocument, Delete, Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import productionContractApi from '@/application/api/productionContractApi.ts';
import type { ProductionContractDto } from '@/application/model/dto/ProductionContractDto';
import type { ProductionContractQuery } from '@/application/model/query/ProductionContractQuery';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import Notifier from '@/framework/util/Notifier.ts';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import ProductionContractEdit from '@/application/view/domain/production/ProductionContractEdit.vue';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import ClauseSelect from '@/application/view/support/select/ClauseSelect.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import type { ClauseDto } from '@/application/model/dto/ClauseDto';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import ProductionContractStatus from '@/application/model/enums/ProductionContractStatus.ts';
import ClauseType from '@/application/model/enums/ClauseType.ts';
import utils from '@/framework/util/Utils.ts';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import { onQuickAction } from '@/framework/util/QuickActions.ts';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import { SystemConsts } from '@/application/common/SystemConsts';
import { get } from '@vueuse/core';

const contractGrid = useDataGrid<ProductionContractDto>();
const contractGridParams = useDataGridParams<ProductionContractQuery>({});
const contractCreator = useDataEditor<ProductionContractDto>();

const contractCreateForm = useTemplateRef<FormInstance>('ContractCreateForm');
const { id, backToList, openById, onBackToList } = useOpenById();

const queryContract = async (reset: boolean = false) => {
  try {
    reset && contractGridParams.reset();
    contractGrid.startLoading();
    const result = await productionContractApi.query(contractGridParams.query, contractGrid.pagination);
    contractGrid.updatePage(result);
  } finally {
    contractGrid.finishLoading();
  }
};

const handleDeleteContract = async (contract: ProductionContractDto) => {
  if (!contract.$action?.delete) {
    Notifier.messageWarning('只有草稿或撤销状态的加工合同可以删除');
    return;
  }
  await Notifier.messageConfirm('请注意，该操作不可逆，确认删除该加工合同吗？');
  try {
    contractGrid.startLoading();
    await productionContractApi.delete(contract.id!);
    Notifier.messageSuccess('加工合同已删除');
    await queryContract();
  } finally {
    contractGrid.finishLoading();
  }
};

const handleCreateContract = async () => {
  contractCreator.edit({
    signingDate: utils.formatter.date(new Date(), SystemConsts.format_date),
  });
};

onQuickAction<any>(SystemConsts.quick_action_create_production_contract, data => {
  contractCreator.edit({
    paymentCurrency: data?.currency ?? SystemConsts.currency_usd,
    productionFactoryId: data?.factoryId,
    paymentFactoryId: data?.factoryId,
    customerId: data?.customerId,
    signingDate: utils.formatter.date(new Date(), SystemConsts.format_date),
  });
});

const handleCopyContract = async (contract: ProductionContractDto) => {
  try {
    const fullContract = await productionContractApi.getById(contract.id!);

    contractCreator.edit({
      productionFactoryId: fullContract.productionFactoryId,
      customerId: fullContract.customerId,
      companyId: fullContract.companyId,
      clauseId: fullContract.clauseId,
      clauseContent: fullContract.clauseContent,
      signingPlace: fullContract.signingPlace,
      signingDate: fullContract.signingDate,
      taxRate: fullContract.taxRate,
      paymentMethod: fullContract.paymentMethod,
      paymentFactoryId: fullContract.paymentFactoryId,
      paymentCurrency: fullContract.paymentCurrency,
      paymentTerm: fullContract.paymentTerm,
      status: ProductionContractStatus.DRAFT.name,
    });
  } catch (e) {
    console.error('复制加工合同失败:', e);
    Notifier.messageError('复制加工合同失败');
  }
};

const handleClauseChange = (clause: ClauseDto) => {
  if (clause) {
    contractCreator.data.clauseId = clause.id;
    if (clause.content) {
      contractCreator.data.clauseContent = clause.content;
    }
  } else {
    contractCreator.data.clauseId = undefined;
    contractCreator.data.clauseContent = undefined;
  }
};

const handlePaymentFactorySelect = (factory: any) => {
  if (factory?.paymentMethod) {
    contractCreator.data.paymentMethod = factory.paymentMethod;
  }
  if (factory?.paymentTerm) {
    contractCreator.data.paymentTerm = factory.paymentTerm;
  }
  if (!contractCreator.data.productionFactoryId) {
    contractCreator.data.productionFactoryId = factory.id;
  }
};

const handleProductionFactorySelect = (factory: any) => {
  // 生产工厂选择时的处理逻辑
};

const handlePaymentCurrencyChange = (currency: string) => {
  if (currency === 'CNY') {
    contractCreator.data.taxRate = 13;
  } else {
    contractCreator.data.taxRate = 0;
  }
};

const saveContract = async () => {
  await get(contractCreateForm)?.validate();
  try {
    const saveData = { ...contractCreator.data } as ProductionContractDto;
    contractCreator.startWriting();
    const newContract = await productionContractApi.save(saveData);
    Notifier.messageSuccess('加工合同已保存');
    contractCreator.close();
    handleOpenContract(newContract);
  } catch (e) {
    contractCreator.addError(e as Error);
  } finally {
    contractCreator.finishWriting();
  }
};

const handleOpenContract = (contract: ProductionContractDto) => {
  openById(contract.id);
};

onBackToList(() => queryContract());
</script>
