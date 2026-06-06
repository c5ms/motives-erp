<template>
  <app-page>
    <app-grid-view :grid="styleGrid" pagination query-form-label-width="5em" show-query-form @query="queryStyle">
      <template #form>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="styleGridParams.query.customerId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="大货款号">
          <el-input v-model="styleGridParams.query.bulkStyleNo" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="开发款号">
          <el-input v-model="styleGridParams.query.devStyleNo" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="款名">
          <el-input v-model="styleGridParams.query.styleName" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="款式季节">
          <el-input v-model="styleGridParams.query.styleSeason" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="款式年份">
          <el-input v-model.number="styleGridParams.query.styleYear" clearable placeholder="如2025">
            <template #prepend>等于</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="styleGridParams.query.status" :dictionary="SysDictionary.StyleStatus" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="款式分类">
          <app-dict-select v-model="styleGridParams.query.styleCategory" :dictionary="SysDictionary.StyleCategory" clearable placeholder="全部" />
        </app-grid-param>
      </template>
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreateStyle()">新建</el-button>
      </template>
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryStyle()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryStyle(true)">重置</el-button>
      </template>
      <template #data>
        <div class="flex flex-wrap gap-2">
          <app-panel class="w-90" v-for="style in styleGrid.rows" :key="style.id" interactive @click="() => handleEditStyle(style)">
            <template #title>
              <span class="truncate">{{ style.styleName || style.bulkStyleNo || '未命名款式' }}</span>
            </template>
            <template #buttons>
              <el-button v-if="StyleService.canSubmit(style)" :icon="CircleCheck" circle type="success" @click.stop="() => handleSubmit(style)" />
              <el-button v-if="StyleService.canEnable(style)" :icon="CircleCheck" circle type="success" @click.stop="() => handleEnable(style)" />
              <el-button v-if="StyleService.canDisable(style)" :icon="CircleClose" circle type="warning" @click.stop="() => handleDisable(style)" />
              <el-button :icon="CopyDocument" circle type="primary" @click.stop="handleCopyStyle(style)" />
              <el-button :disabled="!StyleService.canDelete(style)" :icon="Delete" circle type="danger" @click.stop="() => deleteStyle(style)" />
            </template>
            <div class="flex gap-2">
              <div class="flex-1 min-w-0 space-y-1 text-xs">
                <div class="flex items-center gap-1">
                  <span class="text-gray-500 w-18 shrink-0">客户：</span>
                  <span class="font-medium text-gray-800 truncate">{{ style.customer?.shortName }}</span>
                </div>
                <div class="flex items-center gap-1">
                  <span class="text-gray-500 w-18 shrink-0">大货款号：</span>
                  <span class="font-medium text-gray-800 truncate">{{ style.bulkStyleNo || '-' }}</span>
                </div>
                <div class="flex items-center gap-1">
                  <span class="text-gray-500 w-18 shrink-0">开发款号：</span>
                  <span class="font-medium text-gray-800 truncate">{{ style.devStyleNo || '-' }}</span>
                </div>
                <div class="flex items-center gap-1">
                  <span class="text-gray-500 w-18 shrink-0">季节/年份：</span>
                  <span class="font-medium text-gray-800 truncate">{{ style.styleSeason || '-' }} / {{ style.styleYear || '-' }}</span>
                </div>
                <div class="flex items-center gap-1">
                  <span class="text-gray-500 w-18 shrink-0">分类：</span>
                  <app-dict-render :dictionary="SysDictionary.StyleCategory" :value="style.styleCategory" />
                </div>
                <div v-if="style.garmentUnit" class="flex items-center gap-1">
                  <span class="text-gray-500 w-18 shrink-0">成衣单位：</span>
                  <span class="font-medium text-gray-800 truncate">{{ bizDictionary.GarmentUnit.findLabel(style.garmentUnit) ?? style.garmentUnit }}</span>
                </div>
                <div v-if="style.styleDescription" class="flex items-start gap-1">
                  <span class="text-gray-500 w-18 shrink-0">款式描述：</span>
                  <span class="text-gray-800 line-clamp-2">{{ style.styleDescription }}</span>
                </div>
              </div>
              <div class="shrink-0 w-24 h-24 border border-gray-200 bg-gray-100 flex items-center justify-center overflow-hidden rounded">
                <img v-if="styleImageUrl(style)" :src="styleImageUrl(style)" :alt="style.styleName" class="w-full h-full object-cover rounded" />
                <div v-else class="w-full h-full flex items-center justify-center text-gray-400 text-xs">暂无图片</div>
              </div>
            </div>
            <template #footer>
              <app-dict-render :dictionary="SysDictionary.StyleStatus" :value="style.status" />
            </template>
          </app-panel>
        </div>
        <div v-if="styleGrid.rows.length === 0" class="text-center py-12 text-gray-400">
          <el-empty description="暂无款式数据" />
        </div>
      </template>
    </app-grid-view>
    <app-editor-window :editor="styleEditor" height="600px" title="款式管理" width="800px">
      <app-editor-view :editor="styleEditor" show-logs @save="saveStyle">
        <template #buttons>
          <el-button-group>
            <el-button :disabled="!StyleService.canEdit(styleEditor.data)" :icon="Check" :loading="styleEditor.isLoading" @click="saveStyle">保存</el-button>
            <el-button :disabled="!StyleService.canSubmit(styleEditor.data)" :icon="CircleCheck" :loading="styleEditor.isLoading" @click="handleSubmit(styleEditor.data)">提交</el-button>
            <el-button :disabled="!StyleService.canEnable(styleEditor.data)" :icon="CircleCheck" :loading="styleEditor.isLoading" @click="handleEnable(styleEditor.data)">启用</el-button>
            <el-button :disabled="!StyleService.canDisable(styleEditor.data)" :icon="CircleClose" :loading="styleEditor.isLoading" @click="handleDisable(styleEditor.data)">禁用</el-button>
            <el-button :disabled="!StyleService.canDelete(styleEditor.data)" :icon="Delete" :loading="styleEditor.isLoading" @click="deleteStyle(styleEditor.data)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <div class="px-1">
            <el-form ref="styleForm" :model="styleEditor.data" label-width="10em" @submit.prevent class="space-y-1 pr-24 grid grid-cols-2">
              <el-form-item label="客户" prop="customerId">
                <customer-select-v2 v-model="styleEditor.data.customerId" placeholder="请选择客户" />
              </el-form-item>
              <el-form-item label="大货款号" prop="bulkStyleNo">
                <el-input v-model.trim="styleEditor.data.bulkStyleNo" clearable maxlength="100" />
              </el-form-item>
              <el-form-item label="开发款号" prop="devStyleNo">
                <el-input v-model.trim="styleEditor.data.devStyleNo" clearable maxlength="100" />
              </el-form-item>
              <el-form-item :rules="[{ required: true, message: '款式季节必填' }]" label="款式季节" prop="styleSeason">
                <el-input v-model.trim="styleEditor.data.styleSeason" clearable maxlength="50" />
              </el-form-item>
              <el-form-item :rules="[{ required: true, message: '款式年份必填' }]" label="款式年份" prop="styleYear">
                <el-input type="number" v-model="styleEditor.data.styleYear" :controls="false" :min="2000" :max="2100" placeholder="如2025" />
              </el-form-item>
              <el-form-item :rules="[{ required: true, message: '款式分类必填' }]" label="款式分类" prop="styleCategory">
                <app-dict-select v-model="styleEditor.data.styleCategory" :dictionary="SysDictionary.StyleCategory" placeholder="请选择款式分类" />
              </el-form-item>
              <el-form-item :rules="[{ required: true, message: '款名必填' }]" label="款名" prop="styleName" >
                <el-input v-model.trim="styleEditor.data.styleName" clearable maxlength="200" />
              </el-form-item>
              <el-form-item label="品名（中）" prop="productNameCn">
                <el-input v-model.trim="styleEditor.data.productNameCn" clearable maxlength="200" />
              </el-form-item>
              <el-form-item label="品名（英）" prop="productNameEn">
                <el-input v-model.trim="styleEditor.data.productNameEn" clearable maxlength="200" />
              </el-form-item>
              <el-form-item label="成衣单位" prop="garmentUnit">
                <app-dict-select v-model="styleEditor.data.garmentUnit" :dictionary="bizDictionary.GarmentUnit" clearable placeholder="请选择成衣单位" />
              </el-form-item>
              <el-form-item label="款式描述" prop="styleDescription" class="col-span-2">
                <el-input v-model.trim="styleEditor.data.styleDescription" :rows="3" clearable maxlength="500" type="textarea" />
              </el-form-item>
              <el-divider content-position="left" class="col-span-2">报关信息</el-divider>
              <el-form-item label="HS编码" prop="hsCode">
                <el-input v-model.trim="styleEditor.data.hsCode" clearable maxlength="20" placeholder="海关编码" />
              </el-form-item>
              <el-form-item label="报关单位" prop="customsUnit">
                <el-input v-model.trim="styleEditor.data.customsUnit" clearable maxlength="20" placeholder="报关单位" />
              </el-form-item>
              <el-form-item label="境内货源地" prop="domesticSource" class="col-span-2">
                <el-input v-model.trim="styleEditor.data.domesticSource" clearable maxlength="200" placeholder="境内货源地" />
              </el-form-item>
              <el-form-item label="申报要素" prop="gdsModelDesc" class="col-span-2">
                <el-input v-model.trim="styleEditor.data.gdsModelDesc" :rows="3" clearable maxlength="1000" show-word-limit type="textarea" placeholder="规格型号描述/申报要素" />
              </el-form-item>
              <el-divider class="col-span-2" />
              <el-form-item label="备注说明" prop="remark" class="col-span-2">
                <el-input v-model.trim="styleEditor.data.remark" :rows="4" clearable maxlength="2000" type="textarea" />
              </el-form-item>
              <el-form-item label="款式图" prop="styleImageFileId" class="col-span-2">
                <div class="flex items-start gap-4">
                  <div>
                    <el-button type="primary" @click="selectAndUploadImage">选择图片</el-button>
                    <el-button v-if="styleEditor.data.styleImageFileId" type="danger" @click="clearImage">清除图片</el-button>
                  </div>
                  <div class="shrink-0">
                    <img v-if="styleImagePreviewUrl" :src="styleImagePreviewUrl" alt="款式图预览" class="w-32 h-32 object-cover rounded border border-gray-200" />
                    <div v-else class="w-32 h-32 flex items-center justify-center bg-gray-100 border border-gray-200 rounded text-gray-400 text-xs">暂无款式图片</div>
                  </div>
                </div>
              </el-form-item>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, useTemplateRef } from 'vue';
import { Check, CircleCheck, CircleClose, CopyDocument, Delete, Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import styleApi from '@/application/api/styleApi.ts';
import sysFileApi from '@/application/api/sysFileApi.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto';
import type { StyleQuery } from '@/application/model/query/StyleQuery';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import Notifier from '@/framework/util/Notifier.ts';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import XEUtils from 'xe-utils/ctor';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import StyleService from '@/application/service/StyleService.ts';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import AppPanel from '@/framework/component/AppPanel.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import StyleStatus from '@/application/model/enums/StyleStatus.ts';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import utils from '@/framework/util/Utils.ts';
import { computed } from 'vue';

const styleForm = useTemplateRef<FormInstance>('styleForm');
const styleEditor = useDataEditor<StyleDto>();
const styleGrid = useDataGrid<StyleDto>();
const styleGridParams = useDataGridParams<StyleQuery>({});

const STYLE_IMAGE_DIRECTORY = '/style';

const styleImageUrl = (style: StyleDto) => {
  const id = style?.styleImageFileId ?? style?.styleImageFile?.id;
  return id ? sysFileApi.getPreviewUrl(id) : '';
};

const styleImagePreviewUrl = computed(() => {
  const id = styleEditor.data.styleImageFileId ?? styleEditor.data.styleImageFile?.id;
  return id ? sysFileApi.getPreviewUrl(id) : '';
});

const selectAndUploadImage = async () => {
  try {
    const files = await utils.files.select({ accept: 'image/*' });
    const file = files[0];
    if (!file) return;
    const result = await sysFileApi.upload(STYLE_IMAGE_DIRECTORY, undefined, file).await();
    if (result?.id != null) {
      styleEditor.data.styleImageFileId = result.id;
      styleEditor.data.styleImageFile = result;
    }
  } catch (e) {
    if ((e as Error)?.message !== '未选择文件') {
      Notifier.messageError('图片上传失败');
    }
  }
};

const clearImage = () => {
  styleEditor.data.styleImageFileId = undefined;
  styleEditor.data.styleImageFile = undefined;
};

const queryStyle = async (reset: boolean = false) => {
  try {
    reset && styleGridParams.reset();
    styleGrid.startLoading();
    const result = await styleApi.query(styleGridParams.query, styleGrid.pagination);
    styleGrid.updatePage(result);
  } finally {
    styleGrid.finishLoading();
  }
};

const deleteStyle = async (style: StyleDto) => {
  await Notifier.messageConfirm('您确定要删除该款式吗？');
  try {
    styleEditor.startWriting();
    await styleApi.delete(style.id!);
    await queryStyle();
    styleEditor.addWarning('款式已删除');
    styleEditor.close();
  } catch (e) {
    styleEditor.addError(e as Error);
  } finally {
    styleEditor.finishWriting();
  }
};

const handleCreateStyle = () => {
  styleEditor.edit({ status: StyleStatus.DRAFT.name });
};

const handleEditStyle = async (style: StyleDto) => {
  styleEditor.open();
  try {
    const detail = await styleApi.getById(style.id!);
    styleEditor.edit(detail);
  } catch (e) {
    styleEditor.addError(e as Error);
    styleEditor.close();
  }
};

const handleCopyStyle = (style: StyleDto) => {
  const cloned = XEUtils.clone(style, true) as StyleDto;
  delete cloned.id;
  cloned.status = StyleStatus.DRAFT.name;
  styleEditor.edit(cloned);
};

const handleSubmit = async (style: StyleDto) => {
  if (!style?.id) return;
  await Notifier.messageConfirm('您确定要提交该款式吗？');
  try {
    styleEditor.startWriting();
    const resp = await styleApi.submit(style.id);
    styleEditor.addSuccess('已提交');
    styleEditor.merge(resp);
    await queryStyle();
  } catch (e) {
    styleEditor.addError(e as Error);
  } finally {
    styleEditor.finishWriting();
  }
};

const handleEnable = async (style: StyleDto) => {
  if (!style?.id) return;
  await Notifier.messageConfirm('您确定要启用该款式吗？');
  try {
    styleEditor.startWriting();
    const resp = await styleApi.enable(style.id);
    styleEditor.addSuccess('已启用');
    styleEditor.merge(resp);
    await queryStyle();
  } finally {
    styleEditor.finishWriting();
  }
};

const handleDisable = async (style: StyleDto) => {
  if (!style?.id) return;
  await Notifier.messageConfirm('您确定要禁用该款式吗？');
  try {
    styleEditor.startWriting();
    const resp = await styleApi.disable(style.id);
    styleEditor.addSuccess('已禁用');
    styleEditor.merge(resp);
    await queryStyle();
  } finally {
    styleEditor.finishWriting();
  }
};

const saveStyle = async () => {
  await styleForm.value?.validate();
  if (!styleEditor.data.id && !styleEditor.data.status) {
    styleEditor.data.status = StyleStatus.DRAFT.name;
  }
  try {
    styleEditor.startWriting();
    const response = await styleApi.save(styleEditor.data);
    styleEditor.merge(response);
    styleEditor.addSuccess('款式已保存');
    await queryStyle();
  } catch (e) {
    styleEditor.addError(e as Error);
  } finally {
    styleEditor.finishWriting();
  }
};

onMounted(queryStyle);
</script>
