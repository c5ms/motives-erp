<template>
  <div class="space-y-3">
    <app-panel v-for="group in groups" :key="group.key" :title="group.label">
      <template #buttons>
        <el-checkbox :model-value="isGroupAllChecked(group)" :indeterminate="isGroupIndeterminate(group)" @change="(val: boolean) => toggleGroup(group, val)">全选</el-checkbox>
      </template>
      <el-checkbox-group v-model="selected" class="flex flex-wrap gap-x-4 gap-y-1">
        <el-checkbox v-for="item in group.items" :key="item.code" :label="item.code">
          <span class="inline-block min-w-[4em] text-sm">{{ item.label }}</span>
        </el-checkbox>
      </el-checkbox-group>
    </app-panel>
  </div>
</template>

<script lang="ts" setup>
import { computed, watch } from "vue";
import permissions from "@/application/common/permissions.ts";
import type { Security } from "@/framework/util/security.ts";
import AppPanel from "@/framework/component/AppPanel.vue";

const props = defineProps<{ modelValue: string[] }>();
const emit = defineEmits<{ "update:modelValue": [value: string[]] }>();

const permissionList = Object.values(permissions) as Security[];
const validCodeSet = new Set(permissionList.map((p) => p.code));

function onlyValid(codes: string[]): string[] {
  return codes.filter((c) => validCodeSet.has(c));
}

const selected = computed({
  get: () => onlyValid(props.modelValue ?? []),
  set: (v: string[]) => emit("update:modelValue", v),
});

watch(
  () => props.modelValue,
  (val) => {
    const list = val ?? [];
    const filtered = onlyValid(list);
    if (filtered.length !== list.length) emit("update:modelValue", filtered);
  },
  { immediate: true },
);

const groups = computed(() => {
  const map = new Map<string, { key: string; label: string; items: Security[] }>();
  for (const p of permissionList) {
    const key = p.group;
    let g = map.get(key);
    if (!g) {
      g = { key, label: key, items: [] };
      map.set(key, g);
    }
    g.items.push(p);
  }
  return Array.from(map.values());
});

function isGroupAllChecked(group: { items: { code: string }[] }): boolean {
  const codes = group.items.map((i) => i.code);
  return codes.length > 0 && codes.every((c) => selected.value.includes(c));
}

function isGroupIndeterminate(group: { items: { code: string }[] }): boolean {
  const codes = group.items.map((i) => i.code);
  const n = codes.filter((c) => selected.value.includes(c)).length;
  return n > 0 && n < codes.length;
}

function toggleGroup(group: { items: { code: string }[] }, checked: boolean): void {
  const codes = new Set(selected.value);
  for (const item of group.items) {
    if (checked) codes.add(item.code);
    else codes.delete(item.code);
  }
  emit("update:modelValue", Array.from(codes));
}
</script>
