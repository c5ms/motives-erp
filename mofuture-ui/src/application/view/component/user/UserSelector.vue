<template>
  <app-selector :selector="selector" :disabled="props.disabled" @opened="handleQuery">
    <template #label>
      <user-title :user="selector.data!"/>
    </template>
    <template #data>
      <app-grid-view :grid="dataGrid" @query="handleQuery" pagination>
        <template #title>
          <el-input v-model="dataQuery.query.realName" clearable>
            <template #prepend>姓名包含</template>
          </el-input>
        </template>
        <template #buttons>
          <el-button type="primary" :icon="Search" @click="handleQuery">查询</el-button>
          <el-button type="primary" :icon="Undo" @click="resetQuery()">重置</el-button>
        </template>
        <template #data>
          <div class="space-y-1 p-1 grid xl:grid-cols-2 2xl:grid-cols-3 gap-2">
            <user-card v-for="user in dataGrid.rows" @click="handleSelect(user)" :user="user"/>
          </div>

          <!-- 空状态 -->
          <div v-if="dataGrid.rows.length === 0" class="text-center py-12">
            <el-empty description="暂无用户数据"/>
          </div>
        </template>
      </app-grid-view>
    </template>
  </app-selector>
</template>

<script setup lang="ts">
import {Search, Undo} from "@icon-park/vue-next";
import userApi, {type User, type UserQuery} from "@/application/api/userApi.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppSelector from "@/framework/component/AppSelector.vue";
import {set, watchThrottled} from "@vueuse/core";
import useDataSelector from "@/framework/util/useDataSelector.ts";
import UserCard from "@/application/view/component/user/UserCard.vue";
import UserTitle from "@/application/view/component/user/UserTitle.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";

const input = defineModel<number>()
const props = defineProps<{
  disabled?: boolean;
}>()

const selector = useDataSelector<User>()
const dataQuery = useDataGridParams<UserQuery>({})
const dataGrid = useDataGrid<User>();

const resetQuery = () => {
  dataQuery.reset()
  handleQuery();
}

const handleQuery = async () => {
  try {
    dataGrid.startLoading();
    const result = await userApi.query(dataQuery.query, dataGrid.paginationQuery);
    dataGrid.updatePage(result)
  } finally {
    dataGrid.finishLoading();
  }
};

const handleLoad = async () => {
  if (!input.value) {
    selector.clear()
    return
  }
  try {
    selector.startLoading();
    const user = await userApi.getById(input.value!)
    handleSelect(user)
  } finally {
    selector.stopLoading()
  }
}

const handleSelect = (user: User) => {
  selector.select(user)
  set(input, user.id)
}

watchThrottled(
  () => input.value,
  () => handleLoad(),
  {throttle: 150, immediate: true},
)
</script> 
