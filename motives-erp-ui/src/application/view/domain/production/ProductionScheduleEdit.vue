<template>
  <app-page :is-loading="scheduleDetail.isLoading" :is-ready="scheduleDetail.isReady">
    <hero-header :title="scheduleDetail.data?.id ? `排产 #${scheduleDetail.data.id}` : '排产详情'">
      <template #meta>
        <span>{{ scheduleDetail.data?.factory?.shortName || '-' }}</span>
        <span>·</span>
        <span>{{ scheduleDetail.data?.style?.bulkStyleNo || '-' }}</span>
        <span>·</span>
        <span>{{ scheduleDetail.data?.scheduleQty }} 件</span>
      </template>
      <template #stats>
        <hero-stat label="排产状态">
          <app-dict-render :dictionary="SysDictionary.ProductionScheduleStatus" :value="scheduleDetail.data?.status" />
        </hero-stat>
        <hero-stat label="已生产">{{ utils.formatter.number(scheduleDetail.data?.producedQty || 0) }}</hero-stat>
        <hero-stat label="进度">{{ progressPercent }}%</hero-stat>
      </template>
    </hero-header>

    <template #buttons></template>

    <div class="space-y-1">
      <div class="flex gap-1">
        <app-panel :icon="InfoFilled" class="w-55" title="款式">
          <style-card :style="scheduleDetail.data?.style" />
        </app-panel>

        <app-panel :icon="Document" class="grow" title="订单及排产">
          <template #buttons>
            <el-button-group v-if="scheduleDetail.data?.status === 'DRAFT'">
              <el-button v-if="!isEditingSchedule" :icon="Edit" type="primary" @click="startEditSchedule()">编辑排产</el-button>
              <el-button v-if="isEditingSchedule" :icon="Check" :loading="isSavingSchedule" type="primary" @click="saveSchedule()">保存</el-button>
              <el-button v-if="isEditingSchedule" :icon="Close" @click="cancelEditSchedule()">取消</el-button>
            </el-button-group>
            <el-divider v-if="scheduleDetail.data?.status === 'DRAFT' && !isEditingSchedule" direction="vertical" />
            <el-button v-if="scheduleDetail.data?.status === 'DRAFT' && !isEditingSchedule" :icon="Promotion" type="success" :disabled="!scheduleDetail.data?.$action?.submit" @click="submitSchedule()">提交</el-button>
            <el-button v-if="scheduleDetail.data?.status === 'DRAFT' && !isEditingSchedule" :icon="RefreshLeft" type="warning" :disabled="!scheduleDetail.data?.$action?.edit" @click="cancelProductionSchedule()">取消排产</el-button>
          </template>
          
          <div class="space-y-2">
            <!-- 查看模式：Descriptions展示 -->
            <el-descriptions v-if="!isEditingSchedule" :column="5" border label-width="7em">
              <el-descriptions-item label="订单编号">
                <bulk-order-link v-if="scheduleDetail.data?.bulkOrder?.no" :no="scheduleDetail.data.bulkOrder.no" />
                <span v-else>-</span>
              </el-descriptions-item>
              <el-descriptions-item label="客户订单号">{{ scheduleDetail.data?.bulkOrder?.po || '-' }}{{ scheduleDetail.data?.bulkOrder?.poItem ? '-' + scheduleDetail.data.bulkOrder.poItem : '' }}</el-descriptions-item>
              <el-descriptions-item label="客户">{{ scheduleDetail.data?.customer?.shortName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="订单数量">{{ utils.formatter.number(scheduleDetail.data?.bulkOrder?.totalOrderQuantity || 0) }} 件</el-descriptions-item>
              <el-descriptions-item label="要求出厂日">
                {{ scheduleDetail.data?.bulkOrder?.requiredFactoryDate ? utils.formatter.date(scheduleDetail.data.bulkOrder.requiredFactoryDate, SystemConsts.format_date) : '-' }}
              </el-descriptions-item>

              <el-descriptions-item label="加工厂">{{ scheduleDetail.data?.factory?.shortName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="工厂交期">
                {{ scheduleDetail.data?.deliveryDate ? utils.formatter.date(scheduleDetail.data.deliveryDate, SystemConsts.format_date) : '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="加工数量">{{ utils.formatter.number(scheduleDetail.data?.scheduleQty || 0) }}</el-descriptions-item>
              <el-descriptions-item label="加工费单价">
                {{ scheduleDetail.data?.unitPrice && scheduleDetail.data?.currency ? utils.formatter.money(scheduleDetail.data.unitPrice, { currency: scheduleDetail.data.currency }) : '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="加工费合计">
                {{ scheduleDetail.data?.productionAmount && scheduleDetail.data?.currency ? utils.formatter.money(scheduleDetail.data.productionAmount, { currency: scheduleDetail.data.currency }) : '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="班组人数">{{ scheduleDetail.data?.teamSize || '-' }}</el-descriptions-item>
              <el-descriptions-item label="班组产量">{{ scheduleDetail.data?.teamOutput || '-' }}</el-descriptions-item>
              <el-descriptions-item label="人均产量">{{ scheduleDetail.data?.perCapitaOutput || '-' }}</el-descriptions-item>
              <el-descriptions-item label="手册编号">
                <span v-if="scheduleDetail.data?.emlHead?.emlNo" class="font-medium">{{ scheduleDetail.data.emlHead.emlNo }}</span>
                <span v-else class="text-gray-400">未选择</span>
              </el-descriptions-item>
              <el-descriptions-item label="合同状态">
                <app-dict-render :dictionary="SysDictionary.ProductionContractStatus" :value="scheduleDetail.data?.contract?.status" />
              </el-descriptions-item>
              <el-descriptions-item v-if="scheduleDetail.data?.contract?.no" label="合同编号">
                <production-contract-link v-if="scheduleDetail.data?.contract?.id" :contract-id="scheduleDetail.data.contract.id" :contract-no="scheduleDetail.data.contract.no">
                  {{ scheduleDetail.data.contract.no }}
                </production-contract-link>
              </el-descriptions-item>
            </el-descriptions>

            <!-- 编辑模式：订单信息展示 + 排产信息表单 -->
            <div v-else class="space-y-2">
              <!-- 订单信息：保持展示 -->
              <el-descriptions :column="5" border label-width="7em">
                <el-descriptions-item label="订单编号">
                  <bulk-order-link v-if="scheduleDetail.data?.bulkOrder?.no" :no="scheduleDetail.data.bulkOrder.no" />
                  <span v-else>-</span>
                </el-descriptions-item>
                <el-descriptions-item label="客户订单号">{{ scheduleDetail.data?.bulkOrder?.po || '-' }}{{ scheduleDetail.data?.bulkOrder?.poItem ? '-' + scheduleDetail.data.bulkOrder.poItem : '' }}</el-descriptions-item>
                <el-descriptions-item label="客户">{{ scheduleDetail.data?.customer?.shortName || '-' }}</el-descriptions-item>
                <el-descriptions-item label="订单数量">{{ utils.formatter.number(scheduleDetail.data?.bulkOrder?.totalOrderQuantity || 0) }} 件</el-descriptions-item>
                <el-descriptions-item label="订单交期">
                  {{ scheduleDetail.data?.bulkOrder?.requiredFactoryDate ? utils.formatter.date(scheduleDetail.data.bulkOrder.requiredFactoryDate, SystemConsts.format_date) : '-' }}
                </el-descriptions-item>
                <el-descriptions-item label="合同状态">
                  <app-dict-render :dictionary="SysDictionary.ProductionContractStatus" :value="scheduleDetail.data?.contract?.status" />
                </el-descriptions-item>
              </el-descriptions>
              
              <!-- 排产信息：可编辑表单 -->
              <el-form ref="scheduleFormRef" :model="scheduleEditData" label-width="7em">
                <el-row :gutter="20">
                  <el-col :span="6">
                    <el-form-item label="生产工厂" prop="factoryId" :rules="[{ required: true, message: '请选择工厂' }]">
                      <factory-select-v2 v-model="scheduleEditData.factoryId" placeholder="请选择工厂" @select="handleFactorySelect" />
                    </el-form-item>
                  </el-col>
                  <el-col :span="6">
                    <el-form-item label="工厂交期" prop="deliveryDate" :rules="[{ required: true, message: '请选择交期' }]">
                      <el-date-picker v-model="scheduleEditData.deliveryDate" type="date" value-format="YYYY-MM-DD" placeholder="选择交期" style="width: 100%" />
                    </el-form-item>
                  </el-col>
                  <el-col :span="6">
                    <el-form-item label="加工费单价" prop="unitPrice">
                      <el-input v-model="scheduleEditData.unitPrice" :controls="false" :min="0" placeholder="请输入单价" type="number" />
                    </el-form-item>
                  </el-col>
                  <el-col :span="6">
                    <el-form-item label="加工费币种" prop="currency">
                      <app-dict-select v-model="scheduleEditData.currency" :dictionary="BizDictionary.Currency" clearable placeholder="请选择币种" />
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-row :gutter="20">
                  <el-col :span="6">
                    <el-form-item label="手册编号">
                      <sas-npts-eml-selector v-model="scheduleEditData.emlHeadId" placeholder="请选择手册编号" />
                    </el-form-item>
                  </el-col>
                  <el-col :span="6">
                    <el-form-item label="班组人数">
                      <el-input v-model="scheduleEditData.teamSize" :min="0" placeholder="请输入" type="number" />
                    </el-form-item>
                  </el-col>
                  <el-col :span="6">
                    <el-form-item label="班组产量">
                      <el-input v-model="scheduleEditData.teamOutput" :min="0" placeholder="请输入" type="number" />
                    </el-form-item>
                  </el-col>
                  <el-col :span="6">
                    <el-form-item label="预估金额">
                      <span class="font-semibold">{{ calculatedScheduleAmount }}</span>
                    </el-form-item>
                  </el-col>
                </el-row>
              </el-form>
            </div>

            <!-- 订单明细表格（两种模式都保留） -->
            <div>
              <div class="text-sm text-gray-500 mb-1">订单明细</div>
              <el-table :data="bulkOrder?.items || []" border size="small" max-height="200">
                <el-table-column label="颜色" prop="color" width="100">
                  <template #default="{ row }">{{ row.color || '-' }}</template>
                </el-table-column>
                <el-table-column label="尺码" prop="size" width="80">
                  <template #default="{ row }">{{ row.size || '-' }}</template>
                </el-table-column>
                <el-table-column label="订单数量" prop="totalQuantity" width="100" align="right" :formatter="appGridFormatter.number()" />
                <el-table-column label="出运情况" width="220">
                  <template #default="{ row }">
                    <progress-line :total="row.totalQuantity || 0" :value="row.deliveredQty || 0" />
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </app-panel>
      </div>

      <app-panel :icon="List" title="用料情况">
        <template #buttons>
          <el-button :icon="Refresh" :loading="materialLoading.isLoading" @click="loadMaterialRequests()">刷新</el-button>
        </template>

        <el-table :data="materialRequests" border  highlight-current-row row-key="id" show-overflow-tooltip native-scrollbar>
          <el-table-column type="expand" width="50">
            <template #default="{ row }">
              <div class="p-4 pl-12 bg-sky-50">
                <el-table :data="row.items || []" border empty-text="暂无 SKU 明细" size="small">
                  <el-table-column label="颜色/尺码" width="150">
                    <template #default="{ row: item }">
                      <div v-if="item.bulkOrderItem" class="space-x-1">
                        <span class="text-blue-600">{{ item.bulkOrderItem.color || '-' }}</span>
                        <span>/</span>
                        <span class="text-green-600">{{ item.bulkOrderItem.size || '-' }}</span>
                      </div>
                      <span v-else>-</span>
                    </template>
                  </el-table-column>
                  <el-table-column label="排产数量" prop="bulkOrderItem.totalQuantity" width="100" align="right" :formatter="appGridFormatter.number()" />
                  <el-table-column label="大货单耗" prop="productionConsumption" width="100" align="right" :formatter="appGridFormatter.number(4)" />
                  <el-table-column label="需求数量" prop="demandQty" width="100" align="right" :formatter="appGridFormatter.number(2)" />
                </el-table>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="用途" prop="bulkMaterial.purpose" width="100" />
          <el-table-column label="开票品名" prop="material.invoiceName" width="100" />
          <el-table-column label="供应商品号" prop="material.supplierArticle" width="120" />
          <el-table-column label="客户品号" prop="material.customerArticle" width="120" />
          <el-table-column label="规格" prop="material.specification" />
          <el-table-column label="成分" prop="material.composition" />
          <el-table-column label="颜色" prop="material.color" width="80" />
          <el-table-column label="分类" prop="bulkMaterial.category" width="80" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)" />
          <el-table-column label="采购单位" prop="material.purchaseUnit" width="80" align="center" :formatter="appGridFormatter.dict(BizDictionary.MaterialUnit)" />
          <el-table-column label="使用单位" prop="material.baseUnit" width="80" align="center" :formatter="appGridFormatter.dict(BizDictionary.MaterialUnit)" />
          <el-table-column label="转换比率" prop="material.conversionRate" width="90" align="right" :formatter="appGridFormatter.number(4)" />
          <el-table-column label="采购单耗" prop="bulkMaterial.purchaseConsumption" width="90" align="right" :formatter="appGridFormatter.number(4)" />
          <el-table-column label="大货单耗" prop="bulkMaterial.productionConsumption" width="90" align="right" :formatter="appGridFormatter.number(4)" />
          <el-table-column label="采购需求量" prop="demandQty" width="100" align="right" :formatter="appGridFormatter.number(2)" />
          <el-table-column label="已采购量" prop="purchaseQty" width="100" align="right" :formatter="appGridFormatter.number(2)" />
          <el-table-column label="待采购量" prop="pendingQty" width="100" align="right" :formatter="appGridFormatter.number(2)" />
          <el-table-column label="采购情况" width="240">
            <template #default="{ row }">
              <progress-line :total="row.demandQty || 0" :value="row.purchaseQty || 0" warning-if-overflow />
            </template>
          </el-table-column>
          <el-table-column label="采购状态" width="100" align="center">
            <template #default="{ row }">
              <app-tag v-if="row.purchaseQty > 0 && row.pendingQty === 0" type="success">已采购</app-tag>
              <app-tag v-else-if="row.purchaseQty === 0" type="danger">未采购</app-tag>
              <app-tag v-else type="warning">待采购</app-tag>
            </template>
          </el-table-column>
          <el-table-column label="到料情况" width="240">
            <template #default="{ row }">
              <progress-line :total="row.productionDemandQty || 0" :value="row.receivedQty || 0" warning-if-overflow />
            </template>
          </el-table-column>
          <el-table-column label="齐料状态" width="140" align="center" fixed="right" v-slot="{ row }">
            <div class="flex items-center justify-center gap-2">
              <app-tag v-if="row.isReady" type="success">已齐料</app-tag>
              <app-tag v-else type="warning">未齐料</app-tag>
              <el-button v-if="!row.isReady" size="small" type="primary" @click="handleMarkReady(row, true)">标记</el-button>
              <el-button v-else size="small" type="warning" @click="handleMarkReady(row, false)">取消</el-button>
            </div>
          </el-table-column>
        </el-table>
      </app-panel>

      <app-panel :icon="Edit" title="生产情况">
        <template #buttons>
          <el-button v-if="!scheduleDetail.isEditing" :disabled="!scheduleDetail.data?.id" :icon="Edit" type="primary" @click="scheduleDetail.startEdit()">编辑</el-button>
          <el-button v-if="scheduleDetail.isEditing" :icon="Check" :loading="scheduleDetail.isWriting" type="success" @click="saveProductionInfo()">保存</el-button>
          <el-button v-if="scheduleDetail.isEditing" :icon="Close" type="primary" @click="scheduleDetail.cancelEdit()">取消</el-button>
          <el-divider v-if="!scheduleDetail.isEditing" direction="vertical" />
          <el-button v-if="!scheduleDetail.isEditing" :icon="Plus" type="primary" @click="openReportDialog()">新建日报</el-button>
          <el-button v-if="!scheduleDetail.isEditing" :icon="Refresh" :loading="reportLoading.isLoading" @click="loadReports()">刷新</el-button>
        </template>

        <div class="flex gap-2 items-stretch">
          <div class="w-90 shrink-0">
            <el-form ref="productionInfoFormRef" :disabled="!scheduleDetail.isEditing" :model="scheduleDetail.data" label-width="7em">
              <el-form-item label="齐料日" prop="materialReadyDate">
                <el-date-picker v-model="scheduleDetail.data.materialReadyDate" :disabled="!scheduleDetail.isEditing" format="YYYY-MM-DD" placeholder="选择齐料日" style="width: 100%" type="date" value-format="YYYY-MM-DD" />
              </el-form-item>
              <el-form-item label="放料日" prop="materialReleaseDate">
                <el-date-picker v-model="scheduleDetail.data.materialReleaseDate" :disabled="!scheduleDetail.isEditing" format="YYYY-MM-DD" placeholder="选择放料日" style="width: 100%" type="date" value-format="YYYY-MM-DD" />
              </el-form-item>
              <el-form-item label="开裁日" prop="actualCuttingDate">
                <el-date-picker v-model="scheduleDetail.data.actualCuttingDate" :disabled="!scheduleDetail.isEditing" format="YYYY-MM-DD" placeholder="选择实际裁剪日" style="width: 100%" type="date" value-format="YYYY-MM-DD" />
              </el-form-item>
              <el-form-item label="投产日" prop="productionStartDate">
                <el-date-picker v-model="scheduleDetail.data.productionStartDate" :disabled="!scheduleDetail.isEditing" format="YYYY-MM-DD" placeholder="选择投产日" style="width: 100%" type="date" value-format="YYYY-MM-DD" />
              </el-form-item>
              <el-form-item label="第一周产能" prop="firstWeekCapacity">
                <el-input v-model.number="scheduleDetail.data.firstWeekCapacity" :disabled="!scheduleDetail.isEditing" placeholder="请输入日产量" type="number" />
              </el-form-item>
              <el-form-item label="第二周产能" prop="secondWeekCapacity">
                <el-input v-model.number="scheduleDetail.data.secondWeekCapacity" :disabled="!scheduleDetail.isEditing" placeholder="请输入日产量" type="number" />
              </el-form-item>
            </el-form>
          </div>
          <div class="grow mb-4">
            <production-report-chart :reports="reports" class="h-full" />
          </div>
        </div>

        <el-table :data="reports" border  highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="日期" prop="reportDate" width="110" align="center" />
          <el-table-column label="班组" prop="productionTeam" width="100" />
          <el-table-column label="在册" prop="registeredCount" width="70" align="right" :formatter="appGridFormatter.number()" />
          <el-table-column label="出勤" prop="attendanceCount" width="70" align="right" :formatter="appGridFormatter.number()" />
          <el-table-column label="裁剪" prop="cuttingQuantity" width="70" align="right" :formatter="appGridFormatter.number()" />
          <el-table-column label="上线" prop="onlineQuantity" width="70" align="right" :formatter="appGridFormatter.number()" />
          <el-table-column label="下线" prop="offlineQuantity" width="70" align="right" :formatter="appGridFormatter.number()" />
          <el-table-column label="整熨" prop="ironingQuantity" width="70" align="right" :formatter="appGridFormatter.number()" />
          <el-table-column label="包装" prop="packagingQuantity" width="70" align="right" :formatter="appGridFormatter.number()" />
          <el-table-column label="备注" prop="remark" min-width="150" />
          <el-table-column label="操作" prop="" width="120" align="center" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="editReport(row)">编辑</el-button>
              <el-button link type="danger" @click="deleteReport(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </app-panel>
    </div>

    <app-editor-window :editor="reportEditor" :title="reportEditor.isCreate ? '新建日报' : '编辑日报'" height="650px" width="800px">
      <app-editor-view :editor="reportEditor" @save="saveReport">
        <template #buttons>
          <el-button v-if="reportEditor.isEdit" :icon="Delete" type="danger" @click="deleteReportFromDialog">删除</el-button>
          <el-button :disabled="!reportEditor.data?.reportDate" :icon="Check" :loading="reportEditor.isWriting" type="primary" @click="saveReport">{{ reportEditor.isCreate ? '保存' : '更新' }}</el-button>
        </template>
        <el-form ref="reportFormRef" :model="reportEditor.data" class="p-4" label-width="7em" @submit.prevent>
          <el-descriptions :column="2" border class="mb-4">
            <el-descriptions-item label="工厂">
              <div>
                <span class="font-medium">{{ scheduleDetail.data?.factory?.shortName || '-' }}</span>
                <span v-if="scheduleDetail.data?.factory?.shortName" class="text-gray-500 ml-2">({{ scheduleDetail.data.factory.shortName }})</span>
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="大货款号">
              <div>
                <span class="font-medium">{{ scheduleDetail.data?.style?.bulkStyleNo || '-' }}</span>
                <span v-if="scheduleDetail.data?.style?.styleName" class="text-gray-500 ml-2">{{ scheduleDetail.data.style.styleName }}</span>
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="颜色">
              <span class="font-medium">{{ scheduleDetail.data?.bulkOrder?.color || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="客户">
              <span class="font-medium">{{ scheduleDetail.data?.customer?.shortName || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="订单编号" :span="2">
              <div class="space-x-4">
                <span v-if="scheduleDetail.data?.bulkOrder?.no" class="font-medium">
                  <bulk-order-link :no="scheduleDetail.data.bulkOrder.no" />
                </span>
                <span v-if="scheduleDetail.data?.bulkOrder?.po" class="text-gray-600">PO: {{ scheduleDetail.data.bulkOrder.po }}{{ scheduleDetail.data?.bulkOrder?.poItem ? '-' + scheduleDetail.data.bulkOrder.poItem : '' }}</span>
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="订单数量">
              <span class="font-medium">{{ utils.formatter.number(scheduleDetail.data?.bulkOrder?.totalOrderQuantity || 0) }} 件</span>
            </el-descriptions-item>
            <el-descriptions-item label="订单交期">
              <span class="font-medium">{{ scheduleDetail.data?.bulkOrder?.requiredFactoryDate ? utils.formatter.date(scheduleDetail.data.bulkOrder.requiredFactoryDate, SystemConsts.format_date) : '-' }}</span>
            </el-descriptions-item>
          </el-descriptions>

          <div class="grid grid-cols-2">
            <el-form-item :rules="[{ required: true, message: '请选择日期', trigger: 'change' }]" label="日期" prop="reportDate">
              <el-date-picker v-model="reportEditor.data.reportDate" :disabled="reportEditor.isEdit" format="YYYY-MM-DD" placeholder="选择日报日期" style="width: 100%" type="date" value-format="YYYY-MM-DD" />
            </el-form-item>
            <el-form-item label="颜色" prop="color">
              <el-input v-model="reportEditor.data.color" class="w-full" disabled maxlength="50" />
            </el-form-item>
            <el-form-item label="生产班组" prop="productionTeam">
              <el-input v-model="reportEditor.data.productionTeam" class="w-full" maxlength="50" placeholder="请输入班组" />
            </el-form-item>
            <el-form-item label="在册人数" prop="registeredCount">
              <el-input v-model.number="reportEditor.data.registeredCount" class="w-full" placeholder="请输入在册人数" type="number" />
            </el-form-item>
            <el-form-item label="出勤人数" prop="attendanceCount">
              <el-input v-model.number="reportEditor.data.attendanceCount" class="w-full" placeholder="请输入出勤人数" type="number" />
            </el-form-item>
            <el-form-item label="裁剪数量" prop="cuttingQuantity">
              <el-input v-model.number="reportEditor.data.cuttingQuantity" class="w-full" placeholder="请输入裁剪数量" type="number" />
            </el-form-item>
            <el-form-item label="上线数量" prop="onlineQuantity">
              <el-input v-model.number="reportEditor.data.onlineQuantity" class="w-full" placeholder="请输入上线数量" type="number" />
            </el-form-item>
            <el-form-item label="下线数量" prop="offlineQuantity">
              <el-input v-model.number="reportEditor.data.offlineQuantity" class="w-full" placeholder="请输入下线数量" type="number" />
            </el-form-item>
            <el-form-item label="整熨数量" prop="ironingQuantity">
              <el-input v-model.number="reportEditor.data.ironingQuantity" class="w-full" placeholder="请输入整熨数量" type="number" />
            </el-form-item>
            <el-form-item label="包装数量" prop="packagingQuantity">
              <el-input v-model.number="reportEditor.data.packagingQuantity" class="w-full" placeholder="请输入包装数量" type="number" />
            </el-form-item>
            <el-form-item class="col-span-2" label="备注" prop="remark">
              <el-input v-model="reportEditor.data.remark" :rows="2" class="w-full" maxlength="500" placeholder="请输入备注" show-word-limit type="textarea" />
            </el-form-item>
          </div>
        </el-form>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref } from 'vue';
import { Check, Close, Delete, Document, Edit, InfoFilled, List, Plus, Promotion, Refresh, RefreshLeft } from '@element-plus/icons-vue';
import AppPage from '@/framework/layout/AppPage.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppTag from '@/framework/component/AppTag.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import utils from '@/framework/util/Utils.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';
import Notifier from '@/framework/util/Notifier.ts';
import type { FormInstance } from 'element-plus';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import productionScheduleApi from '@/application/api/productionScheduleApi.ts';
import productionReportApi from '@/application/api/productionReportApi.ts';
import materialRequestApi from '@/application/api/materialRequestApi.ts';
import bulkOrderApi from '@/application/api/bulkOrderApi.ts';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto';
import type { ProductionReportDto } from '@/application/model/dto/ProductionReportDto';
import type { MaterialRequestDto } from '@/application/model/dto/MaterialRequestDto';
import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto';
import ProductionReportChart from './ProductionReportChart.vue';
import BulkOrderLink from '@/application/view/support/link/BulkOrderLink.vue';
import ProductionContractLink from '@/application/view/support/link/ProductionContractLink.vue';
import ProgressLine from '@/application/view/common/ProgressLine.vue';
import StyleCard from '@/application/view/domain/style/StyleCard.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import SasNptsEmlSelector from '@/application/view/domain/customs/select/SasNptsEmlSelector.vue';
import dayjs from 'dayjs';

const emits = defineEmits<{
  changed: [];
  deleted: [];
}>();
const props = defineProps<{ id: number }>();
const scheduleDetail = useDataDetail<ProductionScheduleDto>();
const reportLoading = useLoading();
const materialLoading = useLoading();
const reports = ref<ProductionReportDto[]>([]);
const materialRequests = ref<MaterialRequestDto[]>([]);
const bulkOrder = ref<BulkOrderDto | null>(null);
const productionInfoFormRef = ref<FormInstance | null>(null);
const reportFormRef = ref<FormInstance | null>(null);
const reportEditor = useDataEditor<ProductionReportDto>();

// 新增：排产编辑相关状态
const isEditingSchedule = ref(false);
const isSavingSchedule = ref(false);
const scheduleFormRef = ref<FormInstance | null>(null);
const scheduleEditData = ref<Partial<ProductionScheduleDto>>({});

const formatScheduleMoney = (amount: number, currency?: string) => utils.formatter.money(amount, { currency: currency || 'CNY', digits: 2 });

const progressPercent = computed(() => {
  const quantity = scheduleDetail.data?.scheduleQty || 0;
  const producedQty = scheduleDetail.data?.producedQty || 0;
  return quantity > 0 ? Math.round((producedQty / quantity) * 100) : 0;
});

const calculatedScheduleAmount = computed(() => {
  const qty = scheduleDetail.data?.scheduleQty || 0;
  const price = scheduleEditData.value.unitPrice || scheduleDetail.data?.unitPrice;
  const currency = scheduleEditData.value.currency || scheduleDetail.data?.currency || 'CNY';
  if (!price || qty <= 0) return '金额待定';
  return utils.formatter.money(Number(price) * qty, { currency, digits: 2 });
});

const loadSchedule = async () => {
  if (!props.id) {
    scheduleDetail.isReady = false;
    return;
  }
  try {
    scheduleDetail.startLoading();
    const data = await productionScheduleApi.getById(props.id);
    scheduleDetail.load(data);
    if (data?.bulkOrderId) {
      const bulkOrderData = await bulkOrderApi.getById(data.bulkOrderId);
      bulkOrder.value = bulkOrderData;
    }
  } finally {
    scheduleDetail.finishLoading();
  }
};

const loadReports = async () => {
  if (!props.id) return;
  try {
    reportLoading.startLoading();
    reports.value = await productionReportApi.listByScheduleId(props.id);
  } finally {
    reportLoading.finishLoading();
  }
};

const loadMaterialRequests = async () => {
  if (!props.id) return;
  try {
    materialLoading.startLoading();
    materialRequests.value = await productionScheduleApi.listMaterialRequests(props.id);
  } finally {
    materialLoading.finishLoading();
  }
};

const handleMarkReady = async (row: MaterialRequestDto, isReady: boolean) => {
    try {
      await materialRequestApi.markReady(row.id!);
    Notifier.messageSuccess(isReady ? '已标记为齐料' : '已取消齐料标记');
    await loadMaterialRequests();
  } catch (e) {
    Notifier.messageError('操作失败');
  }
};

// 新增：排产编辑相关函数
const startEditSchedule = () => {
  isEditingSchedule.value = true;
  scheduleEditData.value = {
    factoryId: scheduleDetail.data?.factoryId,
    deliveryDate: scheduleDetail.data?.deliveryDate,
    currency: scheduleDetail.data?.currency,
    unitPrice: scheduleDetail.data?.unitPrice,
    emlHeadId: scheduleDetail.data?.emlHeadId,
    teamSize: scheduleDetail.data?.teamSize,
    teamOutput: scheduleDetail.data?.teamOutput,
    perCapitaOutput: scheduleDetail.data?.perCapitaOutput,
  };
};

const cancelEditSchedule = () => {
  isEditingSchedule.value = false;
  scheduleEditData.value = {};
};

const saveSchedule = async () => {
  if (!scheduleFormRef.value || !props.id) return;
  try {
    await scheduleFormRef.value.validate();
    isSavingSchedule.value = true;
    await productionScheduleApi.saveSchedule({
      id: props.id,
      ...scheduleEditData.value
    });
    await loadSchedule();
    isEditingSchedule.value = false;
    scheduleEditData.value = {};
    Notifier.messageSuccess('排产已保存');
    emits('changed');
  } catch (e: unknown) {
    console.error('保存排产失败:', e);
    Notifier.messageError((e as Error)?.message ?? '保存排产失败');
  } finally {
    isSavingSchedule.value = false;
  }
};

const submitSchedule = async () => {
  if (!props.id) return;
  try {
    await Notifier.messageConfirm('确认提交排产？提交后禁止拆分。');
    scheduleDetail.startWriting();
    await productionScheduleApi.submit(props.id);
    await loadSchedule();
    Notifier.messageSuccess('排产已提交');
    emits('changed');
  } catch (e) {
    console.error('提交排产失败:', e);
  } finally {
    scheduleDetail.finishWriting();
  }
};

const cancelProductionSchedule = async () => {
  if (!props.id) return;
  try {
    await Notifier.messageConfirm('确认取消排产？');
    scheduleDetail.startWriting();
    await productionScheduleApi.cancelSchedule(props.id);
    await loadSchedule();
    Notifier.messageSuccess('排产已取消');
    emits('changed');
  } catch (e) {
    console.error('取消排产失败:', e);
  } finally {
    scheduleDetail.finishWriting();
  }
};

const handleFactorySelect = (factory: { settlementCurrency?: string } | null) => {
  if (factory?.settlementCurrency && scheduleEditData.value) {
    scheduleEditData.value.currency = factory.settlementCurrency;
  }
};

const saveProductionInfo = async () => {
  if (!props.id) return;
  try {
    await productionInfoFormRef.value?.validate();
    scheduleDetail.startWriting();

    const updated = await productionScheduleApi.updateScheduleProductionInfo(props.id, {
      actualCuttingDate: scheduleDetail.data?.actualCuttingDate || undefined,
      materialReadyDate: scheduleDetail.data?.materialReadyDate || undefined,
      materialReleaseDate: scheduleDetail.data?.materialReleaseDate || undefined,
      productionStartDate: scheduleDetail.data?.productionStartDate || undefined,
      firstWeekCapacity: scheduleDetail.data?.firstWeekCapacity,
      secondWeekCapacity: scheduleDetail.data?.secondWeekCapacity,
    });

    if (updated) {
      scheduleDetail.merge(updated);
      scheduleDetail.endEdit();
      Notifier.messageSuccess('生产信息已保存');
      emits('changed');
    }
  } catch (error) {
    console.error('保存生产信息失败:', error);
  } finally {
    scheduleDetail.finishWriting();
  }
};

const openReportDialog = () => {
  reportEditor.edit({
    reportDate: dayjs().format('YYYY-MM-DD'),
    bulkOrderId: scheduleDetail.data?.bulkOrderId,
    scheduleId: props.id,
    factoryId: scheduleDetail.data?.factoryId,
    color: scheduleDetail.data?.bulkOrder?.color || undefined,
    productionTeam: undefined,
    registeredCount: 0,
    attendanceCount: 0,
    cuttingQuantity: 0,
    onlineQuantity: 0,
    offlineQuantity: 0,
    ironingQuantity: 0,
    packagingQuantity: 0,
    remark: '',
  } as ProductionReportDto);
};

const editReport = (report: ProductionReportDto) => {
  reportEditor.edit(report);
};

const saveReport = async () => {
  if (!reportFormRef.value) return;
  try {
    await reportFormRef.value.validate();
    reportEditor.startWriting();
    const saveData = { ...reportEditor.data } as ProductionReportDto;
    const saved = await productionReportApi.save(saveData);
    Notifier.messageSuccess(reportEditor.isCreate ? '日报已创建' : '日报已更新');
    reportEditor.close();
    await Promise.all([loadSchedule(), loadReports()]);
    emits('changed');
  } catch (error: any) {
    console.error('保存日报失败:', error);
    if (error?.isClientError && error?.httpResponse?.message) {
      return;
    }
    const errorMessage = error?.httpResponse?.message || error?.response?.data?.message || error?.message || '保存日报失败';
    if (errorMessage !== '保存日报失败') {
      Notifier.messageError(errorMessage);
    }
  } finally {
    reportEditor.finishWriting();
  }
};

const deleteReportFromDialog = async () => {
  if (!reportEditor.data?.id) return;
  try {
    await Notifier.messageConfirm('确认删除该日报吗？');
    await productionReportApi.delete(reportEditor.data.id);
    Notifier.messageSuccess('删除成功');
    reportEditor.close();
    await Promise.all([loadSchedule(), loadReports()]);
    emits('changed');
  } catch (error) {
    console.error('删除日报失败:', error);
  }
};

const deleteReport = async (report: ProductionReportDto) => {
  try {
    await Notifier.messageConfirm('确认删除该日报吗？');
    await productionReportApi.delete(report.id!);
    Notifier.messageSuccess('删除成功');
    await Promise.all([loadSchedule(), loadReports()]);
    emits('changed');
  } catch (error) {
    console.error('删除日报失败:', error);
  }
};

onMounted(() => {
  loadSchedule();
  loadReports();
  loadMaterialRequests();
});
</script>
