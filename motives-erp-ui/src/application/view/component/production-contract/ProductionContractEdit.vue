<template>
  <app-page :is-loading="contractDetail.isLoading" use-scroll>
    <div class="space-y-1" v-if="contractDetail.isReady">
      <app-panel title="加工合同信息" :icon="FileText" :is-loading="contractDetail.isLoading">
        <template #title>
          <span v-if="contractDetail.data!.no" class="ml-2">{{ contractDetail.data!.no }}</span>
          <app-dict-render class="ml-2" :dictionary="SysDictionary.ProductionContractStatus" :value="contractDetail.data!.status"/>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button type="primary" :icon="Check" @click="handleSaveContract()" v-if="contractDetail.isEditing" :loading="contractDetail.isWriting">保存</el-button>
            <el-button type="primary" :icon="Edit" @click="contractDetail.startEdit()" v-if="!contractDetail.isEditing && productionContractUtils.canDelete(contractDetail.data!)" :loading="contractDetail.isWriting">修改</el-button>
            <el-button type="primary" :icon="Back" @click="contractDetail.cancelEdit()" v-if="contractDetail.isEditing" :loading="contractDetail.isWriting">取消</el-button>
            <el-button type="danger" :icon="Delete" @click="handleDelete()" v-if="productionContractUtils.canDelete(contractDetail.data!)" :loading="contractDetail.isWriting">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="contractDetail.isReady">
          <el-form ref="contractForm" :model="contractDetail.data" label-width="6em" class="pr-8">
            <div class="grid grid-cols-4">
              <el-form-item label="合同编号" prop="no">
                <span>{{ contractDetail.data.no || '-' }}</span>
              </el-form-item>
              <el-form-item label="加工厂" prop="factoryId" :rules="[{required:true,message:'加工厂必填'}]">
                <factory-select v-if="contractDetail.isEditing" v-model="contractDetail.data.factoryId" placeholder="请选择加工厂"/>
                <span v-if="!contractDetail.isEditing">{{ contractDetail.data.factory?.name || '-' }}</span>
              </el-form-item>
              <el-form-item label="总金额" prop="totalAmount">
                <span>{{ contractDetail.data.totalAmount ? utils.formatter.money(contractDetail.data.totalAmount) : '-' }}</span>
              </el-form-item>
              <el-form-item label="状态" prop="status">
                <app-dict-render :dictionary="SysDictionary.ProductionContractStatus" :value="contractDetail.data.status"/>
              </el-form-item>
              <el-form-item label="公司抬头" prop="companyProfileId">
                <company-profile-select v-if="contractDetail.isEditing" v-model="contractDetail.data.companyProfileId" clearable placeholder="请选择公司抬头"/>
                <span v-if="!contractDetail.isEditing">{{ contractDetail.data.companyProfile?.name || '-' }}</span>
              </el-form-item>
              <el-form-item label="合同条款" prop="clauseId">
                <clause-select v-if="contractDetail.isEditing" v-model="contractDetail.data.clauseId" clearable placeholder="请选择合同条款"/>
                <span v-if="!contractDetail.isEditing">{{ contractDetail.data.clause?.name || '-' }}</span>
              </el-form-item>
              <el-form-item label="签约地点" prop="signingPlace" class="col-span-2">
                <el-input v-if="contractDetail.isEditing" v-model.trim="contractDetail.data.signingPlace" maxlength="50" clearable/>
                <span v-if="!contractDetail.isEditing">{{ contractDetail.data.signingPlace || '-' }}</span>
              </el-form-item>
              <el-form-item label="合同条款内容" prop="clauseContent" class="col-span-4">
                <el-input v-if="contractDetail.isEditing" v-model.trim="contractDetail.data.clauseContent" type="textarea" :rows="3" clearable/>
                <span v-if="!contractDetail.isEditing">{{ contractDetail.data.clauseContent || '-' }}</span>
              </el-form-item>
            </div>
          </el-form>
        </div>
      </app-panel>
    </div>
  </app-page>
</template>

<script setup lang="ts">
import {useTemplateRef} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import type {ProductionContractDto} from "@/application/model/dto/ProductionContractDto.ts";
import productionContractApi from '@/application/api/productionContractApi.ts';
import notifier from "@/framework/util/Notifier.ts";
import {Back, Check, Delete, Edit, FileText} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import productionContractUtils from "@/application/service/ProductionContractService.ts";
import FactorySelect from "@/application/view/component/select/FactorySelect.vue";
import CompanyProfileSelect from "@/application/view/component/select/CompanyProfileSelect.vue";
import ClauseSelect from "@/application/view/component/select/ClauseSelect.vue";
import utils from "@/framework/util/Utils.ts";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'deleted'])

const contractDetail = useDataDetail<ProductionContractDto>()
const contractForm = useTemplateRef<FormInstance>('contractForm')

const loadContract = async () => {
  try {
    contractDetail.startLoading();
    const contract = await productionContractApi.getById(props.id);
    contractDetail.load(contract)
  } catch (error) {
    console.error('加载加工合同失败:', error);
    notifier.messageError('加载加工合同失败');
  } finally {
    contractDetail.finishLoading();
  }
};

const handleSaveContract = async () => {
  try {
    await get(contractForm)?.validate();
    contractDetail.startWriting();
    const savedContract = await productionContractApi.save(contractDetail.data);
    contractDetail.merge(savedContract);
    contractDetail.endEdit()
    notifier.messageSuccess("加工合同信息已保存");
    emits('saved');
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存加工合同失败:', e);
      notifier.messageError("保存失败: " + (e as Error).message);
    }
  } finally {
    contractDetail.finishWriting();
  }
}

const handleDelete = async () => {
  try {
    await notifier.messageConfirm('确认删除该加工合同吗？');
    contractDetail.startWriting();
    await productionContractApi.delete(contractDetail.data!.id!);
    notifier.messageSuccess('加工合同删除成功');
    emits('deleted');
  } catch (error) {
    console.error('删除加工合同失败:', error);
  } finally {
    contractDetail.finishWriting();
  }
};

loadContract()
</script>
