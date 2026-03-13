<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady" use-scrollbar>
    <hero-header :title="detail.data!.no ?? '新建物料采购单'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data!.customer?.shortName ?? '-' }}</span>
          <span>·</span>
          <span>{{ detail.data!.style?.styleNo ?? '-' }}</span>
          <span>·</span>
          <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="detail.data!.category" text/>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.MaterialPurchaseOrderStatus" :value="detail.data!.status" text/>
        </hero-stat>
        <hero-stat label="采购目的">
          <app-dict-render :dictionary="SysDictionary.MaterialPurchaseOrderPurpose" :value="detail.data!.purpose" text/>
        </hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button v-if="MaterialPurchaseOrderService.canSubmit(detail.data!)" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSubmit()">提交</el-button>
        <el-button v-if="MaterialPurchaseOrderService.canRevoke(detail.data!)" :icon="Close" :loading="detail.isWriting" type="warning" @click="handleRevoke()">撤销</el-button>
        <el-button v-if="MaterialPurchaseOrderService.canDelete(detail.data!)" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
      </el-button-group>
    </template>

    <div class="space-y-1">
      <div class="flex gap-1 mt-1">
        <app-panel :icon="InfoFilled" title="款式" class="w-55">
          <template #buttons>
            <el-button-group>
              <el-button v-if="detail.isEditing" :icon="Refresh" :loading="detail.isWriting" link @click="showChangeStyleDialog = true">变更</el-button>
            </el-button-group>
          </template>
          <style-card :style="detail.data?.style"/>
        </app-panel>

        <app-panel :icon="Odometer" title="采购单信息" class="grow">
          <template #buttons>
            <el-button-group>
              <el-button v-if="detail.isEditing" :icon="Document" :loading="detail.isWriting" type="success" @click="handleSave()">保存</el-button>
              <el-button v-if="!detail.isEditing && MaterialPurchaseOrderService.canEdit(detail.data!)" :icon="Edit" :loading="detail.isWriting" type="primary" @click="detail.startEdit()">修改</el-button>
              <el-button v-if="detail.isEditing" :icon="CircleClose" :loading="detail.isWriting" type="primary" @click="detail.cancelEdit()">取消</el-button>
            </el-button-group>
          </template>
          <div v-if="detail.isReady">
            <el-form
              ref="formRef"
              :model="detail.data"
              :disabled="!detail.isEditing"
              class="pr-8"
              label-width="8em"
            >
              <div class="grid grid-cols-4 gap-x-12">
                <el-form-item label="采购单号" prop="no">
                  <span>{{ detail.data.no || '-' }}</span>
                </el-form-item>
                <el-form-item label="客户" prop="customerId">
                  <template v-if="detail.isEditing">
                    <customer-select-v2
                      v-model="detail.data.customerId"
                      class="w-full"
                      placeholder="请选择客户"
                      @select="customer => { detail.data.customer = customer! }"
                    />
                  </template>
                  <template v-else>
                    <span>{{ detail.data.customer?.shortName ?? detail.data.customer?.name ?? '-' }}</span>
                  </template>
                </el-form-item>
                <el-form-item label="款名" prop="styleId">
                  <template v-if="detail.isEditing">
                    <style-select-v2
                      v-model="detail.data.styleId"
                      class="w-full"
                      clearable
                      placeholder="请选择款式"
                    />
                  </template>
                  <template v-else>
                    <span>{{ detail.data.style?.styleName || '-' }}</span>
                  </template>
                </el-form-item>
                <el-form-item label="款号">
                  <span>{{ detail.data.style?.styleNo || '-' }}</span>
                </el-form-item>
                <el-form-item label="物料类型" prop="category">
                  <template v-if="detail.isEditing">
                    <app-dict-select
                      v-model="detail.data.category"
                      :dictionary="SysDictionary.MaterialCategory"
                      clearable
                      placeholder="请选择物料类型"
                    />
                  </template>
                  <template v-else>
                    <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="detail.data.category"/>
                  </template>
                </el-form-item>
                <el-form-item label="采购目的" prop="purpose">
                  <template v-if="detail.isEditing">
                    <app-dict-select
                      v-model="detail.data.purpose"
                      :dictionary="SysDictionary.MaterialPurchaseOrderPurpose"
                      clearable
                      placeholder="请选择采购目的"
                    />
                  </template>
                  <template v-else>
                    <app-dict-render :dictionary="SysDictionary.MaterialPurchaseOrderPurpose" :value="detail.data.purpose"/>
                  </template>
                </el-form-item>
                <el-form-item label="计划排产工厂" prop="planFactoryId">
                  <template v-if="detail.isEditing">
                    <factory-select-v2
                      v-model="detail.data.planFactoryId"
                      clearable
                      placeholder="请选择计划排产工厂"
                    />
                  </template>
                  <template v-else>
                    <span>{{ detail.data.planFactory?.shortName ?? detail.data.planFactory?.name ?? '-' }}</span>
                  </template>
                </el-form-item>
                <el-form-item label="计划加贸手册" prop="planEmlHeadId">
                  <template v-if="detail.isEditing">
                    <sas-npts-eml-selector
                      v-model="detail.data.planEmlHeadId"
                      clearable
                      placeholder="请选择计划加贸手册"
                    />
                  </template>
                  <template v-else>
                    <span>{{ detail.data.planEmlHead?.emlNo ?? '-' }}</span>
                  </template>
                </el-form-item>
              </div>
              <el-form-item class="col-span-4" label="备注" prop="remark">
                <template v-if="detail.isEditing">
                  <el-input
                    v-model.trim="detail.data.remark"
                    :rows="3"
                    clearable
                    maxlength="500"
                    type="textarea"
                  />
                </template>
                <template v-else>
                  <span>{{ detail.data.remark || '-' }}</span>
                </template>
              </el-form-item>
            </el-form>
          </div>
        </app-panel>
      </div>

      <material-purchase-order-items :order="detail.data!" @saved="loadDetail()"/>
    </div>

    <style-select-window v-model="showChangeStyleDialog" @change="handleStyleChange"/>
  </app-page>
</template>

<script lang="ts" setup>
import {ref, useTemplateRef} from "vue";
import {Check, CircleClose, Close, Delete, Document, Edit, InfoFilled, Odometer, Refresh} from "@element-plus/icons-vue";
import AppPage from "@/framework/layout/AppPage.vue";
import type {MaterialPurchaseOrderDto} from "@/application/model/dto/MaterialPurchaseOrderDto"
import materialPurchaseOrderApi from "@/application/api/materialPurchaseOrderApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import MaterialPurchaseOrderService from "@/application/service/MaterialPurchaseOrderService.ts";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import MaterialPurchaseOrderItems from "@/application/view/domain/material/MaterialPurchaseOrderItems.vue";
import StyleSelectV2 from "@/application/view/support/select/StyleSelectV2.vue";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";
import MaterialPurchaseOrderStatus from "@/application/model/enums/MaterialPurchaseOrderStatus.ts";
import StyleSelectWindow from "@/application/view/support/select/StyleSelectWindow.vue";
import StyleCard from "@/application/view/domain/style/StyleCard.vue";
import type {StyleDto} from "@/application/model/dto/StyleDto";
import HeroHeader from "@/application/view/common/HeroHeader.vue";
import HeroStat from "@/application/view/common/HeroStat.vue";
import FactorySelectV2 from "@/application/view/support/select/FactorySelectV2.vue";
import SasNptsEmlSelector from "@/application/view/support/select/SasNptsEmlSelector.vue";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['deleted'])

const detail = useDataDetail<MaterialPurchaseOrderDto>()
const formRef = useTemplateRef<FormInstance>('formRef')
const showChangeStyleDialog = ref(false)

const isCreateMode = props.id === -1;

const loadDetail = async () => {
  try {
    detail.startLoading();
    if (isCreateMode) {
      detail.load({
        status: MaterialPurchaseOrderStatus.DRAFT.name,
        items: [],
        purpose: 'PREPARE_FOR_CUSTOMER'
      } as MaterialPurchaseOrderDto);
      detail.startEdit();
    } else {
      const data = await materialPurchaseOrderApi.getById(props.id);
      detail.load(data);
    }
  } finally {
    detail.finishLoading();
  }
};

const handleSave = async () => {
  try {
    await get(formRef)?.validate();
    detail.startWriting();
    const saved = await materialPurchaseOrderApi.save(detail.data);
    detail.merge(saved);
    detail.endEdit();
    Notifier.messageSuccess("物料采购单信息已保存");
    await loadDetail();
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存物料采购单失败:', e);
      Notifier.messageError("保存失败：" + (e as Error).message);
    }
  } finally {
    detail.finishWriting();
  }
}

const handleSubmit = async () => {
  try {
    await Notifier.messageConfirm('确认提交该物料采购单吗？');
    detail.startWriting();
    const resp = await materialPurchaseOrderApi.submit(detail.data!.id!);
    detail.merge(resp);
    detail.endEdit();
    Notifier.messageSuccess('物料采购单提交成功');
    await loadDetail();
  } finally {
    detail.finishWriting();
  }
};

const handleRevoke = async () => {
  try {
    await Notifier.messageConfirm('确认撤销该物料采购单吗？');
    detail.startWriting();
    const resp = await materialPurchaseOrderApi.revoke(detail.data!.id!);
    detail.merge(resp);
    detail.endEdit();
    Notifier.messageSuccess('物料采购单已撤销');
    await loadDetail();
  } catch (error) {
    console.error('撤销物料采购单失败:', error);
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await Notifier.messageConfirm('确认删除该物料采购单吗？');
    detail.startWriting();
    await materialPurchaseOrderApi.delete(detail.data!.id!);
    Notifier.messageSuccess('物料采购单删除成功');
    emits('deleted');
  } catch (error) {
    console.error('删除物料采购单失败:', error);
  } finally {
    detail.finishWriting();
  }
};

const handleStyleChange = (newStyle: StyleDto | null) => {
  if (newStyle) {
    detail.data.style = newStyle;
    detail.data.styleId = newStyle.id;
    Notifier.messageSuccess('款式已变更');
  }
};

loadDetail()
</script>
