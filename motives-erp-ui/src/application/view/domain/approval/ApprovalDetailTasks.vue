<template>
  <div>
    <el-divider content-position="left">审批流程</el-divider>
    <div class="mb-4 max-h-[400px] overflow-y-auto">
      <div v-if="detail.tasks && detail.tasks.length > 0">
        <el-table :data="detail.tasks" border>
          <el-table-column label="处理人" width="200">
            <template #default="{ row }">
              <div class="flex items-center gap-2">
                <el-avatar v-if="row.avatar" :size="32" :src="row.avatar" />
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
          <el-table-column label="部门" prop="deptName" width="150" />
          <el-table-column label="任务状态" width="130">
            <template #default="{ row }">
              {{ DingApprovalTaskStatus[row.taskStatus as keyof typeof DingApprovalTaskStatus]?.label || row.taskStatus }}
            </template>
          </el-table-column>
          <el-table-column label="任务结果" width="130">
            <template #default="{ row }">
              {{ DingApprovalTaskResult[row.taskResult as keyof typeof DingApprovalTaskResult]?.label || row.taskResult }}
            </template>
          </el-table-column>
          <el-table-column label="创建时间" width="180">
            <template #default="{ row }">
              {{ formatTimestamp(row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="完成时间" width="180">
            <template #default="{ row }">
              {{ formatTimestamp(row.finishTime) }}
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div v-else class="text-gray-500">暂无审批流程信息</div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import type { DingApprovalDetailDto } from '@/application/model/dto/DingApprovalDetailDto';
import DingApprovalTaskStatus from '@/application/model/enums/DingApprovalTaskStatus.ts';
import DingApprovalTaskResult from '@/application/model/enums/DingApprovalTaskResult.ts';

const props = defineProps<{
  detail: DingApprovalDetailDto;
}>();

const formatTimestamp = (timestamp?: number): string => {
  if (!timestamp) {
    return '-';
  }
  const date = new Date(timestamp);
  return date.toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit', second: '2-digit' });
};
</script>
