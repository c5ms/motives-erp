<template>
  <app-page :is-loading="quotationDetail.isLoading" use-scroll>
    <div class="space-y-1" v-if="quotationDetail.isReady">
      <app-panel title="报价单信息" :icon="FileText" :is-loading="quotationDetail.isLoading">
        <template #title>
          <span>报价单</span>
          <span>{{ quotationDetail.data!.no }}</span>
          <app-dict-render :dictionary="SysDictionary.BulkQuotationStatus" :value="quotationDetail.data!.status"/>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button type="success" :icon="Check" @click="handleSaveQuotation()" v-if="quotationDetail.isEditing" :loading="quotationDetail.isWriting">保存</el-button>
            <el-button type="primary" :icon="Edit" @click="quotationDetail.startEdit()" v-if="!quotationDetail.isEditing && quotationUtils.canEdit(quotationDetail.data!)" :loading="quotationDetail.isWriting">编辑</el-button>
            <el-button type="primary" :icon="Back" @click="quotationDetail.cancelEdit()" v-if="quotationDetail.isEditing" :loading="quotationDetail.isWriting">取消</el-button>
          </el-button-group>
          &nbsp;
          <el-button-group>
            <el-button type="success" :icon="Check" @click="handleSubmit()" :disabled="!quotationUtils.canSubmit(quotationDetail.data!)" :loading="quotationDetail.isWriting">提交</el-button>
            <el-button type="danger" :icon="Delete" @click="handleDelete()" :disabled="!quotationUtils.canDelete(quotationDetail.data!)" :loading="quotationDetail.isWriting">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="quotationDetail.isReady">
          <el-form ref="quotationForm" :model="quotationDetail.data" label-width="10em" class="px-4">
            <div class="grid grid-cols-4 ">
              <el-form-item label="客户名称" prop="customerId" :rules="[{required:true,message:'客户名称必填'}]">
                <customer-select v-if="quotationDetail.isEditing" v-model="quotationDetail.data.customerId"/>
                <span v-if="!quotationDetail.isEditing">{{ quotationDetail.data.customerName || '-' }}</span>
              </el-form-item>
              <el-form-item label="报价轮数" prop="quotationRound">
                <el-input-number align="left" v-if="quotationDetail.isEditing" v-model="quotationDetail.data.quotationRound" :min="1" :precision="0" :step="1" :controls="false" style="width: 100%"/>
                <span v-if="!quotationDetail.isEditing">{{ quotationDetail.data.quotationRound || '-' }}</span>
              </el-form-item>
              <el-form-item label="款号" prop="styleNo" :rules="[{required: true, message: '款号必填'}]">
                <el-input v-if="quotationDetail.isEditing" v-model.trim="quotationDetail.data.styleNo" maxlength="50" clearable placeholder="请输入款号"/>
                <span v-if="!quotationDetail.isEditing">{{ quotationDetail.data.styleNo || '-' }}</span>
              </el-form-item>
              <el-form-item label="款季" prop="season">
                <el-input v-if="quotationDetail.isEditing" v-model.trim="quotationDetail.data.season" maxlength="50" clearable placeholder="请输入款季"/>
                <span v-if="!quotationDetail.isEditing">{{ quotationDetail.data.season || '-' }}</span>
              </el-form-item>
              <el-form-item label="品名" prop="productName">
                <el-input v-if="quotationDetail.isEditing" v-model.trim="quotationDetail.data.productName" maxlength="100" clearable placeholder="请输入品名"/>
                <span v-if="!quotationDetail.isEditing">{{ quotationDetail.data.productName || '-' }}</span>
              </el-form-item>
              <el-form-item label="备注" prop="remark" class="col-span-4">
                <el-input v-if="quotationDetail.isEditing" v-model.trim="quotationDetail.data.remark" type="textarea" :rows="3" maxlength="500" clearable placeholder="请输入备注信息"/>
                <span v-if="!quotationDetail.isEditing">{{ quotationDetail.data.remark || '-' }}</span>
              </el-form-item>
            </div>
          </el-form>
        </div>
      </app-panel>

      <bulk-quotation-items :key="quotationDetail.data!.id + '-' + quotationDetail.data!.version" :quotation="quotationDetail.data!" @saved="loadQuotation()"/>
    </div>
  </app-page>
</template>

<script setup lang="ts">
import {useTemplateRef} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import type BulkQuotationDto from "@/application/model/dto/BulkQuotationDto.ts";
import quotationApi from "@/application/api/quotationApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {Back, Check, Delete, Edit, FileText} from "@icon-park/vue-next";
import quotationUtils from "@/application/service/BulkQuotationService.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import BulkQuotationItems from "@/application/view/component/bulk/BulkQuotationItems.vue";
import CustomerSelect from "@/application/view/component/support/CustomerSelect.vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import useDataDetail from "@/framework/util/useDataDetail.ts";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'submit', 'deleted'])

const quotationDetail = useDataDetail<BulkQuotationDto>()
const quotationForm = useTemplateRef<FormInstance>('quotationForm')

const loadQuotation = async () => {
  try {
    quotationDetail.startLoading();
    const quotation = await quotationApi.getById(props.id);
    quotationDetail.load(quotation)
  } catch (error) {
    console.error('加载报价单失败:', error);
    Notifier.messageError('加载报价单失败');
  } finally {
    quotationDetail.finishLoading();
  }
};

const handleSaveQuotation = async () => {
  try {
    await get(quotationForm)?.validate();
    quotationDetail.startWriting();
    const savedQuotation = await quotationApi.save(quotationDetail.data);
    quotationDetail.merge(savedQuotation);
    quotationDetail.endEdit()
    Notifier.messageSuccess("报价单信息已保存");
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存报价单失败:', e);
      Notifier.messageError("保存失败: " + (e as Error).message);
    }
  } finally {
    quotationDetail.finishWriting();
  }
}

const handleSubmit = async () => {
  try {
    await Notifier.messageConfirm('确认提交该报价单吗？');
    quotationDetail.startWriting();
    const resp = await quotationApi.submit(quotationDetail.data!.id!);
    quotationDetail.merge(resp);
    quotationDetail.endEdit()
    Notifier.messageSuccess('报价单提交成功');
    emits('submit');
  } catch (error) {
    console.error('提交报价单失败:', error);
  } finally {
    quotationDetail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await Notifier.messageConfirm('确认删除该报价单吗？');
    quotationDetail.startWriting();
    await quotationApi.delete(quotationDetail.data!.id!);
    Notifier.messageSuccess('报价单删除成功');
    emits('deleted');
  } catch (error) {
    console.error('删除报价单失败:', error);
  } finally {
    quotationDetail.finishWriting();
  }
};

loadQuotation()
</script>

