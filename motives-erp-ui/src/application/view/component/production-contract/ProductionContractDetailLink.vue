<template>
  <el-link type="primary" @click="showDialog = true">
    <slot>{{ contractNo || contractId }}</slot>
  </el-link>

  <app-window v-model="showDialog" title="加工合同详情" width="1200px" height="90%" @close="showDialog = false">
    <div v-if="contractDetail.isLoading" class="text-center py-8">加载中...</div>
    <div v-else-if="contractDetail.isReady && contractDetail.data" class="space-y-4 p-4">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="合同编号" :span="2">{{ contractDetail.data.no || '-' }}</el-descriptions-item>
        <el-descriptions-item label="工厂">{{ contractDetail.data.factory?.shortName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <app-dict-render :dictionary="SysDictionary.ProductionContractStatus" :value="contractDetail.data.status"/>
        </el-descriptions-item>
        <el-descriptions-item label="公司抬头">{{ contractDetail.data.companyProfile?.name || '-' }}</el-descriptions-item>
        <el-descriptions-item label="签约地点">{{ contractDetail.data.signingPlace || '-' }}</el-descriptions-item>
        <el-descriptions-item label="签约日期">{{ contractDetail.data.signingDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="总数量">{{ contractDetail.data.totalQuantity || 0 }}</el-descriptions-item>
        <el-descriptions-item label="总金额">{{ contractDetail.data.totalAmount ? utils.formatter.money(contractDetail.data.totalAmount, {currency: contractDetail.data.paymentCurrency}) : '-' }}</el-descriptions-item>
        <el-descriptions-item label="付款方式">
          <app-dict-render :dictionary="bizDictionary.PaymentMethod" :value="contractDetail.data.paymentMethod"/>
        </el-descriptions-item>
        <el-descriptions-item label="付款币种">
          <app-dict-render :dictionary="bizDictionary.Currency" :value="contractDetail.data.paymentCurrency"/>
        </el-descriptions-item>
        <el-descriptions-item label="付款账期">{{ contractDetail.data.paymentTerm || '-' }}</el-descriptions-item>
        <el-descriptions-item label="税率">{{ contractDetail.data.taxRate ? (contractDetail.data.taxRate * 100).toFixed(2) + '%' : '-' }}</el-descriptions-item>
      </el-descriptions>
      <div v-if="contractDetail.data.items && contractDetail.data.items.length > 0">
        <div class="text-lg font-semibold mb-2 border-b border-b-gray-300">合同项目</div>
        <el-table :data="contractDetail.data.items" border>
          <el-table-column label="订单编号" prop="salesOrder.no" width="120" v-slot="{row}">
            <sales-order-detail-link v-if="row.salesOrder?.no" :no="row.salesOrder.no"/>
          </el-table-column>
          <el-table-column label="客户订单号" width="150" v-slot="{row}">
            {{ row.salesOrder?.customerOrderNo || '-' }}{{ row.salesOrder?.customerOrderItemNo ? '-' + row.salesOrder.customerOrderItemNo : '' }}
          </el-table-column>
          <el-table-column label="款号" prop="salesOrder.styleNo" width="100"/>
          <el-table-column label="生产数量" prop="quantity" width="100" align="right"/>
          <el-table-column label="结算单价" prop="unitPrice" width="120" align="right" :formatter="appGridFormatter.number(2)"/>
          <el-table-column label="结算币种" prop="currency" width="80" align="center" :formatter="appGridFormatter.dict(BizDictionary.Currency)"/>
          <el-table-column label="总金额" prop="totalAmount" width="120" align="right" :formatter="appGridFormatter.number(2)"/>
        </el-table>
      </div>
      <div v-if="hasContractFile">
        <div class="text-lg font-semibold mb-2 border-b border-b-gray-300">合同文件</div>
        <div class="border border-gray-200 rounded bg-gray-50 overflow-auto p-4" >
          <app-html-render v-if="contractContent" :content="contractContent" container-class="overflow-auto"/>
          <div v-else class="text-center py-8 text-gray-400">加载中...</div>
        </div>
      </div>
      <div v-else class="text-center py-8 text-gray-400 border border-gray-200 rounded">
        <el-empty description="当前尚未生成正式加工合同文件"/>
      </div>
    </div>
    <div v-else-if="!contractDetail.isLoading" class="text-center py-8 text-gray-500">合同不存在</div>
  </app-window>
</template>

<script setup lang="ts">
import {ref, watch, computed} from "vue";
import type {ProductionContractDto} from "@/application/model/dto/ProductionContractDto";
import productionContractApi from "@/application/api/productionContractApi.ts";
import sysFileApi from "@/application/api/sysFileApi.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import AppWindow from "@/framework/component/AppWindow.vue";
import utils from "@/framework/util/Utils.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppHtmlRender from "@/framework/component/AppHtmlRender.vue";
import SalesOrderDetailLink from "@/application/view/component/order/SalesOrderDetailLink.vue";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";

const props = defineProps<{
  contractId?: number | null;
  contractNo?: string;
}>()

const showDialog = ref(false);
const contractDetail = useDataDetail<ProductionContractDto>();
const contractContent = ref<string>('');

const hasContractFile = computed(() => !!contractDetail.data?.contractFile?.id);

const loadContract = async () => {
  if (!props.contractId) {
    return;
  }
  try {
    contractDetail.startLoading();
    const contract = await productionContractApi.getById(props.contractId);
    contractDetail.load(contract);
    if (contract?.contractFile?.id) {
      try {
        contractContent.value = await sysFileApi.getContent(contract.contractFile.id);
      } catch (error) {
        console.error('加载合同文件内容失败:', error);
        contractContent.value = '';
      }
    } else {
      contractContent.value = '';
    }
  } finally {
    contractDetail.finishLoading();
  }
};

watch(showDialog, (newVal) => {
  if (newVal) {
    loadContract();
  }
});
</script>

