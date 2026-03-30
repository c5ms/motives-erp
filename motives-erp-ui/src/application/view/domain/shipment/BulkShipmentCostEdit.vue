<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">
    <template #buttons>
<el-button-group>
        <el-button v-if="canRecalculate" :icon="Refresh" :loading="recalculating" type="primary" @click="handleRecalculate">重新计算</el-button>
        <el-button :disabled="!detail.data?.$action?.submit" :icon="Upload" :loading="detail.isWriting" type="primary" @click="handleSubmit">提交</el-button>
        <el-button :disabled="!detail.data?.$action?.revoke" :icon="RefreshLeft" :loading="detail.isWriting" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button :disabled="!detail.data?.$action?.delete" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>

    <hero-header :title="detail.data?.no ?? '走货成本单'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data?.customer?.shortName ?? '-' }}</span>
          <span>·</span>
          <span>{{ detail.data?.style?.styleNo ?? '-' }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.BulkShipmentCostStatus" :value="detail.data?.status" text/>
        </hero-stat>
        <hero-stat label="出货单数">{{ detail.data?.totalShipQuantity ?? detail.data?.shipments?.length ?? 0 }}</hero-stat>
        <hero-stat label="总数量">{{ utils.formatter.number(detail.data?.totalShipQuantity, {digits: 0}) }}</hero-stat>
        <hero-stat label="总成本">{{ utils.formatter.money(detail.data?.totalCostUsd, {digits: 2}) }} USD</hero-stat>
        <hero-stat label="单位成本">{{ utils.formatter.money(detail.data?.unitCostUsd, {digits: 2}) }} USD</hero-stat>
      </template>
    </hero-header>

    <div class="space-y-1">
      <app-panel :icon="Document" title="基本信息">
        <el-descriptions :column="4" border label-width="8em">
          <el-descriptions-item label="成本单编号">{{ detail.data?.no ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="客户">{{ detail.data?.customer?.shortName ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="款号">{{ detail.data?.style?.styleNo ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="款描">{{ detail.data?.style?.styleDescription ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ detail.data?.createAt ? utils.formatter.date(detail.data.createAt, SystemFormats.datetime) : '-' }}</el-descriptions-item>
        </el-descriptions>
      </app-panel>

      <app-panel :icon="Coin" title="成本汇总">
        <template #buttons>
          <el-button-group>
            <el-button v-if="!detail.isEditing && canEditCost" :icon="Edit" :loading="detail.isWriting" type="primary" @click="detail.startEdit()">编辑</el-button>
            <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSaveCost">保存</el-button>
            <el-button v-if="detail.isEditing" :icon="Back" :loading="detail.isWriting" type="primary" @click="handleCancelEdit">取消</el-button>
          </el-button-group>
        </template>

        <el-form ref="costForm" :disabled="!detail.isEditing" :model="detail.data" class="grid grid-cols-4" label-width="7em">
          <el-form-item label="物料成本">
            <el-input :model-value="detail.data?.materialCostUsd" disabled>
              <template #append>USD</template>
            </el-input>
          </el-form-item>
          <el-form-item label="加工成本">
            <el-input :model-value="detail.data?.processingCostUsd" disabled>
              <template #append>USD</template>
            </el-input>
          </el-form-item>
          <el-form-item :rules="[{type: 'number', min: 0, message: '请输入有效数字'}]" label="出运成本" prop="shippingCost">
            <el-input v-model.number="detail.data!.shippingCost" :disabled="!detail.isEditing">
              <template #append>USD</template>
            </el-input>
          </el-form-item>
          <el-form-item :rules="[{type: 'number', min: 0, message: '请输入有效数字'}]" label="报关成本" prop="customsCost">
            <el-input v-model.number="detail.data!.customsCost" :disabled="!detail.isEditing">
              <template #append>USD</template>
            </el-input>
          </el-form-item>
          <el-form-item :rules="[{type: 'number', min: 0, message: '请输入有效数字'}]" label="佣金成本" prop="commissionCost">
            <el-input v-model.number="detail.data!.commissionCost" :disabled="!detail.isEditing">
              <template #append>USD</template>
            </el-input>
          </el-form-item>
          <el-form-item label="总成本">
            <el-input :model-value="detail.data?.totalCostUsd" disabled>
              <template #append>USD</template>
            </el-input>
          </el-form-item>
          <el-form-item label="总数量">
            <el-input :model-value="detail.data?.totalShipQuantity" disabled>
              <template #append>件</template>
            </el-input>
          </el-form-item>
          <el-form-item label="单位成本">
            <el-input :model-value="detail.data?.unitCostUsd" disabled>
              <template #append>USD/件</template>
            </el-input>
          </el-form-item>
        </el-form>
      </app-panel>

      <app-panel v-if="detail.data?.exchangeRates?.length" :icon="Coin" title="币种汇率">
        <template #buttons>
          <el-button v-if="canEditCost" :icon="Check" :loading="savingRates" type="primary" @click="handleSaveRates">保存汇率</el-button>
        </template>
        <div class="mb-2 text-gray-500 text-sm">请输入各币种对美元的汇率，保存后将计算美元成本</div>
        <el-table :data="detail.data.exchangeRates" border size="small" row-key="id">
          <el-table-column label="币种" width="100" align="center">
            <template #default="{row}">
              <app-dict-render v-if="row.currency" :dictionary="BizDictionary.Currency" :value="row.currency" text/>
            </template>
          </el-table-column>
          <el-table-column label="汇率" width="150" align="center">
            <template #default="{row}">
              <el-input-number
                v-if="canEditCost"
                v-model="row.rate"
                :precision="4"
                :min="0"
                :step="0.0001"
                size="small"
                style="width: 120px"
              />
              <span v-else>{{ row.rate?.toFixed(4) ?? '-' }}</span>
            </template>
          </el-table-column>
        </el-table>
      </app-panel>

      <app-panel v-else-if="canEditCost" :icon="Coin" title="币种汇率">
        <div class="text-center py-4 text-gray-500">所有成本均为美元，无需输入汇率</div>
      </app-panel>

      <app-panel :icon="List" title="出货单明细">
        <template #buttons>
          <el-button v-if="canAddShipment" :icon="Plus" size="small" type="primary" @click="openShipmentSelector">添加出货单</el-button>
        </template>
        <el-table v-if="detail.data?.shipments?.length" :data="detail.data.shipments" border size="small" row-key="id">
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
          <el-table-column label="物料成本" prop="materialCost" width="110" align="right" :formatter="appGridFormatter.money()"/>
          <el-table-column label="加工成本" prop="processingCost" width="110" align="right" :formatter="appGridFormatter.money()"/>
          <el-table-column v-if="canRemoveShipment" label="操作" width="80" align="center">
            <template #default="{row}">
              <el-button :icon="Delete" link type="danger" @click="handleRemoveShipment(row)"/>
            </template>
          </el-table-column>
        </el-table>
        <div v-else class="text-center py-8 text-gray-400">暂无可添加的出货单。请确保出货单已在"加工费结算"模块完成结算并生效</div>
      </app-panel>

      <app-panel v-if="detail.data?.exchangeRates?.length" :icon="Coin" title="币种汇率">
        <template #buttons>
          <el-button v-if="canEditCost && !isOnlyUsd" :icon="Check" :loading="savingRates" type="primary" @click="handleSaveRates">保存汇率</el-button>
        </template>
        <div class="mb-2 text-gray-500 text-sm">
          <span v-if="isOnlyUsd">所有成本均为美元，无需汇率转换</span>
          <span v-else>请输入各币种对美元的汇率</span>
        </div>
        <el-table :data="detail.data.exchangeRates" border size="small" row-key="id">
          <el-table-column label="币种" width="80" align="center">
            <template #default="{row}">
              <app-dict-render v-if="row.currency" :dictionary="BizDictionary.Currency" :value="row.currency" text/>
            </template>
          </el-table-column>
          <el-table-column label="物料成本（原币）" width="140" align="right">
            <template #default="{row}">{{ utils.formatter.money(row.materialCostLocal, {digits: 2}) }}</template>
          </el-table-column>
          <el-table-column label="加工成本（原币）" width="140" align="right">
            <template #default="{row}">{{ utils.formatter.money(row.processingCostLocal, {digits: 2}) }}</template>
          </el-table-column>
          <el-table-column label="原币合计" width="130" align="right">
            <template #default="{row}">{{ utils.formatter.money(row.totalCostLocal, {digits: 2}) }}</template>
          </el-table-column>
          <el-table-column label="汇率" width="120" align="center">
            <template #default="{row}">
              <el-input-number
                v-if="canEditCost && !isOnlyUsd"
                v-model="row.rate"
                :precision="4"
                :min="0"
                :step="0.0001"
                size="small"
                style="width: 100px"
              />
              <span v-else>{{ row.rate?.toFixed(4) ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="美元金额" width="130" align="right">
            <template #default="{row}">{{ utils.formatter.money(row.totalCostUsd, {digits: 2}) }}</template>
          </el-table-column>
        </el-table>
      </app-panel>

      <app-panel :icon="Wallet" title="物料成本明细">
        <el-table v-if="materialCosts.length" :data="materialCosts" border size="small" row-key="id">
          <el-table-column label="往来账户" width="100">
            <template #default="{row}">{{ row.company?.name ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="供应商" width="100">
            <template #default="{row}">{{ row.supplier?.shortName ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="加工厂" width="100">
            <template #default="{row}">{{ row.factory?.shortName ?? row.factory?.name ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="发票号" width="140">
            <template #default="{row}">{{ row.shipment?.invoiceNo ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="出货日期" width="100" align="center">
            <template #default="{row}">{{ row.shipment?.shipDate ? utils.formatter.date(row.shipment.shipDate, SystemFormats.date) : '-' }}</template>
          </el-table-column>
          <el-table-column label="物料编码" width="120">
            <template #default="{row}">{{ row.material?.code ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="物料名称" min-width="180">
            <template #default="{row}">{{ row.material?.invoiceName ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="物料分类" width="80" align="center">
            <template #default="{row}">
              <app-dict-render v-if="row.material?.category" :dictionary="SysDictionary.MaterialCategory" :value="row.material.category" text/>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="收料单号" width="120">
            <template #default="{row}">{{ row.receipt?.no ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="最后走货" prop="shipment.isFinal" width="85" align="center" :formatter="appGridFormatter.yesOrNo('最后走货', '分批走货')"/>
          <el-table-column label="消耗数量" width="140" align="right">
            <template #default="{row}">
              <div class="text-right">
                <div>{{ utils.formatter.number(row.consumeQty, {digits: 2}) }} {{ row.baseUnit ?? '' }}</div>
                <div class="text-xs text-gray-400">({{ utils.formatter.number(row.ledgerQty, {digits: 2}) }} {{ row.purchaseUnit ?? '' }})</div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="单价" width="110" align="right">
            <template #default="{row}">{{ row.invoiceUnitPrice != null ? utils.formatter.money(row.invoiceUnitPrice, {digits: 4}) : '-' }}</template>
          </el-table-column>
          <el-table-column label="消耗金额" width="120" align="right">
            <template #default="{row}">{{ row.consumeAmount != null ? utils.formatter.money(row.consumeAmount, {digits: 2}) : '-' }}</template>
          </el-table-column>
          <el-table-column label="币种" width="60" align="center">
            <template #default="{row}">
              <app-dict-render v-if="row.currency" :dictionary="BizDictionary.Currency" :value="row.currency" text/>
              <span v-else>-</span>
            </template>
          </el-table-column>
        </el-table>
        <div v-else class="text-center py-8 text-gray-400">暂无物料成本明细</div>
      </app-panel>

      <app-panel :icon="Coin" title="加工成本明细">
        <el-table v-if="processingCosts.length" :data="processingCosts" border size="small" row-key="id">
          <el-table-column label="往来账户" width="100">
            <template #default="{row}">{{ row.settlementCompany?.name ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="收款工厂" width="100">
            <template #default="{row}">{{ row.paymentFactory?.shortName ?? row.paymentFactory?.name ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="出货单号" prop="no" width="120"/>
          <el-table-column label="发票号" prop="invoiceNo" width="120"/>
          <el-table-column label="走货日期" prop="shipDate" width="90" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="订单编号" width="120">
            <template #default="{row}">{{ row.productionSchedule?.bulkOrder?.no ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="客户PO" width="110">
            <template #default="{row}">{{ [row.productionSchedule?.bulkOrder?.po, row.productionSchedule?.bulkOrder?.poItem].filter(Boolean).join('-') || '-' }}</template>
          </el-table-column>
          <el-table-column label="款号" width="90">
            <template #default="{row}">{{ row.style?.styleNo ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="款名" min-width="150">
            <template #default="{row}">{{ row.style?.styleDescription ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="走货数量" prop="shipQuantity" width="90" align="right" :formatter="appGridFormatter.number(0)"/>
          <el-table-column label="结算数量" prop="settledQty" width="90" align="right" :formatter="appGridFormatter.number(0)"/>
          <el-table-column label="合同单价" width="100" align="right">
            <template #default="{row}">{{ row.productionSchedule?.unitPrice != null ? utils.formatter.money(row.productionSchedule.unitPrice, {digits: 4}) : '-' }}</template>
          </el-table-column>
          <el-table-column label="币种" width="60" align="center">
            <template #default="{row}">
              <app-dict-render v-if="row.productionSchedule?.currency" :dictionary="BizDictionary.Currency" :value="row.productionSchedule.currency" text/>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="结算单价" prop="settledUnitPrice" width="100" align="right" :formatter="appGridFormatter.money()"/>
          <el-table-column label="开票单价" prop="invoiceUnitPrice" width="100" align="right" :formatter="appGridFormatter.money()"/>
          <el-table-column label="扣补款" prop="totalFeeAmount" width="100" align="right" :formatter="appGridFormatter.money()"/>
          <el-table-column label="加工费总额" prop="processingCost" width="110" align="right" :formatter="appGridFormatter.money()"/>
        </el-table>
        <div v-else class="text-center py-8 text-gray-400">暂无加工成本明细</div>
      </app-panel>

      <app-panel :icon="Coin" title="成本汇总">
        <template #buttons>
          <el-button-group>
            <el-button v-if="!detail.isEditing && canEditCost" :icon="Edit" :loading="detail.isWriting" type="primary" @click="detail.startEdit()">编辑</el-button>
            <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSaveCost">保存</el-button>
            <el-button v-if="detail.isEditing" :icon="Back" :loading="detail.isWriting" type="primary" @click="handleCancelEdit">取消</el-button>
          </el-button-group>
        </template>

        <el-form ref="costForm" :disabled="!detail.isEditing" :model="detail.data" class="grid grid-cols-4" label-width="7em">
          <el-form-item label="物料成本">
            <el-input :model-value="detail.data?.materialCostUsd" disabled>
              <template #append>USD</template>
            </el-input>
          </el-form-item>
          <el-form-item label="加工成本">
            <el-input :model-value="detail.data?.processingCostUsd" disabled>
              <template #append>USD</template>
            </el-input>
          </el-form-item>
          <el-form-item :rules="[{type: 'number', min: 0, message: '请输入有效数字'}]" label="出运成本" prop="shippingCost">
            <el-input v-model.number="detail.data!.shippingCost" :disabled="!detail.isEditing">
              <template #append>USD</template>
            </el-input>
          </el-form-item>
          <el-form-item :rules="[{type: 'number', min: 0, message: '请输入有效数字'}]" label="报关成本" prop="customsCost">
            <el-input v-model.number="detail.data!.customsCost" :disabled="!detail.isEditing">
              <template #append>USD</template>
            </el-input>
          </el-form-item>
          <el-form-item :rules="[{type: 'number', min: 0, message: '请输入有效数字'}]" label="佣金成本" prop="commissionCost">
            <el-input v-model.number="detail.data!.commissionCost" :disabled="!detail.isEditing">
              <template #append>USD</template>
            </el-input>
          </el-form-item>
          <el-form-item label="总成本">
            <el-input :model-value="detail.data?.totalCostUsd" disabled>
              <template #append>USD</template>
            </el-input>
          </el-form-item>
          <el-form-item label="总数量">
            <el-input :model-value="detail.data?.totalShipQuantity" disabled>
              <template #append>件</template>
            </el-input>
          </el-form-item>
          <el-form-item label="单位成本">
            <el-input :model-value="detail.data?.unitCostUsd" disabled>
              <template #append>USD/件</template>
            </el-input>
          </el-form-item>
        </el-form>
      </app-panel>
    </div>

    <el-dialog v-model="showShipmentSelector" title="选择出货单" width="900px" @open="onDialogOpen">
      <el-table
        ref="availableTableRef"
        :data="availableShipments"
        border
        empty-text='暂无可添加的出货单。请确保出货单已在"加工费结算"模块完成结算并生效'
        row-key="id"
        @selection-change="handleSelectionChange"
      >
        <el-table-column align="center" type="selection" width="50"/>
        <el-table-column label="发票号" prop="invoiceNo" width="140"/>
        <el-table-column label="出货日期" prop="shipDate" width="100" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
        <el-table-column label="出货数量" prop="shipQuantity" width="100" align="right" :formatter="appGridFormatter.number(0)"/>
        <el-table-column label="排产工厂" width="100">
          <template #default="{row}">{{ row.productionSchedule?.factory?.shortName ?? row.productionSchedule?.factory?.name ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="订单号" width="130">
          <template #default="{row}">{{ row.productionSchedule?.bulkOrder?.no ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="客户订单号" width="120">
          <template #default="{row}">{{ [row.productionSchedule?.bulkOrder?.po, row.productionSchedule?.bulkOrder?.poItem].filter(Boolean).join('-') || '-' }}</template>
        </el-table-column>
        <el-table-column label="颜色" width="80">
          <template #default="{row}">{{ row.productionSchedule?.bulkOrder?.color ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="最后走货" prop="isFinal" width="85" align="center" :formatter="appGridFormatter.yesOrNo('走货完成', '分批走货')"/>
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选择 {{ selectedShipmentIds.length }} 个出货单，共 {{ selectedTotalQty }} 件</span>
          <div class="flex gap-2">
            <el-button @click="showShipmentSelector = false">取消</el-button>
            <el-button :disabled="selectedShipmentIds.length === 0" :loading="addingShipments" type="primary" @click="handleConfirmAdd">确定添加</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, useTemplateRef, watch } from 'vue'
import { Back, Check, Coin, Delete, Document, Edit, List, Plus, Refresh, RefreshLeft, Upload, Wallet } from '@element-plus/icons-vue'
import type { FormInstance } from 'element-plus'
import AppPage from '@/framework/layout/AppPage.vue'
import AppPanel from '@/framework/component/AppPanel.vue'
import HeroHeader from '@/application/view/common/HeroHeader.vue'
import HeroStat from '@/application/view/common/HeroStat.vue'
import AppDictRender from '@/framework/component/AppDictRender.vue'
import useDataDetail from '@/framework/util/useDataDetail'
import Notifier from '@/framework/util/Notifier'
import utils from '@/framework/util/Utils'
import appGridFormatter from '@/framework/component/AppGridFormatter'
import SysDictionary from '@/application/dictionary/SysDictionary'
import BizDictionary from '@/application/dictionary/BizDictionary'
import { SystemFormats } from '@/application/common/const'
import bulkShipmentCostApi from '@/application/api/bulkShipmentCostApi'
import type { BulkMaterialCostDto } from '@/application/model/dto/BulkMaterialCostDto'
import type { BulkShipmentCostDto } from '@/application/model/dto/BulkShipmentCostDto'
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto'
import type { CurrencyExchangeRateDto } from '@/application/model/dto/CurrencyExchangeRateDto'
import BulkShipmentCostStatus from '@/application/model/enums/BulkShipmentCostStatus'
import { get } from '@vueuse/core'

const props = defineProps<{ id: number }>()
const emits = defineEmits(['deleted'])
const detail = useDataDetail<BulkShipmentCostDto>()
const costForm = useTemplateRef<FormInstance>('costForm')
const materialCosts = ref<BulkMaterialCostDto[]>([])

const showShipmentSelector = ref(false)
const availableShipments = ref<BulkShipmentDto[]>([])
const availableTableRef = ref<any>(null)
const selectedShipmentIds = ref<number[]>([])
const loadingAvailable = ref(false)
const addingShipments = ref(false)
const recalculating = ref(false)
const savingRates = ref(false)

const canAddShipment = computed(() => detail.data?.status === BulkShipmentCostStatus.DRAFT.name)
const canRemoveShipment = computed(() => detail.data?.status === BulkShipmentCostStatus.DRAFT.name)
const canEditCost = computed(() => detail.data?.status === BulkShipmentCostStatus.DRAFT.name)
const canRecalculate = computed(() => detail.data?.status === BulkShipmentCostStatus.DRAFT.name && (detail.data?.shipments?.length ?? 0) > 0)

const isOnlyUsd = computed(() => {
  const rates = detail.data?.exchangeRates ?? []
  return rates.length === 1 && rates[0]?.currency === 'USD'
})

const processingCosts = computed(() => {
  return detail.data?.shipments?.filter(s => s.processingCost != null && s.processingCost > 0) ?? []
})

const selectedTotalQty = computed(() => {
  return availableShipments.value
    .filter(s => selectedShipmentIds.value.includes(s.id!))
    .reduce((sum, s) => sum + (s.shipQuantity ?? 0), 0)
})

const loadMaterialCosts = async () => {
  materialCosts.value = await bulkShipmentCostApi.listMaterialCosts(props.id)
}

const load = async () => {
  try {
    detail.startLoading()
    const data = await bulkShipmentCostApi.getById(props.id)
    const shipments = await bulkShipmentCostApi.listBoundShipments(props.id)
    if (data) {
      data.shipments = shipments
    }
    detail.load(data)
    await loadMaterialCosts()
  } finally {
    detail.finishLoading()
  }
}

watch(() => detail.data?.version, () => {
  loadMaterialCosts()
})

const loadAvailableShipments = async () => {
  if (!detail.data?.customerId || !detail.data?.styleId) return
  try {
    loadingAvailable.value = true
    availableShipments.value = await bulkShipmentCostApi.listAvailableShipments(
      detail.data.customerId,
      detail.data.styleId
    )
  } finally {
    loadingAvailable.value = false
  }
}

const openShipmentSelector = () => {
  showShipmentSelector.value = true
}

const onDialogOpen = () => {
  loadAvailableShipments()
}

const handleSelectionChange = (selection: BulkShipmentDto[]) => {
  selectedShipmentIds.value = selection.map(s => s.id!)
}

const handleConfirmAdd = async () => {
  if (selectedShipmentIds.value.length === 0) return
  try {
    addingShipments.value = true
    await bulkShipmentCostApi.addShipments(props.id, selectedShipmentIds.value)
    showShipmentSelector.value = false
    selectedShipmentIds.value = []
    Notifier.messageSuccess('已添加出货单')
    await load()
  } catch (error) {
    console.error('添加出货单失败:', error)
  } finally {
    addingShipments.value = false
  }
}

const handleRemoveShipment = async (shipment: BulkShipmentDto) => {
  await Notifier.messageConfirm('确定移除该出货单？')
  try {
    detail.startWriting()
    await bulkShipmentCostApi.removeShipment(props.id, shipment.id!)
    Notifier.messageSuccess('已移除出货单')
    await load()
  } catch (error) {
    console.error('移除出货单失败:', error)
  } finally {
    detail.finishWriting()
  }
}

const handleCancelEdit = () => {
  detail.cancelEdit()
  get(costForm)?.clearValidate()
}

const handleSaveCost = async () => {
  await get(costForm)?.validate()
  try {
    detail.startWriting()
    const saved = await bulkShipmentCostApi.save({
      id: detail.data!.id!,
      shippingCost: detail.data!.shippingCost ?? 0,
      customsCost: detail.data!.customsCost ?? 0,
      commissionCost: detail.data!.commissionCost ?? 0,
    })
    detail.merge(saved)
    detail.endEdit()
    get(costForm)?.clearValidate()
    Notifier.messageSuccess('已保存')
  } finally {
    detail.finishWriting()
  }
}

const handleSaveRates = async () => {
  if (!detail.data?.exchangeRates?.length) return
  try {
    savingRates.value = true
    const saved = await bulkShipmentCostApi.updateExchangeRates(props.id, detail.data.exchangeRates)
    detail.merge(saved)
    Notifier.messageSuccess('汇率已保存')
  } catch (error) {
    console.error('保存汇率失败:', error)
  } finally {
    savingRates.value = false
  }
}

const handleRecalculate = async () => {
  await Notifier.messageConfirm('确定重新计算？将根据最新的BOM单耗、出货明细、台账余额重新计算所有成本')
  try {
    recalculating.value = true
    await bulkShipmentCostApi.recalculate(props.id)
    await load()
    Notifier.messageSuccess('已重新计算')
  } catch (error) {
    console.error('重新计算失败:', error)
  } finally {
    recalculating.value = false
  }
}

const handleSubmit = async () => {
  await Notifier.messageConfirm('确定提交？提交后生效并将扣除台账余额')
  try {
    detail.startWriting()
    await bulkShipmentCostApi.submit(props.id)
    await load()
    Notifier.messageSuccess('已提交')
  } finally {
    detail.finishWriting()
  }
}

const handleRevoke = async () => {
  await Notifier.messageConfirm('确定撤销？撤销后将恢复台账余额')
  try {
    detail.startWriting()
    await bulkShipmentCostApi.revoke(props.id)
    await load()
    Notifier.messageSuccess('已撤销')
  } finally {
    detail.finishWriting()
  }
}

const handleDelete = async () => {
  await Notifier.messageConfirm('确定删除？')
  try {
    detail.startWriting()
    await bulkShipmentCostApi.delete(props.id)
    emits('deleted')
  } finally {
    detail.finishWriting()
  }
}

onMounted(load)
</script>
