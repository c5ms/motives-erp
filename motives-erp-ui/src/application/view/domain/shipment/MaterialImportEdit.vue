<template>
  <el-form :model="form" :rules="rules" label-width="8em" @submit.prevent>
    <div class="grid grid-cols-3 gap-4">
      <el-form-item label="物料" prop="materialId">
        <material-select-v2 v-model="form.materialId" @select="handleMaterialSelect" />
      </el-form-item>
      <el-form-item label="供应商" prop="supplierId">
        <supplier-select-v2 v-model="form.supplierId" @select="handleSupplierSelect" />
      </el-form-item>
      <el-form-item label="收货工厂" prop="receiveFactoryId">
        <factory-select-v2 v-model="form.receiveFactoryId" @select="handleFactorySelect" />
      </el-form-item>
    </div>

    <div class="grid grid-cols-3 gap-4">
      <el-form-item label="公司主体" prop="companyId">
        <company-select v-model="form.companyId" @change="handleCompanyChange" />
      </el-form-item>
      <el-form-item label="采购排产" prop="purchaseScheduleId">
        <el-input v-model="form.purchaseScheduleId" disabled placeholder="暂不支持选择" />
      </el-form-item>
    </div>

    <el-divider content-position="left">数量信息</el-divider>
    <div class="grid grid-cols-3 gap-4">
      <el-form-item label="进口数量" prop="importQty">
        <el-input-number v-model="form.importQty" :min="0" :precision="2" controls-position="right" @change="calculatePrices" />
      </el-form-item>
      <el-form-item label="总毛重" prop="totalGrossWeight">
        <el-input-number v-model="form.totalGrossWeight" :min="0" :precision="2" controls-position="right" />
      </el-form-item>
      <el-form-item label="总净重" prop="totalNetWeight">
        <el-input-number v-model="form.totalNetWeight" :min="0" :precision="2" controls-position="right" />
      </el-form-item>
    </div>

    <div class="grid grid-cols-3 gap-4">
      <el-form-item label="总体积" prop="totalVolume">
        <el-input-number v-model="form.totalVolume" :min="0" :precision="2" controls-position="right" />
      </el-form-item>
      <el-form-item label="总件数" prop="totalPackages">
        <el-input-number v-model="form.totalPackages" :min="0" :precision="0" controls-position="right" />
      </el-form-item>
    </div>

    <el-divider content-position="left">价格信息</el-divider>
    <div class="grid grid-cols-3 gap-4">
      <el-form-item label="采购币种" prop="purchaseCurrency">
        <el-input v-model="form.purchaseCurrency" placeholder="如USD" />
      </el-form-item>
      <el-form-item label="汇率" prop="exchangeRate">
        <el-input-number v-model="form.exchangeRate" :min="0" :precision="4" controls-position="right" @change="calculatePrices" />
      </el-form-item>
      <el-form-item label="合同单价" prop="contractUnitPrice">
        <el-input-number v-model="form.contractUnitPrice" :min="0" :precision="2" controls-position="right" @change="calculatePrices" />
      </el-form-item>
    </div>

    <div class="grid grid-cols-3 gap-4">
      <el-form-item label="税率" prop="tariffRate">
        <el-input-number v-model="form.tariffRate" :min="0" :max="1" :precision="4" :step="0.01" controls-position="right" @change="calculatePrices" />
      </el-form-item>
    </div>

    <el-divider content-position="left">价格计算结果</el-divider>
    <div class="grid grid-cols-3 gap-4">
      <el-form-item label="报关单价">
        <span class="text-primary font-semibold">{{ customsUnitPriceDisplay }}</span>
      </el-form-item>
      <el-form-item label="总金额">
        <span class="text-primary font-semibold">{{ totalAmountDisplay }}</span>
      </el-form-item>
      <el-form-item label="税金">
        <span class="text-primary font-semibold">{{ tariffAmountDisplay }}</span>
      </el-form-item>
    </div>

    <el-divider content-position="left">报关信息</el-divider>
    <div class="grid grid-cols-3 gap-4">
      <el-form-item label="HS编码" prop="hsCode">
        <el-input v-model="form.hsCode" placeholder="海关编码" />
      </el-form-item>
      <el-form-item label="品牌" prop="brand">
        <el-input v-model="form.brand" placeholder="品牌名称" />
      </el-form-item>
      <el-form-item label="国内产地" prop="inlandOrigin">
        <el-input v-model="form.inlandOrigin" placeholder="国内产地" />
      </el-form-item>
    </div>

    <div class="flex justify-end gap-2 mt-4">
      <el-button @click="emits('cancel')">取消</el-button>
      <el-button :loading="saving" type="primary" @click="handleSave">保存</el-button>
    </div>
  </el-form>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, watch } from 'vue';
import type { MaterialImportDto } from '@/application/model/dto/MaterialImportDto';
import MaterialSelectV2 from '@/application/view/support/select/MaterialSelectV2.vue';
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import type { MaterialDto } from '@/application/model/dto/MaterialDto';
import type { SupplierDto } from '@/application/model/dto/SupplierDto';
import type { FactoryDto } from '@/application/model/dto/FactoryDto';
import type { CompanyDto } from '@/application/model/dto/CompanyDto';

const props = defineProps<{
  dto: MaterialImportDto | null;
}>();

const emits = defineEmits<{
  (e: 'save', dto: MaterialImportDto): void;
  (e: 'cancel'): void;
}>();

const form = ref<MaterialImportDto>({
  id: undefined,
  version: undefined,
  importOrderId: undefined,
  materialId: undefined,
  supplierId: undefined,
  receiveFactoryId: undefined,
  companyId: undefined,
  purchaseScheduleId: undefined,
  importQty: undefined,
  totalGrossWeight: undefined,
  totalNetWeight: undefined,
  totalVolume: undefined,
  totalPackages: undefined,
  purchaseCurrency: undefined,
  exchangeRate: undefined,
  contractUnitPrice: undefined,
  customsUnitPrice: undefined,
  totalAmount: undefined,
  tariffRate: undefined,
  tariffAmount: undefined,
  hsCode: undefined,
  brand: undefined,
  inlandOrigin: undefined,
});

const saving = ref(false);

const rules = {
  materialId: [{ required: true, message: '请选择物料', trigger: 'blur' }],
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'blur' }],
  receiveFactoryId: [{ required: true, message: '请选择收货工厂', trigger: 'blur' }],
  companyId: [{ required: true, message: '请选择公司主体', trigger: 'blur' }],
  importQty: [{ required: true, message: '请输入进口数量', trigger: 'blur' }],
};

// 公式：报关单价 = 合同单价 ÷ 汇率
const customsUnitPrice = computed(() => {
  if (!form.value.contractUnitPrice || !form.value.exchangeRate || form.value.exchangeRate === 0) return undefined;
  return form.value.contractUnitPrice / form.value.exchangeRate;
});

const customsUnitPriceDisplay = computed(() => {
  return customsUnitPrice.value ? `${customsUnitPrice.value.toFixed(2)} CNY` : '-';
});

// 公式：总金额 = 合同单价 × 进口数量
const totalAmount = computed(() => {
  if (!form.value.contractUnitPrice || !form.value.importQty) return undefined;
  return form.value.contractUnitPrice * form.value.importQty;
});

const totalAmountDisplay = computed(() => {
  const currency = form.value.purchaseCurrency || 'USD';
  return totalAmount.value ? `${totalAmount.value.toFixed(2)} ${currency}` : '-';
});

// 公式：税金 = 报关单价 × 税率 × 进口数量
const tariffAmount = computed(() => {
  if (!customsUnitPrice.value || !form.value.tariffRate || !form.value.importQty) return undefined;
  return customsUnitPrice.value * form.value.tariffRate * form.value.importQty;
});

const tariffAmountDisplay = computed(() => {
  return tariffAmount.value ? `${tariffAmount.value.toFixed(2)} CNY` : '-';
});

function calculatePrices() {
  form.value.customsUnitPrice = customsUnitPrice.value;
  form.value.totalAmount = totalAmount.value;
  form.value.tariffAmount = tariffAmount.value;
}

function handleMaterialSelect(material: MaterialDto | null) {
  form.value.materialVo = material ? { id: material.id, code: material.code, name: material.invoiceName } : undefined;
}

function handleSupplierSelect(supplier: SupplierDto | null) {
  form.value.supplierVo = supplier ? { id: supplier.id, shortName: supplier.shortName, name: supplier.name } : undefined;
}

function handleFactorySelect(factory: FactoryDto | null) {
  form.value.receiveFactoryVo = factory ? { id: factory.id, name: factory.name } : undefined;
}

function handleCompanyChange(company: CompanyDto | null) {
  form.value.companyVo = company ? { id: company.id, shortName: company.shortName, name: company.name } : undefined;
}

async function handleSave() {
  calculatePrices();
  emits('save', form.value);
}

onMounted(() => {
  if (props.dto) {
    form.value = { ...props.dto };
  }
});
</script>