<!--
  卡片模式模板：列表页用 app-panel 展示
  适用：MaterialPurchaseContractMgr、StyleMgr 等
  参考：MaterialPurchaseContractMgr.vue
-->
<template>
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination show-query-form @query="query">
      <template #form>
        <app-grid-param label="编号">
          <el-input v-model="params.query.no" clearable/>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.XxxStatus"/>
        </app-grid-param>
      </template>
      
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>
      
      <template #buttons>
        <el-button :icon="Search" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" @click="query(true)">重置</el-button>
      </template>
      
      <!-- 卡片模式：grid 布局 + app-panel interactive -->
      <template #data>
        <div class="grid grid-cols-3 xl:grid-cols-4 2xl:grid-cols-5 gap-1 p-1">
          <app-panel
            v-for="item in grid.rows"
            :key="item.id"
            interactive
            @click="() => handleOpen(item)"
          >
            <!-- 标题 -->
            <template #title>
              {{ item.no }}
            </template>
            
            <!-- 操作按钮（@click.stop 防止触发 panel 点击） -->
            <template #buttons>
              <el-button :icon="Copy" circle type="primary" @click.stop="handleCopy(item)"/>
              <el-button :disabled="!XxxService.canDelete(item)" :icon="Delete" circle type="danger" @click.stop="() => handleDelete(item)"/>
            </template>
            
            <!-- 内容：key-value 行 -->
            <div class="space-y-1 text-xs">
              <div class="flex items-center gap-1">
                <span class="text-gray-500 w-18 shrink-0">供应商：</span>
                <span class="font-medium text-gray-800 truncate">{{ item.supplier?.shortName || '-' }}</span>
              </div>
              <div class="flex items-center gap-1">
                <span class="text-gray-500 w-18 shrink-0">金额：</span>
                <span class="font-medium text-gray-800">{{ utils.formatter.money(item.totalAmount) }}</span>
              </div>
            </div>
            
            <!-- 底部：状态 -->
            <template #footer>
              <app-dict-render :dictionary="SysDictionary.XxxStatus" :value="item.status"/>
            </template>
          </app-panel>
        </div>
      </template>
    </app-grid-view>
  </app-page>
  
  <!-- 详情页 -->
  <xxx-edit v-if="id" :id="id" @deleted="backToList"/>
</template>

<script lang="ts" setup>
import { onMounted } from "vue"
import { Plus, Copy, Delete, Search, RefreshLeft } from "@icon-park/vue-next"
import AppPage from "@/framework/component/AppPage.vue"
import AppGridView from "@/framework/component/AppGridView.vue"
import AppGridParam from "@/framework/component/AppGridParam.vue"
import AppPanel from "@/framework/component/AppPanel.vue"
import AppDictRender from "@/framework/component/AppDictRender.vue"
import useDataGrid from "@/framework/util/useDataGrid"
import useDataGridParams from "@/framework/util/useDataGridParams"
import useOpenById from "@/framework/util/useOpenById"
import Notifier from "@/framework/util/Notifier"
import SysDictionary from "@/application/dictionary/SysDictionary"
import XxxService from "@/application/service/XxxService"
import xxxApi from "@/application/api/xxxApi"
import type { XxxDto } from "@/application/model/dto/XxxDto"
import type { XxxQuery } from "@/application/model/query/XxxQuery"
import XxxEdit from './XxxEdit.vue'

const { id, backToList, openById } = useOpenById()
const grid = useDataGrid<XxxDto>()
const params = useDataGridParams<XxxQuery>({})

const handleOpen = (row: XxxDto) => openById(row.id)

const query = async (reset = false) => {
  try {
    reset && params.reset()
    grid.startLoading()
    const result = await xxxApi.query(params.query, grid.pagination)
    grid.updatePage(result)
  } finally {
    grid.finishLoading()
  }
}

const handleCreate = () => {
  // 跳转到新建页或打开弹窗
}

const handleCopy = (row: XxxDto) => {
  // 复制逻辑
}

const handleDelete = async (row: XxxDto) => {
  await Notifier.messageConfirm('确定删除？')
  try {
    await xxxApi.delete(row.id!)
    await query()
  } 
}

onMounted(query)
</script>
