<template>
  <app-page>
    <app-grid-view :grid="thirdPartyCompanyGrid" @query="queryThirdPartyCompany" query-form-label-width="5em" pagination show-query-form>
      <template #form>
        <app-grid-params-field label="公司名称">
          <el-input v-model="thirdPartyCompanyGridParams.query.name" clearable><template #prepend>包含</template></el-input>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="thirdPartyCompanyGridParams.query.status" :dictionary="dictionary.PartnerStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>
      <template #title><el-button type="primary" :icon="Add" @click="handleCreateThirdPartyCompany()">新建</el-button></template>
      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryThirdPartyCompany()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryThirdPartyCompany(true)">重置</el-button>
      </template>
      <template #data>
        <el-table height="100%" row-key="id" border :data="thirdPartyCompanyGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="公司名称" prop="name" width="200" :formatter="appGridFormatter.link(handleEditThirdPartyCompany)"/>
          <el-table-column label="简称" prop="shortName" width="150"/>
          <el-table-column label="国家" prop="country" width="150"/>
          <el-table-column label="地区" prop="region" width="150"/>
          <el-table-column label="法人代表" prop="legalRepresentative" width="150"/>
          <el-table-column label="统一信用代码" prop="unifiedCode" width="150"/>
          <el-table-column label="地址" prop="address" width="auto"/>
          <el-table-column label="电话" prop="phone" width="120"/>
          <el-table-column label="状态" prop="status" width="100" align="center" v-slot="{row}"><app-dict-render :dictionary="dictionary.PartnerStatus" :value="row.status"/></el-table-column>
          <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}">
            <el-button-group>
              <el-button :icon="Copy" @click="handleCopyThirdPartyCompany(row)"/>
              <el-button :icon="Delete" @click="deleteThirdPartyCompany(row)" :disabled="!thirdPartyCompanyUtils.canDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
    <app-editor-window width="1200px" height="900px" :editor="thirdPartyCompanyEditor" title="三方公司">
      <app-editor-view :editor="thirdPartyCompanyEditor" @save="saveThirdPartyCompany" show-logs>
        <template #buttons>
          <el-button-group>
            <el-button :loading="thirdPartyCompanyEditor.isLoading" @click="saveThirdPartyCompany" :icon="Save" :disabled="!thirdPartyCompanyUtils.canEdit(thirdPartyCompanyEditor.data)">保存</el-button>
            <el-button :loading="thirdPartyCompanyEditor.isLoading" @click="handleSubmit(thirdPartyCompanyEditor.data)" :icon="Check" :disabled="!thirdPartyCompanyUtils.canSubmit(thirdPartyCompanyEditor.data)">提交</el-button>
            <el-button :loading="thirdPartyCompanyEditor.isLoading" @click="handleEnable(thirdPartyCompanyEditor.data)" :icon="Check" :disabled="!thirdPartyCompanyUtils.canEnable(thirdPartyCompanyEditor.data)">启用</el-button>
            <el-button :loading="thirdPartyCompanyEditor.isLoading" @click="handleDisable(thirdPartyCompanyEditor.data)" :icon="Close" :disabled="!thirdPartyCompanyUtils.canDisable(thirdPartyCompanyEditor.data)">禁用</el-button>
            <el-button :loading="thirdPartyCompanyEditor.isLoading" @click="deleteThirdPartyCompany(thirdPartyCompanyEditor.data)" :icon="Delete" :disabled="!thirdPartyCompanyUtils.canDelete(thirdPartyCompanyEditor.data)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <div class="px-4 pt-4">
            <el-form ref="thirdPartyCompanyForm" :model="thirdPartyCompanyEditor.data" @submit.prevent label-width="11em" class="px-4">
              <div class="grid grid-cols-2">
                <el-form-item label="三方公司名称" prop="name" :rules="[{required:true,message:'三方公司名称必填'}]"><el-input v-model.trim="thirdPartyCompanyEditor.data.name" maxlength="200" clearable/></el-form-item>
                <el-form-item label="英文名" prop="nameEn"><el-input v-model.trim="thirdPartyCompanyEditor.data.nameEn" maxlength="200" clearable/></el-form-item>
                <el-form-item label="简称" prop="shortName" :rules="[{required:true,message:'三方公司简称必填'}]"><el-input v-model.trim="thirdPartyCompanyEditor.data.shortName" maxlength="100" clearable/></el-form-item>
                <el-form-item label="国家" prop="country"><el-input v-model.trim="thirdPartyCompanyEditor.data.country" maxlength="100" clearable/></el-form-item>
                <el-form-item label="地区" prop="region"><el-input v-model.trim="thirdPartyCompanyEditor.data.region" maxlength="100" clearable/></el-form-item>
                <el-form-item label="法人代表" prop="legalRepresentative"><el-input v-model.trim="thirdPartyCompanyEditor.data.legalRepresentative" maxlength="100" clearable/></el-form-item>
                <el-form-item label="统一信用代码" prop="unifiedCode"><el-input v-model.trim="thirdPartyCompanyEditor.data.unifiedCode" maxlength="100" clearable/></el-form-item>
                <el-form-item label="地址" prop="address" :rules="[{required:true,message:'地址必填'}]" class="col-span-2"><el-input v-model.trim="thirdPartyCompanyEditor.data.address" maxlength="500" clearable/></el-form-item>
                <el-form-item label="地址（英文）" prop="addressEn" class="col-span-2"><el-input v-model.trim="thirdPartyCompanyEditor.data.addressEn" maxlength="500" clearable/></el-form-item>
                <el-form-item label="电话" prop="phone" :rules="[{required:true,message:'电话必填'}]"><el-input v-model.trim="thirdPartyCompanyEditor.data.phone" maxlength="50" clearable/></el-form-item>
                <el-form-item label="传真" prop="fax"><el-input v-model.trim="thirdPartyCompanyEditor.data.fax" maxlength="50" clearable/></el-form-item>
                <el-form-item label="邮箱" prop="email"><el-input v-model.trim="thirdPartyCompanyEditor.data.email" maxlength="100" clearable/></el-form-item>
                <el-form-item label="开户行" prop="bankName"><el-input v-model.trim="thirdPartyCompanyEditor.data.bankName" maxlength="200" clearable/></el-form-item>
                <el-form-item label="银行账户" prop="bankAccount"><el-input v-model.trim="thirdPartyCompanyEditor.data.bankAccount" maxlength="100" clearable/></el-form-item>
                <el-form-item label="SwiftCode" prop="swiftCode"><el-input v-model.trim="thirdPartyCompanyEditor.data.swiftCode" maxlength="50" clearable/></el-form-item>
                <el-form-item label="银行地址" prop="bankAddress" class="col-span-2"><el-input v-model.trim="thirdPartyCompanyEditor.data.bankAddress" maxlength="500" clearable/></el-form-item>
                <el-form-item label="备注" prop="remark" class="col-span-2"><el-input v-model.trim="thirdPartyCompanyEditor.data.remark" type="textarea" :rows="3" maxlength="1000" clearable/></el-form-item>
              </div>
              <app-panel title="联系人管理">
                <template #buttons>
                  <el-button type="primary" size="small" :icon="Add" @click="handleAddContact">添加联系人</el-button>
                </template>
                <div>
                  <el-table :data="thirdPartyCompanyEditor.data.contacts || []" border stripe size="small">
                    <el-table-column label="联系人姓名" prop="contactName" width="120">
                      <template v-slot="{row, $index}">
                        <el-input v-model.trim="row.contactName" maxlength="100" clearable size="small"/>
                      </template>
                    </el-table-column>
                    <el-table-column label="联系电话" prop="contactPhone" width="130">
                      <template v-slot="{row, $index}">
                        <el-input v-model.trim="row.contactPhone" maxlength="50" clearable size="small"/>
                      </template>
                    </el-table-column>
                    <el-table-column label="传真" prop="contactFax" width="120">
                      <template v-slot="{row, $index}">
                        <el-input v-model.trim="row.contactFax" maxlength="50" clearable size="small"/>
                      </template>
                    </el-table-column>
                    <el-table-column label="邮箱" prop="contactEmail" min-width="180">
                      <template v-slot="{row, $index}">
                        <el-input v-model.trim="row.contactEmail" maxlength="100" clearable size="small"/>
                      </template>
                    </el-table-column>
                    <el-table-column label="备注" prop="remark" min-width="150">
                      <template v-slot="{row, $index}">
                        <el-input v-model.trim="row.remark" maxlength="100" clearable size="small"/>
                      </template>
                    </el-table-column>
                    <el-table-column label="操作" width="80" align="center">
                      <template v-slot="{row, $index}">
                        <el-button type="danger" size="small" :icon="Delete" @click="handleRemoveContact($index)">删除</el-button>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>
              </app-panel>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script setup lang="ts">
import {onMounted, useTemplateRef} from "vue";
import {Add, Check, Close, Copy, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import type {FormInstance} from "element-plus";
import AppPage from "@/framework/component/AppPage.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import thirdPartyCompanyApi, {type ThirdPartyCompany, type ThirdPartyCompanyQuery} from '@/application/api/thirdPartyCompanyApi.ts';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import XEUtils from "xe-utils/ctor";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import dictionary from "@/application/common/dictionary.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import thirdPartyCompanyUtils from "@/application/view/service/thirdPartyCompanyUtils.ts";

const thirdPartyCompanyForm = useTemplateRef<FormInstance>('thirdPartyCompanyForm')
const thirdPartyCompanyEditor = useDataEditor<ThirdPartyCompany>();
const thirdPartyCompanyGrid = useDataGrid<ThirdPartyCompany>();
const thirdPartyCompanyGridParams = useDataGridParams<ThirdPartyCompanyQuery>({})

const queryThirdPartyCompany = async (reset: boolean = false) => {
  try {
    reset && thirdPartyCompanyGridParams.reset();
    thirdPartyCompanyGrid.startLoading();
    const result = await thirdPartyCompanyApi.query(thirdPartyCompanyGridParams.query, thirdPartyCompanyGrid.pagination);
    thirdPartyCompanyGrid.updatePage(result)
  } finally {
    thirdPartyCompanyGrid.finishLoading();
  }
};

const deleteThirdPartyCompany = async (thirdPartyCompany: ThirdPartyCompany) => {
  await Notifier.messageConfirm('您确定要删除该三方公司吗？')
  try {
    thirdPartyCompanyEditor.startWriting();
    await thirdPartyCompanyApi.delete(thirdPartyCompany.id!);
    await queryThirdPartyCompany();
    thirdPartyCompanyEditor.addWarning("三方公司已删除");
    thirdPartyCompanyEditor.close();
  } catch (e) {
    thirdPartyCompanyEditor.addError(e as Error);
  } finally {
    thirdPartyCompanyEditor.finishWriting();
  }
};

const handleCreateThirdPartyCompany = async () => {
  thirdPartyCompanyEditor.edit({status: 'DRAFT', contacts: []});
};

const handleEditThirdPartyCompany = async (thirdPartyCompany: ThirdPartyCompany) => {
  thirdPartyCompanyEditor.open();
  try {
    const detail = await thirdPartyCompanyApi.getById(thirdPartyCompany.id!);
    detail.contacts = detail.contacts ?? [];
    thirdPartyCompanyEditor.edit(detail);
  } catch (e) {
    thirdPartyCompanyEditor.addError(e as Error);
    thirdPartyCompanyEditor.close();
  }
};

const handleDisable = async (thirdPartyCompany: ThirdPartyCompany) => {
  await Notifier.messageConfirm('您确定要禁用该三方公司吗？')
  try {
    thirdPartyCompanyEditor.startWriting();
    const resp = await thirdPartyCompanyApi.disable(thirdPartyCompany.id!);
    thirdPartyCompanyEditor.addSuccess("已禁用");
    if (thirdPartyCompanyEditor.isVisible && thirdPartyCompanyEditor.data.id === thirdPartyCompany.id) {
      thirdPartyCompanyEditor.merge(resp);
    }
    await queryThirdPartyCompany();
  } catch (e) {
    thirdPartyCompanyEditor.addError(e as Error);
  } finally {
    thirdPartyCompanyEditor.finishWriting();
  }
};

const handleEnable = async (thirdPartyCompany: ThirdPartyCompany) => {
  await Notifier.messageConfirm('您确定要启用该三方公司吗？')
  try {
    thirdPartyCompanyEditor.startWriting();
    const resp = await thirdPartyCompanyApi.enable(thirdPartyCompany.id!);
    thirdPartyCompanyEditor.addSuccess("已启用");
    if (thirdPartyCompanyEditor.isVisible && thirdPartyCompanyEditor.data.id === thirdPartyCompany.id) {
      thirdPartyCompanyEditor.merge(resp);
    }
    await queryThirdPartyCompany();
  } catch (e) {
    thirdPartyCompanyEditor.addError(e as Error);
  } finally {
    thirdPartyCompanyEditor.finishWriting();
  }
};

const handleSubmit = async (thirdPartyCompany: ThirdPartyCompany) => {
  await Notifier.messageConfirm('您确定要提交该三方公司吗？提交后状态将变为已启用')
  try {
    thirdPartyCompanyEditor.startWriting();
    const resp = await thirdPartyCompanyApi.submit(thirdPartyCompany.id!);
    thirdPartyCompanyEditor.addSuccess("已提交");
    if (thirdPartyCompanyEditor.isVisible && thirdPartyCompanyEditor.data.id === thirdPartyCompany.id) {
      thirdPartyCompanyEditor.merge(resp);
    }
    await queryThirdPartyCompany();
  } catch (e) {
    thirdPartyCompanyEditor.addError(e as Error);
  } finally {
    thirdPartyCompanyEditor.finishWriting();
  }
};

const handleCopyThirdPartyCompany = async (thirdPartyCompany: ThirdPartyCompany) => {
  try {
    const cloned = XEUtils.clone(thirdPartyCompany, true) as ThirdPartyCompany;
    delete cloned.id;
    delete cloned.version;
    cloned.contacts = (cloned.contacts ?? []).map((contact) => {
      const next = {...contact};
      delete next.id;
      return next;
    });
    thirdPartyCompanyEditor.edit(cloned);
  } catch (e) {
    thirdPartyCompanyEditor.addError(e as Error);
  }
};

const handleAddContact = () => {
  if (!thirdPartyCompanyEditor.data.contacts) {
    thirdPartyCompanyEditor.data.contacts = [];
  }
  const newContact = {
    contactName: ""
  };
  thirdPartyCompanyEditor.data.contacts.push(newContact);
};

const handleRemoveContact = (index: number) => {
  thirdPartyCompanyEditor.data.contacts?.splice(index, 1);
};

const saveThirdPartyCompany = async () => {
  await thirdPartyCompanyForm.value?.validate();
  try {
    thirdPartyCompanyEditor.startWriting();
    if (!thirdPartyCompanyEditor.data.status) {
      thirdPartyCompanyEditor.data.status = 'DRAFT';
    }
    const response = await thirdPartyCompanyApi.save(thirdPartyCompanyEditor.data);
    thirdPartyCompanyEditor.merge(response);
    thirdPartyCompanyEditor.addSuccess("三方公司已保存");
    await queryThirdPartyCompany();
  } catch (e) {
    thirdPartyCompanyEditor.addError(e as Error);
  } finally {
    thirdPartyCompanyEditor.finishWriting();
  }
};

onMounted(queryThirdPartyCompany)
</script>
