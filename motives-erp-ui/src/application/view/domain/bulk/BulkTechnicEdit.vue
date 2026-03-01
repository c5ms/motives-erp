<template>
  <app-page :is-loading="technicManualDetail.isLoading" :is-ready="technicManualDetail.isReady" use-scrollbar>
    <app-toolbar class="  shadow mb-1 ">
      <el-button-group>
        <el-button v-if="technicManualDetail.isEditing" :icon="Check" :loading="technicManualDetail.isWriting" type="success" @click="handleSaveTechnicManual()">保存</el-button>
        <el-button v-if="!technicManualDetail.isEditing && BulkTechnicService.canEdit(technicManualDetail.data!)" :icon="Edit" :loading="technicManualDetail.isWriting" type="primary" @click="technicManualDetail.startEdit()">编辑</el-button>
        <el-button v-if="technicManualDetail.isEditing" :icon="Back" :loading="technicManualDetail.isWriting" type="primary" @click="technicManualDetail.cancelEdit()">取消</el-button>
        <el-button :disabled="!BulkTechnicService.canSubmit(technicManualDetail.data!)" :icon="Check" :loading="technicManualDetail.isWriting" type="success" @click="handleSubmit()">提交</el-button>
        <el-button :disabled="!BulkTechnicService.canDelete(technicManualDetail.data!)" :icon="Delete" :loading="technicManualDetail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
      </el-button-group>
    </app-toolbar>
    <div class="space-y-1">
      <app-panel :icon="FileText" :is-loading="technicManualDetail.isLoading" title="大货工艺书信息" allow-collapse>
        <template #title>
          <span>大货工艺书</span>
          <span v-if="technicManualDetail.data!.no" class="ml-2">{{ technicManualDetail.data!.no }}</span>
        </template>
        <!--        <template #buttons>
                  <el-button-group>
                    <el-button v-if="technicManualDetail.isEditing" :icon="Check" :loading="technicManualDetail.isWriting" type="success" @click="handleSaveTechnicManual()">保存</el-button>
                    <el-button v-if="!technicManualDetail.isEditing && BulkTechnicService.canEdit(technicManualDetail.data!)" :icon="Edit" :loading="technicManualDetail.isWriting" type="primary" @click="technicManualDetail.startEdit()">编辑</el-button>
                    <el-button v-if="technicManualDetail.isEditing" :icon="Back" :loading="technicManualDetail.isWriting" type="primary" @click="technicManualDetail.cancelEdit()">取消</el-button>
                    <el-button :disabled="!BulkTechnicService.canSubmit(technicManualDetail.data!)" :icon="Check" :loading="technicManualDetail.isWriting" type="success" @click="handleSubmit()">提交</el-button>
                    <el-button :disabled="!BulkTechnicService.canDelete(technicManualDetail.data!)" :icon="Delete" :loading="technicManualDetail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
                  </el-button-group>
                </template>-->
        <div v-if="technicManualDetail.isReady">
          <el-form ref="technicManualForm" :model="technicManualDetail.data" class="pr-24" label-width="10em">
            <div class="grid grid-cols-4">
              <el-form-item :rules="[{required: true, message: '客户名称必填'}]" label="客户" prop="customerId">
                <customer-select-v2 v-if="technicManualDetail.isEditing" v-model="technicManualDetail.data.customerId"/>
                <span v-if="!technicManualDetail.isEditing">{{ technicManualDetail.data.customer?.shortName || '-' }}</span>
              </el-form-item>
              <el-form-item :rules="[{required: true, message: '款式必填'}]" label="订单款式" prop="styleId">
                <style-select-v2 v-if="technicManualDetail.isEditing" v-model="technicManualDetail.data.styleId" :disabled="!!technicManualDetail.data.id"/>
                <span v-if="!technicManualDetail.isEditing">{{ technicManualDetail.data.style?.styleName || '-' }}</span>
              </el-form-item>
              <el-form-item class="col-span-4" label="备注" prop="remark">
                <el-input v-if="technicManualDetail.isEditing" v-model.trim="technicManualDetail.data.remark" :rows="3" maxlength="500" show-word-limit type="textarea"/>
                <span v-if="!technicManualDetail.isEditing">{{ technicManualDetail.data.remark || '-' }}</span>
              </el-form-item>

              <el-form-item class="col-span-4" label="状态">
                <app-dict-render :dictionary="SysDictionary.BulkTechnicStatus" :value="technicManualDetail.data!.status"/>
              </el-form-item>
            </div>
          </el-form>
        </div>
      </app-panel>
      <bulk-technic-orders :bulk-technic="technicManualDetail.data!" @orders-changed="loadTechnicManual()"/>

      <el-tabs type="border-card">
        <el-tab-pane label="工艺文件">
          <file-list-panel title="工艺文件"
                           v-model:fileIds="technicManualDetail.data.fileIds"
                           :directory="'/technic-manual/'+technicManualDetail.data.id"
                           :editable="technicManualDetail.isEditing"
                           @change="handleFilesChange"/>
        </el-tab-pane>
        <el-tab-pane label="工艺说明">
          <div v-if="technicManualDetail.isEditing" class="h-96 w-full">
            <rich-text-editor-v2 v-model="descriptionContent"/>
          </div>
          <div v-else class="h-auto border border-gray-200 w-full rounded bg-gray-50 overflow-auto p-2">
            <app-html-render v-if="descriptionContent" :content="descriptionContent" container-class="overflow-auto"/>
            <div v-else class="text-gray-400 text-sm">暂无工艺说明</div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {ref, useTemplateRef, watch} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import type { BulkTechnicDto } from "@/application/model/dto/BulkTechnicDto"
import technicManualApi from "@/application/api/technicManualApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {Back, Check, Delete, Edit, FileText} from "@icon-park/vue-next";
import BulkTechnicService from "@/application/service/BulkTechnicService.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import BulkTechnicOrders from "@/application/view/domain/bulk/BulkTechnicOrders.vue";
import FileListPanel from "@/application/view/domain/file/FileListPanel.vue";
import RichTextEditorV2 from "@/application/view/common/RichTextEditorV2.vue";
import AppHtmlRender from "@/framework/component/AppHtmlRender.vue";
import AppToolbar from "@/framework/component/AppToolbar.vue";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";
import StyleSelectV2 from "@/application/view/support/select/StyleSelectV2.vue";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'submit', 'deleted'])

const technicManualDetail = useDataDetail<BulkTechnicDto>()
const technicManualForm = useTemplateRef<FormInstance>('technicManualForm')
const descriptionContent = ref<string>('')

const loadTechnicManual = async () => {
  try {
    technicManualDetail.startLoading();
    const technicManual = await technicManualApi.getById(props.id);
    technicManualDetail.load(technicManual)
    descriptionContent.value = technicManual.description || ''
  } catch (error) {
    console.error('加载大货工艺书失败:', error);
    Notifier.messageError('加载大货工艺书失败');
  } finally {
    technicManualDetail.finishLoading();
  }
};

watch(() => technicManualDetail.data?.description, (newDesc) => {
  if (newDesc !== undefined) {
    descriptionContent.value = newDesc
  }
}, {immediate: true})

const handleFilesChange = async (fileIds: number[]) => {
  technicManualDetail.data!.fileIds = fileIds
  if (technicManualDetail.data!.id) {
    try {
      const saved = await technicManualApi.saveFiles(technicManualDetail.data!.id, fileIds)
      technicManualDetail.merge(saved)
    } catch (e) {
      console.error('保存文件失败:', e)
      Notifier.messageError('保存文件失败')
    }
  }
}


const handleSaveTechnicManual = async () => {
  try {
    await get(technicManualForm)?.validate();

    technicManualDetail.data!.description = descriptionContent.value
    technicManualDetail.startWriting();
    const saved = await technicManualApi.save(technicManualDetail.data);
    technicManualDetail.merge(saved);
    descriptionContent.value = saved.description || ''
    technicManualDetail.endEdit()
    Notifier.messageSuccess("大货工艺书信息已保存");
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存大货工艺书失败:', e);
      Notifier.messageError("保存失败: " + (e as Error).message);
    }
  } finally {
    technicManualDetail.finishWriting();
  }
}

const handleSubmit = async () => {
  try {
    await Notifier.messageConfirm('确认提交该大货工艺书吗？');
    technicManualDetail.startWriting();
    const resp = await technicManualApi.submit(technicManualDetail.data!.id!);
    technicManualDetail.merge(resp)
    technicManualDetail.endEdit()
    Notifier.messageSuccess('大货工艺书提交成功');
    emits('submit');
  } catch (error) {
    console.error('提交大货工艺书失败:', error);
  } finally {
    technicManualDetail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await Notifier.messageConfirm('确认删除该大货工艺书吗？');
    technicManualDetail.startWriting();
    await technicManualApi.delete(technicManualDetail.data!.id!);
    Notifier.messageSuccess('大货工艺书删除成功');
    emits('deleted');
  } catch (error) {
    console.error('删除大货工艺书失败:', error);
  } finally {
    technicManualDetail.finishWriting();
  }
};

loadTechnicManual()
</script>
