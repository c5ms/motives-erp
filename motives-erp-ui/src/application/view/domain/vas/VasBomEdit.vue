<template>
  <app-page :is-ready="detail.isReady" use-scrollbar>
    <template #buttons>
      <el-button-group>
        <el-button :disabled="!detail.data?.$action?.submit" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSubmit()">提交</el-button>
        <el-button :disabled="!detail.data?.$action?.delete" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
      </el-button-group>
    </template>
    <hero-header :title="detail.data?.no ?? 'VAS物料清单'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data?.customer?.shortName }}</span>
          <span>·</span>
          <span>{{ detail.data?.style?.styleNo }}</span>
          <span>·</span>
          <span>{{ detail.data?.style?.styleName }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态"><app-dict-render :dictionary="SysDictionary.VasBomStatus" :value="detail.data?.status" text /></hero-stat>
        <hero-stat label="物料需求">
          <app-tag v-if="detail.data?.mrpDirty" type="warning" text>需重新计算</app-tag>
          <app-tag v-else type="success" text>已计算</app-tag>
        </hero-stat>
      </template>
    </hero-header>

    <div class="space-y-1">
      <app-panel :icon="InfoFilled" title="基本信息">
        <template #buttons>
          <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSave()">保存</el-button>
          <el-button v-if="!detail.isEditing && detail.data?.$action?.edit" :icon="Edit" :loading="detail.isWriting" type="primary" @click="detail.startEdit()">修改</el-button>
          <el-button v-if="detail.isEditing" :icon="CircleClose" :loading="detail.isWriting" type="primary" @click="detail.cancelEdit()">取消</el-button>
        </template>
        <el-form ref="formRef" :disabled="!detail.isEditing" :model="detail.data" class="pr-8" label-width="8em">
          <el-form-item label="SKU维度">
            <el-checkbox v-model="detail.data!.configByOrder" :disabled="(detail.data?.items?.length || 0) > 0">按订单</el-checkbox>
            <el-checkbox v-model="detail.data!.configByColor" :disabled="(detail.data?.items?.length || 0) > 0">按颜色</el-checkbox>
            <el-checkbox v-model="detail.data!.configBySize" :disabled="(detail.data?.items?.length || 0) > 0">按尺码</el-checkbox>
            <div v-if="detail.data?.items?.length" class="text-amber-600 pl-2">已有物料配置，无法修改SKU维度</div>
          </el-form-item>
          <el-form-item label="备注" prop="remark"><el-input v-model.trim="detail.data!.remark" :rows="3" clearable maxlength="500" type="textarea" /></el-form-item>
        </el-form>
      </app-panel>

      <vas-bom-orders v-if="detail.data?.id" :vas-bom="detail.data!" @orders-changed="loadDetail" />
      <vas-bom-sku-list v-if="detail.data?.id" :vas-bom="detail.data!" @saved="handleSkuSaved" />
      <vas-bom-material-requests v-if="detail.data?.id" :vas-bom="detail.data!" @calculated="handleMrpCalculated" />
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { useTemplateRef, watch } from 'vue';
import { Check, CircleClose, Delete, Edit, InfoFilled } from '@element-plus/icons-vue';
import AppPage from '@/framework/layout/AppPage.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import type { VasBomDto } from '@/application/model/dto/VasBomDto';
import vasBomApi from '@/application/api/vasBomApi.ts';
import Notifier from '@/framework/util/Notifier.ts';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import AppTag from '@/framework/component/AppTag.vue';
import type { FormInstance } from 'element-plus';
import { get } from '@vueuse/core';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import VasBomOrders from '@/application/view/domain/vas/VasBomOrders.vue';
import VasBomSkuList from '@/application/view/domain/vas/VasBomSkuList.vue';
import VasBomMaterialRequests from '@/application/view/domain/vas/VasBomMaterialRequests.vue';

const props = defineProps<{ id: number }>();
const emits = defineEmits(['deleted']);

const detail = useDataDetail<VasBomDto>();
const formRef = useTemplateRef<FormInstance>('formRef');

const loadDetail = async () => {
  try {
    detail.startLoading();
    const data = await vasBomApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const handleSave = async () => {
  try {
    await get(formRef)?.validate();
    detail.startWriting();
    const saved = await vasBomApi.update(detail.data!);
    detail.load(saved);
    detail.endEdit();
    Notifier.messageSuccess('已保存');
  } catch (e) {
    if (e !== 'cancel') {
      Notifier.messageError('保存失败: ' + (e as Error).message);
    }
  } finally {
    detail.finishWriting();
  }
};

const handleSubmit = async () => {
  try {
    await Notifier.messageConfirm('确认提交该VAS清单吗？提交后将不可修改物料行。');
    detail.startWriting();
    const resp = await vasBomApi.submit(detail.data!.id!);
    detail.merge(resp);
    detail.endEdit();
    Notifier.messageSuccess('已提交');
    await loadDetail();
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await Notifier.messageConfirm('确认删除该VAS清单吗？');
    detail.startWriting();
    await vasBomApi.delete(detail.data!.id!);
    Notifier.messageSuccess('已删除');
    emits('deleted');
  } finally {
    detail.finishWriting();
  }
};

const handleSkuSaved = (vasBom: VasBomDto) => {
  detail.merge(vasBom);
};

const handleMrpCalculated = (vasBom: VasBomDto) => {
  detail.merge(vasBom);
};

watch(() => props.id, loadDetail, { immediate: true });
</script>
