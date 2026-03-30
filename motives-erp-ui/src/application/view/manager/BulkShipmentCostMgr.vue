<template>
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="params.query.customerId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="款号">
          <style-select-v2 v-model="params.query.styleId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.BulkShipmentCostStatus" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="创建时间">
          <el-date-picker v-model="params.query.createAtStart" clearable placeholder="开始日期" type="date" value-format="YYYY-MM-DD"/>
        </app-grid-param>
        <app-grid-param label="至">
          <el-date-picker v-model="params.query.createAtEnd" clearable placeholder="结束日期" type="date" value-format="YYYY-MM-DD"/>
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="状态" prop="status" width="90" align="center" fixed="left">
            <template #default="{row}">
              <app-dict-render :dictionary="SysDictionary.BulkShipmentCostStatus" :value="row.status"/>
            </template>
          </el-table-column>
          <el-table-column label="编号" prop="no" width="150" fixed="left"
            :formatter="appGridFormatter.link(handleOpen)"/>
          <el-table-column label="客户" width="120">
            <template #default="{row}">{{ row.customer?.shortName ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="款号" width="100">
            <template #default="{row}">{{ row.style?.styleNo ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="出货单数" width="90" align="center">
            <template #default="{row}">{{ row.shipments?.length ?? 0 }}</template>
          </el-table-column>
          <el-table-column label="总数量" prop="totalShipQuantity" width="90" align="right" :formatter="appGridFormatter.number(0)"/>
          <el-table-column label="总成本" prop="totalCost" width="110" align="right" :formatter="appGridFormatter.money(2)"/>
          <el-table-column label="单位成本" prop="unitCost" width="100" align="right" :formatter="appGridFormatter.money(2)"/>
          <el-table-column label="创建时间" prop="createAt" width="160" align="center" :formatter="appGridFormatter.date()"/>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="100">
            <el-button-group>
              <el-button type="primary" link @click="handleOpen(row)">详情</el-button>
              <el-button v-if="row.$action?.delete" type="danger" link @click="handleDelete(row)">删除</el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="creator" title="创建走货成本单" width="900px">
      <div class="flex flex-col size-full">
        <div class="p-4 grow overflow-auto">
          <el-form ref="createForm" :model="creator.data" label-width="7em">
            <div class="grid grid-cols-2 gap-4 mb-4">
              <el-form-item :rules="[{ required: true, message: '请选择客户' }]" label="客户" prop="customerId">
                <customer-select-v2 v-model="creator.data.customerId" clearable placeholder="请选择客户" @change="onCustomerChange"/>
              </el-form-item>
              <el-form-item :rules="[{ required: true, message: '请选择款式' }]" label="款式" prop="styleId">
                <style-select-v2 v-model="creator.data.styleId" clearable placeholder="请选择款式" @change="onStyleChange"/>
              </el-form-item>
            </div>
          </el-form>

          <template v-if="creator.data.customerId && creator.data.styleId">
            <div class="space-y-4">
              <div class="bg-blue-50 rounded-lg p-3">
                <div class="flex items-center gap-2 mb-2 text-blue-700 font-medium">
                  <el-icon><Document /></el-icon>
                  <span>待做成本出货单统计</span>
                </div>
                <div class="flex items-center justify-center gap-8">
                  <div class="text-center">
                    <div class="text-2xl font-bold text-blue-600">{{ availableShipments.length }}</div>
                    <div class="text-xs text-gray-500">可做成本出货单</div>
                  </div>
                  <div class="text-center">
                    <div class="text-2xl font-bold text-green-600">{{ totalAvailableQty }}</div>
                    <div class="text-xs text-gray-500">待做成本总数量</div>
                  </div>
                </div>
              </div>

              <div v-if="availableShipments.length > 0" class="border rounded">
                <div class="text-sm text-gray-500 px-3 py-2 border-b bg-gray-50">出货单列表（已生效且未做成本）</div>
                <el-table :data="availableShipments" border size="small" max-height="300">
                  <el-table-column label="发票号" prop="invoiceNo" width="140"/>
                  <el-table-column label="订单号" width="130">
                    <template #default="{row}">{{ row.productionSchedule?.bulkOrder?.no ?? '-' }}</template>
                  </el-table-column>
                  <el-table-column label="客户订单号" width="120">
                    <template #default="{row}">{{ [row.productionSchedule?.bulkOrder?.po, row.productionSchedule?.bulkOrder?.poItem].filter(Boolean).join('-') || '-' }}</template>
                  </el-table-column>
                  <el-table-column label="排产工厂" width="100">
                    <template #default="{row}">{{ row.productionSchedule?.factory?.shortName ?? row.productionSchedule?.factory?.name ?? '-' }}</template>
                  </el-table-column>
                  <el-table-column label="出货日期" prop="shipDate" width="100" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
                  <el-table-column label="出货数量" prop="shipQuantity" width="100" align="right" :formatter="appGridFormatter.number(0)"/>
                  <el-table-column label="最后走货" prop="isFinal" width="85" align="center" :formatter="appGridFormatter.yesOrNo('最后走货', '分批走货')"/>
                  <el-table-column label="币种" width="60" align="center">
                    <template #default="{row}">{{ row.productionSchedule?.bulkOrder?.currency ?? '-' }}</template>
                  </el-table-column>
                </el-table>
              </div>

              <div v-else class="text-center py-8 text-gray-400">
                <el-icon :size="48"><Box /></el-icon>
                <div class="mt-3">该客户+款式下暂无待做成本的出货单</div>
              </div>
            </div>
          </template>

          <template v-else>
            <div class="text-center py-12 text-gray-400">
              <el-icon :size="48"><DocumentCopy /></el-icon>
              <div class="mt-3">请选择客户和款式以查看待做成本出货单</div>
            </div>
          </template>
        </div>
        <div class="flex justify-end gap-2 p-4 border-t bg-gray-50">
          <el-button @click="creator.close()">取消</el-button>
          <el-button :icon="Check" :disabled="availableShipments.length === 0" :loading="creator.isLoading" type="primary" @click="save">创建并进入编辑</el-button>
        </div>
      </div>
    </app-editor-window>
  </app-page>

  <bulk-shipment-cost-edit v-if="id" :id="id" @deleted="backToList"/>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, useTemplateRef, watch } from 'vue'
import { Box, Check, Document, DocumentCopy, Plus, RefreshLeft, Search } from '@element-plus/icons-vue'
import type { FormInstance } from 'element-plus'
import AppPage from '@/framework/layout/AppPage.vue'
import AppGridView from '@/framework/component/AppGridView.vue'
import AppGridParam from '@/framework/component/AppGridParam.vue'
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue'
import AppDictSelect from '@/framework/component/AppDictSelect.vue'
import AppDictRender from '@/framework/component/AppDictRender.vue'
import useDataGrid from '@/framework/util/useDataGrid'
import useDataGridParams from '@/framework/util/useDataGridParams'
import useDataEditor from '@/framework/util/useDataEditor'
import { useOpenById } from '@/framework/util/useOpenById'
import Notifier from '@/framework/util/Notifier'
import appGridFormatter from '@/framework/component/AppGridFormatter'
import SysDictionary from '@/application/dictionary/SysDictionary'
import { SystemFormats } from '@/application/common/const'
import bulkShipmentCostApi from '@/application/api/bulkShipmentCostApi'
import type { BulkShipmentCostDto } from '@/application/model/dto/BulkShipmentCostDto'
import type { BulkShipmentCostQuery } from '@/application/model/query/BulkShipmentCostQuery'
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto'
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue'
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue'
import BulkShipmentCostEdit from '@/application/view/domain/shipment/BulkShipmentCostEdit.vue'
import { get } from '@vueuse/core'

const { id, backToList, openById } = useOpenById()
const creator = useDataEditor<{ customerId?: number; styleId?: number }>()
const grid = useDataGrid<BulkShipmentCostDto>()
const params = useDataGridParams<BulkShipmentCostQuery>({ createAtStart: undefined, createAtEnd: undefined })
const createForm = useTemplateRef<FormInstance>('createForm')
const availableShipments = ref<BulkShipmentDto[]>([])
const loadingAvailable = ref(false)

const totalAvailableQty = computed(() => {
  return availableShipments.value.reduce((sum, s) => sum + (s.shipQuantity ?? 0), 0)
})

const handleOpen = (row: BulkShipmentCostDto) => openById(row.id)

const query = async (reset = false) => {
  try {
    if (reset) params.reset()
    grid.startLoading()
    const result = await bulkShipmentCostApi.query(params.query, grid.pagination)
    grid.updatePage(result)
  } catch (error) {
    Notifier.messageError((error as Error).message || '查询失败')
  } finally {
    grid.finishLoading()
  }
}

const handleCreate = () => {
  creator.edit({ customerId: undefined, styleId: undefined })
  availableShipments.value = []
}

const loadAvailableShipments = async () => {
  if (!creator.data.customerId || !creator.data.styleId) {
    availableShipments.value = []
    return
  }
  try {
    loadingAvailable.value = true
    availableShipments.value = await bulkShipmentCostApi.listAvailableShipments(
      creator.data.customerId,
      creator.data.styleId
    )
  } catch (error) {
    Notifier.messageError((error as Error).message || '查询出货单失败')
  } finally {
    loadingAvailable.value = false
  }
}

const onCustomerChange = () => {
  loadAvailableShipments()
}

const onStyleChange = () => {
  loadAvailableShipments()
}

watch(
  () => [creator.data.customerId, creator.data.styleId],
  () => {
    if (creator.data.customerId && creator.data.styleId) {
      loadAvailableShipments()
    }
  }
)

const save = async () => {
  await get(createForm)?.validate()
  if (availableShipments.value.length === 0) {
    Notifier.messageWarning('该客户+款式下没有可做成本的出货单')
    return
  }
  try {
    creator.startWriting()
    const saved = await bulkShipmentCostApi.create(creator.data.customerId!, creator.data.styleId!)
    creator.close()
    Notifier.messageSuccess('创建成功')
    openById(saved.id)
  } catch (error) {
    Notifier.showError(error as Error)
  } finally {
    creator.finishWriting()
  }
}

const handleDelete = async (row: BulkShipmentCostDto) => {
  await Notifier.messageConfirm('确定删除？')
  try {
    await bulkShipmentCostApi.delete(row.id!)
    Notifier.messageSuccess('已删除')
    await query()
  } catch (error) {
    Notifier.showError(error as Error)
  }
}

onMounted(query)
</script>