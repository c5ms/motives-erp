<template>
  <app-page :is-loading="quotationDetail.isLoading" use-scroll>
    <div v-if="quotationDetail.isReady" class="space-y-1">
      <app-panel :icon="FileText" :is-loading="quotationDetail.isLoading" title="报价单信息">
        <template #title>
          <span>报价单</span>
          <span>{{ quotationDetail.data!.no }}</span>
          <app-dict-render :dictionary="SysDictionary.BulkQuotationStatus" :value="quotationDetail.data!.status"/>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button v-if="quotationDetail.isEditing" :icon="Check" :loading="quotationDetail.isWriting" type="success" @click="handleSaveQuotation()">保存</el-button>
            <el-button v-if="!quotationDetail.isEditing && quotationUtils.canEdit(quotationDetail.data!)" :icon="Edit" :loading="quotationDetail.isWriting" type="primary" @click="quotationDetail.startEdit()">编辑</el-button>
            <el-button v-if="quotationDetail.isEditing" :icon="Back" :loading="quotationDetail.isWriting" type="primary" @click="quotationDetail.cancelEdit()">取消</el-button>
          </el-button-group>
          &nbsp;
          <el-button-group>
            <el-button :disabled="!quotationUtils.canSubmit(quotationDetail.data!)" :icon="Check" :loading="quotationDetail.isWriting" type="success" @click="handleSubmit()">提交</el-button>
            <el-button :disabled="!quotationUtils.canDelete(quotationDetail.data!)" :icon="Delete" :loading="quotationDetail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="quotationDetail.isReady">
          <el-form ref="quotationForm" :model="quotationDetail.data" class="px-4" label-width="10em">
            <div class="grid grid-cols-4 ">
              <el-form-item :rules="[{required:true,message:'客户名称必填'}]" label="客户名称" prop="customerId">
                <customer-select-v2 v-if="quotationDetail.isEditing" v-model="quotationDetail.data.customerId"/>
                <span v-if="!quotationDetail.isEditing">{{ quotationDetail.data.customerName || '-' }}</span>
              </el-form-item>
              <el-form-item label="报价轮数" prop="quotationRound">
                <el-input  type="number" v-if="quotationDetail.isEditing" v-model="quotationDetail.data.quotationRound" :controls="false" :min="1" :precision="0" :step="1" align="left" />
                <span v-if="!quotationDetail.isEditing">{{ quotationDetail.data.quotationRound || '-' }}</span>
              </el-form-item>
              <el-form-item :rules="[{required: true, message: '款号必填'}]" label="款号" prop="styleNo">
                <el-input v-if="quotationDetail.isEditing" v-model.trim="quotationDetail.data.styleNo" clearable maxlength="50" placeholder="请输入款号"/>
                <span v-if="!quotationDetail.isEditing">{{ quotationDetail.data.styleNo || '-' }}</span>
              </el-form-item>
              <el-form-item label="款季" prop="season">
                <el-input v-if="quotationDetail.isEditing" v-model.trim="quotationDetail.data.season" clearable maxlength="50" placeholder="请输入款季"/>
                <span v-if="!quotationDetail.isEditing">{{ quotationDetail.data.season || '-' }}</span>
              </el-form-item>
              <el-form-item label="品名" prop="productName">
                <el-input v-if="quotationDetail.isEditing" v-model.trim="quotationDetail.data.productName" clearable maxlength="100" placeholder="请输入品名"/>
                <span v-if="!quotationDetail.isEditing">{{ quotationDetail.data.productName || '-' }}</span>
              </el-form-item>
              <el-form-item class="col-span-4" label="备注" prop="remark">
                <el-input v-if="quotationDetail.isEditing" v-model.trim="quotationDetail.data.remark" :rows="3" clearable maxlength="500" placeholder="请输入备注信息" type="textarea"/>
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

<script lang="ts" setup>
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
import BulkQuotationItems from "@/application/view/domain/bulk/BulkQuotationItems.vue";
import CustomerSelect from "@/application/view/support/select/CustomerSelect.vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";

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

