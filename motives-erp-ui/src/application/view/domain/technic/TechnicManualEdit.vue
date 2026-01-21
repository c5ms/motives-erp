<template>
  <app-page :is-loading="technicManualDetail.isLoading" use-scroll>
    <div v-if="technicManualDetail.isReady" class="space-y-1">
      <app-panel :icon="FileText" :is-loading="technicManualDetail.isLoading" title="工艺书信息">
        <template #title>
          <span>工艺书</span>
          <span v-if="technicManualDetail.data!.no" class="ml-2">{{ technicManualDetail.data!.no }}</span>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button v-if="technicManualDetail.isEditing" :icon="Check" :loading="technicManualDetail.isWriting" type="success" @click="handleSaveTechnicManual()">保存</el-button>
            <el-button v-if="!technicManualDetail.isEditing && TechnicManualService.canEdit(technicManualDetail.data!)" :icon="Edit" :loading="technicManualDetail.isWriting" type="primary" @click="technicManualDetail.startEdit()">编辑</el-button>
            <el-button v-if="technicManualDetail.isEditing" :icon="Back" :loading="technicManualDetail.isWriting" type="primary" @click="technicManualDetail.cancelEdit()">取消</el-button>
            <el-button :disabled="!TechnicManualService.canSubmit(technicManualDetail.data!)" :icon="Check" :loading="technicManualDetail.isWriting" type="success" @click="handleSubmit()">提交</el-button>
            <el-button :disabled="!TechnicManualService.canDelete(technicManualDetail.data!)" :icon="Delete" :loading="technicManualDetail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="technicManualDetail.isReady">
          <el-form ref="technicManualForm" :model="technicManualDetail.data" class="pr-24" label-width="10em">
            <div class="grid grid-cols-4">
              <el-form-item :rules="[{required: true, message: '客户名称必填'}]" label="客户" prop="customerId">
                <customer-select v-if="technicManualDetail.isEditing" v-model="technicManualDetail.data.customerId"/>
                <span v-if="!technicManualDetail.isEditing">{{ technicManualDetail.data.customer?.shortName || '-' }}</span>
              </el-form-item>
              <el-form-item :rules="[{required: true, message: '款号必填'}]" label="款号" prop="styleNo">
                <el-input v-if="technicManualDetail.isEditing" v-model.trim="technicManualDetail.data.styleNo" clearable maxlength="50"/>
                <span v-if="!technicManualDetail.isEditing">{{ technicManualDetail.data.styleNo || '-' }}</span>
              </el-form-item>
              <el-form-item class="col-span-4" label="备注" prop="remark">
                <el-input v-if="technicManualDetail.isEditing" v-model.trim="technicManualDetail.data.remark" :rows="3" maxlength="500" show-word-limit type="textarea"/>
                <span v-if="!technicManualDetail.isEditing">{{ technicManualDetail.data.remark || '-' }}</span>
              </el-form-item>
              <el-form-item class="col-span-4" label="技术描述" prop="techDescription">
                <div v-if="technicManualDetail.isEditing" class="h-96 w-full">
                  <rich-text-editor-v2 v-model="technicManualDetail.data.techDescription"/>
                </div>
                <div v-else class="h-auto border border-gray-200 w-full rounded bg-gray-50 overflow-auto p-2">
                  <app-html-render :content="technicManualDetail.data.techDescription" container-class="overflow-auto"/>
                </div>
              </el-form-item>
              <el-form-item class="col-span-4" label="技术附件">
                <div v-if="technicManualDetail.isEditing" class="space-y-2">
                  <el-upload
                    v-model:file-list="fileList"
                    :auto-upload="false"
                    :on-change="handleFileChange"
                    :on-remove="handleFileRemove"
                    class="w-full"
                    drag
                    multiple>
                    <el-icon class="el-icon--upload"><upload-web /></el-icon>
                    <div class="el-upload__text">
                      将文件拖到此处，或<em>点击上传</em>
                    </div>
                  </el-upload>
                  <div v-if="existingFiles.length > 0" class="space-y-1">
                    <div v-for="file in existingFiles" :key="file.id" class="flex items-center justify-between p-2 border border-gray-200 rounded">
                      <span class="flex-1">{{ file.name }}</span>
                      <el-button :icon="Delete" link type="danger" @click="handleRemoveExistingFile(file.id!)">删除</el-button>
                    </div>
                  </div>
                </div>
                <div v-else class="space-y-1">
                  <div v-for="fileId in technicManualDetail.data.attachments" :key="fileId" class="flex items-center justify-between p-2 border border-gray-200 rounded">
                    <span class="flex-1">{{ getFileName(fileId) }}</span>
                    <el-button :icon="MailReview" link type="primary" @click="handleViewFile(fileId)">查看</el-button>
                  </div>
                  <div v-if="!technicManualDetail.data.attachments || technicManualDetail.data.attachments.length === 0" class="text-gray-400 text-sm">暂无附件</div>
                </div>
              </el-form-item>
              <el-form-item class="col-span-4" label="状态">
                <app-dict-render :dictionary="SysDictionary.TechnicManualStatus" :value="technicManualDetail.data!.status"/>
              </el-form-item>
            </div>
          </el-form>
        </div>
      </app-panel>
      <technic-manual-orders :technic-manual="technicManualDetail.data!" @orders-changed="loadTechnicManual()"/>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {computed, ref, useTemplateRef} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import type TechnicManualDto from "@/application/model/dto/TechnicManualDto.ts";
import technicManualApi from "@/application/api/technicManualApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {Back, Check, Delete, Edit, FileText, UploadWeb,MailReview} from "@icon-park/vue-next";
import TechnicManualService from "@/application/service/TechnicManualService.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import CustomerSelect from "@/application/view/support/select/CustomerSelect.vue";
import RichTextEditor from "@/application/view/common/RichTextEditor.vue";
import AppHtmlRender from "@/framework/component/AppHtmlRender.vue";
import type {FormInstance, UploadFile} from "element-plus";
import {get} from "@vueuse/core";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import sysFileApi from "@/application/api/sysFileApi.ts";
import type SysFileDto from "@/application/model/dto/SysFileDto.ts";
import TechnicManualOrders from "@/application/view/domain/technic/TechnicManualOrders.vue";
import RichTextEditorV2 from "@/application/view/common/RichTextEditorV2.vue";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'submit', 'deleted'])

const technicManualDetail = useDataDetail<TechnicManualDto>()
const technicManualForm = useTemplateRef<FormInstance>('technicManualForm')
const fileList = ref<UploadFile[]>([])
const existingFiles = ref<SysFileDto[]>([])
const fileMap = ref<Map<number, SysFileDto>>(new Map())

const loadTechnicManual = async () => {
  try {
    technicManualDetail.startLoading();
    const technicManual = await technicManualApi.getById(props.id);
    technicManualDetail.load(technicManual)
    await loadAttachments()
  } catch (error) {
    console.error('加载工艺书失败:', error);
    Notifier.messageError('加载工艺书失败');
  } finally {
    technicManualDetail.finishLoading();
  }
};

const loadAttachments = async () => {
  const attachmentIds = technicManualDetail.data?.attachments || []
  if (attachmentIds.length === 0) {
    existingFiles.value = []
    fileMap.value.clear()
    return
  }
  try {
    const files: SysFileDto[] = []
    for (const fileId of attachmentIds) {
      try {
        const file = await sysFileApi.getById(fileId)
        if (file) {
          files.push(file)
          fileMap.value.set(fileId, file)
        }
      } catch (e) {
        console.warn(`加载文件失败: ${fileId}`, e)
      }
    }
    existingFiles.value = files
  } catch (e) {
    console.error('加载附件失败', e)
  }
}

const getFileName = (fileId: number): string => {
  return fileMap.value.get(fileId)?.name || `文件${fileId}`
}

const handleFileChange = (file: UploadFile) => {
  // 文件选择后的处理，实际上传在保存时进行
}

const handleFileRemove = (file: UploadFile) => {
  // 从待上传列表中移除
}

const handleRemoveExistingFile = async (fileId: number) => {
  const attachments = technicManualDetail.data?.attachments || []
  technicManualDetail.data!.attachments = attachments.filter(id => id !== fileId)
  await loadAttachments()
}

const handleViewFile = (fileId: number) => {
  window.open(sysFileApi.getPreviewUrl(fileId), '_blank')
}

const handleSaveTechnicManual = async () => {
  try {
    await get(technicManualForm)?.validate();
    
    // 处理文件上传
    const newFileIds: number[] = []
    for (const file of fileList.value) {
      if (file.raw) {
        try {
          const uploadedFile = await sysFileApi.upload(undefined, file.raw, file.name).await()
          if (uploadedFile?.id) {
            newFileIds.push(uploadedFile.id)
          }
        } catch (e) {
          console.error('文件上传失败:', e)
          Notifier.messageError(`文件 ${file.name} 上传失败`)
          return
        }
      }
    }
    
    // 合并附件列表
    const existingIds = technicManualDetail.data?.attachments || []
    technicManualDetail.data!.attachments = [...existingIds, ...newFileIds]
    
    technicManualDetail.startWriting();
    const saved = await technicManualApi.save(technicManualDetail.data);
    technicManualDetail.merge(saved);
    technicManualDetail.endEdit()
    fileList.value = []
    await loadAttachments()
    Notifier.messageSuccess("工艺书信息已保存");
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存工艺书失败:', e);
      Notifier.messageError("保存失败: " + (e as Error).message);
    }
  } finally {
    technicManualDetail.finishWriting();
  }
}

const handleSubmit = async () => {
  try {
    await Notifier.messageConfirm('确认提交该工艺书吗？');
    technicManualDetail.startWriting();
    const resp = await technicManualApi.submit(technicManualDetail.data!.id!);
    technicManualDetail.merge(resp)
    technicManualDetail.endEdit()
    Notifier.messageSuccess('工艺书提交成功');
    emits('submit');
  } catch (error) {
    console.error('提交工艺书失败:', error);
  } finally {
    technicManualDetail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await Notifier.messageConfirm('确认删除该工艺书吗？');
    technicManualDetail.startWriting();
    await technicManualApi.delete(technicManualDetail.data!.id!);
    Notifier.messageSuccess('工艺书删除成功');
    emits('deleted');
  } catch (error) {
    console.error('删除工艺书失败:', error);
  } finally {
    technicManualDetail.finishWriting();
  }
};

loadTechnicManual()
</script>
