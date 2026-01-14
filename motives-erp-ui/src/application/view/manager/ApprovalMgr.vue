<template>
  <app-page>
    <app-grid-view :grid="approvalGrid" pagination query-form-label-width="5em" show-query-form @query="queryApproval">

      <template #form>
        <app-grid-params-field label="流程实例ID">
          <el-input v-model="approvalGridParams.query.processInstanceId" clearable placeholder="请输入流程实例ID"/>
        </app-grid-params-field>
        <app-grid-params-field label="标题">
          <el-input v-model="approvalGridParams.query.title" clearable placeholder="请输入标题"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button :icon="Add" type="primary" @click="handleCreateApproval">发起审批</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryApproval()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryApproval(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="approvalGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="钉钉审批号" prop="businessId" width="200" v-slot="{row}">
            <el-link v-if="row.businessId && row.processInstanceId" type="primary" @click="handleViewDetail(row.processInstanceId)" style="cursor: pointer;">{{ row.businessId }}</el-link>
            <span v-else>{{ row.businessId || '-' }}</span>
          </el-table-column>
          <el-table-column label="审批标题" prop="title" min-width="160"/>
          <el-table-column label="当前状态" prop="status" width="120">
            <template #default="{row}">
              {{ DingApprovalStatus[row.status as keyof typeof DingApprovalStatus]?.label || row.status || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="发起人" prop="originatorUserName" min-width="140"/>
          <el-table-column label="发起人部门" prop="originatorDeptName" width="160"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.datetime)" label="创建时间" prop="createAt" width="200"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.datetime)" label="完成时间" prop="finishTime" width="200"/>
          <el-table-column label="操作" width="100" align="center" fixed="right">
            <template #default="{row}">
              <el-button type="primary" link @click="handleRefreshApproval(row)">刷新</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <el-dialog v-model="createDialogVisible" :close-on-click-modal="false" title="发起审批" width="800px">
      <el-form ref="approvalFormRef" :model="approvalForm" label-width="120px">
        <el-form-item label="标题">
          <el-input v-model="approvalForm.title" clearable placeholder="title"/>
        </el-form-item>
        <el-form-item label="多行标题">
          <el-input v-model="approvalForm.multiTitle" type="textarea" :rows="3" clearable placeholder="请输入"/>
        </el-form-item>
        <el-form-item label="天数">
          <el-input-number v-model="approvalForm.days" :controls="false" :min="0" class="w-full" clearable placeholder="请输入数字"/>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker v-model="approvalForm.date" :format="SystemFormats.date" :value-format="SystemFormats.date" class="w-full" clearable placeholder="请选择" type="date"/>
        </el-form-item>
        <el-form-item label="金额">
          <el-input-number v-model="approvalForm.amount" :controls="false" :precision="2" :min="0" class="w-full" placeholder="请输入金额"/>
        </el-form-item>
        <el-form-item label="大写" v-if="approvalForm.amount">
          <span>{{ formatAmountToChinese(approvalForm.amount) }}</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button :loading="submitLoading.isLoading" type="primary" @click="handleSubmitApproval">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailDialogVisible" :close-on-click-modal="false" title="审批详情" width="1000px">
      <div v-loading="detailLoading.isLoading">
        <div v-if="approvalDetail">
          <el-descriptions :column="2" border class="mb-4">
            <el-descriptions-item label="审批标题" :span="2">{{ approvalDetail.title || '-' }}</el-descriptions-item>
            <el-descriptions-item label="发起人">{{ approvalDetail.originatorUserName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="当前审批状态">{{ DingApprovalStatus[approvalDetail.status as keyof typeof DingApprovalStatus]?.label || approvalDetail.status || '-' }}</el-descriptions-item>
            <el-descriptions-item label="钉钉审批号">{{ approvalDetail.businessId || '-' }}</el-descriptions-item>
            <el-descriptions-item label="发起人部门">{{ approvalDetail.originatorDeptName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ formatTimestamp(approvalDetail.createTime) }}</el-descriptions-item>
            <el-descriptions-item label="完成时间">{{ formatTimestamp(approvalDetail.finishTime) }}</el-descriptions-item>
          </el-descriptions>

          <el-divider content-position="left">审批内容</el-divider>
          <div v-if="approvalDetail.formComponentValues && Object.keys(approvalDetail.formComponentValues).length > 0" class="mb-4">
            <el-descriptions :column="2" border>
              <el-descriptions-item v-for="(value, key) in approvalDetail.formComponentValues" :key="key" :label="key" :span="2">
                <span v-if="key === '多选框'">
                  <pre class="whitespace-pre-wrap m-0">{{ formatJsonValue(value) }}</pre>
                </span>
                <span v-else>{{ (value === null || value === undefined || value === 'null') ? '' : value }}</span>
              </el-descriptions-item>
            </el-descriptions>
          </div>
          <div v-else class="text-gray-500 mb-4">暂无审批内容</div>

          <el-divider content-position="left">审批流程</el-divider>
          <div v-if="approvalDetail.tasks && approvalDetail.tasks.length > 0" class="mb-4">
            <el-table :data="approvalDetail.tasks" border>
              <el-table-column label="处理人" width="200">
                <template #default="{row}">
                  <div class="flex items-center gap-2">
                    <el-avatar v-if="row.avatar" :src="row.avatar" :size="32"/>
                    <el-avatar v-else :size="32">
                      <span>{{ row.userName?.charAt(0) || '' }}</span>
                    </el-avatar>
                    <div>
                      <div>{{ row.userName || '-' }}</div>
                      <div v-if="row.alias" class="text-xs text-gray-500">{{ row.alias }}</div>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="部门" prop="deptName" width="150"/>
              <el-table-column label="任务状态" width="120">
                <template #default="{row}">
                  {{ DingApprovalTaskStatus[row.taskStatus as keyof typeof DingApprovalTaskStatus]?.label || row.taskStatus }}
                </template>
              </el-table-column>
              <el-table-column label="任务结果" width="120">
                <template #default="{row}">
                  {{ DingApprovalTaskResult[row.taskResult as keyof typeof DingApprovalTaskResult]?.label || row.taskResult }}
                </template>
              </el-table-column>
              <el-table-column label="创建时间" width="180">
                <template #default="{row}">
                  {{ formatTimestamp(row.createTime) }}
                </template>
              </el-table-column>
              <el-table-column label="完成时间" width="180">
                <template #default="{row}">
                  {{ formatTimestamp(row.finishTime) }}
                </template>
              </el-table-column>
            </el-table>
          </div>
          <div v-else class="text-gray-500 mb-4">暂无审批流程信息</div>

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

          <el-divider content-position="left">操作记录</el-divider>
          <div v-if="approvalDetail.operationRecords && approvalDetail.operationRecords.length > 0" class="mb-4">
            <el-table :data="approvalDetail.operationRecords" border>
              <el-table-column label="操作人" width="200">
                <template #default="{row}">
                  <div class="flex items-center gap-2">
                    <el-avatar v-if="row.avatar" :src="row.avatar" :size="32"/>
                    <el-avatar v-else :size="32">
                      <span>{{ row.userName?.charAt(0) || '' }}</span>
                    </el-avatar>
                    <div>
                      <div>{{ row.userName || '-' }}</div>
                      <div v-if="row.alias" class="text-xs text-gray-500">{{ row.alias }}</div>
                      <div v-if="row.deptName" class="text-xs text-gray-500">{{ row.deptName }}</div>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="操作类型" width="150">
                <template #default="{row}">
                  {{ DingApprovalOperationType[row.operationType as keyof typeof DingApprovalOperationType]?.label || row.operationType }}
                </template>
              </el-table-column>
              <el-table-column label="操作结果" prop="result" width="120"/>
              <el-table-column label="操作时间" width="180">
                <template #default="{row}">
                  {{ formatTimestamp(row.date) }}
                </template>
              </el-table-column>
              <el-table-column label="备注" prop="remark" min-width="200" show-overflow-tooltip/>
            </el-table>
          </div>
          <div v-else class="text-gray-500">暂无操作记录</div>
        </div>
        <div v-else class="text-gray-500">暂无数据</div>
      </div>
      <template #footer>
        <div class="flex justify-between items-center w-full">
          <div class="flex gap-2">
            <el-button type="primary" @click="handleComment">审批评论</el-button>
            <el-button type="primary" @click="handleForward">审批转交</el-button>
            <el-button type="success" @click="handleExecute('agree')">审批同意</el-button>
            <el-button type="danger" @click="handleExecute('refuse')">审批拒绝</el-button>
            <el-button type="warning" @click="handleRevoke">审批撤回</el-button>
          </div>
          <el-button @click="detailDialogVisible = false">关闭</el-button>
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

    <el-dialog v-model="revokeDialogVisible" :close-on-click-modal="false" title="审批撤回" width="500px">
      <el-form ref="revokeFormRef" :model="revokeForm" label-width="100px">
        <el-form-item label="备注">
          <el-input v-model="revokeForm.remark" type="textarea" :rows="4" placeholder="请输入备注"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="revokeDialogVisible = false">取消</el-button>
        <el-button :loading="revokeLoading.isLoading" type="primary" @click="handleSubmitRevoke">提交</el-button>
      </template>
    </el-dialog>
  </app-page>
</template>

<script lang="ts" setup>
import {onMounted, ref} from "vue";
import {Add, Search, Undo} from "@icon-park/vue-next";
import type {FormInstance} from "element-plus";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import dingApprovalApi from "@/application/api/dingApprovalApi.ts";
import type DingApprovalDto from "@/application/model/dto/DingApprovalDto";
import type DingApprovalQuery from "@/application/model/query/DingApprovalQuery";
import type DingApprovalSaveCommand from "@/application/model/command/DingApprovalSaveCommand.ts";
import type DingApprovalCommentCommand from "@/application/model/command/DingApprovalCommentCommand.ts";
import type DingApprovalExecuteCommand from "@/application/model/command/DingApprovalExecuteCommand.ts";
import type DingApprovalForwardCommand from "@/application/model/command/DingApprovalForwardCommand.ts";
import type DingApprovalRevokeCommand from "@/application/model/command/DingApprovalRevokeCommand.ts";
import type DingApprovalDetailDto from "@/application/model/dto/DingApprovalDetailDto.ts";
import type {DingUserDto} from "@/application/model/dto/DingUserDto.ts";
import {SystemFormats} from "@/application/common/const.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import Notifier from "@/framework/util/Notifier.ts";
import DingApprovalOperationType from "@/application/model/enums/DingApprovalOperationType.ts";
import DingApprovalTaskStatus from "@/application/model/enums/DingApprovalTaskStatus.ts";
import DingApprovalTaskResult from "@/application/model/enums/DingApprovalTaskResult.ts";
import DingApprovalStatus from "@/application/model/enums/DingApprovalStatus.ts";
import dingUserApi from "@/application/api/dingUserApi.ts";

const approvalGrid = useDataGrid<DingApprovalDto>();
const approvalGridParams = useDataGridParams<DingApprovalQuery>({});
const createDialogVisible = ref(false);
const detailDialogVisible = ref(false);
const approvalFormRef = ref<FormInstance>();
const approvalDetail = ref<DingApprovalDetailDto | null>(null);
const detailLoading = useLoading();
const approvalForm = ref({
  title: undefined as string | undefined,
  multiTitle: undefined as string | undefined,
  days: undefined as number | undefined,
  date: undefined as string | undefined,
  amount: undefined as number | undefined,
  singleSelect: undefined as string | undefined,
  multiSelect: undefined as string[] | undefined
});
const submitLoading = useLoading();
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
const revokeDialogVisible = ref(false);
const revokeFormRef = ref<FormInstance>();
const revokeForm = ref({remark: ''});
const revokeLoading = useLoading();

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

const formatAmountToChinese = (amount: number | undefined): string => {
  if (!amount || amount === 0) {
    return '';
  }
  const chineseNumbers = ['零', '壹', '贰', '叁', '肆', '伍', '陆', '柒', '捌', '玖'];
  const chineseUnits = ['', '拾', '佰', '仟'];
  const chineseBigUnits = ['', '万', '亿'];
  const decimalUnits = ['角', '分'];
  
  const integerPart = Math.floor(amount);
  const decimalPart = Math.round((amount - integerPart) * 100);
  
  let result = '';
  
  if (integerPart === 0) {
    result = '零';
  } else {
    const integerStr = integerPart.toString();
    let unitIndex = 0;
    for (let i = integerStr.length - 1; i >= 0; i--) {
      const digit = parseInt(integerStr[i]);
      if (digit !== 0) {
        result = chineseNumbers[digit] + chineseUnits[unitIndex % 4] + chineseBigUnits[Math.floor(unitIndex / 4)] + result;
      } else if (result && !result.startsWith('零')) {
        result = '零' + result;
      }
      unitIndex++;
    }
  }
  
  if (decimalPart > 0) {
    const jiao = Math.floor(decimalPart / 10);
    const fen = decimalPart % 10;
    if (jiao > 0) {
      result += chineseNumbers[jiao] + decimalUnits[0];
    }
    if (fen > 0) {
      result += chineseNumbers[fen] + decimalUnits[1];
    }
  } else {
    result += '整';
  }
  
  return result + '元';
};

const queryApproval = async (reset: boolean = false) => {
  try {
    reset && approvalGridParams.reset();
    approvalGrid.startLoading();
    const result = await dingApprovalApi.query(approvalGridParams.query, approvalGrid.pagination);
    approvalGrid.updatePage(result);
  } finally {
    approvalGrid.finishLoading();
  }
};

const handleCreateApproval = () => {
  approvalForm.value = {
    title: undefined,
    multiTitle: undefined,
    days: undefined,
    date: undefined,
    amount: undefined,
    singleSelect: undefined,
    multiSelect: undefined
  };
  createDialogVisible.value = true;
};

const handleSubmitApproval = async () => {
  await approvalFormRef.value?.validate();
  try {
    submitLoading.startLoading();

    const command: DingApprovalSaveCommand = {
      title: approvalForm.value.title,
      multiTitle: approvalForm.value.multiTitle,
      days: approvalForm.value.days,
      date: approvalForm.value.date,
      amount: approvalForm.value.amount
    };
    
    await dingApprovalApi.save(command);
    Notifier.messageSuccess('审批已发起');
    createDialogVisible.value = false;
    await queryApproval();
  } catch (error) {
    console.error('提交审批失败:', error);
    Notifier.messageError('提交审批失败');
  } finally {
    submitLoading.finishLoading();
  }
};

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

const handleRevoke = () => {
  if (!approvalDetail.value?.processInstanceId) {
    Notifier.messageError('流程实例ID不存在');
    return;
  }
  revokeForm.value = {remark: ''};
  revokeDialogVisible.value = true;
};

const handleSubmitRevoke = async () => {
  await Notifier.messageConfirm('您确定要撤回该审批吗？');
  if (!approvalDetail.value?.processInstanceId) {
    Notifier.messageError('流程实例ID不存在');
    return;
  }
  try {
    revokeLoading.startLoading();
    const command: DingApprovalRevokeCommand = {
      processInstanceId: approvalDetail.value.processInstanceId,
      remark: revokeForm.value.remark
    };
    await dingApprovalApi.revoke(command);
    Notifier.messageSuccess('审批已撤回');
    revokeDialogVisible.value = false;
    await handleViewDetail(approvalDetail.value.processInstanceId);
  } catch (error) {
    console.error('撤回审批失败:', error);
    Notifier.messageError('撤回审批失败');
  } finally {
    revokeLoading.finishLoading();
  }
};

onMounted(queryApproval);
</script>

