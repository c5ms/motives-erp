<script setup lang="ts">
import {onMounted, ref} from "vue";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import materialTypeApi from "@/application/api/materialTypeApi.ts";
import XEUtils from "xe-utils/ctor";
import type {MaterialTypeDto} from "@/application/model/dto/MaterialTypeDto";

interface MaterialTypeTreeNode extends MaterialTypeDto {
  children?: MaterialTypeTreeNode[];
}

const props = withDefaults(
  defineProps<{
    modelValue?: string | null;
    clearable?: boolean;
    placeholder?: string;
    disabled?: boolean;
  }>(),
  {
    modelValue: null,
    clearable: true,
    placeholder: "请选择物料分类",
  }
);

const emit = defineEmits<{
  "update:modelValue": [value: string | null];
}>();

const materialTypeCascaderOptions = ref<any[]>([]);

const ensureCode = (nodes: MaterialTypeTreeNode[]): void => {
  nodes.forEach((n) => {
    if (n.code == null && n.id != null) n.code = String(n.id);
    if (n.children?.length) ensureCode(n.children);
  });
};

const loadMaterialTypes = async () => {
  try {
    const result = await materialTypeApi.listAll();
    const fabricList = result.filter((item: MaterialTypeDto) => item.category === MaterialCategory.FABRIC.name);
    const accessoryList = result.filter((item: MaterialTypeDto) => item.category === MaterialCategory.ACCESSORY.name);
    const fabricTree = XEUtils.toArrayTree(fabricList, {parentKey: "parentId", key: "id"});
    const accessoryTree = XEUtils.toArrayTree(accessoryList, {parentKey: "parentId", key: "id"});
    ensureCode(fabricTree);
    ensureCode(accessoryTree);
    materialTypeCascaderOptions.value = [
      {
        id: -1,
        code: "",
        name: SysDictionary.MaterialCategory.findLabel(MaterialCategory.FABRIC.name),
        category: MaterialCategory.FABRIC.name,
        children: fabricTree,
      } as MaterialTypeDto,
      {
        id: -2,
        code: "",
        name: SysDictionary.MaterialCategory.findLabel(MaterialCategory.ACCESSORY.name),
        category: MaterialCategory.ACCESSORY.name,
        children: accessoryTree,
      } as MaterialTypeDto,
    ];
  } catch (e) {
    console.error("加载物料分类失败:", e);
  }
};

const onCascaderChange = (value: string | number | null) => {
  emit("update:modelValue", value != null ? String(value) : null);
};

onMounted(() => {
  loadMaterialTypes();
});
</script>

<template>
  <el-cascader :model-value="modelValue"
               :options="materialTypeCascaderOptions"
               :props="{ value: 'id', label: 'name', children: 'children', checkStrictly: false, emitPath: false }"
               class="w-full"
               :clearable="clearable"
               filterable
               :placeholder="placeholder"
               :disabled="disabled===true?true:undefined"
               @update:model-value="onCascaderChange"
  />
</template>
