<template>
  <app-page>
    <app-grid-view :grid="approvalGrid" pagination query-form-label-width="5em" show-query-form @query="queryApproval">

      <template #title>
        <el-tabs v-model="activeTab" class="approval-tabs">
          <el-tab-pane name="ALL">
            <template #label>
              <span class="flex items-center gap-2">
                <app-icon :icon="List" size="1em"/>
                <span>全部审批</span>
              </span>
            </template>
          </el-tab-pane>
          <el-tab-pane name="PENDING">
            <template #label>
              <span class="flex items-center gap-2">
                <app-icon :icon="Checklist" size="1em"/>
                <span>待处理的</span>
              </span>
            </template>
          </el-tab-pane>
          <el-tab-pane name="PROCESSED">
            <template #label>
              <span class="flex items-center gap-2">
                <app-icon :icon="Check" size="1em"/>
                <span>已处理的</span>
              </span>
            </template>
          </el-tab-pane>
          <el-tab-pane name="MY_INITIATED">
            <template #label>
              <span class="flex items-center gap-2">
                <app-icon :icon="Send" size="1em"/>
                <span>我发起的</span>
              </span>
            </template>
          </el-tab-pane>
          <el-tab-pane name="CC_TO_ME">
            <template #label>
              <span class="flex items-center gap-2">
                <app-icon :icon="Share" size="1em"/>
                <span>抄送我的</span>
              </span>
            </template>
          </el-tab-pane>
        </el-tabs>
      </template>

      <template #form>
        <app-grid-params-field label="钉钉审批号">
          <el-input v-model="approvalGridParams.query.businessId" clearable placeholder="请输入钉钉审批号"/>
        </app-grid-params-field>
        <app-grid-params-field label="合同号">
          <el-input v-model="approvalGridParams.query.contractNo" clearable placeholder="请输入合同号"/>
        </app-grid-params-field>
        <app-grid-params-field label="审批标题">
          <el-input v-model="approvalGridParams.query.title" clearable placeholder="请输入标题"/>
        </app-grid-params-field>
        <app-grid-params-field label="当前状态">
          <el-select v-model="approvalGridParams.query.status" clearable placeholder="全部" class="w-full">
            <el-option v-for="(value, key) in DingApprovalStatus" :key="key" :label="value.label" :value="key"/>
          </el-select>
        </app-grid-params-field>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryApproval()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryApproval(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="approvalGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column type="index" label="序号" width="60" align="center"/>
          <el-table-column label="钉钉审批号" prop="businessId" width="180" v-slot="{row}">
            <el-link v-if="row.businessId && row.processInstanceId" type="primary" @click="handleViewDetail(row.processInstanceId)" style="cursor: pointer;">{{ row.businessId }}</el-link>
            <span v-else>{{ row.businessId || '-' }}</span>
          </el-table-column>
          <el-table-column label="发起人" min-width="180" v-slot="{row}">
            <div v-if="row.originatorUserName || row.originatorDeptName" class="space-y-0.5">
              <div v-if="row.originatorUserName" class="font-semibold">{{ row.originatorUserName }}</div>
              <div v-if="row.originatorDeptName" class="text-xs text-gray-500">{{ row.originatorDeptName }}</div>
            </div>
            <span v-else class="text-gray-500">-</span>
          </el-table-column>
          <el-table-column label="审批标题" prop="title" min-width="200"/>
          <el-table-column label="合同号" prop="contractNo" min-width="150" v-slot="{row}">
            <span v-if="row.contractNo" class="text-sm">{{ row.contractNo }}</span>
            <span v-else class="text-gray-500">-</span>
          </el-table-column>
          <el-table-column label="完税金额" v-slot="{row}" min-width="150">
            <span v-if="row.taxAmount">{{ formatMoney(row.taxAmount, row.currency) }}</span>
            <span v-else class="text-gray-500">-</span>
          </el-table-column>
          <el-table-column label="客户" v-slot="{row}" min-width="200">
            <customer-cell :customer="row.customer"/>
          </el-table-column>
          <el-table-column label="供应商" v-slot="{row}" min-width="200">
            <supplier-cell :supplier="row.supplier"/>
          </el-table-column>
          <el-table-column label="审批人" v-slot="{row}" min-width="200">
            <div v-if="row.waitExecutorUserNames && row.waitExecutorUserNames.length > 0" class="flex flex-wrap gap-1">
              <el-tag v-for="(userName, index) in row.waitExecutorUserNames" :key="index" size="small" class="mb-1">{{ userName }}</el-tag>
            </div>
            <span v-else class="text-gray-500">-</span>
          </el-table-column>
          <el-table-column label="当前状态" prop="status" width="120">
            <template #default="{row}">
              {{ DingApprovalStatus[row.status as keyof typeof DingApprovalStatus]?.label || row.status || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="创建时间" prop="createAt" width="200" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="完成时间" prop="finishTime" width="200" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="操作" width="100" align="center" fixed="right">
            <template #default="{row}">
              <el-button type="primary" link @click="handleRefreshApproval(row)">刷新</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <el-dialog v-model="detailDialogVisible" :close-on-click-modal="false" title="审批详情" width="1000px">
      <div v-loading="detailLoading.isLoading" class="approval-detail-content">
        <div v-if="approvalDetail">
          <approval-detail-basic-info :detail="approvalDetail"/>

          <approval-detail-content :detail="approvalDetail"/>

          <approval-detail-tasks :detail="approvalDetail"/>

          <el-divider content-position="left">抄送人</el-divider>
          <div v-if="approvalDetail.ccUsers && approvalDetail.ccUsers.length > 0" class="mb-4">
            <div class="flex flex-wrap gap-3">
              <div v-for="ccUser in approvalDetail.ccUsers" :key="ccUser.userId" class="flex items-center gap-2">
                <el-avatar v-if="ccUser.avatar" :src="ccUser.avatar" :size="32"/>
                <el-avatar v-else :size="32">
                  <span>{{ ccUser.userName?.charAt(0) || '' }}</span>
                </el-avatar>
                <span>{{ ccUser.userName || '-' }}</span>
              </div>
            </div>
          </div>
          <div v-else class="text-gray-500 mb-4">暂无抄送人</div>

          <approval-detail-operations :detail="approvalDetail"/>
        </div>
        <div v-else class="text-gray-500">暂无数据</div>
      </div>
      <template #footer>
          <div class="flex gap-2">
            <el-button type="primary" @click="handleComment">审批评论</el-button>
            <el-button v-if="canOperateApproval" type="primary" @click="handleForward">审批转交</el-button>
            <el-button v-if="canOperateApproval" type="success" @click="handleExecute('agree')">审批同意</el-button>
            <el-button v-if="canOperateApproval" type="danger" @click="handleExecute('refuse')">审批拒绝</el-button>
          </div>
      </template>
    </el-dialog>

    <el-dialog v-model="commentDialogVisible" :close-on-click-modal="false" title="审批评论" width="500px">
      <el-form ref="commentFormRef" :model="commentForm" label-width="100px">
        <el-form-item label="评论内容" prop="text" :rules="[{required: true, message: '评论内容不能为空'}]">
          <el-input v-model="commentForm.text" type="textarea" :rows="4" placeholder="请输入评论内容"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="commentDialogVisible = false">取消</el-button>
        <el-button :loading="commentLoading.isLoading" type="primary" @click="handleSubmitComment">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="forwardDialogVisible" :close-on-click-modal="false" title="审批转交" width="500px">
      <el-form ref="forwardFormRef" :model="forwardForm" label-width="100px">
        <el-form-item label="转交给" prop="toUserId" :rules="[{required: true, message: '请选择转交人'}]">
          <el-select v-model="forwardForm.toUserId" filterable :loading="userSearchLoading" clearable placeholder="请选择转交人" class="w-full">
            <el-option v-for="user in userList" :key="user.userId" :label="user.name" :value="user.userId">
              <div class="flex items-center gap-2">
                <el-avatar v-if="user.avatar" :src="user.avatar" :size="24"/>
                <el-avatar v-else :size="24">
                  <span>{{ user.name?.charAt(0) || '' }}</span>
                </el-avatar>
                <span>{{ user.name }}</span>
              </div>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="forwardForm.remark" type="textarea" :rows="3" placeholder="请输入备注"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="forwardDialogVisible = false">取消</el-button>
        <el-button :loading="forwardLoading.isLoading" type="primary" @click="handleSubmitForward">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="executeDialogVisible" :close-on-click-modal="false" :title="executeForm.result === 'agree' ? '审批同意' : '审批拒绝'" width="500px">
      <el-form ref="executeFormRef" :model="executeForm" label-width="100px">
        <el-form-item label="备注">
          <el-input v-model="executeForm.remark" type="textarea" :rows="4" placeholder="请输入备注"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="executeDialogVisible = false">取消</el-button>
        <el-button :loading="executeLoading.isLoading" type="primary" @click="handleSubmitExecute">提交</el-button>
      </template>
    </el-dialog>

  </app-page>
</template>

<script lang="ts" setup>
import {computed, onMounted, ref, watch} from "vue";
import {Search, Undo, List, Checklist, Check, Send, Share} from "@icon-park/vue-next";
import type {FormInstance} from "element-plus";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppIcon from "@/framework/component/AppIcon.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import dingApprovalApi from "@/application/api/dingApprovalApi.ts";
import type DingApprovalDto from "@/application/model/dto/DingApprovalDto";
import type DingApprovalQuery from "@/application/model/query/DingApprovalQuery";
import type DingApprovalCommentCommand from "@/application/model/command/DingApprovalCommentCommand.ts";
import type DingApprovalExecuteCommand from "@/application/model/command/DingApprovalExecuteCommand.ts";
import type DingApprovalForwardCommand from "@/application/model/command/DingApprovalForwardCommand.ts";
import type DingApprovalDetailDto from "@/application/model/dto/DingApprovalDetailDto.ts";
import type {DingUserDto} from "@/application/model/dto/DingUserDto.ts";
import {SystemFormats} from "@/application/common/const.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import Notifier from "@/framework/util/Notifier.ts";
import DingApprovalStatus from "@/application/model/enums/DingApprovalStatus.ts";
import DingApprovalTaskStatus from "@/application/model/enums/DingApprovalTaskStatus.ts";
import dingUserApi from "@/application/api/dingUserApi.ts";
import CustomerCell from "@/application/view/support/cell/CustomerCell.vue";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";
import utils from "@/framework/util/Utils.ts";
import ApprovalDetailBasicInfo from "@/application/view/manager/approval/ApprovalDetailBasicInfo.vue";
import ApprovalDetailContent from "@/application/view/manager/approval/ApprovalDetailContent.vue";
import ApprovalDetailTasks from "@/application/view/manager/approval/ApprovalDetailTasks.vue";
import ApprovalDetailOperations from "@/application/view/manager/approval/ApprovalDetailOperations.vue";
import {useAuthentication} from "@/application/store/AuthStore.ts";

const approvalGrid = useDataGrid<DingApprovalDto>();
const approvalGridParams = useDataGridParams<DingApprovalQuery>({});
const activeTab = ref('ALL');
const detailDialogVisible = ref(false);
const approvalDetail = ref<DingApprovalDetailDto | null>(null);
const detailLoading = useLoading();
const commentDialogVisible = ref(false);
const commentFormRef = ref<FormInstance>();
const commentForm = ref({text: ''});
const commentLoading = useLoading();
const forwardDialogVisible = ref(false);
const forwardFormRef = ref<FormInstance>();
const forwardForm = ref({toUserId: '', remark: ''});
const forwardLoading = useLoading();
const userSearchLoading = ref(false);
const userList = ref<DingUserDto[]>([]);
const executeDialogVisible = ref(false);
const executeFormRef = ref<FormInstance>();
const executeForm = ref({result: 'agree' as 'agree' | 'refuse', remark: ''});
const executeLoading = useLoading();

const auth = useAuthentication();

const canOperateApproval = computed(() => {
  const detail = approvalDetail.value;
  const currentUserId = auth.userId;
  if (!detail || !detail.tasks || !currentUserId) {
    return false;
  }
  return detail.tasks.some(task => task.taskStatus === DingApprovalTaskStatus.RUNNING.name && task.dingUserId === currentUserId);
});

const formatJsonValue = (value: string): string => {
  try {
    const parsed = JSON.parse(value);
    if (Array.isArray(parsed)) {
      return parsed.join(', ');
    }
    return JSON.stringify(parsed, null, 2);
  } catch {
    return value;
  }
};

const formatTimestamp = (timestamp?: number): string => {
  if (!timestamp) {
    return '-';
  }
  const date = new Date(timestamp);
  return date.toLocaleString('zh-CN', {year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit', second: '2-digit'});
};

const handleViewDetail = async (processInstanceId: string) => {
  if (!processInstanceId) {
    return;
  }
  try {
    detailLoading.startLoading();
    detailDialogVisible.value = true;
    approvalDetail.value = await dingApprovalApi.getDetail(processInstanceId);
  } catch (error) {
    console.error('获取审批详情失败:', error);
    Notifier.messageError('获取审批详情失败');
    detailDialogVisible.value = false;
  } finally {
    detailLoading.finishLoading();
  }
};

const handleRefreshApproval = async (approval: DingApprovalDto) => {
  if (!approval?.id) {
    Notifier.messageError("审批ID不存在");
    return;
  }
  try {
    await dingApprovalApi.refresh(approval.id);
    Notifier.messageSuccess("审批已刷新");
    await queryApproval();
  } catch (error) {
    console.error("刷新审批失败:", error);
    Notifier.messageError("刷新审批失败");
  }
};

const formatMoney = (amount?: number, currency?: string) => {
  if (amount == null) return '-';
  return utils.formatter.money(amount, {currency: currency});
};

const queryApproval = async (reset: boolean = false) => {
  try {
    reset && approvalGridParams.reset();
    
    const query = {...approvalGridParams.query};
    query.tabType = activeTab.value;
    
    approvalGrid.startLoading();
    const result = await dingApprovalApi.query(query, approvalGrid.pagination);
    approvalGrid.updatePage(result);
  } finally {
    approvalGrid.finishLoading();
  }
};

watch(activeTab, () => {
  queryApproval();
});

const handleComment = () => {
  if (!approvalDetail.value?.processInstanceId) {
    Notifier.messageError('流程实例ID不存在');
    return;
  }
  commentForm.value = {text: ''};
  commentDialogVisible.value = true;
};

const handleSubmitComment = async () => {
  await commentFormRef.value?.validate();
  if (!approvalDetail.value?.processInstanceId) {
    Notifier.messageError('流程实例ID不存在');
    return;
  }
  try {
    commentLoading.startLoading();
    const command: DingApprovalCommentCommand = {
      processInstanceId: approvalDetail.value.processInstanceId,
      text: commentForm.value.text
    };
    await dingApprovalApi.comment(command);
    Notifier.messageSuccess('评论已提交');
    commentDialogVisible.value = false;
    await handleViewDetail(approvalDetail.value.processInstanceId);
  } catch (error) {
    console.error('提交评论失败:', error);
    Notifier.messageError('提交评论失败');
  } finally {
    commentLoading.finishLoading();
  }
};

const loadUserList = async () => {
  try {
    userSearchLoading.value = true;
    const users = await dingUserApi.searchUser({});
    userList.value = users;
  } catch (error) {
    console.error('加载用户列表失败:', error);
    userList.value = [];
  } finally {
    userSearchLoading.value = false;
  }
};

const handleForward = async () => {
  if (!approvalDetail.value?.processInstanceId) {
    Notifier.messageError('流程实例ID不存在');
    return;
  }
  forwardForm.value = {toUserId: '', remark: ''};
  forwardDialogVisible.value = true;
  await loadUserList();
};

const handleSubmitForward = async () => {
  await forwardFormRef.value?.validate();
  if (!approvalDetail.value?.processInstanceId) {
    Notifier.messageError('流程实例ID不存在');
    return;
  }
  try {
    forwardLoading.startLoading();
    const command: DingApprovalForwardCommand = {
      processInstanceId: approvalDetail.value.processInstanceId,
      toUserId: forwardForm.value.toUserId,
      remark: forwardForm.value.remark
    };
    await dingApprovalApi.forward(command);
    Notifier.messageSuccess('审批已转交');
    forwardDialogVisible.value = false;
    await handleViewDetail(approvalDetail.value.processInstanceId);
  } catch (error) {
    console.error('转交审批失败:', error);
    Notifier.messageError('转交审批失败');
  } finally {
    forwardLoading.finishLoading();
  }
};

const handleExecute = (result: 'agree' | 'refuse') => {
  if (!approvalDetail.value?.processInstanceId) {
    Notifier.messageError('流程实例ID不存在');
    return;
  }
  executeForm.value = {result, remark: ''};
  executeDialogVisible.value = true;
};

const handleSubmitExecute = async () => {
  if (!approvalDetail.value?.processInstanceId) {
    Notifier.messageError('流程实例ID不存在');
    return;
  }
  try {
    executeLoading.startLoading();
    const command: DingApprovalExecuteCommand = {
      processInstanceId: approvalDetail.value.processInstanceId,
      result: executeForm.value.result,
      remark: executeForm.value.remark
    };
    await dingApprovalApi.execute(command);
    Notifier.messageSuccess(executeForm.value.result === 'agree' ? '审批已同意' : '审批已拒绝');
    executeDialogVisible.value = false;
    await handleViewDetail(approvalDetail.value.processInstanceId);
  } catch (error) {
    console.error('执行审批失败:', error);
    Notifier.messageError('执行审批失败');
  } finally {
    executeLoading.finishLoading();
  }
};

onMounted(queryApproval);
</script>

<style scoped>
@reference "tailwindcss";

.approval-tabs {
  @apply -mb-1;
}

.approval-tabs :deep(.el-tabs__header) {
  @apply mb-0;
}

.approval-tabs :deep(.el-tabs__nav-wrap::after) {
  @apply bg-gray-200;
}

.approval-tabs :deep(.el-tabs__item) {
  @apply px-4 py-2 text-sm font-medium text-gray-600 transition-colors duration-200;
  @apply hover:text-blue-600;
}

.approval-tabs :deep(.el-tabs__item.is-active) {
  @apply text-blue-600 font-semibold;
}

.approval-tabs :deep(.el-tabs__item .flex) {
  @apply items-center;
}

.approval-tabs :deep(.el-tabs__item .flex span) {
  @apply leading-none;
}

.approval-tabs :deep(.el-tabs__active-bar) {
  @apply bg-blue-600;
  height: 2px;
}

.approval-detail-content {
  max-height: 70vh;
  overflow-y: auto;
  padding-right: 8px;
}
</style>

