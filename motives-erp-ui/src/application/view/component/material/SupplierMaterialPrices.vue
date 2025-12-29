<template>
  <app-panel class="h-full" title="物料采购价格" :icon="Money">
    <template #buttons>
      <el-button type="primary" :icon="Plus" @click="handleCreate" :disabled="!supplierMaterialId">新增价格</el-button>
    </template>
    <el-table :data="prices" border stripe height="100%" row-key="id" highlight-current-row show-overflow-tooltip>
      <el-table-column label="价格" prop="price" width="120" align="right" v-slot="{row}">
        <span class="font-semibold">{{ utils.formatter.money(row.price, row.currency) }}</span>
      </el-table-column>
      <el-table-column label="币种" prop="currency" width="100" align="center" v-slot="{row}">
        <app-dict-render :dictionary="bizDictionary.Currency" :value="row.currency"/>
      </el-table-column>
      <el-table-column label="可用" prop="enabled" width="100" align="center" v-slot="{row}" :formatter="appGridFormatter.yesOrNo('启用','禁用')"/>
      <el-table-column label="启用日期" prop="enabledDate" width="120" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
      <el-table-column label="登记日期" prop="registerDate" width="120" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
      <el-table-column label="操作" width="150" align="center" fixed="right" v-slot="{row}">
        <el-button-group>
          <el-button :icon="CheckOne" @click="handleEnable(row)" v-if="!row.enabled" :loading="loadingPriceId === row.id">启用</el-button>
          <el-button :icon="Close" @click="handleDisable(row)" v-if="row.enabled" :loading="loadingPriceId === row.id">禁用</el-button>
          <el-button :icon="Delete" @click="handleDelete(row)" :loading="loadingPriceId === row.id">删除</el-button>
        </el-button-group>
      </el-table-column>
    </el-table>
  </app-panel>

  <el-dialog v-model="priceEditor.visible" title="新增价格" width="500px" @close="handleCloseDialog">
    <el-form ref="priceForm" :model="priceEditor.data" :rules="priceRules" label-width="100px">
      <el-form-item label="价格" prop="price">
        <el-input-number v-model="priceEditor.data.price" :precision="2" :min="0" :controls="false" style="width: 100%"/>
      </el-form-item>
      <el-form-item label="币种" prop="currency">
        <app-dict-select v-model="priceEditor.data.currency" :dictionary="bizDictionary.Currency" placeholder="请选择币种" style="width: 100%"/>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="handleCloseDialog">取消</el-button>
      <el-button type="primary" @click="handleSave" :loading="priceEditor.loading">确定</el-button>
    </template>
  </el-dialog>

</template>

<script setup lang="ts">
import {ref, watch} from "vue";
import {CheckOne, Close, Delete, Plus} from "@icon-park/vue-next";
import type {FormInstance, FormRules} from "element-plus";
import type SupplierMaterialPriceDto from "@/application/model/dto/SupplierMaterialPriceDto.ts";
import supplierMaterialApi from "@/application/api/supplierMaterialApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppTag from "@/framework/component/AppTag.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import {SystemFormats} from "@/application/common/const.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import {Money} from "@element-plus/icons-vue";

const props = withDefaults(defineProps<{
  supplierMaterialId?: number;
  prices?: SupplierMaterialPriceDto[];
}>(), {
  prices: () => []
});

const emits = defineEmits<{
  refresh: [];
}>();

const priceForm = ref<FormInstance>();
const loadingPriceId = ref<number | null>(null);
const priceEditor = ref({
  visible: false,
  loading: false,
  data: {
    price: undefined as number | undefined,
    currency: undefined as string | undefined
  } as Partial<SupplierMaterialPriceDto>
});

const priceRules: FormRules = {
  price: [{required: true, message: '价格不能为空', trigger: 'blur'}],
  currency: [{required: true, message: '币种不能为空', trigger: 'change'}]
};

const prices = ref<SupplierMaterialPriceDto[]>([]);

watch(() => props.prices, (newPrices) => {
  prices.value = newPrices ? [...newPrices] : [];
}, {immediate: true, deep: true});

const handleCreate = () => {
  priceEditor.value.data = {
    price: undefined,
    currency: undefined
  };
  priceEditor.value.visible = true;
};

const handleCloseDialog = () => {
  priceEditor.value.visible = false;
  priceForm.value?.resetFields();
};

const handleSave = async () => {
  await priceForm.value?.validate();
  try {
    priceEditor.value.loading = true;
    await supplierMaterialApi.createPrice({
      supplierMaterialId: props.supplierMaterialId,
      price: priceEditor.value.data.price,
      currency: priceEditor.value.data.currency
    });
    Notifier.messageSuccess('价格已新增');
    handleCloseDialog();
    emits('refresh');
  }finally {
    priceEditor.value.loading = false;
  }
};

const handleEnable = async (price: SupplierMaterialPriceDto) => {
  await Notifier.messageConfirm('您确定要启用该价格吗？');
  try {
    loadingPriceId.value = price.id!;
    await supplierMaterialApi.enablePrice(price.id!);
    Notifier.messageSuccess('价格已启用');
    emits('refresh');
  } finally {
    loadingPriceId.value = null;
  }
};

const handleDisable = async (price: SupplierMaterialPriceDto) => {
  await Notifier.messageConfirm('您确定要禁用该价格吗？');
  try {
    loadingPriceId.value = price.id!;
    await supplierMaterialApi.disablePrice(price.id!);
    Notifier.messageSuccess('价格已禁用');
    emits('refresh');
  }  finally {
    loadingPriceId.value = null;
  }
};

const handleDelete = async (price: SupplierMaterialPriceDto) => {
  await Notifier.messageConfirm('您确定要删除该价格吗？');
  try {
    loadingPriceId.value = price.id!;
    await supplierMaterialApi.deletePrice(price.id!);
    Notifier.messageSuccess('价格已删除');
    emits('refresh');
  }finally {
    loadingPriceId.value = null;
  }
};
</script>

