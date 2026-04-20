<template>
  <app-page>
    <app-grid-view :grid="userGrid" pagination query-form-label-width="5em" show-query-form use-auto-height @query="queryUser">
      <template #form>
        <app-grid-param label="姓名">
          <el-input v-model="userGridQuery.query.name" clearable placeholder="包含">
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="工号">
          <el-input v-model="userGridQuery.query.jobNumber" clearable placeholder="精确匹配">
            <template #prepend>等于</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="采购岗位">
          <el-select v-model="userGridQuery.query.positionId" clearable placeholder="请选择" style="width: 100%">
            <el-option v-for="r in purchasePositionList" :key="r.id" :label="r.name" :value="r.id" />
          </el-select>
        </app-grid-param>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryUser()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryUser(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="userGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="ID" prop="id" align="right" width="70" />
          <el-table-column label="姓名" prop="name" width="100" :formatter="appGridFormatter.link(handleEdit)" />
          <el-table-column label="工号" prop="jobNumber" width="120" />
          <el-table-column label="邮箱" prop="email" width="180" />
          <el-table-column label="手机" prop="mobile" width="130" />
          <el-table-column label="部门" prop="departmentName" width="160" />
          <el-table-column label="职位" prop="position" width="140" />
          <el-table-column label="采购岗位" min-width="200">
            <template #default="{ row }">
              <template v-if="row.purchasePositionIds?.length">
                <el-tag v-for="id in row.purchasePositionIds" :key="id" class="mr-1" size="small" :type="isPurchasePositionEnabled(id) ? '' : 'info'">
                  {{ getPurchasePositionName(id) }}
                  <span v-if="!isPurchasePositionEnabled(id)" class="ml-1 text-xs">(禁用)</span>
                </el-tag>
              </template>
              <span v-else class="text-gray-400">未分配</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" prop="active" width="80" align="center">
            <template #default="{ row }">
              <app-tag v-if="row.active" type="success">启用</app-tag>
              <app-tag v-else type="warning">禁用</app-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" align="center" fixed="right" width="80">
            <template #default="{ row }">
              <el-button :icon="Edit" type="primary" @click="handleEdit(row)">授权</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="userEditor" height="400px" title="采购岗位授权" width="600px">
      <app-editor-view :editor="userEditor" show-logs @save="saveUserPurchasePositions">
        <template #buttons>
          <el-button :icon="Check" :loading="userEditor.isLoading" type="primary" @click="saveUserPurchasePositions">保存</el-button>
        </template>
        <template #default>
          <div class="p-4 space-y-4">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="姓名" label-width="6em">
                {{ userEditor.data.name || '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="工号" label-width="6em">
                {{ userEditor.data.jobNumber || '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="部门" label-width="6em">
                {{ userEditor.data.departmentName || '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="职位" label-width="6em">
                {{ userEditor.data.position || '-' }}
              </el-descriptions-item>
            </el-descriptions>

            <el-form label-width="6em">
              <el-form-item label="采购岗位">
                <el-checkbox-group v-model="userEditor.data.purchasePositionIds">
                  <el-checkbox v-for="r in enabledPurchasePositionList" :key="r.id" :label="r.id" class="position-checkbox-item">
                    {{ r.name }}
                  </el-checkbox>
                </el-checkbox-group>
              </el-form-item>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref } from 'vue';
import { Check, Edit, RefreshLeft, Search } from '@element-plus/icons-vue';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import AppTag from '@/framework/component/AppTag.vue';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import type { DingUserDto } from '@/application/model/dto/DingUserDto';
import type { DingUserQuery } from '@/application/model/query/DingUserQuery';
import type { PurchasePositionDto } from '@/application/model/dto/PurchasePositionDto';
import dingUserApi from '@/application/api/dingUserApi.ts';
import purchasePositionApi from '@/application/api/purchasePositionApi.ts';
import Notifier from '@/framework/util/Notifier.ts';

const userGrid = useDataGrid<DingUserDto>();
const userGridQuery = useDataGridParams<DingUserQuery>({});
const userEditor = useDataEditor<DingUserDto>();
const purchasePositionList = ref<PurchasePositionDto[]>([]);

const enabledPurchasePositionList = computed(() => {
  return purchasePositionList.value.filter(r => r.status === 'ENABLED');
});

const getPurchasePositionName = (id: number) => {
  return purchasePositionList.value.find(r => r.id === id)?.name ?? String(id);
};

const isPurchasePositionEnabled = (id: number) => {
  return purchasePositionList.value.find(r => r.id === id)?.status === 'ENABLED';
};

const queryUser = async (reset = false) => {
  try {
    if (reset) userGridQuery.reset();
    userGrid.startLoading();
    const result = await dingUserApi.query(userGridQuery.query, userGrid.pagination);
    userGrid.updatePage(result);
  } finally {
    userGrid.finishLoading();
  }
};

const handleEdit = async (user: DingUserDto) => {
  userEditor.open();
  try {
    const detail = await dingUserApi.getById(user.id!);
    if (!detail) {
      userEditor.close();
      return;
    }
    userEditor.edit({ ...detail, purchasePositionIds: detail.purchasePositionIds ?? [] });
  } catch (e) {
    userEditor.addError(e as Error);
    userEditor.close();
  }
};

const saveUserPurchasePositions = async () => {
  const data = userEditor.data;
  if (data.id == null) return;
  try {
    userEditor.startWriting();
    await dingUserApi.saveUserPurchasePositions(data.id, data.purchasePositionIds ?? []);
    Notifier.messageSuccess('采购岗位已保存');
    const detail = await dingUserApi.getById(data.id);
    userEditor.merge({ ...detail, purchasePositionIds: detail.purchasePositionIds ?? [] });
    await queryUser();
  } catch (e) {
    userEditor.addError(e as Error);
  } finally {
    userEditor.finishWriting();
  }
};

onMounted(async () => {
  purchasePositionList.value = (await purchasePositionApi.list()) ?? [];
  await queryUser();
});
</script>

<style scoped>
.position-checkbox-item {
  margin-right: 16px;
  margin-bottom: 8px;
}
</style>
