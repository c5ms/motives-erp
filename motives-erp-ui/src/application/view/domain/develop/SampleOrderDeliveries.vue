<template>
  <app-panel :icon="Position" title="交付记录">
    <template #buttons>
      <el-button :icon="Plus" :loading="loading.isLoading" type="primary" @click="handleAddDelivery">新增交付</el-button>
    </template>
    <div class="space-y-1">
      <el-empty v-if="deliveries.length === 0" description="暂无交付记录" />
      <app-panel v-for="d in deliveries" v-else :key="d.id" :allow-collapse="true">
        <template #title>
          <span class="text-sm font-medium">{{ d.deliveryDate ?? '-' }} · {{ d.quantity ?? 0 }}件</span>
          <app-dict-render :dictionary="SysDictionary.SampleOrderDeliveryStatus" :value="d.status" class="ml-2" />
        </template>
        <template #buttons>
          <template v-if="SampleOrderDeliveryService.canEdit(d)">
            <template v-if="!SampleOrderDeliveryService.isEditing(d, editingDeliveryId)">
              <el-button :icon="Edit" type="primary" @click.stop="editingDeliveryId = d.id!">编辑</el-button>
              <el-button :icon="Check" :loading="writingId === d.id" type="primary" @click.stop="handleSubmit(d)">提交</el-button>
              <el-button :icon="Delete" :loading="writingId === d.id" type="danger" @click.stop="handleDelete(d)">删除</el-button>
            </template>
            <template v-else>
              <el-button :icon="Check" :loading="writingId === d.id" type="success" @click.stop="handleSave(d)">保存</el-button>
              <el-button :icon="Back" @click.stop="editingDeliveryId = null">取消</el-button>
            </template>
          </template>
          <el-button v-else-if="SampleOrderDeliveryService.canRevoke(d)" :icon="Back" :loading="writingId === d.id" type="warning" @click.stop="handleRevoke(d)">撤销</el-button>
        </template>
        <el-form class="grid grid-cols-3" label-width="6em">
          <el-form-item label="交付日期" label-width="6em">
            <el-date-picker v-model="d.deliveryDate" :disabled="!isEditing(d)" :format="SystemConsts.format_date" :value-format="SystemConsts.format_date" clearable placeholder="选择日期" type="date" />
          </el-form-item>
          <el-form-item class="col-span-2" label="快递单号" label-width="6em">
            <el-input v-model="d.expressNo" :disabled="!isEditing(d)" clearable placeholder="请输入快递单号" />
          </el-form-item>
          <el-form-item label="数量" label-width="6em">
            <el-input v-model="d.quantity" :disabled="!isEditing(d)" type="number" />
          </el-form-item>
          <el-form-item class="col-span-2" label="备注" label-width="6em">
            <el-input v-model="d.remark" :disabled="!isEditing(d)" :rows="2" clearable type="textarea" />
          </el-form-item>
        </el-form>
      </app-panel>
    </div>
  </app-panel>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { Back, Check, Delete, Edit, Plus, Position } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import sampleOrderApi from '@/application/api/sampleOrderApi.ts';
import type { SampleOrderDto } from '@/application/model/dto/SampleOrderDto';
import type { SampleOrderDeliveryDto } from '@/application/model/dto/SampleOrderDeliveryDto';
import Notifier from '@/framework/util/Notifier.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import SampleOrderDeliveryService from '@/application/service/SampleOrderDeliveryService.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import AppDictRender from '@/framework/component/AppDictRender.vue';

const props = defineProps<{ sampleOrder: SampleOrderDto }>();

const loading = useLoading();
const writingId = ref<number | null>(null);
const editingDeliveryId = ref<number | null>(null);
const deliveries = ref<SampleOrderDeliveryDto[]>([]);

const emits = defineEmits(['saved']);

const isEditing = (d: SampleOrderDeliveryDto) => SampleOrderDeliveryService.isEditing(d, editingDeliveryId.value);

const load = async () => {
  if (!props.sampleOrder?.id) return;
  loading.startLoading();
  try {
    deliveries.value = await sampleOrderApi.listDeliveries(props.sampleOrder.id);
  } finally {
    loading.finishLoading();
  }
};

watch(() => props.sampleOrder?.id, load, { immediate: true });

const handleAddDelivery = async () => {
  if (!props.sampleOrder?.id) return;
  try {
    loading.startLoading();
    const created = await sampleOrderApi.createDelivery(props.sampleOrder.id);
    deliveries.value = [created, ...deliveries.value];
    Notifier.messageSuccess('已新增交付记录');
  } catch (e) {
    Notifier.messageError('新增失败: ' + (e as Error).message);
  } finally {
    loading.finishLoading();
  }
};

const handleSave = async (d: SampleOrderDeliveryDto) => {
  if (!d.id) return;
  try {
    writingId.value = d.id;
    await sampleOrderApi.saveDelivery(d);
    editingDeliveryId.value = null;
    Notifier.messageSuccess('已保存');
    await load();
  } catch (e) {
    Notifier.messageError('保存失败: ' + (e as Error).message);
  } finally {
    writingId.value = null;
  }
};

const handleSubmit = async (d: SampleOrderDeliveryDto) => {
  if (!d.id) return;
  await Notifier.messageConfirm('确认提交？提交后将出库。');
  try {
    writingId.value = d.id;
    await sampleOrderApi.submitDelivery(d.id);
    editingDeliveryId.value = null;
    Notifier.messageSuccess('已提交');
    emits('saved');
    await load();
  } catch (e) {
    Notifier.messageError('提交失败: ' + (e as Error).message);
  } finally {
    writingId.value = null;
  }
};

const handleRevoke = async (d: SampleOrderDeliveryDto) => {
  if (!d.id) return;
  await Notifier.messageConfirm('确认撤销交付？');
  try {
    writingId.value = d.id;
    await sampleOrderApi.cancelDelivery(d.id);
    Notifier.messageSuccess('已撤销');
    emits('saved');
    await load();
  } catch (e) {
    Notifier.messageError('撤销失败: ' + (e as Error).message);
  } finally {
    writingId.value = null;
  }
};

const handleDelete = async (d: SampleOrderDeliveryDto) => {
  if (!d.id) return;
  await Notifier.messageConfirm('确认删除该交付记录？');
  try {
    writingId.value = d.id;
    await sampleOrderApi.deleteDelivery(d.id);
    editingDeliveryId.value = null;
    Notifier.messageSuccess('已删除');
    await load();
  } catch (e) {
    Notifier.messageError('删除失败: ' + (e as Error).message);
  } finally {
    writingId.value = null;
  }
};
</script>
