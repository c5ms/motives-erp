<template>
  <el-link type="primary" @click="showDialog = true">
    <slot>{{ factoryName }}</slot>
  </el-link>
  <app-window v-model="showDialog" title="工厂详情" width="800px" height="300px" @close="showDialog = false">
    <div v-if="factoryDetail.isLoading" class="text-center py-8">加载中...</div>
    <div v-else-if="factoryDetail.isReady && factoryDetail.data" class="space-y-4 p-4">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="工厂名称" :span="2">{{ factoryDetail.data.name }}</el-descriptions-item>
        <el-descriptions-item label="工厂简称">{{ factoryDetail.data.shortName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <app-dict-render :dictionary="SysDictionary.PartnerStatus" :value="factoryDetail.data.status"/>
        </el-descriptions-item>
        <el-descriptions-item label="统一信用代码">{{ factoryDetail.data.unifiedCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="地址">{{ factoryDetail.data.address || '-' }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ factoryDetail.data.phone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="传真">{{ factoryDetail.data.fax || '-' }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ factoryDetail.data.email || '-' }}</el-descriptions-item>
        <el-descriptions-item label="所属国家">{{ factoryDetail.data.country || '-' }}</el-descriptions-item>
        <el-descriptions-item label="所属地区">{{ factoryDetail.data.region || '-' }}</el-descriptions-item>
        <el-descriptions-item label="开户银行">{{ factoryDetail.data.bank || '-' }}</el-descriptions-item>
        <el-descriptions-item label="银行账号">{{ factoryDetail.data.bankAccount || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ factoryDetail.data.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <div v-if="factoryDetail.data.contacts && factoryDetail.data.contacts.length > 0">
        <div class="text-lg font-semibold mb-2 border-b border-b-gray-300">联系人信息</div>
        <el-table :data="factoryDetail.data.contacts" border>
          <el-table-column label="联系人姓名" prop="contactName" width="180"/>
          <el-table-column label="联系电话" prop="contactPhone" width="180"/>
          <el-table-column label="传真" prop="contactFax" width="180"/>
          <el-table-column label="邮箱" prop="contactEmail" width="200"/>
          <el-table-column label="备注" prop="contactRemark" min-width="200"/>
        </el-table>
      </div>
    </div>
    <div v-else-if="!factoryDetail.isLoading" class="text-center py-8 text-gray-500">工厂不存在</div>
  </app-window>
</template>

<script setup lang="ts">
import {ref, watch} from "vue";
import type FactoryDto from "@/application/model/dto/FactoryDto";
import factoryApi from "@/application/api/factoryApi.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import AppWindow from "@/framework/component/AppWindow.vue";

const props = defineProps<{
  factoryId?: number | null;
  factoryName?: string;
}>()

const showDialog = ref(false);
const factoryDetail = useDataDetail<FactoryDto>();

const loadFactory = async () => {
  if (!props.factoryId) {
    return;
  }
  try {
    factoryDetail.startLoading();
    const factory = await factoryApi.getById(props.factoryId);
    factoryDetail.load(factory);
  } finally {
    factoryDetail.finishLoading();
  }
};

watch(showDialog, (newVal) => {
  if (newVal) {
    loadFactory();
  }
});
</script>

<style scoped>
.text-primary {
  color: var(--el-color-primary);
}
</style>
