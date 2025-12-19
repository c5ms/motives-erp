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
            <el-button type="primary" :icon="Edit" @click="contractDetail.startEdit()" v-if="!contractDetail.isEditing && productionContractUtils.canEdit(contractDetail.data!)" :loading="contractDetail.isWriting">修改</el-button>
            <el-button type="primary" :icon="Back" @click="contractDetail.cancelEdit()" v-if="contractDetail.isEditing" :loading="contractDetail.isWriting">取消</el-button>
            <el-button type="success" :icon="Check" @click="handleSubmit()" v-if="productionContractUtils.canSubmit(contractDetail.data!)" :loading="contractDetail.isWriting">提交</el-button>
            <el-button type="warning" :icon="Close" @click="handleRevoke()" v-if="productionContractUtils.canRevoke(contractDetail.data!)" :loading="contractDetail.isWriting">撤销</el-button>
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
                <factory-select v-if="contractDetail.isEditing" v-model="contractDetail.data.factoryId" placeholder="请选择加工厂" :disabled="true"/>
                <span v-else>{{ contractDetail.data.factory?.name || '-' }}</span>
              </el-form-item>
              <el-form-item label="总金额" prop="totalAmount">
                <span>{{ contractDetail.data.totalAmount ? utils.formatter.money(contractDetail.data.totalAmount) : '-' }}</span>
              </el-form-item>
              <el-form-item label="状态" prop="status">
                <app-dict-render :dictionary="SysDictionary.ProductionContractStatus" :value="contractDetail.data.status"/>
              </el-form-item>
              <el-form-item label="公司抬头" prop="companyProfileId">
                <company-profile-select v-if="contractDetail.isEditing" v-model="contractDetail.data.companyProfileId" clearable placeholder="请选择公司抬头" @change="handleCompanyProfileChange"/>
                <span v-else>{{ contractDetail.data.companyProfile?.name || '-' }}</span>
              </el-form-item>
              <el-form-item label="签约地点" prop="signingPlace">
                <el-input v-if="contractDetail.isEditing" v-model.trim="contractDetail.data.signingPlace" maxlength="50" clearable/>
                <span v-else>{{ contractDetail.data.signingPlace || '-' }}</span>
              </el-form-item>
              <el-form-item label="签订日期" prop="signingDate">
                <el-date-picker v-if="contractDetail.isEditing" v-model="contractDetail.data.signingDate" type="date" value-format="YYYY-MM-DD" style="width: 100%"/>
                <span v-else>{{ contractDetail.data.signingDate || '-' }}</span>
              </el-form-item>
              <el-form-item label="税率" prop="taxRate">
                <el-input-number v-if="contractDetail.isEditing" v-model="contractDetail.data.taxRate" :precision="2" :min="0" :max="100" :controls="false" style="width: 100%"/>
                <span v-else>{{ contractDetail.data.taxRate != null ? contractDetail.data.taxRate + '%' : '-' }}</span>
              </el-form-item>
              <el-form-item label="付款方式" prop="paymentMethod">
                <app-dict-select v-if="contractDetail.isEditing" v-model="contractDetail.data.paymentMethod" :dictionary="bizDictionary.PaymentMethod" placeholder="请选择付款方式" clearable/>
                <app-dict-render v-else :dictionary="bizDictionary.PaymentMethod" :value="contractDetail.data.paymentMethod"/>
              </el-form-item>
              <el-form-item label="收款工厂" prop="receivingFactoryId">
                <factory-select v-if="contractDetail.isEditing" v-model="contractDetail.data.receivingFactoryId" clearable placeholder="请选择收款工厂" @change="handleReceivingFactoryChange"/>
                <span v-else>{{ contractDetail.data.receivingFactory?.name || '-' }}</span>
              </el-form-item>
              <el-form-item label="付款币种" prop="paymentCurrency">
                <app-dict-select v-if="contractDetail.isEditing" v-model="contractDetail.data.paymentCurrency" :dictionary="bizDictionary.Currency" placeholder="请选择付款币种" clearable/>
                <app-dict-render v-else :dictionary="bizDictionary.Currency" :value="contractDetail.data.paymentCurrency"/>
              </el-form-item>
              <el-form-item label="付款期限" prop="paymentTerm">
                <el-input v-if="contractDetail.isEditing" v-model.trim="contractDetail.data.paymentTerm" maxlength="100" clearable/>
                <span v-else>{{ contractDetail.data.paymentTerm || '-' }}</span>
              </el-form-item>
              <el-form-item label="总加工数量" prop="totalQuantity">
                <span>{{ contractDetail.data.totalQuantity != null ? utils.formatter.number(contractDetail.data.totalQuantity) : '-' }}</span>
              </el-form-item>
            </div>
          </el-form>
        </div>
      </app-panel>

      <el-tabs type="border-card">
        <el-tab-pane label="合同项">
          <production-contract-items v-if="contractDetail.data" :items="contractDetail.data.items || []" :contract-id="contractDetail.data.id" :contract-status="contractDetail.data.status" @saved="loadContract"/>
        </el-tab-pane>
        <el-tab-pane label="合同文件">
          <production-contract-file v-if="contractDetail.data" :contract="contractDetail.data" @saved="loadContract"/>
        </el-tab-pane>
      </el-tabs>
    </div>
  </app-page>
</template>

<script setup lang="ts">
import {useTemplateRef} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import type {ProductionContractDto} from "@/application/model/dto/ProductionContractDto.ts";
import productionContractApi from '@/application/api/productionContractApi.ts';
import notifier from "@/framework/util/Notifier.ts";
import {Back, Check, Close, Delete, Edit, FileText} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import productionContractUtils from "@/application/service/ProductionContractService.ts";
import FactorySelect from "@/application/view/component/select/FactorySelect.vue";
import CompanyProfileSelect from "@/application/view/component/select/CompanyProfileSelect.vue";
import utils from "@/framework/util/Utils.ts";
import type CompanyProfileDto from "@/application/model/dto/CompanyProfileDto.ts";
import type FactoryDto from "@/application/model/dto/FactoryDto.ts";
import ProductionContractItems from "@/application/view/component/production-contract/ProductionContractItems.vue";
import ProductionContractFile from "@/application/view/component/production-contract/ProductionContractFile.vue";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'deleted', 'submitted', 'revoked'])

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

const handleCompanyProfileChange = (profile: CompanyProfileDto) => {
  contractDetail.data.companyProfileId = profile.id;
  contractDetail.data.companyProfile = profile;
};

const handleReceivingFactoryChange = (factory: FactoryDto) => {
  contractDetail.data.receivingFactoryId = factory.id;
  contractDetail.data.receivingFactory = factory as any;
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

const handleSubmit = async () => {
  try {
    await notifier.messageConfirm('确认提交该加工合同吗？');
    contractDetail.startWriting();
    const submittedContract = await productionContractApi.submit(contractDetail.data!.id!);
    contractDetail.merge(submittedContract);
    contractDetail.endEdit();
    notifier.messageSuccess('加工合同提交成功');
    emits('submitted', submittedContract);
    emits('saved', submittedContract);
    await loadContract();
  } catch (e) {
    if (e !== 'cancel') {
      console.error('提交加工合同失败:', e);
      notifier.messageError('提交失败: ' + (e as Error).message);
    }
  } finally {
    contractDetail.finishWriting();
  }
};

const handleRevoke = async () => {
  try {
    await notifier.messageConfirm('确认撤销该加工合同吗？');
    contractDetail.startWriting();
    const revokedContract = await productionContractApi.revoke(contractDetail.data!.id!);
    contractDetail.merge(revokedContract);
    contractDetail.endEdit();
    notifier.messageSuccess('加工合同撤销成功');
    emits('revoked', revokedContract);
    emits('saved', revokedContract);
    await loadContract();
  } catch (e) {
    if (e !== 'cancel') {
      console.error('撤销加工合同失败:', e);
      notifier.messageError('撤销失败: ' + (e as Error).message);
    }
  } finally {
    contractDetail.finishWriting();
  }
};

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
