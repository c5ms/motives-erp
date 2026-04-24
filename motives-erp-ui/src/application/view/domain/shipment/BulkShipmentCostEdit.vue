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
        <hero-stat label="单位成本">{{ utils.formatter.money(detail.data?.totalCostUsd && detail.data?.totalShipQuantity ? detail.data.totalCostUsd / detail.data.totalShipQuantity : 0, {digits: 2}) }} USD</hero-stat>
      </template>
    </hero-header>

    <div class="space-y-1">
      <app-panel :icon="Document" title="基本信息">
        <el-descriptions :column="4" border label-width="8em">
          <el-descriptions-item label="成本单编号">{{ detail.data?.no ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="客户">{{ detail.data?.customer?.shortName ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="款号">{{ detail.data?.style?.styleNo ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="款描">{{ detail.data?.style?.styleDescription ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="发票号">{{ invoiceNosSummary }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ detail.data?.createAt ? utils.formatter.date(detail.data.createAt, SystemConsts.format_datetime) : '-' }}</el-descriptions-item>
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
          <el-form-item label="出口报关日期" prop="customsDeclarationDate">
            <span v-if="!detail.isEditing">{{ detail.data?.customsDeclarationDate ? utils.formatter.date(detail.data.customsDeclarationDate, SystemConsts.format_date) : '-' }}</span>
            <el-date-picker
              v-else
              v-model="detail.data!.customsDeclarationDate"
              placeholder="选择日期"
              style="width: 100%"
              type="date"
              value-format="YYYY-MM-DD"
            />
          </el-form-item>
          <el-form-item label="美金成本合计">
            <span v-if="!detail.isEditing">{{ utils.formatter.money(detail.data?.coreCostUsd, {currency: 'USD'}) }} (不含税)</span>
            <el-input v-else :model-value="detail.data?.coreCostUsd" disabled>
              <template #append>USD(不含税)</template>
            </el-input>
          </el-form-item>
          <el-form-item label="物料成本">
            <span v-if="!detail.isEditing">{{ utils.formatter.money(detail.data?.materialCostUsd, {currency: 'USD'}) }} (不含税)</span>
            <el-input v-else :model-value="detail.data?.materialCostUsd" disabled>
              <template #append>USD(含税)</template>
            </el-input>
          </el-form-item>
          <el-form-item label="加工成本">
            <span v-if="!detail.isEditing">{{ utils.formatter.money(detail.data?.processingCostUsd, {currency: 'USD'}) }} (不含税)</span>
            <el-input v-else :model-value="detail.data?.processingCostUsd" disabled>
              <template #append>USD(不含税)</template>
            </el-input>
          </el-form-item>
          <el-form-item label="出运成本">
            <span v-if="!detail.isEditing">{{ utils.formatter.money(detail.data?.shippingCost, {currency: 'USD'}) }} (不含税)</span>
            <el-input v-else :model-value="detail.data?.shippingCost" disabled>
              <template #append>USD(不含税)</template>
            </el-input>
          </el-form-item>
          <el-form-item label="税金成本">
            <span>{{ utils.formatter.money(detail.data?.taxCostUsd, {currency: 'USD'}) }} (自动汇总)</span>
          </el-form-item>
          <el-form-item :rules="[{type: 'number', min: 0, max: 100, message: '请输入0-100之间的比例'}]" label="佣金比例1" prop="commissionRate1">
            <span v-if="!detail.isEditing">{{ detail.data?.commissionRate1 ?? 0 }}%</span>
            <el-input-number v-else v-model="detail.data!.commissionRate1" :min="0" :max="100" :precision="2" controls-position="right">
              <template #append>%</template>
            </el-input-number>
          </el-form-item>
          <el-form-item label="佣金成本1">
            <span>{{ utils.formatter.money(calculatedCommissionCost1, {currency: 'USD'}) }} (自动计算)</span>
          </el-form-item>
          <el-form-item :rules="[{type: 'number', min: 0, max: 100, message: '请输入0-100之间的比例'}]" label="佣金比例2" prop="commissionRate2">
            <span v-if="!detail.isEditing">{{ detail.data?.commissionRate2 ?? 0 }}%</span>
            <el-input-number v-else v-model="detail.data!.commissionRate2" :min="0" :max="100" :precision="2" controls-position="right">
              <template #append>%</template>
            </el-input-number>
          </el-form-item>
          <el-form-item label="佣金成本2">
            <span>{{ utils.formatter.money(calculatedCommissionCost2, {currency: 'USD'}) }} (自动计算)</span>
          </el-form-item>
<el-form-item label="其他杂费">
              <span>{{ utils.formatter.money(detail.data?.otherCost ?? 0, {currency: 'USD'}) }} (由费用明细汇算)</span>
            </el-form-item>
            <el-form-item label="其他费用">
              <span>{{ utils.formatter.money(detail.data?.otherCost ?? 0, {currency: 'USD'}) }}</span>
            </el-form-item>
           <el-form-item label="物料出口费用">
             <span v-if="!detail.isEditing">{{ utils.formatter.money(detail.data?.materialExportCostUsd, {currency: 'USD'}) }} (不含税)</span>
             <el-input v-else :model-value="detail.data?.materialExportCostUsd" disabled>
               <template #append>USD(不含税)</template>
             </el-input>
           </el-form-item>
          <el-form-item label="总成本">
            <span v-if="!detail.isEditing">{{ utils.formatter.money(detail.data?.totalCostUsd, {currency: 'USD'}) }} (含税)</span>
            <el-input v-else :model-value="detail.data?.totalCostUsd" disabled>
              <template #append>USD(含税)</template>
            </el-input>
          </el-form-item>
        </el-form>
      </app-panel>

      <app-panel :icon="Coin" title="收汇利润">
        <el-form :disabled="!detail.isEditing" :model="detail.data" class="grid grid-cols-4" label-width="7em">
          <el-form-item label="出货数量">
            <span v-if="!detail.isEditing">{{ detail.data?.totalShipQuantity ?? '-' }} 件</span>
            <el-input v-else :model-value="detail.data?.totalShipQuantity" disabled>
              <template #append>件</template>
            </el-input>
          </el-form-item>
          <el-form-item label="收汇金额">
            <span v-if="!detail.isEditing">{{ utils.formatter.money(detail.data?.foreignExchangeAmount, {currency: 'USD'}) }}</span>
            <el-input v-else :model-value="detail.data?.foreignExchangeAmount" disabled>
              <template #append>USD</template>
            </el-input>
          </el-form-item>
          <el-form-item label="利润">
            <span v-if="!detail.isEditing">{{ utils.formatter.money(detail.data?.profit, {currency: 'USD'}) }}</span>
            <el-input v-else :model-value="detail.data?.profit" disabled>
              <template #append>USD</template>
            </el-input>
          </el-form-item>
          <el-form-item label="利润率">
            <span v-if="!detail.isEditing">{{ utils.formatter.number(detail.data?.profitRate, {digits: 2}) }} %</span>
            <el-input v-else :model-value="detail.data?.profitRate" disabled>
              <template #append>%</template>
            </el-input>
          </el-form-item>
          <el-form-item label="美金成本合计">
            <span v-if="!detail.isEditing">{{ utils.formatter.money(totalUsdCost, {currency: 'USD'}) }}</span>
            <el-input v-else :model-value="totalUsdCost" disabled>
              <template #append>USD</template>
            </el-input>
          </el-form-item>
        </el-form>
      </app-panel>

      <app-panel v-if="detail.data?.exchangeRates?.length" :icon="Coin" title="币种汇率">
        <template #buttons>
          <el-button v-if="canEditCost" :icon="Check" :loading="savingRates" type="primary" @click="handleSaveRates">保存汇率</el-button>
        </template>
        <div class="mb-2 text-gray-500 text-sm">请输入美元对各币种的汇率（例：USD/CNY = 7.2 表示 1美元 = 7.2人民币），保存后将计算美元成本</div>
        <el-table :data="detail.data.exchangeRates" border size="small" row-key="id">
          <el-table-column label="币种" width="100" align="center">
            <template #default="{row}">
              <app-dict-render v-if="row.currency" :dictionary="BizDictionary.Currency" :value="row.currency" text/>
            </template>
          </el-table-column>
          <el-table-column label="汇率" width="150" align="center">
            <template #default="{row}">
              <el-input type="number" v-if="canEditCost" v-model="row.rate"/>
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
           <el-table-column label="出货单号" prop="no" width="140"/>
           <el-table-column label="订单号" width="130">
             <template #default="{row}">{{ row.productionSchedule?.bulkOrder?.no ?? '-' }}</template>
           </el-table-column>
           <el-table-column label="客户订单号" width="120">
             <template #default="{row}">{{ [row.productionSchedule?.bulkOrder?.po, row.productionSchedule?.bulkOrder?.poItem].filter(Boolean).join('-') || '-' }}</template>
           </el-table-column>
           <el-table-column label="排产工厂" width="100">
             <template #default="{row}">{{ row.productionSchedule?.factory?.shortName ?? row.productionSchedule?.factory?.name ?? '-' }}</template>
           </el-table-column>
           <el-table-column label="出货日期" prop="shipDate" width="100" align="center" :formatter="appGridFormatter.date(SystemConsts.format_date)"/>
           <el-table-column label="出货数量" prop="shipQuantity" width="100" align="right" :formatter="appGridFormatter.number(0)"/>
<el-table-column label="订单单价" width="100" align="right">
                <template #default="{row}">{{ row.unitPrice != null ? utils.formatter.money(row.unitPrice, {currency: row.currency ?? row.productionSchedule?.bulkOrder?.currency, digits: 4}) : '-' }}</template>
              </el-table-column>
             <el-table-column label="出运单价" width="100" align="right">
               <template #default="{row}">{{ row.shippingUnitPrice != null ? utils.formatter.money(row.shippingUnitPrice, {currency: row.currency ?? row.productionSchedule?.bulkOrder?.currency, digits: 4}) : '-' }}</template>
             </el-table-column>
             <el-table-column label="报关单价(USD)" prop="customsUnitPrice" width="120" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.customsUnitPrice ?? 0, {currency: 'USD', digits: 4}) }}</template>
            </el-table-column>
            <el-table-column label="关税税率(%)" prop="customsTaxRate" width="100" align="right">
              <template #default="{row}">
                <el-input-number v-if="canEditCost" v-model="row.customsTaxRate" :controls="false" :min="0" :precision="2" size="small" @change="handleCustomsTaxRateChange(row)"/>
                <span v-else>{{ row.customsTaxRate != null ? row.customsTaxRate.toFixed(2) : '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="税金(USD)" prop="customsTaxAmountUsd" width="100" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.customsTaxAmountUsd ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
<el-table-column label="币种" width="70" align="center">
              <template #default="{row}">
                <app-dict-render v-if="row.currency || row.bulkOrder?.currency" :dictionary="BizDictionary.Currency" :value="row.currency ?? row.bulkOrder?.currency" text/>
                <span v-else>-</span>
              </template>
            </el-table-column>
<el-table-column label="收汇金额" width="120" align="right">
             <template #default="{row}">{{ row.totalAmount != null ? utils.formatter.money(row.totalAmount, {currency: row.currency ?? row.bulkOrder?.currency, digits: 2}) : '-' }}</template>
           </el-table-column>
           <el-table-column label="报价GP" width="80" align="right">
             <template #default="{row}">{{ row.quotedGp != null ? row.quotedGp.toFixed(2) + '%' : '-' }}</template>
           </el-table-column>
           <el-table-column label="预算GP" width="80" align="right">
             <template #default="{row}">{{ row.budgetGp != null ? row.budgetGp.toFixed(2) + '%' : '-' }}</template>
           </el-table-column>
<el-table-column label="最后走货" prop="isFinal" width="85" align="center" :formatter="appGridFormatter.yesOrNo('最后走货', '分批走货')"/>
            <el-table-column label="物料成本(USD)" prop="materialCostUsd" width="120" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.materialCostUsd ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
            <el-table-column label="加工成本(USD)" prop="processingCostUsd" width="120" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.processingCostUsd ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
            <el-table-column label="出运成本(USD)" prop="shippingCostUsd" width="120" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.shippingCostUsd ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
            <el-table-column label="FOB金额(USD)" prop="fobAmountUsd" width="120" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.fobAmountUsd ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
            <el-table-column label="佣金成本1(USD)" prop="commissionCost1Usd" width="120" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.commissionCost1Usd ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
            <el-table-column label="佣金成本2(USD)" prop="commissionCost2Usd" width="120" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.commissionCost2Usd ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
<el-table-column label="其他杂费(USD)" prop="allocatedOtherCostUsd" width="110" align="right">
               <template #default="{row}">{{ utils.formatter.money(row.allocatedOtherCostUsd ?? 0, {currency: 'USD'}) }}</template>
             </el-table-column>
             <el-table-column v-if="canRemoveShipment" label="操作" width="80" align="center">
             <template #default="{row}">
               <el-button :icon="Delete" link type="danger" @click="handleRemoveShipment(row)"/>
             </template>
           </el-table-column>
         </el-table>
<div v-else class="text-center py-8 text-gray-400">暂无可添加的出货单。请确保出货单已在"加工费结算"模块完成结算并生效</div>
       </app-panel>

       <app-panel :icon="Money" title="其他费用明细">
         <template #buttons>
           <el-button v-if="canEditCost" :icon="Plus" size="small" type="primary" @click="showOtherFeeSelector = true">关联费用登记</el-button>
         </template>
         <el-table v-if="detail.data?.otherFeeDetails?.length" :data="detail.data.otherFeeDetails" border size="small" row-key="id">
           <el-table-column label="费用单号" prop="no" width="140"/>
           <el-table-column label="费用类型" prop="feeType" width="120" :formatter="appGridFormatter.dict(BizDictionary.FeeType)"/>
           <el-table-column label="原币金额" width="130" align="right">
             <template #default="{row}">{{ utils.formatter.money(row.amount ?? 0, {currency: row.currency || 'USD'}) }}</template>
           </el-table-column>
           <el-table-column label="币种" prop="currency" width="80" align="center" :formatter="appGridFormatter.dict(BizDictionary.Currency)"/>
           <el-table-column label="折合美元" width="130" align="right">
             <template #default="{row}">{{ utils.formatter.money(row.amountUsd ?? 0, {currency: 'USD', digits: 3}) }}</template>
           </el-table-column>
<el-table-column label="付款方" prop="payerCompanyName" width="120"/>
            <el-table-column label="收款方类型" prop="payeeType" width="100" :formatter="appGridFormatter.dict(SysDictionary.PayeeType)"/>
            <el-table-column label="收款方" prop="payeeName" width="120"/>
            <el-table-column label="备注" prop="remark" min-width="150"/>
           <el-table-column v-if="canEditCost" label="操作" width="80" align="center">
             <template #default="{row}">
               <el-button :icon="Delete" link type="danger" @click="handleUnlinkOtherFee(row)"/>
             </template>
           </el-table-column>
         </el-table>
         <div v-else class="text-center py-8 text-gray-400">暂无关联费用</div>
         <div class="mt-2 text-right font-semibold">
           其他费用合计(USD): {{ utils.formatter.money(detail.data?.otherCost ?? 0, {currency: 'USD'}) }}
         </div>
       </app-panel>

       <app-panel :icon="Wallet" title="物料成本明细">
        <el-table v-if="materialCosts.length" :data="materialCosts" border size="small" row-key="id">
          <el-table-column type="expand">
            <template #default="{row}">
              <div v-if="row.freightCosts && row.freightCosts.length > 0" class="p-4 bg-gray-50">
                <div class="mb-2 text-sm text-gray-500">出运费用分摊明细</div>
                <el-table :data="row.freightCosts" border size="small">
                  <el-table-column label="往来账户" width="120">
                    <template #default="{row}">{{ row.payerName ?? '-' }}</template>
                  </el-table-column>
                    <el-table-column label="费用类型" width="120">
                     <template #default="{row}">
                       <app-dict-render :dictionary="BizDictionary.FeeType" :value="row.feeType"/>
                     </template>
                   </el-table-column>
                   <el-table-column label="费用类别" width="100" align="center">
                     <template #default="{row}">
                       <span v-if="row.feeTypeCate">{{ row.feeTypeCate }}</span>
                       <span v-else class="text-gray-400">-</span>
                     </template>
                   </el-table-column>

                   <el-table-column label="订舱单号" width="140">
                     <template #default="{row}">{{ row.deliveryBookingNo ?? '-' }}</template>
                   </el-table-column>
                   <el-table-column label="收料单号" width="120">
                     <template #default="{row}">{{ row.receiptNo ?? '-' }}</template>
                   </el-table-column>
                  <el-table-column label="币种" width="80" align="center">
                    <template #default="{row}">
                      <app-dict-render v-if="row.currency" :dictionary="BizDictionary.Currency" :value="row.currency" text/>
                      <span v-else>-</span>
                    </template>
                  </el-table-column>
                  <el-table-column label="原币金额" width="120" align="right">
                    <template #default="{row}">
                      {{ row.allocatedAmountOriginal != null ? utils.formatter.money(row.allocatedAmountOriginal, {currency: row.currency}) : '-' }}
                    </template>
                  </el-table-column>
<el-table-column label="美元金额" width="120" align="right">
                     <template #default="{row}">
                       {{ row.allocatedAmountUsd != null ? utils.formatter.money(row.allocatedAmountUsd, {currency: 'USD', digits: 3}) : '-' }}
                     </template>
                   </el-table-column>
                 </el-table>
                 <div class="mt-2 text-right font-medium">
                   出运费用合计：{{ utils.formatter.money(row.totalFreightCostUsd ?? 0, {currency: 'USD', digits: 3}) }}
                 </div>
              </div>
              <div v-else class="p-4 text-center text-gray-400">暂无出运费用分摊</div>
            </template>
          </el-table-column>
          <el-table-column label="往来账户" width="100">
            <template #default="{row}">{{ row.company?.shortName ?? '-' }}</template>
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
            <template #default="{row}">{{ row.shipment?.shipDate ? utils.formatter.date(row.shipment.shipDate, SystemConsts.format_date) : '-' }}</template>
          </el-table-column>
          <el-table-column label="物料名称" min-width="180">
            <template #default="{row}">
              <div>{{ row.material?.invoiceName ?? '-' }}</div>
              <div v-if="row.materialColor" class="text-xs text-gray-400">颜色：{{ row.materialColor }}</div>
            </template>
          </el-table-column>
          <el-table-column label="物料分类" width="80" align="center">
            <template #default="{row}">
              <app-dict-render v-if="row.material?.category" :dictionary="SysDictionary.MaterialCategory" :value="row.material.category" text/>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="大货订单" width="130">
            <template #default="{row}">{{ row.order?.no ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="收料单号" width="120">
            <template #default="{row}">{{ row.receipt?.no ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="合同编号" width="140">
            <template #default="{row}">{{ row.contractNo ?? '-' }}</template>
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
<el-table-column label="开票单价" width="110" align="right">
              <template #default="{row}">{{ row.invoiceUnitPrice != null ? utils.formatter.money(row.invoiceUnitPrice, {currency: row.currency, digits: 4}) : '-' }}</template>
            </el-table-column>
<el-table-column label="总成本额" width="120" align="right">
             <template #default="{row}">{{ row.consumeAmount != null ? utils.formatter.money(row.consumeAmount, {currency: row.currency, digits: 2}) : '-' }}</template>
           </el-table-column>
           <el-table-column label="去税金额" width="120" align="right">
             <template #default="{row}">{{ row.consumeAmountWithoutTax != null ? utils.formatter.money(row.consumeAmountWithoutTax, {currency: row.currency, digits: 2}) : '-' }}</template>
           </el-table-column>
           <el-table-column label="币种" width="60" align="center">
            <template #default="{row}">
              <app-dict-render v-if="row.currency" :dictionary="BizDictionary.Currency" :value="row.currency" text/>
              <span v-else>-</span>
            </template>
          </el-table-column>
<el-table-column label="物料成本(USD)" width="120" align="right">
             <template #default="{row}">{{ row.consumeAmountUsd != null ? utils.formatter.money(row.consumeAmountUsd, {currency: 'USD', digits: 3}) : '-' }}</template>
           </el-table-column>
           <el-table-column label="出运费用(USD)" width="120" align="right">
             <template #default="{row}">
               {{ row.totalFreightCostUsd != null && row.totalFreightCostUsd > 0 ? utils.formatter.money(row.totalFreightCostUsd, {currency: 'USD', digits: 3}) : '-' }}
             </template>
           </el-table-column>
           <el-table-column label="总成本含运费(USD)" width="130" align="right">
             <template #default="{row}">
               {{ utils.formatter.money((row.consumeAmountUsd ?? 0) + (row.totalFreightCostUsd ?? 0), {currency: 'USD', digits: 3}) }}
             </template>
           </el-table-column>
        </el-table>
        <div v-else class="text-center py-8 text-gray-400">暂无物料成本明细</div>
      </app-panel>

      <app-panel :icon="Coin" title="加工成本明细">
        <el-table v-if="processingCosts.length" :data="processingCosts" border size="small" row-key="id">
          <el-table-column label="往来账户" width="100">
            <template #default="{row}">{{ row.settlementCompany?.shortName ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="收款工厂" width="100">
            <template #default="{row}">{{ row.paymentFactory?.shortName ?? row.paymentFactory?.name ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="出货单号" prop="no" width="120"/>
          <el-table-column label="发票号" prop="invoiceNo" width="120"/>
          <el-table-column label="走货日期" prop="shipDate" width="90" align="center" :formatter="appGridFormatter.date(SystemConsts.format_date)"/>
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
              <template #default="{row}">{{ row.productionSchedule?.unitPrice != null ? utils.formatter.money(row.productionSchedule.unitPrice, {currency: row.productionSchedule?.currency, digits: 4}) : '-' }}</template>
            </el-table-column>
            <el-table-column label="结算单价" prop="settledUnitPrice" width="100" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.settledUnitPrice, {currency: row.productionSchedule?.currency}) }}</template>
            </el-table-column>
            <el-table-column label="开票单价" prop="invoiceUnitPrice" width="100" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.invoiceUnitPrice, {currency: row.productionSchedule?.currency}) }}</template>
            </el-table-column>
            <el-table-column label="扣补款" prop="totalFeeAmount" width="100" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.totalFeeAmount, {currency: row.productionSchedule?.currency}) }}</template>
            </el-table-column>
            <el-table-column label="总成本额" prop="processingCost" width="110" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.processingCost, {currency: row.productionSchedule?.currency}) }}</template>
            </el-table-column>
          <el-table-column label="币种" width="60" align="center">
            <template #default="{row}">
              <app-dict-render v-if="row.productionSchedule?.currency" :dictionary="BizDictionary.Currency" :value="row.productionSchedule.currency" text/>
              <span v-else>-</span>
            </template>
          </el-table-column>
<el-table-column label="总成本(USD)" prop="processingCostUsd" width="110" align="right">
             <template #default="{row}">{{ utils.formatter.money(row.processingCostUsd ?? 0, {currency: 'USD', digits: 3}) }}</template>
           </el-table-column>
        </el-table>
        <div v-else class="text-center py-8 text-gray-400">暂无加工成本明细</div>
      </app-panel>

<app-panel :icon="Coin" title="出运费用明细">
         <template #buttons>
           <el-button v-if="detail.data?.otherFeeDetails?.length" :icon="List" size="small" @click="showOtherFeeDetail = true">查看其他费用</el-button>
         </template>
         <el-table :data="shipmentShippingCosts" border size="small" row-key="shipmentId">
          <el-table-column type="expand">
            <template #default="{row}">
              <div class="p-4 bg-gray-50">
                <div class="mb-2 text-sm text-gray-500">订舱分摊明细</div>
                <el-table :data="getShipmentCostDetails(row.shipmentId)" border size="small">
                  <el-table-column label="往来账户" prop="payerName" width="100"/>
                  <el-table-column label="货代" prop="forwarderName" width="100"/>
                  <el-table-column label="订舱编号" prop="bookingNo" width="120"/>
                  <el-table-column label="费用类型" width="100">
                     <template #default="{row}">
                       <app-dict-render v-if="row.feeType" :dictionary="BizDictionary.FeeType" :value="row.feeType" text/>
                     </template>
                   </el-table-column>
                      <el-table-column label="费用类别" width="100" align="center">
                      <template #default="{row}">{{ row.feeTypeCate ?? '-' }}</template>
                    </el-table-column>
                  <el-table-column label="币种" width="70" align="center">
                    <template #default="{row}">
                      <app-dict-render v-if="row.currency" :dictionary="BizDictionary.Currency" :value="row.currency" text/>
                    </template>
                  </el-table-column>
<el-table-column label="原币金额" width="100" align="right">
                      <template #default="{row}">{{ utils.formatter.money(row.shippingCostOriginal, {currency: row.currency}) }}</template>
                    </el-table-column>
                  <el-table-column label="汇率" width="80" align="center">
                    <template #default="{row}">{{ row.rate?.toFixed(4) ?? '-' }}</template>
                  </el-table-column>
<el-table-column label="美元金额" width="100" align="right">
                     <template #default="{row}">{{ utils.formatter.money(row.shippingCostUsd, {currency: 'USD', digits: 3}) }}</template>
                   </el-table-column>
                 </el-table>
               </div>
             </template>
           </el-table-column>
           <el-table-column label="发票号" prop="invoiceNo" width="200"/>
           <el-table-column label="大货订单号" prop="bulkOrderNo" width="190"/>
           <el-table-column label="出货日期" prop="shipDate" width="140" align="center" :formatter="appGridFormatter.date(SystemConsts.format_date)"/>
           <el-table-column label="出货数量" prop="shipQuantity" width="140" align="right" :formatter="appGridFormatter.number(0)"/>
           <el-table-column label="最后走货" width="120" align="center">
             <template #default="{row}">
               <span v-if="detail.data?.shipments?.find(s => s.id === row.shipmentId)?.isFinal">最后走货</span>
               <span v-else>分批走货</span>
             </template>
           </el-table-column>
           <el-table-column label="出运费(USD)" width="180" align="right">
             <template #default="{row}">{{ utils.formatter.money(row.shippingCostUsd, {currency: 'USD', digits: 3}) }}</template>
           </el-table-column>
        </el-table>
        <div v-if="shipmentShippingCosts.length === 0" class="text-center py-8 text-gray-400">暂无出运费用明细</div>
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
        <el-table-column label="出货日期" prop="shipDate" width="100" align="center" :formatter="appGridFormatter.date(SystemConsts.format_date)"/>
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

<el-dialog v-model="showOtherFeeSelector" title="选择其他费用" width="1000px">
        <div class="mb-2">
          <el-input v-model="otherFeeNoFilter" clearable placeholder="单据编号筛选" style="width: 200px"/>
        </div>
        <el-table :data="filteredAvailableOtherFees" border row-key="id" @selection-change="handleOtherFeeSelectionChange">
         <el-table-column type="selection" width="50" align="center" />
         <el-table-column label="单据编号" prop="no" width="140" />
         <el-table-column label="费用类型" prop="feeType" width="120" :formatter="appGridFormatter.dict(BizDictionary.FeeType)" />
         <el-table-column label="金额" width="130" align="right">
           <template #default="{row}">{{ utils.formatter.money(row.amount ?? 0, {currency: row.currency || 'USD'}) }}</template>
         </el-table-column>
<el-table-column label="币种" prop="currency" width="80" align="center" :formatter="appGridFormatter.dict(BizDictionary.Currency)" />
          <el-table-column label="付款方" prop="payerCompanyName" width="120" />
          <el-table-column label="收款方类型" prop="payeeType" width="100" :formatter="appGridFormatter.dict(SysDictionary.PayeeType)" />
          <el-table-column label="收款方" prop="payeeName" width="120" />
          <el-table-column label="备注" prop="remark" min-width="150" show-overflow-tooltip />
       </el-table>
       <template #footer>
         <el-button @click="showOtherFeeSelector = false">取消</el-button>
         <el-button :disabled="selectedOtherFeeIds.length === 0" :loading="savingOtherFees" type="primary" @click="handleConfirmOtherFees">确定添加</el-button>
       </template>
     </el-dialog>

     <el-dialog v-model="showOtherFeeDetail" title="已关联其他费用" width="800px">
       <el-table :data="detail.data?.otherFeeDetails ?? []" border row-key="id">
         <el-table-column label="单据编号" prop="no" width="140" />
         <el-table-column label="费用类型" prop="feeType" width="120" :formatter="appGridFormatter.dict(BizDictionary.FeeType)" />
         <el-table-column label="原币金额" width="130" align="right">
           <template #default="{row}">{{ utils.formatter.money(row.amount ?? 0, {currency: row.currency || 'USD'}) }}</template>
         </el-table-column>
         <el-table-column label="美元金额" width="130" align="right">
           <template #default="{row}">{{ utils.formatter.money(row.amountUsd ?? 0, {currency: 'USD', digits: 3}) }}</template>
         </el-table-column>
         <el-table-column label="备注" prop="remark" min-width="200" show-overflow-tooltip />
       </el-table>
     </el-dialog>
   </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, useTemplateRef, watch } from 'vue'
import { Back, Check, Coin, Delete, Document, Edit, List, Money, Plus, Refresh, RefreshLeft, Upload, Wallet } from '@element-plus/icons-vue'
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
import { SystemConsts } from '@/application/common/SystemConsts'
import bulkShipmentCostApi from '@/application/api/bulkShipmentCostApi'
import type { BulkMaterialCostDto } from '@/application/model/dto/BulkMaterialCostDto'
import type { BulkShipmentCostDetailDto } from '@/application/model/dto/BulkShipmentCostDetailDto'
import type { BulkShipmentCostDto } from '@/application/model/dto/BulkShipmentCostDto'
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto'
import type { CurrencyExchangeRateDto } from '@/application/model/dto/CurrencyExchangeRateDto'
import type { OtherFeeSimpleDto } from '@/application/model/dto/OtherFeeSimpleDto'
import { get } from '@vueuse/core'

const props = defineProps<{ id: number }>()
const emits = defineEmits(['deleted'])
const detail = useDataDetail<BulkShipmentCostDto>()
const costForm = useTemplateRef<FormInstance>('costForm')
const materialCosts = ref<BulkMaterialCostDto[]>([])
const shippingCostDetails = ref<BulkShipmentCostDetailDto[]>([])

const showShipmentSelector = ref(false)
const availableShipments = ref<BulkShipmentDto[]>([])
const availableTableRef = ref<any>(null)
const selectedShipmentIds = ref<number[]>([])
const loadingAvailable = ref(false)
const addingShipments = ref(false)
const recalculating = ref(false)
const savingRates = ref(false)
const showOtherFeeSelector = ref(false)
const showOtherFeeDetail = ref(false)
const availableOtherFees = ref<OtherFeeSimpleDto[]>([])
const selectedOtherFeeIds = ref<number[]>([])
const savingOtherFees = ref(false)
const otherFeeNoFilter = ref('')

const filteredAvailableOtherFees = computed(() => {
  if (!otherFeeNoFilter.value) return availableOtherFees.value
  const keyword = otherFeeNoFilter.value.toLowerCase()
  return availableOtherFees.value.filter(f =>
    f.no?.toLowerCase().includes(keyword)
  )
})

const canEdit = computed(() => !!detail.data?.$action?.edit)
const canAddShipment = computed(() => !!detail.data?.$action?.edit)
const canRemoveShipment = computed(() => !!detail.data?.$action?.edit)
const canEditCost = computed(() => !!detail.data?.$action?.edit)
const canRecalculate = computed(() => !!detail.data?.$action?.edit && (detail.data?.shipments?.length ?? 0) > 0)

const totalUsdCost = computed(() => {
  const total = (detail.data?.totalCostUsd ?? 0) + (detail.data?.otherCost ?? 0)
  return total
})

const calculatedCommissionCost1 = computed(() => {
  const forex = detail.data?.foreignExchangeAmount ?? 0
  const rate = detail.data?.commissionRate1 ?? 0
  return Math.round(forex * rate / 100 * 100) / 100
})

const calculatedCommissionCost2 = computed(() => {
  const forex = detail.data?.foreignExchangeAmount ?? 0
  const rate = detail.data?.commissionRate2 ?? 0
  return Math.round(forex * rate / 100 * 100) / 100
})

const invoiceNosSummary = computed(() => {
  const invoiceNos = detail.data?.shipments
    ?.map(s => s.invoiceNo)
    ?.filter(Boolean)
    ?? []
  const uniqueNos = [...new Set(invoiceNos)]
  return uniqueNos.length > 0 ? uniqueNos.join(', ') : '-'
})

const processingCosts = computed(() => {
  return detail.data?.shipments?.filter(s => s.processingCost != null && s.processingCost > 0) ?? []
})

const hasShippingCostDetails = computed(() => {
  return shippingCostDetails.value.length > 0
})

const shipmentShippingCosts = computed(() => {
  const grouped = new Map<number, {
    shipmentId: number
    invoiceNo: string
    bulkOrderNo: string
    shipDate: string
    shipQuantity: number
    shippingCostUsd: number
  }>()

  for (const item of shippingCostDetails.value) {
    const shipmentId = item.bulkShipmentId
    if (!shipmentId) continue

    if (!grouped.has(shipmentId)) {
      grouped.set(shipmentId, {
        shipmentId,
        invoiceNo: item.invoiceNo ?? '',
        bulkOrderNo: item.bulkOrderNo ?? '',
        shipDate: item.shipDate ?? '',
        shipQuantity: item.shipQuantity ?? 0,
        shippingCostUsd: 0
      })
    }
    const group = grouped.get(shipmentId)!
    group.shippingCostUsd += item.shippingCostUsd ?? 0
  }

  return Array.from(grouped.values())
})

const getShipmentCostDetails = (shipmentId: number) => {
  return shippingCostDetails.value.filter(d => d.bulkShipmentId === shipmentId)
}

const selectedTotalQty = computed(() => {
  return availableShipments.value
    .filter(s => selectedShipmentIds.value.includes(s.id!))
    .reduce((sum, s) => sum + (s.shipQuantity ?? 0), 0)
})

const loadMaterialCosts = async () => {
  materialCosts.value = await bulkShipmentCostApi.listMaterialCosts(props.id)
}

const loadShippingCostDetails = async () => {
  shippingCostDetails.value = await bulkShipmentCostApi.listShippingCostDetails(props.id)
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
    await Promise.all([loadMaterialCosts(), loadShippingCostDetails()])
  } finally {
    detail.finishLoading()
  }
}

watch(() => showOtherFeeSelector.value, async (show) => {
  if (show) {
    try {
      availableOtherFees.value = await bulkShipmentCostApi.listAvailableOtherFees(props.id)
    } catch (e) {
      console.error('加载可用费用失败:', e)
    }
  }
})

watch(() => detail.data?.version, () => {
  loadMaterialCosts()
  loadShippingCostDetails()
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
      commissionRate1: detail.data!.commissionRate1 ?? 0,
      commissionRate2: detail.data!.commissionRate2 ?? 0,
      customsDeclarationDate: detail.data!.customsDeclarationDate,
      otherCost: detail.data!.otherCost ?? 0,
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
    await load();
  } catch (error) {
    console.error('保存汇率失败:', error)
  } finally {
    savingRates.value = false
  }
}

const handleCustomsTaxRateChange = async (row: BulkShipmentDto) => {
  if (!row.customsUnitPrice || !row.customsTaxRate || !row.shipQuantity) {
    row.customsTaxAmountUsd = 0
  } else {
    const customsTaxAmountUsd = row.customsUnitPrice * row.customsTaxRate / 100 * row.shipQuantity
    row.customsTaxAmountUsd = Math.round(customsTaxAmountUsd * 100) / 100
  }

  const totalCustomsTaxUsd = detail.data?.shipments?.reduce((sum, s) => sum + (s.customsTaxAmountUsd ?? 0), 0) ?? 0
  if (detail.data) {
    detail.data.taxCostUsd = totalCustomsTaxUsd
  }

  if (canEditCost.value && row.id) {
    try {
      await bulkShipmentCostApi.updateCustomsTaxRates(props.id, [
        { shipmentId: row.id, customsTaxRate: row.customsTaxRate ?? 0 }
      ])
    } catch (error) {
      Notifier.messageError('保存税率失败')
    }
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

const handleOtherFeeSelectionChange = (selection: OtherFeeSimpleDto[]) => {
  selectedOtherFeeIds.value = selection.map(f => f.id!)
}

const handleConfirmOtherFees = async () => {
  if (selectedOtherFeeIds.value.length === 0) return
  try {
    savingOtherFees.value = true
    for (const otherFeeId of selectedOtherFeeIds.value) {
      await bulkShipmentCostApi.linkOtherFee(props.id, otherFeeId)
    }
    showOtherFeeSelector.value = false
    selectedOtherFeeIds.value = []
    availableOtherFees.value = []
    otherFeeNoFilter.value = ''
    Notifier.messageSuccess('已关联其他费用')
    await load()
  } catch (error) {
    console.error('关联其他费用失败:', error)
  } finally {
    savingOtherFees.value = false
  }
}

const handleUnlinkOtherFee = async (row: OtherFeeSimpleDto) => {
  await Notifier.messageConfirm('确定移除该费用登记？')
  try {
    detail.startWriting()
    await bulkShipmentCostApi.unlinkOtherFee(props.id, row.id!)
    Notifier.messageSuccess('已移除费用登记')
    await load()
  } catch (error) {
    console.error('移除费用登记失败:', error)
  } finally {
    detail.finishWriting()
  }
}

onMounted(load)
</script>
