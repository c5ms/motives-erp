<template>
  <div>
    <el-divider content-position="left">操作记录</el-divider>
    <div class="mb-4 max-h-[400px] overflow-y-auto">
      <div v-if="detail.operationRecords && detail.operationRecords.length > 0">
        <el-table :data="detail.operationRecords" border>
          <el-table-column label="操作人" width="200">
            <template #default="{ row }">
              <div class="flex items-center gap-2">
                <el-avatar v-if="row.avatar" :size="32" :src="row.avatar" />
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
            <template #default="{ row }">
              {{ DingApprovalOperationType[row.operationType as keyof typeof DingApprovalOperationType]?.label || row.operationType }}
            </template>
          </el-table-column>
          <el-table-column label="操作时间" width="180">
            <template #default="{ row }">
              {{ formatTimestamp(row.date) }}
            </template>
          </el-table-column>
          <el-table-column label="备注" min-width="200" prop="remark" show-overflow-tooltip />
        </el-table>
      </div>
      <div v-else class="text-gray-500">暂无操作记录</div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import type { DingApprovalDetailDto } from '@/application/model/dto/DingApprovalDetailDto';
import DingApprovalOperationType from '@/application/model/enums/DingApprovalOperationType.ts';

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
