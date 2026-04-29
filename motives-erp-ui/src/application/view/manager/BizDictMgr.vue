<template>
  <app-page>
    <div class="flex h-full space-x-2">
      <app-panel :icon="Notebook" class="w-96" title="字典组">
        <el-table :data="schemas" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @row-click="handleSelectSchema">
          <el-table-column label="字典名称" prop="label" />
          <el-table-column label="字典代码" prop="code" />
        </el-table>
      </app-panel>

      <app-grid-view :grid="bizDictGrid" class="grow">
        <template #title>
          <el-button :disabled="!canEditBizDict" :icon="Plus" type="primary" @click="handleCreateBizDict()">新建</el-button>
          <el-button :disabled="!canEditBizDict" :icon="Upload" type="primary" @click="handleImport()">快速导入</el-button>
          <el-button :disabled="!canEditBizDict" :icon="RefreshLeft" type="primary" @click="queryBizDict()">刷新</el-button>
        </template>

        <template #data>
          <el-table :data="bizDictGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
            <el-table-column label="编码" prop="code" width="150" />
            <el-table-column :formatter="appGridFormatter.link(handleEditBizDict)" label="名称" prop="label" width="200" />
            <template v-for="property in selectedSchema?.extension">
              <el-table-column v-slot="{ row }" :label="property.label" width="150">
                {{ row.extension[property.code] }}
              </el-table-column>
            </template>
            <el-table-column label="描述" prop="description" />
            <el-table-column label="状态" prop="status" v-slot="{ row }" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.BizDictStatus)" />
            <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="140">
              <el-button-group>
                <el-button v-if="BizDictService.canSubmit(row)" :icon="Check" @click="handleSubmit(row)">提交</el-button>
                <el-button v-if="BizDictService.canEnable(row)" :icon="CircleCheck" @click="handleEnable(row)">启用</el-button>
                <el-button v-if="BizDictService.canDisable(row)" :icon="CircleClose" @click="handleDisable(row)">禁用</el-button>
                <el-button :disabled="!BizDictService.canDelete(row)" :icon="Delete" @click="deleteBizDict(row)">删除</el-button>
              </el-button-group>
            </el-table-column>
          </el-table>
        </template>
      </app-grid-view>
    </div>

    <app-editor-window :editor="bizDictEditor" height="600px" title="业务字典" width="600px">
      <app-editor-view :editor="bizDictEditor" show-logs @save="saveBizDict">
        <template #buttons>
          <el-button-group>
            <el-button :disabled="!BizDictService.canEdit(bizDictEditor.data)" :icon="Check" :loading="bizDictEditor.isLoading" @click="saveBizDict">保存</el-button>
            <el-button :disabled="!BizDictService.canSubmit(bizDictEditor.data)" :icon="Check" :loading="bizDictEditor.isLoading" @click="handleSubmit(bizDictEditor.data)">提交</el-button>
            <el-button :disabled="!BizDictService.canEnable(bizDictEditor.data)" :icon="CircleCheck" :loading="bizDictEditor.isLoading" @click="handleEnable(bizDictEditor.data)">启用</el-button>
            <el-button :disabled="!BizDictService.canDisable(bizDictEditor.data)" :icon="CircleClose" :loading="bizDictEditor.isLoading" @click="handleDisable(bizDictEditor.data)">禁用</el-button>
            <el-button :disabled="!BizDictService.canDelete(bizDictEditor.data)" :icon="Delete" :loading="bizDictEditor.isLoading" @click="deleteBizDict(bizDictEditor.data)">删除</el-button>
          </el-button-group>
        </template>

        <template #default>
          <div class="p-2 space-y-2 pr-12">
            <el-form ref="bizDictForm" :model="bizDictEditor.data" class="px-4" label-width="10em" @submit.prevent>
              <el-form-item :rules="[{ required: true, message: '字典编码必填' }]" class="flex-1" label="字典编码" prop="code">
                <el-input v-model.trim="bizDictEditor.data.code" clearable maxlength="100" />
              </el-form-item>
              <el-form-item :rules="[{ required: true, message: '字典名称必填' }]" label="字典名称" prop="label">
                <el-input v-model.trim="bizDictEditor.data.label" clearable maxlength="200" />
              </el-form-item>
              <el-form-item label="描述" prop="description">
                <el-input v-model.trim="bizDictEditor.data.description" :rows="3" clearable maxlength="500" type="textarea" />
              </el-form-item>

              <template v-if="selectedSchema?.extension?.length ?? 0 > 0">
                <el-divider>扩展属性</el-divider>
                <template v-for="property in selectedSchema?.extension">
                  <el-form-item :label="property.label">
                    <el-input v-if="property.type === 'string'" v-model="bizDictEditor.data.extension![property.code]" clearable />
                    <el-input v-if="property.type === 'number'" v-model.number="bizDictEditor.data.extension![property.code]" clearable type="number" />
                  </el-form-item>
                </template>
              </template>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>

    <biz-dict-import v-model="bizDictImporter.isVisible" :dictionary="bizDictImporter.data" @imported="queryBizDict()" />
  </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, useTemplateRef } from 'vue';
import { Check, CircleCheck, CircleClose, Delete, Notebook, Plus, RefreshLeft, Upload } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import bizDictApi from '@/application/api/bizDictApi.ts';
import type { BizDictDto } from '@/application/model/dto/BizDictDto';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import Notifier from '@/framework/util/Notifier.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import BizDictService from '@/application/service/BizDictService.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictStatus from '@/application/model/enums/BizDictStatus.ts';
import AppPanel from '@/framework/component/AppPanel.vue';
import type { DictionarySchema } from '@/framework/util/Dictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import BizDictImport from '@/application/view/domain/bizdict/BizDictImport.vue';
import AppGridView from '@/framework/component/AppGridView.vue';

const bizDictForm = useTemplateRef<FormInstance>('bizDictForm');
const bizDictEditor = useDataEditor<BizDictDto>();
const bizDictImporter = useDataEditor<DictionarySchema>();
const bizDictGrid = useDataGrid<BizDictDto>();

const schemas = Object.values(BizDictionary).filter(item => item.schema).map(item => ({ ...item.schema!, id: item.schema!.code })) as DictionarySchema[];
const selectedSchema = ref<DictionarySchema | null>(null);
const canEditBizDict = computed(() => selectedSchema.value !== null);

const handleSelectSchema = (row: DictionarySchema) => {
  selectedSchema.value = row;
  queryBizDict();
};

const queryBizDict = async () => {
  try {
    bizDictGrid.startLoading();
    const group = selectedSchema.value?.code;
    const result = await bizDictApi.listByDictionary(group!);
    bizDictGrid.updateRows(result);
  } finally {
    bizDictGrid.finishLoading();
  }
};

const deleteBizDict = async (bizDict: BizDictDto) => {
  await Notifier.messageConfirm('您确定要删除该业务字典吗？');
  try {
    bizDictEditor.startWriting();
    await bizDictApi.delete(bizDict.id!);
    await queryBizDict();
    bizDictEditor.addWarning('业务字典已删除');
    bizDictEditor.close();
  } catch (e) {
    bizDictEditor.addError(e as Error);
  } finally {
    bizDictEditor.finishWriting();
  }
};

const handleCreateBizDict = async () => {
  bizDictEditor.edit({
    dictionary: selectedSchema.value?.code,
    status: BizDictStatus.DRAFT.name,
    extension: {},
  });
};

const handleEditBizDict = async (bizDict: BizDictDto) => {
  try {
    bizDictEditor.edit(bizDict);
  } catch (e) {
    bizDictEditor.addError(e as Error);
  }
};

const handleSubmit = async (bizDict: BizDictDto) => {
  await Notifier.messageConfirm('您确定要提交该业务字典吗？');
  try {
    bizDictEditor.startWriting();
    const resp = await bizDictApi.submit(bizDict.id!);
    bizDictEditor.addSuccess('已提交');
    bizDictEditor.merge(resp);
    await queryBizDict();
  } catch (e) {
    bizDictEditor.addError(e as Error);
  } finally {
    bizDictEditor.finishWriting();
  }
};

const handleEnable = async (bizDict: BizDictDto) => {
  await Notifier.messageConfirm('您确定要启用该业务字典吗？');
  try {
    bizDictEditor.startWriting();
    const resp = await bizDictApi.enable(bizDict.id!);
    bizDictEditor.addSuccess('已启用');
    bizDictEditor.merge(resp);
    await queryBizDict();
  } catch (e) {
    bizDictEditor.addError(e as Error);
  } finally {
    bizDictEditor.finishWriting();
  }
};

const handleDisable = async (bizDict: BizDictDto) => {
  await Notifier.messageConfirm('您确定要禁用该业务字典吗？');
  try {
    bizDictEditor.startWriting();
    const resp = await bizDictApi.disable(bizDict.id!);
    bizDictEditor.addSuccess('已禁用');
    bizDictEditor.merge(resp);
    await queryBizDict();
  } catch (e) {
    bizDictEditor.addError(e as Error);
  } finally {
    bizDictEditor.finishWriting();
  }
};

const saveBizDict = async () => {
  await bizDictForm.value?.validate();
  try {
    bizDictEditor.startWriting();
    const response = await bizDictApi.save(bizDictEditor.data);
    bizDictEditor.merge(response);
    bizDictEditor.addSuccess('业务字典已保存');
    await queryBizDict();
  } catch (e) {
    bizDictEditor.addError(e as Error);
  } finally {
    bizDictEditor.finishWriting();
  }
};

const handleImport = () => {
  bizDictImporter.edit(selectedSchema.value!);
};

onMounted(queryBizDict);
</script>
