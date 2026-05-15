<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">
    <hero-header :title="detail.data?.no">
      <template #meta>
        <div class="space-x-1">
          <span>{{ SysDictionary.DeliveryType.findLabel(detail.data?.deliveryType) }}</span>
          <span>·</span>
          <span>{{ SysDictionary.DeliveryTradeMode.findLabel(detail.data?.tradeMode) }}</span>
          <span>·</span>
          <span>{{ detail.data?.customerVo?.shortName ?? detail.data?.customerVo?.name ?? '-' }}</span>
          <span>·</span>
          <span>{{ SysDictionary.Incoterms.findLabel(detail.data?.incoterms) }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">{{ SysDictionary.DeliveryRequestStatus.findLabel(detail.data?.status) }}</hero-stat>
        <hero-stat label="物流状态">{{ SysDictionary.CompleteStatus.findLabel(detail.data?.deliveryStatus) }}</hero-stat>
        <hero-stat label="报关状态">{{ SysDictionary.CompleteStatus.findLabel(detail.data?.customsStatus) }}</hero-stat>
        <hero-stat label="总毛重">{{ detail.data?.totalGrossWeight ?? 0 }}</hero-stat>
        <hero-stat label="总净重">{{ detail.data?.totalNetWeight ?? 0 }}</hero-stat>
        <hero-stat label="总纸箱">{{ detail.data?.totalCarton ?? 0 }}</hero-stat>
        <hero-stat label="总体积">{{ detail.data?.totalVolume ?? 0 }}</hero-stat>
        <hero-stat label="总价值">{{ utils.formatter.money(detail.data?.totalValue, { currency: 'USD' }) ?? '-' }}</hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button :disabled="detail.isEditing || !canSubmit" :icon="Upload" :loading="isSubmitting" type="primary" @click="handleSubmit">提交</el-button>
        <el-button :disabled="detail.isEditing || !canRevoke" :icon="RefreshLeft" :loading="isRevoking" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button :disabled="!canDelete" :icon="Delete" :loading="isDeleting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>

    <div class="space-y-1">
      <app-panel :icon="Document" title="出运委托信息">
        <template #buttons>
          <el-button-group>
            <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSaveOrder">保存</el-button>
            <el-button v-if="!detail.isEditing || !canEdit" :icon="Edit" :loading="detail.isWriting" type="primary" @click="detail.startEdit()">编辑</el-button>
            <el-button v-if="detail.isEditing" :icon="Back" :loading="detail.isWriting" type="primary" @click="handleCancelEdit">取消</el-button>
          </el-button-group>
        </template>
        <div class="px-2 py-2">
          <el-form ref="requestFormRef" :disabled="formDisabled" :model="detail.data" class="grid grid-cols-4 pr-24" label-width="8em">
            <el-form-item label="发票号" prop="invoiceNo">
              <template v-if="detail.data?.deliveryType === 'MATERIAL'">
                <el-input v-model="detail.data!.invoiceNo" clearable maxlength="100"  />
              </template>
              <template v-else>
                <div>{{ invoiceNoDisplay }}</div>
              </template>
            </el-form-item>
            <el-form-item label="卖方" prop="sellerId">
              <span>{{ detail.data?.seller?.shortName }}</span>
            </el-form-item>
            <el-form-item label="买方" prop="buyerId">
              <span>{{ detail.data?.buyer?.shortName }}</span>
            </el-form-item>
            <el-form-item :rules="[{ required: true, message: '请选择运输方式' }]" label="运输方式" prop="transportType">
              <app-dict-select v-model="detail.data!.transportType" :dictionary="SysDictionary.TransportType"  />
            </el-form-item>
            <el-form-item label="船期" prop="shipDate">
              <el-date-picker v-model="detail.data!.shipDate" format="YYYY-MM-DD" type="date" value-format="YYYY-MM-DD" />
            </el-form-item>
            <el-form-item label="启运港" prop="portOfLoading">
              <app-dict-select v-model="detail.data!.portOfLoading" :dictionary="BizDictionary.Port" clearable  />
            </el-form-item>
            <el-form-item label="目的港" prop="portOfDestination">
              <app-dict-select v-model="detail.data!.portOfDestination" :dictionary="BizDictionary.Port" clearable  />
            </el-form-item>
            <el-form-item label="申报地海关" prop="customMaster">
              <app-dict-select v-model="detail.data!.customMaster" :dictionary="BizDictionary.Customs" clearable  />
            </el-form-item>
            <el-form-item label="进出境海关" prop="ieCustom">
              <app-dict-select v-model="detail.data!.ieCustom" :dictionary="BizDictionary.Customs" clearable  />
            </el-form-item>
            <el-form-item label="启运国/运抵国" prop="tradeCountry">
              <app-dict-select v-model="detail.data!.tradeCountry" :dictionary="BizDictionary.Country" clearable  />
            </el-form-item>
            <el-form-item label="经停港/指运港" prop="distinatePort">
              <app-dict-select v-model="detail.data!.distinatePort" :dictionary="BizDictionary.Port" clearable  />
            </el-form-item>
            <el-form-item label="入境/出境口岸" prop="entyPortCode">
              <app-dict-select v-model="detail.data!.entyPortCode" :dictionary="BizDictionary.Port" clearable  />
            </el-form-item>
            <el-form-item label="发货人" prop="shipper">
              <el-input v-model="detail.data!.shipper" clearable maxlength="100" />
            </el-form-item>
            <el-form-item label="收货人" prop="consignee">
              <el-input v-model="detail.data!.consignee" clearable maxlength="100" />
            </el-form-item>
            <el-form-item label="通知人" prop="notifier">
              <el-input v-model="detail.data!.notifier" clearable maxlength="100" />
            </el-form-item>
            <el-form-item label="装货联系人" prop="loadingContact">
              <el-input v-model="detail.data!.loadingContact" clearable maxlength="100" />
            </el-form-item>
            <el-form-item label="集装箱规格" prop="containerType">
              <el-input v-model="detail.data!.containerType" clearable maxlength="100" />
            </el-form-item>
            <el-form-item label="集装箱数量" prop="containerQuantity">
              <el-input v-model="detail.data!.containerQuantity" :controls="false" :min="0" type="number" />
            </el-form-item>
            <el-form-item label="装箱方式" prop="packingDescription">
              <el-input v-model="detail.data!.packingDescription" clearable maxlength="100" />
            </el-form-item>
            <el-form-item label="装箱顺序" prop="packingSequence">
              <el-input v-model="detail.data!.packingSequence" :controls="false" :min="0" type="number" />
            </el-form-item>
            <el-form-item label="订舱箱型" prop="containerMode">
              <el-select v-model="detail.data!.containerMode" clearable placeholder="请选择" class="w-full">
                <el-option label="拼箱" value="LCL" />
                <el-option label="整箱" value="FCL" />
              </el-select>
            </el-form-item>
            <el-form-item label="预排箱号" prop="prePackingNo">
              <el-input v-model="detail.data!.prePackingNo" clearable maxlength="100" />
            </el-form-item>
            <el-form-item label="实际箱号" prop="actualPackingNo">
              <el-input v-model="detail.data!.actualPackingNo" clearable maxlength="100" />
            </el-form-item>
            <el-form-item class="col-span-4" label="备注" prop="remark">
              <el-input v-model="detail.data!.remark" :rows="2" type="textarea" />
            </el-form-item>

            <!--            <div class="col-span-4">
                          <el-divider>汇总</el-divider>
                          <div class="grid grid-cols-6">
                            <el-form-item label="总毛重" prop="totalGrossWeight">
                              <el-input type="number" v-model="detail.data!.totalGrossWeight" :controls="false" :min="0" :precision="3"/>
                            </el-form-item>
                            <el-form-item label="总净重" prop="totalNetWeight">
                              <el-input type="number" v-model="detail.data!.totalNetWeight" :controls="false" :min="0" :precision="3"/>
                            </el-form-item>
                            <el-form-item label="总纸箱" prop="totalCarton">
                              <el-input type="number" v-model="detail.data!.totalCarton" :controls="false" :min="0"/>
                            </el-form-item>
                            <el-form-item label="总体积" prop="totalVolume">
                              <el-input type="number" v-model="detail.data!.totalVolume" :controls="false" :min="0" :precision="3"/>
                            </el-form-item>
                            <el-form-item label="总价值" prop="totalValue">
                              <el-input type="number" v-model="detail.data!.totalValue" :controls="false" :min="0" :precision="2" readonly/>
                            </el-form-item>
                          </div>
                        </div>-->
          </el-form>
        </div>
      </app-panel>

      <delivery-request-bulks v-if="detail.data?.id && detail.data?.deliveryType === 'BULK'" :can-edit="canEdit" :request-id="detail.data.id" @updated="dto => detail.merge(dto)" />
      <delivery-request-materials v-if="detail.data?.id && detail.data?.deliveryType === 'MATERIAL'" :can-edit="canEdit" :request-id="detail.data.id" @updated="dto => detail.merge(dto)" />
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, useTemplateRef } from 'vue';
import { Back, Check, Delete, Document, Edit, RefreshLeft, Upload } from '@element-plus/icons-vue';
import { get } from '@vueuse/core';
import type { FormInstance } from 'element-plus';
import HeroStat from '@/application/view/common/HeroStat.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import deliveryRequestApi from '@/application/api/deliveryRequestApi.ts';
import type { DeliveryRequestDto } from '@/application/model/dto/DeliveryRequestDto';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import notifier from '@/framework/util/Notifier.ts';
import DeliveryRequestService from '@/application/service/DeliveryRequestService.ts';
import DeliveryRequestBulks from '@/application/view/domain/delivery/DeliveryRequestBulks.vue';
import DeliveryRequestMaterials from '@/application/view/domain/delivery/DeliveryRequestMaterials.vue';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import utils from '@/framework/util/Utils.ts';
import AppPage from '@/framework/layout/AppPage.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';

const props = defineProps<{ id: number }>();
const emits = defineEmits<{ (e: 'deleted'): void; (e: 'back'): void }>();

const detail = useDataDetail<DeliveryRequestDto>();
const requestFormRef = useTemplateRef<FormInstance>('requestFormRef');
const isSubmitting = ref(false);
const isRevoking = ref(false);
const isDeleting = ref(false);

const formDisabled = computed(() => !detail.isEditing);

/** 发票号展示：大货为只读（后端已汇总为单字符串），物料为可编辑由表单项直接绑定 */
const invoiceNoDisplay = computed(() => detail.data?.invoiceNo ?? '-');

const canEdit = computed(() => DeliveryRequestService.canEdit(detail.data));
const canDelete = computed(() => DeliveryRequestService.canDelete(detail.data));
const canSubmit = computed(() => DeliveryRequestService.canSubmit(detail.data));
const canRevoke = computed(() => DeliveryRequestService.canRevoke(detail.data));

async function load() {
  if (!props.id) return;
  try {
    detail.startLoading();
    const data = await deliveryRequestApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
}

function handleBack() {
  emits('back');
}

function handleCancelEdit() {
  detail.cancelEdit();
  get(requestFormRef)?.clearValidate();
}

async function handleSaveOrder() {
  try {
    await get(requestFormRef)?.validate();
    detail.startWriting();
    const dto = { ...detail.data };
    delete (dto as Record<string, unknown>).bulks;
    const saved = await deliveryRequestApi.save(dto);
    detail.merge(saved);
    detail.endEdit();
    get(requestFormRef)?.clearValidate();
    notifier.messageSuccess('已保存');
  } finally {
    detail.finishWriting();
  }
}

async function handleSubmit() {
  if (!props.id || !DeliveryRequestService.canSubmit(detail.data)) return;
  try {
    await notifier.messageConfirm('确认提交该出运委托？提交后将变为待受理状态。');
    isSubmitting.value = true;
    const saved = await deliveryRequestApi.submit(props.id);
    detail.merge(saved);
    notifier.messageSuccess('已提交');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '提交失败');
  } finally {
    isSubmitting.value = false;
  }
}

async function handleRevoke() {
  if (!props.id || !DeliveryRequestService.canRevoke(detail.data)) return;
  try {
    await notifier.messageConfirm('确认撤销该出运委托？撤销后变为草稿可继续编辑。');
    isRevoking.value = true;
    const saved = await deliveryRequestApi.revoke(props.id);
    detail.merge(saved);
    notifier.messageSuccess('已撤销');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '撤销失败');
  } finally {
    isRevoking.value = false;
  }
}

async function handleDelete() {
  if (!props.id || !DeliveryRequestService.canDelete(detail.data)) return;
  try {
    await notifier.messageConfirm('确认删除该出运委托？删除后不可恢复。');
    isDeleting.value = true;
    await deliveryRequestApi.delete(props.id);
    notifier.messageSuccess('已删除');
    emits('deleted');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '删除失败');
  } finally {
    isDeleting.value = false;
  }
}

onMounted(load);
</script>
