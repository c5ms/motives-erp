<template>
  <app-page>
    <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="关键字">
          <el-input v-model="params.query.keyword" clearable placeholder="单号/物料名称" />
        </app-grid-param>
        <app-grid-param label="分类">
          <el-select v-model="params.query.category" clearable placeholder="全部">
            <el-option label="面料" value="FABRIC" />
            <el-option label="辅料" value="ACCESSORY" />
          </el-select>
        </app-grid-param>
        <app-grid-param label="状态">
          <el-select v-model="params.query.status" clearable placeholder="全部">
            <el-option label="未完成" value="PENDING" />
            <el-option label="已完成" value="COMPLETED" />
          </el-select>
        </app-grid-param>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id">
          <el-table-column label="申请单号" prop="no" width="120" />
          <el-table-column label="打样单号" prop="sampleOrderNo" width="120" />
          <el-table-column label="供应商" prop="supplierName" width="120" />
          <el-table-column label="物料信息" min-width="200">
            <template #default="{ row }">
              <material-cell v-if="row.material" :material="row.material" :border="true" :show-main="true" />
              <span v-else>{{ row.materialName || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="分类" prop="category" width="60">
            <template #default="{ row }">
              {{ row.category === 'FABRIC' ? '面料' : row.category === 'ACCESSORY' ? '辅料' : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="单价" prop="unitPrice" width="100" align="right">
            <template #default="{ row }">
              <span v-if="row.unitPrice">{{ row.unitPrice }}</span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="币种" prop="currency" width="80" align="center">
            <template #default="{ row }">
              <span v-if="row.currency" class="text-xs">{{ bizDictionary.Currency.findLabel(row.currency) }}</span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="采购单耗" prop="purchaseConsumption" width="80" align="right">
            <template #default="{ row }">
              {{ row.purchaseConsumption ?? '-' }}
            </template>
          </el-table-column>
          <el-table-column label="需求量" prop="demandQty" width="80" align="right" />
          <el-table-column label="采购数量" prop="purchaseQty" width="120" align="center">
            <template #default="{ row }">
              <el-input-number
                v-if="row.status === 'PENDING'"
                v-model="row.purchaseQty"
                :precision="2"
                :min="0"
                size="small"
                controls-position="right"
                @change="handleUpdatePurchaseQty(row)"
              />
              <span v-else>{{ row.purchaseQty ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="采购进度" width="180">
            <template #default="{ row }">
              <div v-if="row.status === 'PENDING'" class="cursor-pointer hover:bg-gray-50 p-1 rounded" @click="handleEditPurchaseQty(row)">
                <progress-line
                  :value="row.purchaseQty || 0"
                  :total="row.demandQty || 0"
                  :warning-if-overflow="true"
                />
              </div>
              <div v-else>
                <progress-line
                  :value="row.purchaseQty || 0"
                  :total="row.demandQty || 0"
                  :warning-if-overflow="true"
                />
              </div>
            </template>
          </el-table-column>
          <el-table-column label="状态" prop="status" width="80">
            <template #default="{ row }">
              <el-tag v-if="row.status === 'PENDING'" type="warning" size="small">未完成</el-tag>
              <el-tag v-else-if="row.status === 'COMPLETED'" type="success" size="small">已完成</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button v-if="row.status === 'PENDING'" size="small" type="success" @click="handleConfirmCompleted(row)">标记完成</el-button>
              <el-button v-else size="small" type="warning" @click="handleCancelCompleted(row)">取消完成</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>

      <app-editor-window :editor="qtyEditor" title="编辑采购数量" width="400px">
        <app-editor-view :editor="qtyEditor" @save="savePurchaseQty">
          <template #buttons>
            <el-button :icon="Check" :loading="qtyEditor.isLoading" type="primary" @click="savePurchaseQty">保存</el-button>
          </template>
          <template #default>
            <el-form class="p-4" label-width="7em">
              <el-form-item label="采购数量">
                <el-input-number v-model="qtyEditor.data.purchaseQty" :precision="2" :min="0" controls-position="right" class="w-full" />
              </el-form-item>
            </el-form>
          </template>
        </app-editor-view>
      </app-editor-window>
    </app-grid-view>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted } from 'vue'
import { Check, RefreshLeft, Search } from '@element-plus/icons-vue'
import AppPage from '@/framework/layout/AppPage.vue'
import AppGridView from '@/framework/component/AppGridView.vue'
import AppGridParam from '@/framework/component/AppGridParam.vue'
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue'
import AppEditorView from '@/framework/component/AppEditorView.vue'
import useDataGrid from '@/framework/util/useDataGrid'
import useDataGridParams from '@/framework/util/useDataGridParams'
import useDataEditor from '@/framework/util/useDataEditor'
import sampleMaterialRequestApi from '@/application/api/sampleMaterialRequestApi.ts'
import type { SampleMaterialRequestDto, SampleMaterialRequestStatus, MaterialCategory } from '@/application/model/dto/SampleMaterialRequestDto'
import MaterialCell from '@/application/view/support/cell/MaterialCell.vue'
import ProgressLine from '@/application/view/common/ProgressLine.vue'
import Notifier from '@/framework/util/Notifier.ts'
import bizDictionary from '@/application/dictionary/BizDictionary.ts'

const grid = useDataGrid<SampleMaterialRequestDto>()
const params = useDataGridParams<{ keyword?: string; category?: MaterialCategory; status?: SampleMaterialRequestStatus }>({})
const qtyEditor = useDataEditor<SampleMaterialRequestDto>()

const query = async (reset = false) => {
  if (reset) params.reset()
  grid.startLoading()
  try {
    const result = await sampleMaterialRequestApi.query(params.query.keyword, params.query.category, params.query.status, grid.pagination)
    grid.queryResult.items = result.items ?? []
    grid.queryResult.total = result.total ?? 0
  } finally {
    grid.finishLoading()
  }
}

const handleEditPurchaseQty = (row: SampleMaterialRequestDto) => {
  qtyEditor.edit({ ...row })
}

const savePurchaseQty = async () => {
  if (!qtyEditor.data.id) return
  try {
    qtyEditor.startWriting()
    const updated = await sampleMaterialRequestApi.updatePurchaseQty(qtyEditor.data.id, qtyEditor.data.purchaseQty || 0)
    qtyEditor.addSuccess('采购数量已更新')
    qtyEditor.close()
    await query()
  } catch (e) {
    qtyEditor.addError(e as Error)
  } finally {
    qtyEditor.finishWriting()
  }
}

const handleUpdatePurchaseQty = async (row: SampleMaterialRequestDto) => {
  if (!row.id || row.purchaseQty === undefined) return
  try {
    grid.startLoading()
    const updated = await sampleMaterialRequestApi.updatePurchaseQty(row.id, row.purchaseQty)
    row.purchaseDiff = updated.purchaseDiff
    row.isOverPurchase = updated.isOverPurchase
    Notifier.messageSuccess('采购数量已更新')
  } catch (e) {
    Notifier.messageError('更新失败：' + (e as Error).message)
    await query()
  } finally {
    grid.finishLoading()
  }
}

const handleConfirmCompleted = async (row: SampleMaterialRequestDto) => {
  await Notifier.messageConfirm('确认标记完成？')
  try {
    grid.startLoading()
    await sampleMaterialRequestApi.confirmCompleted(row.id!)
    row.status = 'COMPLETED'
    Notifier.messageSuccess('已标记完成')
  } catch (e) {
    Notifier.messageError('操作失败：' + (e as Error).message)
  } finally {
    grid.finishLoading()
  }
}

const handleCancelCompleted = async (row: SampleMaterialRequestDto) => {
  await Notifier.messageConfirm('确认取消完成？')
  try {
    grid.startLoading()
    await sampleMaterialRequestApi.cancelCompleted(row.id!)
    row.status = 'PENDING'
    Notifier.messageSuccess('已取消完成')
  } catch (e) {
    Notifier.messageError('操作失败：' + (e as Error).message)
  } finally {
    grid.finishLoading()
  }
}

onMounted(query)
</script>