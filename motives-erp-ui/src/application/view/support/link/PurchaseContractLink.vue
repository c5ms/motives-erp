<template>
  <el-link type="primary" @click="showDialog = true">
    <slot>{{ contractNo || contractId }}</slot>
  </el-link>

  <app-window v-model="showDialog" height="80%" title="采购合同详情" width="80%" @close="showDialog = false">
    <div v-if="contractDetail.isLoading" class="text-center py-8">加载中...</div>
    <div v-else-if="contractDetail.isReady && contractDetail.data" class="space-y-4 p-4">
      <!--      <el-descriptions :column="2" border>-->
      <!--        <el-descriptions-item label="合同编号" :span="2">{{ contractDetail.data.no || '-' }}</el-descriptions-item>-->
      <!--        <el-descriptions-item label="供应商">{{ contractDetail.data.supplier?.name || '-' }}</el-descriptions-item>-->
      <!--        <el-descriptions-item label="客户">{{ contractDetail.data.customer?.name || '-' }}</el-descriptions-item>-->
      <!--        <el-descriptions-item label="状态">-->
      <!--          <app-dict-render :dictionary="SysDictionary.PurchaseContractStatus" :value="contractDetail.data.status"/>-->
      <!--        </el-descriptions-item>-->
      <!--        <el-descriptions-item label="结算状态">-->
      <!--          <app-dict-render :dictionary="SysDictionary.PurchaseContractSettlementStatus" :value="contractDetail.data.settlementStatus"/>-->
      <!--        </el-descriptions-item>-->
      <!--        <el-descriptions-item label="公司抬头">{{ contractDetail.data.companyProfile?.name || '-' }}</el-descriptions-item>-->
      <!--        <el-descriptions-item label="物料类别">-->
      <!--          <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="contractDetail.data.materialCategory"/>-->
      <!--        </el-descriptions-item>-->
      <!--        <el-descriptions-item label="采购方式">-->
      <!--          <app-dict-render :dictionary="SysDictionary.PurchaseType" :value="contractDetail.data.purchaseType"/>-->
      <!--        </el-descriptions-item>-->
      <!--        <el-descriptions-item label="采购原因">-->
      <!--          <app-dict-render :dictionary="SysDictionary.PurchasePurpose" :value="contractDetail.data.purpose"/>-->
      <!--        </el-descriptions-item>-->
      <!--        <el-descriptions-item label="签约地点">{{ contractDetail.data.signingPlace || '-' }}</el-descriptions-item>-->
      <!--        <el-descriptions-item label="付款方式">-->
      <!--          <app-dict-render :dictionary="bizDictionary.PaymentMethod" :value="contractDetail.data.paymentMethod"/>-->
      <!--        </el-descriptions-item>-->
      <!--        <el-descriptions-item label="合同账期">{{ contractDetail.data.contractTerm || '-' }}</el-descriptions-item>-->
      <!--        <el-descriptions-item label="价格条款">-->
      <!--          <app-dict-render :dictionary="bizDictionary.Incoterms" :value="contractDetail.data.incoterms"/>-->
      <!--        </el-descriptions-item>-->
      <!--        <el-descriptions-item label="对色光源">{{ contractDetail.data.lightSource || '-' }}</el-descriptions-item>-->
      <!--        <el-descriptions-item label="币种">-->
      <!--          <app-dict-render :dictionary="bizDictionary.Currency" :value="contractDetail.data.currency"/>-->
      <!--        </el-descriptions-item>-->
      <!--        <el-descriptions-item label="税率">{{ contractDetail.data.taxRate != null ? utils.formatter.number(contractDetail.data.taxRate, {digits: 2}) + '%' : '-' }}</el-descriptions-item>-->
      <!--        <el-descriptions-item label="不含税总金额">-->
      <!--          <span v-if="contractDetail.data.totalAmount">{{ utils.formatter.money(contractDetail.data.totalAmount, {currency: contractDetail.data.currency}) }}</span>-->
      <!--          <span v-else>-</span>-->
      <!--        </el-descriptions-item>-->
      <!--        <el-descriptions-item label="税额">-->
      <!--          <span v-if="contractDetail.data.taxAmount">{{ utils.formatter.money(contractDetail.data.taxAmount, {currency: contractDetail.data.currency}) }}</span>-->
      <!--          <span v-else>-</span>-->
      <!--        </el-descriptions-item>-->
      <!--        <el-descriptions-item label="附加费用金额">-->
      <!--          <span v-if="contractDetail.data.extraAmount">{{ utils.formatter.money(contractDetail.data.extraAmount, {currency: contractDetail.data.currency}) }}</span>-->
      <!--          <span v-else>-</span>-->
      <!--        </el-descriptions-item>-->
      <!--        <el-descriptions-item label="含税总金额">-->
      <!--          <span v-if="contractDetail.data.totalAmountWithTax">{{ utils.formatter.money(contractDetail.data.totalAmountWithTax, {currency: contractDetail.data.currency}) }}</span>-->
      <!--          <span v-else>-</span>-->
      <!--        </el-descriptions-item>-->
      <!--        <el-descriptions-item label="创建时间">-->
      <!--          <span v-if="contractDetail.data.createAt">{{ utils.formatter.date(contractDetail.data.createAt, SystemFormats.datetime) }}</span>-->
      <!--          <span v-else>-</span>-->
      <!--        </el-descriptions-item>-->
      <!--        <el-descriptions-item label="更新时间">-->
      <!--          <span v-if="contractDetail.data.updateAt">{{ utils.formatter.date(contractDetail.data.updateAt, SystemFormats.datetime) }}</span>-->
      <!--          <span v-else>-</span>-->
      <!--        </el-descriptions-item>-->
      <!--      </el-descriptions>-->
      <!--      <div v-if="contractDetail.data.entries && contractDetail.data.entries.length > 0">-->
      <!--        <div class="text-lg font-semibold mb-2 border-b border-b-gray-300">合同汇总</div>-->
      <!--        <el-table :data="contractDetail.data.entries" border>-->
      <!--          <el-table-column label="物料信息" min-width="200" v-slot="{row}">-->
      <!--            <div v-if="row.material">-->
      <!--              <div class="font-semibold">{{ row.material.name || '-' }}</div>-->
      <!--              <div class="text-xs text-gray-500">品号：{{ row.material.supplierProductNo || '-' }}</div>-->
      <!--              <div class="text-xs text-gray-500" v-if="row.materialColor || row.materialSize">-->
      <!--                规格：{{ row.materialColor || '' }} / {{ row.materialSize || '' }}-->
      <!--              </div>-->
      <!--            </div>-->
      <!--            <span v-else class="text-gray-400">-</span>-->
      <!--          </el-table-column>-->
      <!--          <el-table-column label="供应商" width="120" v-slot="{row}">-->
      <!--            {{ row.supplier?.name || '-' }}-->
      <!--          </el-table-column>-->
      <!--          <el-table-column label="单位" prop="unitLabel" width="80" align="center"/>-->
      <!--          <el-table-column label="采购数量" width="120" align="right" v-slot="{row}">-->
      <!--            <span v-if="row.quantity">{{ utils.formatter.number(row.quantity, {digits: 2}) }}</span>-->
      <!--            <span v-else>-</span>-->
      <!--          </el-table-column>-->
      <!--          <el-table-column label="单价" width="120" align="right" v-slot="{row}">-->
      <!--            <span v-if="row.unitPrice">{{ utils.formatter.money(row.unitPrice, {currency: contractDetail.data.currency}) }}</span>-->
      <!--            <span v-else>-</span>-->
      <!--          </el-table-column>-->
      <!--          <el-table-column label="交期" width="100" align="center" v-slot="{row}">-->
      <!--            <span v-if="row.deliveryDate">{{ utils.formatter.date(row.deliveryDate, SystemFormats.date) }}</span>-->
      <!--            <span v-else>-</span>-->
      <!--          </el-table-column>-->
      <!--          <el-table-column label="不含税总金额" width="120" align="right" v-slot="{row}">-->
      <!--            <span v-if="row.totalAmount">{{ utils.formatter.money(row.totalAmount, {currency: contractDetail.data.currency}) }}</span>-->
      <!--            <span v-else>-</span>-->
      <!--          </el-table-column>-->
      <!--          <el-table-column label="税额" width="120" align="right" v-slot="{row}">-->
      <!--            <span v-if="row.taxAmount">{{ utils.formatter.money(row.taxAmount, {currency: contractDetail.data.currency}) }}</span>-->
      <!--            <span v-else>-</span>-->
      <!--          </el-table-column>-->
      <!--          <el-table-column label="含税总金额" width="120" align="right" v-slot="{row}">-->
      <!--            <span v-if="row.totalAmountWithTax">{{ utils.formatter.money(row.totalAmountWithTax, {currency: contractDetail.data.currency}) }}</span>-->
      <!--            <span v-else>-</span>-->
      <!--          </el-table-column>-->
      <!--        </el-table>-->
      <!--      </div>-->
      <div v-if="hasContractFile">
        <!--        <div class="text-lg font-semibold mb-2 border-b border-b-gray-300">合同文件</div>-->
        <div class="border border-gray-200 rounded bg-gray-50 overflow-auto p-4">
          <app-html-render v-if="contractContent" :content="contractContent" container-class="overflow-auto"/>
          <div v-else class="text-center py-8 text-gray-400">加载中...</div>
        </div>
      </div>
      <div v-else-if="contractDetail.data.contractFileId" class="text-center py-8 text-gray-400 border border-gray-200 rounded">
        <el-empty description="当前尚未生成正式采购合同文件"/>
      </div>
    </div>
    <div v-else-if="!contractDetail.isLoading" class="text-center py-8 text-gray-500">合同不存在</div>
  </app-window>
</template>

<script lang="ts" setup>
import {computed, ref, watch} from "vue";
import type {PurchaseContractDto} from "@/application/model/dto/PurchaseContractDto.ts";
import purchaseContractApi from "@/application/api/purchaseContractApi.ts";
import sysFileApi from "@/application/api/sysFileApi.ts";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import AppWindow from "@/framework/component/AppWindow.vue";
import AppHtmlRender from "@/framework/component/AppHtmlRender.vue";

const props = defineProps<{
  contractId?: number | null;
  contractNo?: string;
}>()

const showDialog = ref(false);
const contractDetail = useDataDetail<PurchaseContractDto>();
const contractContent = ref<string>('');

const hasContractFile = computed(() => !!contractDetail.data?.contractFile?.id);

const loadContract = async () => {
  if (!props.contractId) {
    return;
  }
  try {
    contractDetail.startLoading();
    const contract = await purchaseContractApi.getById(props.contractId);
    if (contract) {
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
    } else {
      contractDetail.load(null);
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
