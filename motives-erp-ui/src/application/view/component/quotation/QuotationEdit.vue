<template>
  <app-page :is-loading="loading.isLoading" use-scroll>
    <div class="space-y-1" v-if="isReady">
      <app-panel title="报价单信息" :icon="FileText" :is-loading="loading.isLoading">
        <template #buttons>
          <el-button-group>
            <el-button type="success" :icon="Check" @click="handleSaveQuotation()" v-if="isEditing" :loading="loading.isLoading">保存</el-button>
            <el-button type="primary" :icon="Edit" @click="startEditQuotation()" v-if="!isEditing && quotationUtils.canEdit(state.quotation!)" :loading="loading.isLoading">编辑</el-button>
            <el-button type="primary" :icon="Back" @click="cancelEditQuotation()" v-if="isEditing" :loading="loading.isLoading">取消</el-button>
            <el-button type="success" :icon="Check" @click="handleSubmit()" :disabled="!quotationUtils.canSubmit(state.quotation!)" :loading="loading.isLoading">提交</el-button>
            <el-button type="danger" :icon="Delete" @click="handleDelete()" :disabled="!quotationUtils.canDelete(state.quotation!)" :loading="loading.isLoading">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="isReady">
          <el-form ref="quotationForm" :model="formData" label-width="10em" class="px-4">
            <div class="grid grid-cols-4 gap-4">
              <el-form-item label="报价单编号" v-if="state.quotation!.no">
                <span class="font-medium">{{ state.quotation!.no || '待生成' }}</span>
              </el-form-item>
              <el-form-item label="报价状态">
                <app-dict-render :dictionary="SysDictionary.QuotationStatus" :value="state.quotation!.status"/>
              </el-form-item>
              <el-form-item label="客户名称" prop="customerId" :rules="[{required:true,message:'客户名称必填'}]">
                <customer-select v-model="formData.customerId" :disabled="!isEditing"/>
              </el-form-item>
              <el-form-item label="报价轮数">
                <span class="font-medium">{{ state.quotation!.quotationRound || '-' }}</span>
              </el-form-item>
              <el-form-item label="产品季节" prop="season">
                <el-input v-model.trim="formData.season" maxlength="50" clearable placeholder="请输入季节" :disabled="!isEditing"/>
              </el-form-item>
              <el-form-item label="订单款号" prop="styleNo">
                <el-input v-model.trim="formData.styleNo" maxlength="50" clearable placeholder="请输入款号" :disabled="!isEditing"/>
              </el-form-item>
              <el-form-item label="产品品名" prop="productName">
                <el-input v-model.trim="formData.productName" maxlength="100" clearable placeholder="请输入品名" :disabled="!isEditing"/>
              </el-form-item>
              <el-form-item label="报价备注" prop="remark" class="col-span-4">
                <el-input v-model.trim="formData.remark" type="textarea" :rows="3" maxlength="500" clearable placeholder="请输入备注信息" :disabled="!isEditing"/>
              </el-form-item>
            </div>
          </el-form>
        </div>
      </app-panel>

      <quotation-items :key="state.quotation!.id + '-' + state.quotation!.version" :quotation="state.quotation!" @saved="loadQuotation()"/>
    </div>
  </app-page>
</template>

<script setup lang="ts">
import {computed, reactive, ref, useTemplateRef} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import type {QuotationDto} from "@/application/model/dto/QuotationDto";
import quotationApi from "@/application/api/quotationApi.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {Back, Check, Delete, Edit, FileText} from "@icon-park/vue-next";
import quotationUtils from "@/application/service/QuotationService.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import XEUtils from "xe-utils/ctor";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import QuotationItems from "@/application/view/component/quotation/QuotationItems.vue";
import CustomerSelect from "@/application/view/component/select/CustomerSelect.vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'submit', 'deleted'])
const loading = useLoading(false)

const state = reactive({
  quotation: null as QuotationDto | null,
})

const isEditing = ref(false)
const quotationData = reactive<Partial<QuotationDto>>({})
const originalQuotationData = reactive<Partial<QuotationDto>>({})
const quotationForm = useTemplateRef<FormInstance>('quotationForm')

const formData = reactive<Partial<QuotationDto>>({})

const loadQuotation = async () => {
  try {
    loading.startLoading();
    state.quotation = await quotationApi.getById(props.id);
    updateFormData();
    cancelEditQuotation();
  } catch (error) {
    console.error('加载报价单失败:', error);
    Notifier.messageError('加载报价单失败');
  } finally {
    loading.finishLoading();
  }
};

const updateFormData = () => {
  if (state.quotation) {
    Object.assign(formData, {
      customerId: state.quotation.customerId,
      season: state.quotation.season,
      styleNo: state.quotation.styleNo,
      productName: state.quotation.productName,
      remark: state.quotation.remark
    })
  }
}

const startEditQuotation = () => {
  if (!state.quotation) return;
  Object.assign(originalQuotationData, formData);
  Object.assign(quotationData, formData);
  Object.assign(formData, quotationData);
  isEditing.value = true;
}

const cancelEditQuotation = () => {
  isEditing.value = false;
  updateFormData();
  Object.keys(quotationData).forEach(key => {
    delete quotationData[key as keyof QuotationDto];
  });
  Object.keys(originalQuotationData).forEach(key => {
    delete originalQuotationData[key as keyof QuotationDto];
  });
}

const handleSaveQuotation = async () => {
  if (!state.quotation) return;
  
  try {
    await get(quotationForm)?.validate();
    loading.startLoading();
    
    const savedQuotation = await quotationApi.save({
      ...state.quotation,
      ...formData
    });
    
    XEUtils.merge(state.quotation, savedQuotation);
    updateFormData();
    Notifier.messageSuccess("报价单信息已保存");
    cancelEditQuotation();
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存报价单失败:', e);
      Notifier.messageError("保存失败: " + (e as Error).message);
    }
  } finally {
    loading.finishLoading();
  }
}

const handleSubmit = async () => {
  try {
    await Notifier.messageConfirm('确认提交该报价单吗？');
    loading.startLoading();
    const resp = await quotationApi.submit(state.quotation!.id!);
    XEUtils.merge(state.quotation, resp)
    Notifier.messageSuccess('报价单提交成功');
    emits('submit');
  } catch (error) {
    console.error('提交报价单失败:', error);
  } finally {
    loading.finishLoading();
  }
};

const handleDelete = async () => {
  try {
    await Notifier.messageConfirm('确认删除该报价单吗？');
    loading.startLoading();
    await quotationApi.delete(state.quotation!.id!);
    Notifier.messageSuccess('报价单删除成功');
    emits('deleted');
  } catch (error) {
    console.error('删除报价单失败:', error);
  } finally {
    loading.finishLoading();
  }
};

const isReady = computed(() => {
  return !!state.quotation
})

loadQuotation()
</script>

