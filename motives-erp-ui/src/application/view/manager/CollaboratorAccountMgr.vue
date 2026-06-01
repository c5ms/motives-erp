<template>
  <app-page>
    <app-grid-view :grid="accountGrid" pagination query-form-label-width="5em" show-query-form @query="queryAccount">
      <template #form>
        <app-grid-param label="用户名">
          <el-input v-model="accountGridParams.query.username" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="合作方名称">
          <el-input v-model="accountGridParams.query.partnerName" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="合作方类型">
          <app-dict-select v-model="accountGridParams.query.partnerType" :dictionary="SysDictionary.PartnerType" placeholder="全部" clearable />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="accountGridParams.query.status" :dictionary="SysDictionary.CollaboratorAccountStatus" placeholder="全部" clearable />
        </app-grid-param>
      </template>
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreateAccount()">新建</el-button>
      </template>
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryAccount()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryAccount(true)">重置</el-button>
      </template>
      <template #data>
        <el-table :data="accountGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="合作方名称" prop="partnerName" width="200" />
          <el-table-column label="状态" prop="status" align="center" width="100">
            <template #default="{ row }">
              <app-tag v-if="row.status === CollaboratorAccountStatus.ENABLED.name" type="success">启用</app-tag>
              <app-tag v-else type="danger">禁用</app-tag>
            </template>
          </el-table-column>
          <el-table-column label="合作方类型" prop="partnerType" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.PartnerType)" />
          <el-table-column label="用户名" prop="username" width="150" :formatter="appGridFormatter.link(handleEditAccount)" />
          <el-table-column label="创建时间" prop="createdAt" width="180" />
          <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="130">
            <el-button-group>
              <el-button v-if="CollaboratorAccountService.canEnable(row)" :icon="CircleCheck" title="启用" @click="handleEnable(row)"></el-button>
              <el-button v-if="CollaboratorAccountService.canDisable(row)" :icon="CircleClose" title="禁用" @click="handleDisable(row)"></el-button>
              <el-button :disabled="!CollaboratorAccountService.canDelete(row)" :icon="Delete" title="删除" @click="deleteAccount(row)"></el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
    <app-editor-window :editor="accountEditor" height="400px" title="协同账号管理" width="600px">
      <app-editor-view :editor="accountEditor" show-logs @save="saveAccount">
        <template #buttons>
          <el-button-group>
            <el-button :icon="Check" :loading="accountEditor.isLoading" @click="saveAccount">保存</el-button>
            <el-button :disabled="!CollaboratorAccountService.canEnable(accountEditor.data)" :icon="CircleCheck" :loading="accountEditor.isLoading" @click="handleEnable(accountEditor.data)">启用</el-button>
            <el-button :disabled="!CollaboratorAccountService.canDisable(accountEditor.data)" :icon="CircleClose" :loading="accountEditor.isLoading" @click="handleDisable(accountEditor.data)">禁用</el-button>
            <el-button :disabled="!CollaboratorAccountService.canDelete(accountEditor.data)" :icon="Delete" :loading="accountEditor.isLoading" @click="deleteAccount(accountEditor.data)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <div class="px-1">
            <el-form ref="accountForm" :model="accountEditor.data" label-width="8em" @submit.prevent>
              <div class="space-y-1 pr-24">
                <template v-if="!accountEditor.data.id">
                  <el-form-item :rules="[{ required: true, message: '合作方类型必填' }]" label="合作方类型" prop="partnerType">
                    <app-dict-select v-model="accountEditor.data.partnerType" :dictionary="SysDictionary.PartnerType" clearable placeholder="请选择" @change="handlePartnerTypeChange" />
                  </el-form-item>
                  <el-form-item :rules="[{ required: true, message: '合作方必填' }]" label="合作方" prop="partnerId">
                    <factory-select-v2 v-if="accountEditor.data.partnerType === PartnerType.FACTORY.name" v-model="accountEditor.data.partnerId" @select="handleFactorySelect" />
                    <supplier-select-v2 v-else-if="accountEditor.data.partnerType === PartnerType.SUPPLIER.name" v-model="accountEditor.data.partnerId" @select="handleSupplierSelect" />
                    <el-input v-else disabled placeholder="请先选择合作方类型" />
                  </el-form-item>
                  <el-form-item :rules="[{ required: true, message: '用户名必填' }]" label="用户名" prop="username">
                    <el-input v-model.trim="accountEditor.data.username" clearable maxlength="50" />
                  </el-form-item>
                  <el-form-item label="密码">
                    <el-input v-model="createPassword" clearable maxlength="50" placeholder="至少6位" show-password type="password" />
                  </el-form-item>
                  <el-form-item label="确认密码">
                    <el-input v-model="confirmPassword" clearable maxlength="50" placeholder="与密码一致" show-password type="password" />
                  </el-form-item>
                </template>
                <template v-else>
                  <el-form-item label="用户名">
                    <el-input :model-value="accountEditor.data.username" disabled />
                  </el-form-item>
                  <el-form-item label="合作方名称">
                    <el-input :model-value="accountEditor.data.partnerName" disabled />
                  </el-form-item>
                  <el-form-item label="合作方类型">
                    <app-dict-select :model-value="accountEditor.data.partnerType" :dictionary="SysDictionary.PartnerType" disabled />
                  </el-form-item>
                  <el-form-item label="状态">
                    <app-tag v-if="accountEditor.data.status === CollaboratorAccountStatus.ENABLED.name" type="success">启用</app-tag>
                    <app-tag v-else type="danger">禁用</app-tag>
                  </el-form-item>
                  <el-form-item label="重置密码">
                    <el-input v-model="resetPassword" clearable maxlength="50" placeholder="填写则重置密码" show-password type="password" />
                  </el-form-item>
                </template>
              </div>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, ref, useTemplateRef } from 'vue';
import { Check, CircleCheck, CircleClose, Delete, Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import collaboratorAccountApi from '@/application/api/collaboratorAccountApi.ts';
import type { CollaboratorAccountDto } from '@/application/model/dto/CollaboratorAccountDto';
import type { CollaboratorAccountQuery } from '@/application/model/query/CollaboratorAccountQuery';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import Notifier from '@/framework/util/Notifier.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import AppTag from '@/framework/component/AppTag.vue';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import CollaboratorAccountService from '@/application/service/CollaboratorAccountService.ts';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import PartnerType from '@/application/model/enums/PartnerType.ts';
import CollaboratorAccountStatus from '@/application/model/enums/CollaboratorAccountStatus.ts';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue';
import type { FactoryDto } from '@/application/model/dto/FactoryDto';
import type { SupplierDto } from '@/application/model/dto/SupplierDto';

const accountForm = useTemplateRef<FormInstance>('accountForm');
const accountEditor = useDataEditor<CollaboratorAccountDto>();
const accountGrid = useDataGrid<CollaboratorAccountDto>();
const accountGridParams = useDataGridParams<CollaboratorAccountQuery>({ status: CollaboratorAccountStatus.ENABLED.name });

const createPassword = ref('');
const confirmPassword = ref('');
const resetPassword = ref('');

const queryAccount = async (reset: boolean = false) => {
  try {
    reset && accountGridParams.reset();
    accountGrid.startLoading();
    const result = await collaboratorAccountApi.query(accountGridParams.query, accountGrid.pagination);
    accountGrid.updatePage(result);
  } finally {
    accountGrid.finishLoading();
  }
};

const deleteAccount = async (account: CollaboratorAccountDto) => {
  await Notifier.messageConfirm('您确定要删除该协同账号吗？');
  try {
    accountEditor.startWriting();
    await collaboratorAccountApi.delete(account.id!);
    await queryAccount();
    accountEditor.addWarning('协同账号已删除');
    accountEditor.close();
  } catch (e) {
    accountEditor.addError(e as Error);
  } finally {
    accountEditor.finishWriting();
  }
};

const handleCreateAccount = async () => {
  createPassword.value = '';
  confirmPassword.value = '';
  resetPassword.value = '';
  accountEditor.edit({ status: CollaboratorAccountStatus.ENABLED.name });
};

const handleEditAccount = async (account: CollaboratorAccountDto) => {
  createPassword.value = '';
  confirmPassword.value = '';
  resetPassword.value = '';
  accountEditor.open();
  try {
    const detail = await collaboratorAccountApi.getById(account.id!);
    accountEditor.edit(detail);
  } catch (e) {
    accountEditor.addError(e as Error);
    accountEditor.close();
  }
};

const handleDisable = async (account: CollaboratorAccountDto) => {
  if (!account?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要禁用该协同账号吗？');
  try {
    accountEditor.startWriting();
    const resp = await collaboratorAccountApi.disable(account.id!);
    accountEditor.addSuccess('已禁用');
    accountEditor.merge(resp);
    Notifier.messageSuccess('已禁用');
    await queryAccount();
  } finally {
    accountEditor.finishWriting();
  }
};

const handleEnable = async (account: CollaboratorAccountDto) => {
  if (!account?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要启用该协同账号吗？');
  try {
    accountEditor.startWriting();
    const resp = await collaboratorAccountApi.enable(account.id!);
    accountEditor.addSuccess('已启用');
    accountEditor.merge(resp);
    Notifier.messageSuccess('已启用');
    await queryAccount();
  } finally {
    accountEditor.finishWriting();
  }
};

const handlePartnerTypeChange = () => {
  accountEditor.data.partnerId = undefined;
  accountEditor.data.partnerName = undefined;
};

const handleFactorySelect = (factory: FactoryDto | null) => {
  if (factory) {
    accountEditor.data.partnerId = factory.id;
    accountEditor.data.partnerName = factory.name;
  } else {
    accountEditor.data.partnerId = undefined;
    accountEditor.data.partnerName = undefined;
  }
};

const handleSupplierSelect = (supplier: SupplierDto | null) => {
  if (supplier) {
    accountEditor.data.partnerId = supplier.id;
    accountEditor.data.partnerName = supplier.name;
  } else {
    accountEditor.data.partnerId = undefined;
    accountEditor.data.partnerName = undefined;
  }
};

const saveAccount = async () => {
  await accountForm.value?.validate();
  if (!accountEditor.data.id) {
    if (!createPassword.value) {
      Notifier.messageError('密码必填');
      return;
    }
    if (createPassword.value.length < 6) {
      Notifier.messageError('密码至少6位');
      return;
    }
    if (!confirmPassword.value) {
      Notifier.messageError('确认密码必填');
      return;
    }
    if (createPassword.value !== confirmPassword.value) {
      Notifier.messageError('两次输入的密码不一致');
      return;
    }
  }
  try {
    accountEditor.startWriting();
    if (!accountEditor.data.id) {
      accountEditor.data.password = createPassword.value;
      const response = await collaboratorAccountApi.save(accountEditor.data);
      accountEditor.merge(response);
      accountEditor.addSuccess('协同账号已创建');
    } else {
      if (resetPassword.value && resetPassword.value.length >= 6) {
        await collaboratorAccountApi.resetPassword(accountEditor.data.id!, resetPassword.value);
        accountEditor.addSuccess('密码已重置');
        resetPassword.value = '';
      }
      accountEditor.addSuccess('协同账号已保存');
    }
    await queryAccount();
  } catch (e) {
    accountEditor.addError(e as Error);
  } finally {
    accountEditor.finishWriting();
  }
};

onMounted(queryAccount);
</script>