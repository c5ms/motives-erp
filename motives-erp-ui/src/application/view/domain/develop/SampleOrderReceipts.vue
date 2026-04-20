<template>
  <app-panel :icon="Check" title="签收记录">
    <template #buttons>
      <el-button :disabled="!canAddReceipt" :icon="Plus" :loading="loading.isLoading" type="primary" @click="handleAddReceipt">新增签收</el-button>
    </template>
    <div class="space-y-1">
      <el-empty v-if="receipts.length === 0" description="暂无签收记录" />
      <app-panel v-for="r in receipts" v-else :key="r.id" :allow-collapse="true">
        <template #title>
          <span class="text-sm font-medium">{{ r.receiptDate ?? '-' }} · {{ r.quantity ?? 0 }}件</span>
          <app-dict-render :dictionary="SysDictionary.SampleOrderReceiptStatus" :value="r.status" class="ml-2" />
        </template>
        <template #buttons>
          <template v-if="SampleOrderReceiptService.canEdit(r)">
            <template v-if="!SampleOrderReceiptService.isEditing(r, editingReceiptId)">
              <el-button :icon="Edit" type="primary" @click.stop="editingReceiptId = r.id!">编辑</el-button>
              <el-button :icon="Check" :loading="writingId === r.id" type="primary" @click.stop="handleSubmit(r)">提交</el-button>
              <el-button :icon="Delete" :loading="writingId === r.id" type="danger" @click.stop="handleDelete(r)">删除</el-button>
            </template>
            <template v-else>
              <el-button :icon="Check" :loading="writingId === r.id" type="success" @click.stop="handleSave(r)">保存</el-button>
              <el-button :icon="Back" @click.stop="editingReceiptId = null">取消</el-button>
            </template>
          </template>
          <el-button v-else-if="SampleOrderReceiptService.canRevoke(r)" :icon="Back" :loading="writingId === r.id" type="warning" @click.stop="handleRevoke(r)">撤销</el-button>
        </template>
        <el-form class="grid grid-cols-3" label-width="6em">
          <el-form-item label="签收日期" label-width="6em">
            <el-date-picker v-model="r.receiptDate" :disabled="!isEditing(r)" :format="SystemConsts.format_date" :value-format="SystemConsts.format_date" clearable placeholder="选择日期" type="date" />
          </el-form-item>
          <el-form-item class="col-span-2" label="存放仓库" label-width="6em">
            <el-input v-model="r.warehouse" :disabled="!isEditing(r)" clearable placeholder="请输入仓库" />
          </el-form-item>
          <el-form-item label="数量" label-width="6em">
            <el-input v-model="r.quantity" :disabled="!isEditing(r)" type="number" />
          </el-form-item>
          <el-form-item class="col-span-2" label="备注" label-width="6em">
            <el-input v-model="r.remark" :disabled="!isEditing(r)" :rows="2" clearable type="textarea" />
          </el-form-item>
        </el-form>
      </app-panel>
    </div>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, ref, watch } from 'vue';
import { Back, Check, Delete, Edit, Plus } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import sampleOrderApi from '@/application/api/sampleOrderApi.ts';
import type { SampleOrderDto } from '@/application/model/dto/SampleOrderDto';
import type { SampleOrderReceiptDto } from '@/application/model/dto/SampleOrderReceiptDto';
import Notifier from '@/framework/util/Notifier.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import SampleOrderReceiptService from '@/application/service/SampleOrderReceiptService.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import AppDictRender from '@/framework/component/AppDictRender.vue';

const props = defineProps<{ sampleOrder: SampleOrderDto }>();

const loading = useLoading();
const writingId = ref<number | null>(null);
const editingReceiptId = ref<number | null>(null);
const receipts = ref<SampleOrderReceiptDto[]>([]);

const emits = defineEmits(['saved']);

const canAddReceipt = computed(() => props.sampleOrder?.status === 'ONGOING');

const isEditing = (r: SampleOrderReceiptDto) => SampleOrderReceiptService.isEditing(r, editingReceiptId.value);

const load = async () => {
  if (!props.sampleOrder?.id) return;
  loading.startLoading();
  try {
    receipts.value = await sampleOrderApi.listReceipts(props.sampleOrder.id);
  } finally {
    loading.finishLoading();
  }
};

watch(() => props.sampleOrder?.id, load, { immediate: true });

const handleAddReceipt = async () => {
  if (!props.sampleOrder?.id) return;
  try {
    loading.startLoading();
    const created = await sampleOrderApi.createReceipt(props.sampleOrder.id);
    receipts.value = [created, ...receipts.value];
    Notifier.messageSuccess('已新增签收记录');
  } catch (e) {
    Notifier.messageError('新增失败: ' + (e as Error).message);
  } finally {
    loading.finishLoading();
  }
};

const handleSave = async (r: SampleOrderReceiptDto) => {
  if (!r.id) return;
  try {
    writingId.value = r.id;
    await sampleOrderApi.saveReceipt(r);
    editingReceiptId.value = null;
    Notifier.messageSuccess('已保存');
    await load();
  } catch (e) {
    Notifier.messageError('保存失败: ' + (e as Error).message);
  } finally {
    writingId.value = null;
  }
};

const handleSubmit = async (r: SampleOrderReceiptDto) => {
  if (!r.id) return;
  await Notifier.messageConfirm('确认提交？提交后将入库。');
  try {
    writingId.value = r.id;
    await sampleOrderApi.submitReceipt(r.id);
    editingReceiptId.value = null;
    Notifier.messageSuccess('已提交');
    emits('saved');
    await load();
  } catch (e) {
    Notifier.messageError('提交失败: ' + (e as Error).message);
  } finally {
    writingId.value = null;
  }
};

const handleRevoke = async (r: SampleOrderReceiptDto) => {
  if (!r.id) return;
  await Notifier.messageConfirm('确认撤销签收？');
  try {
    writingId.value = r.id;
    await sampleOrderApi.revokeReceipt(r.id);
    Notifier.messageSuccess('已撤销');
    emits('saved');
    await load();
  } catch (e) {
    Notifier.messageError('撤销失败: ' + (e as Error).message);
  } finally {
    writingId.value = null;
  }
};

const handleDelete = async (r: SampleOrderReceiptDto) => {
  if (!r.id) return;
  await Notifier.messageConfirm('确认删除该签收记录？');
  try {
    writingId.value = r.id;
    await sampleOrderApi.deleteReceipt(r.id);
    editingReceiptId.value = null;
    Notifier.messageSuccess('已删除');
    await load();
  } catch (e) {
    Notifier.messageError('删除失败: ' + (e as Error).message);
  } finally {
    writingId.value = null;
  }
};
</script>
