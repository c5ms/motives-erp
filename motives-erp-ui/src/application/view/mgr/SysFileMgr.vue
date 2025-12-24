<template>
  <app-page>
    <app-grid-view :grid="fileGrid" @query="queryFile" query-form-label-width="6em" pagination show-query-form>
      <template #form>
        <app-grid-params-field label="目录">
          <el-input v-model="fileGridParams.query.directory" clearable placeholder="请输入目录"/>
        </app-grid-params-field>
        <app-grid-params-field label="文件名">
          <el-input v-model="fileGridParams.query.name" clearable placeholder="请输入文件名"/>
        </app-grid-params-field>
        <app-grid-params-field label="扩展名">
          <el-input v-model="fileGridParams.query.extension" clearable placeholder="请输入扩展名"/>
        </app-grid-params-field>
        <app-grid-params-field label="业务类型">
          <el-input v-model="fileGridParams.query.bizType" clearable placeholder="请输入业务类型"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button type="primary" :icon="Upload" @click="handleUploadFile">上传文件</el-button>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryFile()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryFile(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="fileGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column type="selection" width="55" align="center"/>
          <el-table-column label="文件名" prop="name" min-width="200" :formatter="appGridFormatter.link(handleViewFile)"/>
          <el-table-column label="原始文件" prop="originalName" min-width="200" show-overflow-tooltip/>
          <el-table-column label="目录" prop="directory" width="200" show-overflow-tooltip/>
          <el-table-column label="扩展名" prop="extension" width="100" align="center"/>
          <el-table-column label="文件大小" prop="size" width="120" align="right" v-slot="{row}">
            <span>{{ utils.formatter.fileSize(row.size) }}</span>
          </el-table-column>
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="操作" width="180" align="center" fixed="right" v-slot="{row}">
            <el-button-group>
              <el-button :icon="Download" @click="handleDownloadFile(row)">下载</el-button>
              <el-button :icon="Delete" @click="deleteFile(row)">删除</el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <el-dialog v-model="uploadDialogVisible" title="上传文件" width="600px" @close="handleUploadDialogClose">
      <el-progress :percentage="precentVal"/>

      <el-form ref="uploadForm" :model="uploadFormData" label-width="8em">
        <el-form-item label="目录" prop="directory" :rules="[{required: true, message: '请设置文件存储目录'}]">
          <el-input v-model.trim="uploadFormData.directory" placeholder="留空则使用根目录 /" clearable/>
        </el-form-item>
        <el-form-item label="文件名" prop="name">
          <el-input v-model.trim="uploadFormData.name" placeholder="文件在系统显示的名字" clearable/>
        </el-form-item>
        <el-form-item label="文件" prop="file" :rules="[{required: true, message: '请选择要上传的文件'}]">
          <el-upload ref="uploadRef" :auto-upload="false" :limit="1" :on-change="handleFileChange" :on-remove="handleFileRemove" drag>
            <el-icon class="el-icon--upload">
              <UploadWeb/>
            </el-icon>
            <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
            <template #tip>
              <div class="el-upload__tip">支持常见文件格式，单个文件不超过100MB</div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="uploadDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="handleConfirmUpload">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="previewDialogVisible" :title="previewFile?.name || '文件预览'" width="80%" @close="handlePreviewDialogClose">
      <div v-if="previewFile" style="height: 70vh; display: flex; align-items: center; justify-content: center; overflow: auto;">
        <img v-if="isImageFile(previewFile)" :src="previewUrl" :alt="previewFile.name" style="max-width: 100%; max-height: 100%; object-fit: contain;"/>
        <iframe v-else-if="isPdfFile(previewFile)" :src="previewUrl" style="width: 100%; height: 100%; border: none;"></iframe>
        <iframe v-else-if="isTextFile(previewFile)" :src="previewUrl" style="width: 100%; height: 100%; border: none;"></iframe>
        <div v-else style="text-align: center; color: #909399;">
          <p>该文件类型不支持在线预览</p>
          <el-button type="primary" :icon="Download" @click="handleDownloadFile(previewFile)">下载文件</el-button>
        </div>
      </div>
      <template #footer>
        <el-button @click="previewDialogVisible = false">关闭</el-button>
        <el-button v-if="previewFile" type="primary" :icon="Download" @click="handleDownloadFile(previewFile)">下载</el-button>
      </template>
    </el-dialog>
  </app-page>
</template>

<script setup lang="ts">
import {onMounted, ref, useTemplateRef} from "vue";
import {Delete, Download, Search, Undo, Upload, UploadWeb} from "@icon-park/vue-next";
import type {FormInstance, UploadFile, UploadInstance} from "element-plus";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import sysFileApi from "@/application/api/sysFileApi.ts";
import type SysFileDto from "@/application/model/dto/SysFileDto";
import type SysFileQuery from "@/application/model/query/SysFileQuery";
import {SystemFormats} from "@/application/common/const.ts";
import utils from "@/framework/util/Utils.ts";

const uploadForm = useTemplateRef<FormInstance>("uploadForm");
const uploadRef = useTemplateRef<UploadInstance>("uploadRef");
const fileGrid = useDataGrid<SysFileDto>();
const fileGridParams = useDataGridParams<SysFileQuery>({});
const uploadDialogVisible = ref(false);
const uploading = ref(false);
const uploadFormData = ref({
  directory: "/",
  file: null as File | null,
  name: "",
});
const previewDialogVisible = ref(false);
const previewFile = ref<SysFileDto | null>(null);
const previewUrl = ref<string>("");

const queryFile = async (reset: boolean = false) => {
  try {
    reset && fileGridParams.reset();
    fileGrid.startLoading();
    const result = await sysFileApi.query(fileGridParams.query, fileGrid.pagination);
    fileGrid.updatePage(result);
  } finally {
    fileGrid.finishLoading();
  }
};

const isImageFile = (file: SysFileDto): boolean => {
  if (!file.extension && !file.contentType) {
    return false;
  }
  const imageExtensions = ["jpg", "jpeg", "png", "gif", "bmp", "webp", "svg", "ico"];
  const imageContentTypes = ["image/jpeg", "image/png", "image/gif", "image/bmp", "image/webp", "image/svg+xml", "image/x-icon"];
  const ext = file.extension?.toLowerCase();
  const contentType = file.contentType?.toLowerCase();
  return (ext && imageExtensions.includes(ext)) || (contentType && imageContentTypes.some(type => contentType.startsWith(type)));
};

const isPdfFile = (file: SysFileDto): boolean => {
  if (!file.extension && !file.contentType) {
    return false;
  }
  const ext = file.extension?.toLowerCase();
  const contentType = file.contentType?.toLowerCase();
  return ext === "pdf" || contentType === "application/pdf";
};

const isTextFile = (file: SysFileDto): boolean => {
  if (!file.extension && !file.contentType) {
    return false;
  }
  const textExtensions = ["txt", "md", "json", "xml", "html", "htm", "css", "js", "ts", "vue", "java", "py", "sh", "log", "csv"];
  const textContentTypes = ["text/plain", "text/html", "text/css", "text/javascript", "application/json", "application/xml", "text/xml", "text/csv"];
  const ext = file.extension?.toLowerCase();
  const contentType = file.contentType?.toLowerCase();
  return (ext && textExtensions.includes(ext)) || (contentType && textContentTypes.some(type => contentType.startsWith(type)));
};

const isPreviewable = (file: SysFileDto): boolean => {
  return isImageFile(file) || isPdfFile(file) || isTextFile(file);
};

const handleViewFile = (file: SysFileDto) => {
  if (isPreviewable(file)) {
    previewFile.value = file;
    previewUrl.value = sysFileApi.getPreviewUrl(file.id!);
    previewDialogVisible.value = true;
  } else {
    handleDownloadFile(file);
  }
};

const handlePreviewDialogClose = () => {
  previewFile.value = null;
  previewUrl.value = "";
};

const handleDownloadFile = async (file: SysFileDto) => {
  if (!file?.id) {
    return;
  }
  try {
    await sysFileApi.download(file.id);
  } catch (e) {
    Notifier.messageError("文件下载失败");
  }
};

const deleteFile = async (file: SysFileDto) => {
  if (!file?.id) {
    return;
  }
  await Notifier.messageConfirm("您确定要删除该文件吗？");
  try {
    fileGrid.startLoading();
    await sysFileApi.delete(file.id);
    await queryFile();
    Notifier.messageSuccess("文件已删除");
  } catch (e) {
    Notifier.messageError("文件删除失败");
  } finally {
    fileGrid.finishLoading();
  }
};

const handleUploadFile = () => {
  uploadFormData.value = {
    directory: "/",
    file: null,
    name: "",
  };
  uploadRef.value?.clearFiles();
  uploadDialogVisible.value = true;
};

const handleUploadDialogClose = () => {
  uploadForm.value?.resetFields();
  uploadRef.value?.clearFiles();
};

const handleFileChange = (file: UploadFile) => {
  uploadFormData.value.file = file.raw as File;
};

const handleFileRemove = () => {
  uploadFormData.value.file = null;
};

const precentVal = ref<number>(0);

const handleConfirmUpload = async () => {
  await uploadForm.value?.validate();
  if (!uploadFormData.value.file) {
    Notifier.messageWarning("请选择要上传的文件");
    return;
  }
  try {
    uploading.value = true;
    await sysFileApi.upload(
      uploadFormData.value.directory || undefined,
      uploadFormData.value.file,
      uploadFormData.value.name || undefined,
    )
      .onProgress((precent) => {
        precentVal.value = precent;
      })
      .await()
    uploadDialogVisible.value = false;
    await queryFile();
    Notifier.messageSuccess("文件上传成功");
  } catch (e) {
    Notifier.messageError("文件上传失败");
  } finally {
    uploading.value = false;
  }
};


onMounted(queryFile);
</script>





