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
          <el-form ref="quotationForm" :model="quotationData" label-width="8em" v-if="isEditing">
            <div class="grid grid-cols-2 gap-4 p-4">
              <el-form-item label="报价单编号">
                <span class="font-medium">{{ state.quotation!.no || '待生成' }}</span>
              </el-form-item>
              <el-form-item label="状态">
                <app-dict-render :dictionary="SysDictionary.QuotationStatus" :value="state.quotation!.status"/>
              </el-form-item>
              <el-form-item label="客户" prop="customerId" :rules="[{required:true,message:'请选择客户'}]">
                <el-select v-model="quotationData.customerId" placeholder="请选择客户" filterable class="w-full">
                  <el-option v-for="c in customers" :key="c.id" :label="c.name" :value="c.id"/>
                </el-select>
              </el-form-item>
              <el-form-item label="部门ID" prop="departmentId" :rules="[{required:true,message:'请输入部门ID'}]">
                <el-input-number v-model="quotationData.departmentId" :min="1" :controls="false" class="w-full"/>
              </el-form-item>
              <el-form-item label="报价轮数" prop="quotationRound">
                <el-input-number v-model="quotationData.quotationRound" :min="1" :controls="false" class="w-full"/>
              </el-form-item>
              <el-form-item label="季节" prop="season">
                <el-input v-model.trim="quotationData.season" maxlength="50" clearable placeholder="请输入季节"/>
              </el-form-item>
              <el-form-item label="款号" prop="styleNo">
                <el-input v-model.trim="quotationData.styleNo" maxlength="50" clearable placeholder="请输入款号"/>
              </el-form-item>
              <el-form-item label="品名" prop="productName">
                <el-input v-model.trim="quotationData.productName" maxlength="100" clearable placeholder="请输入品名"/>
              </el-form-item>
              <el-form-item label="备注" prop="remark" class="col-span-2">
                <el-input v-model.trim="quotationData.remark" type="textarea" :rows="3" maxlength="500" clearable placeholder="请输入备注信息"/>
              </el-form-item>
            </div>
          </el-form>
          <el-descriptions :column="2" border v-else>
            <el-descriptions-item label="报价单编号">
              <span class="font-medium">{{ state.quotation!.no || '待生成' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="状态">
              <app-dict-render :dictionary="SysDictionary.QuotationStatus" :value="state.quotation!.status"/>
            </el-descriptions-item>
            <el-descriptions-item label="客户">
              <span class="font-medium">{{ state.quotation!.customerName || '未选择' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="部门ID">
              <span class="font-medium">{{ state.quotation!.departmentId || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="报价轮数">
              <span class="font-medium">{{ state.quotation!.quotationRound || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="季节">
              <span class="font-medium">{{ state.quotation!.season || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="款号">
              <span class="font-medium">{{ state.quotation!.styleNo || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="品名">
              <span class="font-medium">{{ state.quotation!.productName || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="备注" :span="2">
              <span class="font-medium">{{ state.quotation!.remark || '无' }}</span>
            </el-descriptions-item>
          </el-descriptions>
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
import customerApi from "@/application/api/customerApi.ts";
import type {CustomerDto} from "@/application/model/dto/CustomerDto";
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
const customers = ref<CustomerDto[]>([])
const quotationForm = useTemplateRef<FormInstance>('quotationForm')

const loadCustomers = async () => {
  try {
    const result = await customerApi.query({}, {page: 0, size: 1000});
    customers.value = result.items || [];
  } catch (e) {
    console.error('Failed to load customers:', e);
  }
}

const loadQuotation = async () => {
  try {
    loading.startLoading();
    state.quotation = await quotationApi.getById(props.id);
    cancelEditQuotation(); // 重置编辑状态
  } catch (error) {
    console.error('加载报价单失败:', error);
    Notifier.messageError('加载报价单失败');
  } finally {
    loading.finishLoading();
  }
};

const startEditQuotation = () => {
  if (!state.quotation) return;
  originalQuotationData.customerId = state.quotation.customerId;
  originalQuotationData.departmentId = state.quotation.departmentId;
  originalQuotationData.quotationRound = state.quotation.quotationRound ?? 1;
  originalQuotationData.season = state.quotation.season;
  originalQuotationData.styleNo = state.quotation.styleNo;
  originalQuotationData.productName = state.quotation.productName;
  originalQuotationData.remark = state.quotation.remark;
  
  quotationData.customerId = state.quotation.customerId;
  quotationData.departmentId = state.quotation.departmentId;
  quotationData.quotationRound = state.quotation.quotationRound ?? 1;
  quotationData.season = state.quotation.season;
  quotationData.styleNo = state.quotation.styleNo;
  quotationData.productName = state.quotation.productName;
  quotationData.remark = state.quotation.remark;
  
  isEditing.value = true;
}

const cancelEditQuotation = () => {
  isEditing.value = false;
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
      ...quotationData
    });
    
    XEUtils.merge(state.quotation, savedQuotation);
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

loadCustomers()
loadQuotation()
</script>

