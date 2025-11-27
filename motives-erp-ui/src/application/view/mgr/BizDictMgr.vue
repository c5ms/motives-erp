<template>
  <app-page>
    <div class="flex h-full space-x-2">

      <app-panel title="字典组" :icon="Book" class="w-96">
        <el-table height="100%" row-key="id" border :data="schemas" highlight-current-row show-overflow-tooltip @row-click="handleSelectSchema">
          <el-table-column label="字典名称" prop="label"/>
          <el-table-column label="字典代码" prop="code"/>
        </el-table>
      </app-panel>


      <app-panel :title="selectedSchema ? `${selectedSchema.label}` : '请选择左侧的分组后编辑字典项'" class="flex-1" :is-loading="bizDictGrid.isLoading">
        <template #title>
          <el-button type="primary" :icon="Add" :disabled="!canEditBizDict" @click="handleCreateBizDict()">新建</el-button>
          <el-button type="primary" :icon="Upload" :disabled="!canEditBizDict" @click="handleImport()">快速导入</el-button>
          <el-button type="primary" :icon="Undo" @click="queryBizDict()" :disabled="!canEditBizDict">刷新</el-button>
        </template>

        <app-block>
          <el-empty v-if="!canEditBizDict" description="请选择左侧的分组后编辑字典项" :image-size="200"/>
          <el-table v-if="canEditBizDict" row-key="id" border height="100%" :data="bizDictGrid.rows" highlight-current-row show-overflow-tooltip>
            <el-table-column label="编码" prop="code" width="150"/>
            <el-table-column label="名称" prop="label" width="200" :formatter="appGridFormatter.link(handleEditBizDict)"/>
            <template v-for="property in selectedSchema?.extension">
              <el-table-column :label="property.label" width="150" v-slot="{row}">
                {{ row.extension[property.code] }}
              </el-table-column>
            </template>
            <el-table-column label="描述" prop="description"/>
            <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(dictionary.BizDictStatus)" v-slot="{row}"/>
            <el-table-column label="操作" width="140" align="center" fixed="right" v-slot="{row}">
              <el-button-group>
                <el-button :icon="Check" @click="handleSubmit(row)" v-if="bizDictUtils.canSubmit(row)">提交</el-button>
                <el-button :icon="CheckOne" @click="handleEnable(row)" v-if="bizDictUtils.canEnable(row)">启用</el-button>
                <el-button :icon="Close" @click="handleDisable(row)" v-if="bizDictUtils.canDisable(row)">禁用</el-button>
                <el-button :icon="Delete" @click="deleteBizDict(row)" :disabled="!bizDictUtils.canDelete(row)">删除</el-button>
              </el-button-group>
            </el-table-column>
          </el-table>
        </app-block>
      </app-panel>
    </div>


    <app-editor-window width="600px" height="600px" :editor="bizDictEditor" title="业务字典">
      <app-editor-view :editor="bizDictEditor" @save="saveBizDict" show-logs>

        <template #buttons>
          <el-button-group>
            <el-button :loading="bizDictEditor.isLoading" @click="saveBizDict" :icon="Save" :disabled="!bizDictUtils.canEdit(bizDictEditor.data)">保存</el-button>
            <el-button :loading="bizDictEditor.isLoading" @click="handleSubmit(bizDictEditor.data)" :icon="Check" :disabled="!bizDictUtils.canSubmit(bizDictEditor.data)">提交</el-button>
            <el-button :loading="bizDictEditor.isLoading" @click="handleEnable(bizDictEditor.data)" :icon="CheckOne" :disabled="!bizDictUtils.canEnable(bizDictEditor.data)">启用</el-button>
            <el-button :loading="bizDictEditor.isLoading" @click="handleDisable(bizDictEditor.data)" :icon="Close" :disabled="!bizDictUtils.canDisable(bizDictEditor.data)">禁用</el-button>
            <el-button :loading="bizDictEditor.isLoading" @click="deleteBizDict(bizDictEditor.data)" :icon="Delete" :disabled="!bizDictUtils.canDelete(bizDictEditor.data)">删除</el-button>
          </el-button-group>
        </template>

        <template #default>
          <div class="p-2 space-y-2 pr-12">
            <el-form ref="bizDictForm" :model="bizDictEditor.data" @submit.prevent label-width="10em" class="px-4">
              <el-form-item class="flex-1" label="字典编码" prop="code" :rules="[{required:true,message:'字典编码必填'}]">
                <el-input v-model.trim="bizDictEditor.data.code" maxlength="100" clearable/>
              </el-form-item>
              <el-form-item label="字典名称" prop="label" :rules="[{required:true,message:'字典名称必填'}]">
                <el-input v-model.trim="bizDictEditor.data.label" maxlength="200" clearable/>
              </el-form-item>
              <el-form-item label="描述" prop="description">
                <el-input v-model.trim="bizDictEditor.data.description" type="textarea" :rows="3" maxlength="500" clearable/>
              </el-form-item>

              <template v-if="selectedSchema?.extension?.length??0>0">
                <el-divider>扩展属性</el-divider>
                <template v-for="property in selectedSchema?.extension">
                  <el-form-item :label="property.label">
                    <el-input v-if="property.type==='string'" v-model="bizDictEditor.data.extension![property.code]" clearable/>
                    <el-input v-if="property.type==='number'" type="number" v-model.number="bizDictEditor.data.extension![property.code]" clearable/>
                  </el-form-item>
                </template>
              </template>

            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>

    <biz-dict-import v-model="bizDictImporter.isVisible" :dictionary="bizDictImporter.data" @imported="queryBizDict()"/>

  </app-page>
</template>

<script setup lang="ts">
import {computed, onMounted, ref, useTemplateRef} from "vue";
import {Add, Book, Check, CheckOne, Close, Delete, Save, Undo, Upload} from "@icon-park/vue-next";
import type {FormInstance} from "element-plus";
import AppPage from "@/framework/component/AppPage.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import bizDictApi, {type BizDict} from '@/application/api/bizDictApi.ts';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import bizDictUtils from "@/application/view/service/bizDictUtils.ts";
import dictionary from "@/application/common/dictionary.ts";
import {BizDictStatus} from "@/application/common/enums.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {DictionarySchema} from "@/framework/util/Dictionary.ts";
import BizDictionary from "@/application/common/BizDictionary.ts";
import BizDictImport from "@/application/view/component/bizdict/BizDictImport.vue";
import AppBlock from "@/framework/component/AppBlock.vue";

const bizDictForm = useTemplateRef<FormInstance>('bizDictForm')
const bizDictEditor = useDataEditor<BizDict>();
const bizDictGrid = useDataGrid<BizDict>();

const schemas = Object.values(BizDictionary).map(item => item.schema) as DictionarySchema[];
const selectedSchema = ref<DictionarySchema | null>(null);
const canEditBizDict = computed(() => selectedSchema.value !== null);
const bizDictImporter = useDataEditor<DictionarySchema>();

const handleSelectSchema = (row: DictionarySchema) => {
  selectedSchema.value = row;
  queryBizDict();
};

const queryBizDict = async () => {
  try {
    bizDictGrid.startLoading();
    const group = selectedSchema.value?.code
    const result = await bizDictApi.listByDictionary(group!);
    bizDictGrid.updateRows(result)
  } finally {
    bizDictGrid.finishLoading();
  }
};

const deleteBizDict = async (bizDict: BizDict) => {
  await Notifier.messageConfirm('您确定要删除该业务字典吗？')
  try {
    bizDictEditor.startWriting();
    await bizDictApi.delete(bizDict.id!);
    await queryBizDict();
    bizDictEditor.addWarning("业务字典已删除");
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
    status: BizDictStatus.DRAFT,
    extension: {}
  });
};

const handleEditBizDict = async (bizDict: BizDict) => {
  try {
    bizDictEditor.edit(bizDict)
  } catch (e) {
    bizDictEditor.addError(e as Error);
  }
};

const handleSubmit = async (bizDict: BizDict) => {
  await Notifier.messageConfirm('您确定要提交该业务字典吗？')
  try {
    bizDictEditor.startWriting();
    const resp = await bizDictApi.submit(bizDict.id!);
    bizDictEditor.addSuccess("已提交");
    bizDictEditor.merge(resp);
    await queryBizDict();
  } catch (e) {
    bizDictEditor.addError(e as Error);
  } finally {
    bizDictEditor.finishWriting();
  }
};

const handleEnable = async (bizDict: BizDict) => {
  await Notifier.messageConfirm('您确定要启用该业务字典吗？')
  try {
    bizDictEditor.startWriting();
    const resp = await bizDictApi.enable(bizDict.id!);
    bizDictEditor.addSuccess("已启用");
    bizDictEditor.merge(resp);
    await queryBizDict();
  } catch (e) {
    bizDictEditor.addError(e as Error);
  } finally {
    bizDictEditor.finishWriting();
  }
};

const handleDisable = async (bizDict: BizDict) => {
  await Notifier.messageConfirm('您确定要禁用该业务字典吗？')
  try {
    bizDictEditor.startWriting();
    const resp = await bizDictApi.disable(bizDict.id!);
    bizDictEditor.addSuccess("已禁用");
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
    bizDictEditor.addSuccess("业务字典已保存");
    await queryBizDict();
  } catch (e) {
    bizDictEditor.addError(e as Error);
  } finally {
    bizDictEditor.finishWriting();
  }
};

const handleImport = () => {
  bizDictImporter.edit(selectedSchema.value!)
}


onMounted(queryBizDict)
</script>

