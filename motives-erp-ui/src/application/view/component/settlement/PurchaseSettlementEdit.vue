<template>
  <app-page :is-loading="purchaseSettlementDetail.isLoading" use-scroll>
    <div class="space-y-1" v-if="purchaseSettlementDetail.isReady">
      <app-panel title="结算信息" :icon="FileText" :is-loading="purchaseSettlementDetail.isLoading">
        <template #title>
          <span>采购结算</span>
          <app-dict-render class="ml-2" :dictionary="SysDictionary.SettlementStatus" :value="purchaseSettlementDetail.data!.status"/>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button type="success" :icon="Check" @click="handleSaveSettlement()" v-if="purchaseSettlementDetail.isEditing" :loading="purchaseSettlementDetail.isWriting">保存</el-button>
            <el-button type="primary" :icon="Edit" @click="purchaseSettlementDetail.startEdit()" v-if="!purchaseSettlementDetail.isEditing" :loading="purchaseSettlementDetail.isWriting">编辑</el-button>
            <el-button type="primary" :icon="Back" @click="purchaseSettlementDetail.cancelEdit()" v-if="purchaseSettlementDetail.isEditing" :loading="purchaseSettlementDetail.isWriting">取消</el-button>
          </el-button-group>
        </template>
        <div v-if="purchaseSettlementDetail.isReady">
          <el-form ref="purchaseSettlementForm" :model="purchaseSettlementDetail.data" label-width="12em" class="pr-24">
            <div class="grid grid-cols-3">
              <el-form-item label="采购单ID" prop="purchaseOrderId">
                <el-input-number v-model="purchaseSettlementDetail.data.purchaseOrderId" :controls="false" :min="0" clearable placeholder="采购单ID" style="width: 100%" v-if="purchaseSettlementDetail.isEditing"/>
                <span v-if="!purchaseSettlementDetail.isEditing">{{ purchaseSettlementDetail.data.purchaseOrderId || '-' }}</span>
              </el-form-item>
              <el-form-item label="结算类型" prop="type">
                <app-dict-select v-model="purchaseSettlementDetail.data.type" :dictionary="SysDictionary.PurchaseSettlementBizType" placeholder="请选择" clearable v-if="purchaseSettlementDetail.isEditing"/>
                <app-dict-render v-if="!purchaseSettlementDetail.isEditing" :dictionary="SysDictionary.PurchaseSettlementBizType" :value="purchaseSettlementDetail.data.type"/>
              </el-form-item>
              <el-form-item label="结算状态" prop="status">
                <app-dict-select v-model="purchaseSettlementDetail.data.status" :dictionary="SysDictionary.SettlementStatus" placeholder="请选择" clearable v-if="purchaseSettlementDetail.isEditing"/>
                <app-dict-render v-if="!purchaseSettlementDetail.isEditing" :dictionary="SysDictionary.SettlementStatus" :value="purchaseSettlementDetail.data.status"/>
              </el-form-item>
              <el-form-item label="付款币种" prop="currency">
                <app-dict-select v-model="purchaseSettlementDetail.data.currency" :dictionary="bizDictionary.Currency" placeholder="全部" clearable v-if="purchaseSettlementDetail.isEditing"/>
                <app-dict-render v-if="!purchaseSettlementDetail.isEditing" :dictionary="bizDictionary.Currency" :value="purchaseSettlementDetail.data.currency"/>
              </el-form-item>
              <el-form-item label="结汇方式" prop="paymentMethod">
                <app-dict-select v-model="purchaseSettlementDetail.data.paymentMethod" :dictionary="bizDictionary.PaymentMethod" placeholder="全部" clearable v-if="purchaseSettlementDetail.isEditing"/>
                <app-dict-render v-if="!purchaseSettlementDetail.isEditing" :dictionary="bizDictionary.PaymentMethod" :value="purchaseSettlementDetail.data.paymentMethod"/>
              </el-form-item>
              <el-form-item label="合同金额" prop="contractAmount">
                <el-input-number align="left" v-model="purchaseSettlementDetail.data.contractAmount" :precision="2" :step="1" :controls="false" :min="0" placeholder="合同金额" style="width: 100%" v-if="purchaseSettlementDetail.isEditing"/>
                <span v-if="!purchaseSettlementDetail.isEditing">{{ purchaseSettlementDetail.data.contractAmount || '-' }}</span>
              </el-form-item>
              <el-form-item label="结算金额" prop="totalAmount">
                <el-input-number align="left" v-model="purchaseSettlementDetail.data.totalAmount" :precision="2" :step="1" :controls="false" :min="0" placeholder="结算金额" style="width: 100%" v-if="purchaseSettlementDetail.isEditing"/>
                <span v-if="!purchaseSettlementDetail.isEditing">{{ purchaseSettlementDetail.data.totalAmount || '-' }}</span>
              </el-form-item>
              <el-form-item label="扣款金额" prop="deductionAmount">
                <el-input-number align="left" v-model="purchaseSettlementDetail.data.deductionAmount" :precision="2" :step="1" :controls="false" :min="0" placeholder="扣款金额" style="width: 100%" v-if="purchaseSettlementDetail.isEditing"/>
                <span v-if="!purchaseSettlementDetail.isEditing">{{ purchaseSettlementDetail.data.deductionAmount || '-' }}</span>
              </el-form-item>
              <el-form-item label="补款金额" prop="additionAmount">
                <el-input-number align="left" v-model="purchaseSettlementDetail.data.additionAmount" :precision="2" :step="1" :controls="false" :min="0" placeholder="补款金额" style="width: 100%" v-if="purchaseSettlementDetail.isEditing"/>
                <span v-if="!purchaseSettlementDetail.isEditing">{{ purchaseSettlementDetail.data.additionAmount || '-' }}</span>
              </el-form-item>
              <el-form-item label="应付金额" prop="payableAmount">
                <el-input-number align="left" v-model="purchaseSettlementDetail.data.payableAmount" :precision="2" :step="1" :controls="false" :min="0" placeholder="应付金额" style="width: 100%" v-if="purchaseSettlementDetail.isEditing"/>
                <span v-if="!purchaseSettlementDetail.isEditing">{{ purchaseSettlementDetail.data.payableAmount || '-' }}</span>
              </el-form-item>
              <el-form-item label="已付金额" prop="paidAmount">
                <el-input-number align="left" v-model="purchaseSettlementDetail.data.paidAmount" :precision="2" :step="1" :controls="false" :min="0" placeholder="已付金额" style="width: 100%" v-if="purchaseSettlementDetail.isEditing"/>
                <span v-if="!purchaseSettlementDetail.isEditing">{{ purchaseSettlementDetail.data.paidAmount || '-' }}</span>
              </el-form-item>
              <el-form-item label="未付金额" prop="unpaidAmount">
                <el-input-number align="left" v-model="purchaseSettlementDetail.data.unpaidAmount" :precision="2" :step="1" :controls="false" :min="0" placeholder="未付金额" style="width: 100%" v-if="purchaseSettlementDetail.isEditing"/>
                <span v-if="!purchaseSettlementDetail.isEditing">{{ purchaseSettlementDetail.data.unpaidAmount || '-' }}</span>
              </el-form-item>
              <el-form-item label="结算中金额" prop="pendingAmount">
                <el-input-number align="left" v-model="purchaseSettlementDetail.data.pendingAmount" :precision="2" :step="1" :controls="false" :min="0" placeholder="结算中金额" style="width: 100%" v-if="purchaseSettlementDetail.isEditing"/>
                <span v-if="!purchaseSettlementDetail.isEditing">{{ purchaseSettlementDetail.data.pendingAmount || '-' }}</span>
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
import type PurchaseSettlementDto from "@/application/model/dto/PurchaseSettlementDto";
import purchaseSettlementApi from "@/application/api/purchaseSettlementApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {Back, Check, Edit, FileText} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import useDataDetail from "@/framework/util/useDataDetail.ts";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved'])

const purchaseSettlementDetail = useDataDetail<PurchaseSettlementDto>()
const purchaseSettlementForm = useTemplateRef<FormInstance>('purchaseSettlementForm')

const loadPurchaseSettlement = async () => {
  try {
    purchaseSettlementDetail.startLoading();
    const purchaseSettlement = await purchaseSettlementApi.getById(props.id);
    purchaseSettlementDetail.load(purchaseSettlement)
  } catch (error) {
    console.error('加载采购结算失败:', error);
    Notifier.messageError('加载采购结算失败');
  } finally {
    purchaseSettlementDetail.finishLoading();
  }
};

const handleSaveSettlement = async () => {
  try {
    await get(purchaseSettlementForm)?.validate();
    purchaseSettlementDetail.startWriting();
    const savedPurchaseSettlement = await purchaseSettlementApi.save(purchaseSettlementDetail.data);
    purchaseSettlementDetail.merge(savedPurchaseSettlement);
    purchaseSettlementDetail.endEdit()
    Notifier.messageSuccess("结算信息已保存");
    emits('saved');
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存结算失败:', e);
      Notifier.messageError("保存失败: " + (e as Error).message);
    }
  } finally {
    purchaseSettlementDetail.finishWriting();
  }
}

loadPurchaseSettlement()
</script>

