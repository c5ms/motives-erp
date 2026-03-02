<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady" use-scrollbar>
    <template #buttons>
      <el-button-group>
        <el-button v-if="CusExpDecService.canSubmit(detail.data!)" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSubmit()">提交</el-button>
        <el-button v-if="CusExpDecService.canRevoke(detail.data!)" :icon="Close" :loading="detail.isWriting" type="warning" @click="handleRevoke()">撤销</el-button>
        <el-button v-if="CusExpDecService.canDelete(detail.data!)" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
      </el-button-group>
    </template>
    <div class="space-y-1">
      <app-panel :icon="FileText" title="报关受理基本信息">
        <template #title>
          <span>报关受理</span>
          <span v-if="detail.data?.no" class="ml-2">{{ detail.data.no }}</span>
          <app-dict-render :dictionary="SysDictionary.CusExpDecStatus" :value="detail.data?.status" class="ml-2"/>
        </template>
        <template #buttons>
          <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSave()">保存</el-button>
          <el-button v-if="!detail.isEditing && CusExpDecService.canEdit(detail.data!)" :icon="Edit" :loading="detail.isWriting" type="primary" @click="detail.startEdit()">编辑</el-button>
          <el-button v-if="detail.isEditing" :icon="Back" :loading="detail.isWriting" type="primary" @click="handleCancelEdit()">取消</el-button>
        </template>

        <template #default>
          <el-form ref="decForm" :disabled="formDisabled" :model="detail.data" class="pr-24 grid grid-cols-4 " label-width="7em">
            <el-form-item label="报关受理编号" prop="no">
              {{ detail.data?.no ?? "-" }}
            </el-form-item>
            <el-form-item label="发票号汇总" prop="invoiceNos">
              {{ detail.data?.invoiceNos?.join?.("/") ?? "-" }}
            </el-form-item>
            <el-form-item label="往来帐户" prop="companyId">
              <company-select v-model="detail.data!.companyId" class="w-full" clearable placeholder="请选择往来帐户"/>
            </el-form-item>
            <el-form-item label="币种" prop="currency">
              <app-dict-select v-model="detail.data!.currency" :dictionary="bizDictionary.Currency" class="w-full" clearable placeholder="请选择币种"/>
            </el-form-item>
            <el-form-item label="汇率" prop="exchangeRate">
              <el-input v-model.number="detail.data!.exchangeRate" clearable placeholder="汇率" type="number"/>
            </el-form-item>
            <el-form-item label="总金额" prop="totalAmount">
              <el-input v-model.number="detail.data!.totalAmount" clearable placeholder="总金额" type="number"/>
            </el-form-item>

            <el-form-item class="col-span-4" label="备注" prop="remark">
              <el-input v-model="detail.data!.remark" :rows="1" clearable maxlength="1000"/>
            </el-form-item>

            <el-form-item class="col-span-4">
              <div class="grid grid-cols-5 text-center bg-blue-50 p-1 w-full">
                <el-statistic :value="detail.data?.totalQuantity" title="总数量"/>
                <el-statistic :value="detail.data?.totalGrossWeight" title="总毛重"/>
                <el-statistic :value="detail.data?.totalNetWeight" title="总净重"/>
                <el-statistic :value="detail.data?.totalBoxes" title="总箱数"/>
                <el-statistic :precision="2" :value="detail.data?.totalValue" title="总货值"/>
              </div>
            </el-form-item>
          </el-form>
        </template>
      </app-panel>

      <cus-exp-dec-requests :dec="detail.data!" @requests-changed="loadDetail"/>
      <cus-exp-dec-shipments :dec="detail.data!"/>
      <cus-exp-dec-fees :dec="detail.data!" @fees-changed="loadDetail"/>

      <el-tabs v-model="activeDocTab" type="border-card" class="mt-4">
        <el-tab-pane label="箱单" name="packing">
          <cus-exp-dec-packing-list v-if="detail.data" :dec="detail.data" @saved="(d) => detail.merge(d)"/>
        </el-tab-pane>
        <el-tab-pane label="发票" name="invoice">
          <cus-exp-dec-invoice v-if="detail.data" :dec="detail.data" @saved="(d) => detail.merge(d)"/>
        </el-tab-pane>
        <el-tab-pane label="合同" name="contract">
          <cus-exp-dec-contract v-if="detail.data" :dec="detail.data" @saved="(d) => detail.merge(d)"/>
        </el-tab-pane>
        <el-tab-pane label="报关单" name="customs">
          <cus-exp-dec-customs-form v-if="detail.data" :dec="detail.data" @saved="(d) => detail.merge(d)"/>
        </el-tab-pane>
      </el-tabs>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {computed, ref, useTemplateRef} from "vue";
import {Back, Check, Close, Delete, Edit, FileText} from "@icon-park/vue-next";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import AppPage from "@/framework/layout/AppPage.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import type {CusExpDecDto} from "@/application/model/dto/CusExpDecDto.ts"
import cusExpDecApi from "@/application/api/cusExpDecApi.ts";
import CusExpDecService from "@/application/service/CusExpDecService.ts";
import Notifier from "@/framework/util/Notifier.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import CusExpDecRequests from "@/application/view/domain/customs/CusExpDecRequests.vue";
import CusExpDecShipments from "@/application/view/domain/customs/CusExpDecShipments.vue";
import CusExpDecFees from "@/application/view/domain/customs/CusExpDecFees.vue";
import CusExpDecPackingList from "@/application/view/domain/customs/CusExpDecPackingList.vue";
import CusExpDecInvoice from "@/application/view/domain/customs/CusExpDecInvoice.vue";
import CusExpDecContract from "@/application/view/domain/customs/CusExpDecContract.vue";
import CusExpDecCustomsForm from "@/application/view/domain/customs/CusExpDecCustomsForm.vue";
import CompanySelect from "@/application/view/support/select/CompanySelect.vue";

const props = defineProps<{ id: number }>();
const emits = defineEmits<{ (e: "deleted"): void }>();

const activeDocTab = ref<string>("packing");
const detail = useDataDetail<CusExpDecDto>();
const decForm = useTemplateRef<FormInstance>("decForm");
const formDisabled = computed(() => !detail.isEditing);

const loadDetail = async () => {
  detail.startLoading();
  try {
    const data = await cusExpDecApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const handleCancelEdit = () => {
  detail.cancelEdit();
  get(decForm)?.clearValidate();
};

const handleSave = async () => {
  try {
    await get(decForm)?.validate();
    detail.startWriting();
    const saved = await cusExpDecApi.save(detail.data!);
    detail.merge(saved);
    detail.endEdit();
    get(decForm)?.clearValidate();
    Notifier.messageSuccess("已保存");
    await loadDetail();
  } catch (e) {
  } finally {
    detail.finishWriting();
  }
};

const handleSubmit = async () => {
  await Notifier.messageConfirm("提交后报关受理将生效，确定提交吗？");
  try {
    detail.startWriting();
    await cusExpDecApi.submit(props.id);
    Notifier.messageSuccess("已提交");
    await loadDetail();
  } catch (e) {
  } finally {
    detail.finishWriting();
  }
};

const handleRevoke = async () => {
  await Notifier.messageConfirm("确定要撤销该报关受理吗？");
  try {
    detail.startWriting();
    await cusExpDecApi.revoke(props.id);
    Notifier.messageSuccess("已撤销");
    await loadDetail();
  } catch (e) {
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  await Notifier.messageConfirm("确定要删除该报关受理吗？");
  try {
    detail.startWriting();
    await cusExpDecApi.delete(props.id);
    Notifier.messageSuccess("已删除");
    emits("deleted");
  } catch (e) {
  } finally {
    detail.finishWriting();
  }
};

loadDetail();
</script>
