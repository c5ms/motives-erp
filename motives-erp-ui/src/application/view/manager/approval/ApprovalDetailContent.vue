<template>
  <app-panel title="审批内容" :allow-maximize="true">
    <div class="approval-content-container" @wheel.prevent="handleWheel" ref="containerRef">
      <div class="approval-content-wrapper" :style="{transform: `scale(${scale})`, transformOrigin: 'top left'}">
        <div v-if="detail.formComponentValues && Object.keys(detail.formComponentValues).length > 0">
          <el-table :data="Object.entries(detail.formComponentValues).map(([key, value]) => ({key, value}))" border>
            <el-table-column label="字段名称" prop="key" width="200"/>
            <el-table-column label="字段内容" prop="value" min-width="300">
              <template #default="{row}">
                <div v-if="isMultiLineText(row.value) && parseTableData(row.value).length > 0">
                  <el-table :data="parseTableData(row.value)" border size="small" style="width: 100%">
                    <el-table-column v-for="(col, index) in getTableColumns(parseTableData(row.value))" :key="index" :label="col" :prop="col" min-width="120">
                      <template #default="{row: tableRow}">
                        <span class="whitespace-pre-wrap break-words">{{ tableRow[col] || '' }}</span>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>
                <span v-else-if="row.key === '多选框'">
                  <pre class="whitespace-pre-wrap m-0 break-words">{{ formatJsonValue(row.value) }}</pre>
                </span>
                <span v-else class="whitespace-pre-wrap break-words">{{ (row.value === null || row.value === undefined || row.value === 'null') ? '' : row.value }}</span>
              </template>
            </el-table-column>
          </el-table>
        </div>
        <div v-else class="text-gray-500">暂无审批内容</div>
      </div>
    </div>
  </app-panel>
</template>

<script lang="ts" setup>
import {ref} from "vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import type DingApprovalDetailDto from "@/application/model/dto/DingApprovalDetailDto.ts";

const props = defineProps<{
  detail: DingApprovalDetailDto;
}>();

const scale = ref(1);
const containerRef = ref<HTMLElement>();

const handleZoomIn = () => {
  if (scale.value < 2) {
    scale.value = Math.min(scale.value + 0.1, 2);
  }
};

const handleZoomOut = () => {
  if (scale.value > 0.5) {
    scale.value = Math.max(scale.value - 0.1, 0.5);
  }
};

const handleWheel = (event: WheelEvent) => {
  if (event.ctrlKey || event.metaKey) {
    event.preventDefault();
    if (event.deltaY < 0) {
      handleZoomIn();
    } else {
      handleZoomOut();
    }
  }
};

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

const isMultiLineText = (value: any): boolean => {
  if (!value || typeof value !== 'string') return false;
  return value.includes('\n') || value.includes('\r\n') || value.includes('\r');
};

const parseTableData = (value: any): any[] => {
  if (!value || typeof value !== 'string') return [];
  const lines = value.split(/\r?\n/).filter(line => line.trim());
  if (lines.length < 2) return [];
  
  const firstLine = lines[0];
  const separator = firstLine.includes('\t') ? '\t' : (firstLine.includes(',') ? ',' : null);
  if (!separator) return [];
  
  const headers = firstLine.split(separator).map(h => h.trim()).filter(h => h);
  if (headers.length < 2) return [];
  
  const data = [];
  for (let i = 1; i < lines.length; i++) {
    const cells = lines[i].split(separator).map(c => c.trim());
    if (cells.length === headers.length) {
      const row: any = {};
      headers.forEach((header, index) => {
        row[header] = cells[index] || '';
      });
      data.push(row);
    }
  }
  return data;
};

const getTableColumns = (data: any[]): string[] => {
  if (!data || data.length === 0) return [];
  return Object.keys(data[0]);
};
</script>

<style scoped>
.approval-content-container {
  @apply w-full h-full overflow-auto;
}

.approval-content-wrapper {
  @apply transition-transform duration-200;
}
</style>

