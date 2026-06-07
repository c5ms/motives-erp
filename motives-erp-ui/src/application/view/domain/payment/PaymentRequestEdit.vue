<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady" use-scrollbar>
    <template #buttons>
      <el-button-group>
        <el-button v-if="detail.data?.$action?.submit" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSubmit">提交</el-button>
        <el-button v-if="detail.data?.$action?.revoke" :icon="RefreshLeft" :loading="detail.isWriting" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button v-if="detail.data?.$action?.confirmPayment" :icon="Money" :loading="detail.isWriting" type="primary" @click="handleConfirmPayment">确认付款</el-button>
        <el-button v-if="detail.data?.$action?.delete" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>

    <hero-header :title="detail.data?.no ?? '付款申请'">
      <template #meta>
        <div class="space-x-1">
          <el-tooltip v-if="payeeContactInfo" placement="top">
            <template #content>
              <pre class="whitespace-pre-wrap">{{ payeeContactInfo }}</pre>
            </template>
            <span class="cursor-pointer">{{ payeeDisplayName }}</span>
          </el-tooltip>
          <span v-else>{{ payeeDisplayName }}</span>
          <span>·</span>
          <app-dict-render :dictionary="SysDictionary.PaymentRequestBiz" :value="detail.data?.biz" />
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.PaymentRequestStatus" :value="detail.data?.status" />
        </hero-stat>
        <hero-stat v-if="detail.data?.applicantName" label="申请人">
          {{ detail.data?.applicantName }}
        </hero-stat>
        <hero-stat v-if="detail.data?.applicantDeptName" label="申请部门">
          {{ detail.data?.applicantDeptName }}
        </hero-stat>
        <hero-stat :label="isAdvancePayment ? '预付款金额' : '本次付款'">
          {{ utils.formatter.money(detail.data?.totalAmount, { currency: detail.data?.currency }) }}
        </hero-stat>
        <hero-stat v-if="showAdvanceOffsetSummary" label="总抵扣">
          {{ utils.formatter.money(advanceOffsetTotalAmount, { currency: detail.data?.currency }) }}
        </hero-stat>
        <hero-stat v-if="isAdvancePayment && detail.data?.status === 'PAID'" label="已核销抵扣">
          {{ utils.formatter.money(detail.data?.advanceConsumedAmount ?? 0, { currency: detail.data?.currency }) }}
        </hero-stat>
        <hero-stat v-if="isAdvancePayment && detail.data?.status === 'PAID'" label="剩余可抵">
          {{ utils.formatter.money(detail.data?.advanceRemainingAmount ?? 0, { currency: detail.data?.currency }) }}
        </hero-stat>
        <hero-stat v-if="detail.data?.advancePaymentRatio" label="预付款比例">{{ detail.data.advancePaymentRatio }}%</hero-stat>
        <hero-stat v-if="detail.data?.contractTotalAmount" label="合同总金额">
          {{ utils.formatter.money(detail.data?.contractTotalAmount, { currency: detail.data?.currency }) }}
        </hero-stat>
        <hero-stat v-if="!isAdvancePayment && !isSampleFeePayment && !isTariffSettlementPayment" label="结算单数">
          {{ settlementsCount }}
        </hero-stat>
        <hero-stat v-if="isSampleFeePayment" label="调放样申请数">
          {{ detail.data?.sampleApplications?.length ?? 0 }}
        </hero-stat>
        <hero-stat v-if="isTariffSettlementPayment" label="关税结算单数">
          {{ detail.data?.tariffSettlements?.length ?? 0 }}
        </hero-stat>
        <hero-stat v-if="detail.data?.createAt" label="创建时间">
          {{ utils.formatter.date(detail.data?.createAt) }}
        </hero-stat>
        <hero-stat v-if="detail.data?.submittedAt" label="提交时间">
          {{ utils.formatter.date(detail.data?.submittedAt) }}
        </hero-stat>
        <hero-stat v-if="detail.data?.paidAt" label="付款时间">
          {{ utils.formatter.date(detail.data?.paidAt) }}
        </hero-stat>
      </template>
    </hero-header>

    <div class="space-y-1">
      <app-panel :icon="InfoFilled" title="基本信息">
        <template #buttons>
          <el-button-group>
            <el-button v-if="!detail.isEditing && detail.data?.$action?.edit" :icon="Edit" :loading="detail.isWriting" type="primary" @click="detail.startEdit()">编辑</el-button>
            <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSave">保存</el-button>
            <el-button v-if="detail.isEditing" :icon="Back" :loading="detail.isWriting" type="primary" @click="handleCancelEdit">取消</el-button>
          </el-button-group>
        </template>

        <el-form ref="formRef" :disabled="!detail.isEditing" :model="detail.data" class="grid grid-cols-4" label-width="7em">
          <el-form-item label="申请人">
            <span>{{ detail.data?.applicantName ?? '-' }}</span>
          </el-form-item>
          <el-form-item label="申请部门">
            <span>{{ detail.data?.applicantDeptName ?? '-' }}</span>
          </el-form-item>
          <el-form-item label="付款方" prop="companyId">
            <app-dict-render v-if="!detail.isEditing" :value="detail.data?.company?.shortName" />
            <company-select v-else v-model="detail.data.companyId" disabled />
          </el-form-item>
          <el-form-item label="收款方" prop="payee">
            <span>{{ payeeDisplayName }}</span>
          </el-form-item>
          <el-form-item label="收款银行">
            <span>{{ detail.data?.supplier?.bank ?? detail.data?.factory?.bank ?? detail.data?.forwarder?.bank ?? '-' }}</span>
          </el-form-item>
          <el-form-item label="银行账号">
            <span>{{ detail.data?.supplier?.bankAccount ?? detail.data?.factory?.bankAccount ?? detail.data?.forwarder?.bankAccount ?? '-' }}</span>
          </el-form-item>
          <el-form-item label="Swift Code">
            <span>{{ detail.data?.supplier?.swiftCode ?? detail.data?.factory?.swiftCode ?? detail.data?.forwarder?.swiftCode ?? '-' }}</span>
          </el-form-item>
          <el-form-item v-if="contractNo" label="合同编号" prop="contractNo">
            <span>{{ contractNo }}</span>
          </el-form-item>
          <el-form-item label="币种" prop="currency">
            <app-dict-render v-if="!detail.isEditing || isLogisticsPayment" :dictionary="BizDictionary.Currency" :value="detail.data?.currency" />
            <app-dict-select v-else v-model="detail.data.currency" :dictionary="BizDictionary.Currency" />
          </el-form-item>
          <el-form-item label="付款方式" prop="paymentMethod">
            <app-dict-render v-if="!detail.isEditing" :dictionary="BizDictionary.PaymentMethod" :value="detail.data?.paymentMethod" />
            <app-dict-select v-else v-model="detail.data.paymentMethod" :dictionary="BizDictionary.PaymentMethod" />
          </el-form-item>
          <el-form-item class="col-span-4" label="备注" prop="remark">
            <el-input v-model="detail.data.remark" :rows="2" type="textarea" />
          </el-form-item>
        </el-form>
      </app-panel>

      <PaymentRequestSettlements
        v-if="!isAdvancePayment && !isLogisticsPayment && !isLogisticsSettlementPayment && detail.data?.biz !== 'OTHER_FEE' && detail.data?.biz !== 'SAMPLE_FEE' && detail.data?.biz !== 'TARIFF_SETTLEMENT'"
        :can-edit="!!detail.data?.$action?.edit"
        :payment-request="detail.data!"
        @changed="load"
      />

      <app-panel v-if="isLogisticsPayment" :icon="List" title="部门费用明细">
        <template v-if="detail.data?.$action?.edit" #buttons>
          <el-button :icon="Plus" type="primary" @click="openLogisticsDeptFeeSelector">添加部门费用</el-button>
        </template>
        <el-table :data="detail.data?.logisticsDepts || []" border size="small" row-key="id">
          <el-table-column label="账单编号" prop="logisticsBillRequestNo" width="140" />
          <el-table-column label="部门" prop="deptName" width="120" />
          <el-table-column label="金额" prop="amount" width="120" align="right" :formatter="appGridFormatter.money()" />
          <el-table-column v-if="detail.data?.$action?.edit" label="操作" width="80" align="center" fixed="right">
            <template #default="{ row }">
              <el-button :icon="Delete" link type="danger" @click="handleRemoveLogisticsDeptFee(row)" />
            </template>
          </el-table-column>
        </el-table>
        <div v-if="!detail.data?.logisticsDepts?.length" class="text-center py-8 text-gray-400">暂无部门费用</div>
      </app-panel>

      <app-panel v-if="isLogisticsSettlementPayment" :icon="List" title="船务费结算单">
        <template v-if="detail.data?.$action?.edit" #buttons>
          <el-button :icon="Plus" type="primary" @click="showLogisticsSettlementSelector = true">添加结算单</el-button>
        </template>
        <el-table :data="detail.data?.logisticsSettlements || []" border size="small" row-key="id">
          <el-table-column label="结算单编号" prop="no" min-width="130" />
          <el-table-column label="状态" prop="status" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.LogisticsSettlementStatus)" />
          <el-table-column label="订舱委托号" prop="bulkShipmentOrder.bookingVo.no" min-width="120" />
          <el-table-column label="付款方" prop="payer.shortName" min-width="120" />
          <el-table-column label="收款方" prop="payee.shortName" min-width="100" />
          <el-table-column label="币种" prop="currency" align="center" width="72" :formatter="appGridFormatter.dict(BizDictionary.Currency)" />
          <el-table-column label="金额" prop="totalAmount" width="120" align="right" :formatter="appGridFormatter.moneyFromRow(r => r.currency)" />
          <el-table-column v-if="detail.data?.$action?.edit" label="操作" width="80" align="center" fixed="right">
            <template #default="{ row }">
              <el-button :icon="Delete" link type="danger" @click="handleRemoveLogisticsSettlement(row)" />
            </template>
          </el-table-column>
        </el-table>
        <div v-if="!detail.data?.logisticsSettlements?.length" class="text-center py-8 text-gray-400">暂无船务结算单</div>
      </app-panel>

      <app-panel v-if="isOtherFeePayment" :icon="List" title="费用登记明细">
        <template v-if="detail.data?.$action?.edit" #buttons>
          <el-button :icon="Plus" type="primary" @click="openOtherFeeSelector">添加费用登记</el-button>
        </template>
        <el-table :data="detail.data?.otherFees || []" border size="small" row-key="id">
          <el-table-column label="费用单号" prop="no" width="140"/>
          <el-table-column label="费用类型" prop="feeType" width="120" :formatter="appGridFormatter.dict(SysDictionary.FeeType)"/>
          <el-table-column label="金额" prop="amount" width="130" align="right" :formatter="appGridFormatter.money()"/>
          <el-table-column label="币种" prop="currency" width="80" align="center" :formatter="appGridFormatter.dict(BizDictionary.Currency)"/>
          <el-table-column label="付款方" prop="payerCompanyName" min-width="120"/>
          <el-table-column label="备注" prop="remark" min-width="150" show-overflow-tooltip/>
          <el-table-column v-if="detail.data?.$action?.edit" label="操作" width="80" align="center" fixed="right">
            <template #default="{ row }">
              <el-button :icon="Delete" link type="danger" @click="handleRemoveOtherFee(row)"/>
            </template>
          </el-table-column>
        </el-table>
        <div v-if="!detail.data?.otherFees?.length" class="text-center py-8 text-gray-400">暂无费用登记</div>
        <div class="mt-2 text-right font-semibold">
          费用合计: {{ utils.formatter.money(detail.data?.totalAmount ?? 0, { currency: detail.data?.currency }) }}
        </div>
      </app-panel>

      <app-panel v-if="isSampleFeePayment" :icon="List" title="调放样申请">
        <template v-if="detail.data?.$action?.edit" #buttons>
          <el-button :icon="Plus" type="primary" @click="openSampleApplicationSelector">添加调放样申请</el-button>
        </template>
        <el-table :data="detail.data?.sampleApplications || []" border size="small" row-key="id">
          <el-table-column type="expand">
            <template #default="{ row }">
              <div style="padding: 8px 20px">
                <div class="mb-2 font-semibold text-gray-600">{{ row.no }} - 样料明细</div>
                <el-table :data="row.details || []" border size="small" max-height="400" :row-class-name="({ row: d }: any) => d.sampleFeeApplicationAmount === 0 ? 'line-through text-gray-400' : ''">
                  <el-table-column label="开发需求" prop="devRequirement" min-width="150" show-overflow-tooltip />
                  <el-table-column label="款号/品号" prop="styleNo" width="100" />
                  <el-table-column label="颜色" prop="color" width="80" />
                  <el-table-column label="样衣件数" prop="samplePieceCount" width="80" align="right" />
                  <el-table-column label="样品单耗" prop="sampleConsumption" width="80" align="right" :formatter="(r: any) => r.sampleConsumption?.toFixed(4) ?? '-'" />
                  <el-table-column label="单耗单位" prop="consumptionUnit" width="80" align="center" :formatter="appGridFormatter.dict(BizDictionary.MaterialUnit)" />
                  <el-table-column label="需求数量" prop="demandQuantity" width="80" align="right" :formatter="(r: any) => r.demandQuantity?.toFixed(4) ?? '-'" />
                  <el-table-column label="申请数量" prop="applicationQuantity" width="80" align="right" :formatter="(r: any) => r.applicationQuantity?.toFixed(4) ?? '-'" />
                  <el-table-column label="物料品号" prop="materialNo" width="100" />
                  <el-table-column label="样品单价" prop="sampleUnitPrice" width="80" align="right" :formatter="(r: any) => r.sampleUnitPrice?.toFixed(4) ?? '-'" />
                  <el-table-column label="样品费" width="80" align="right">
                    <template #default="{ row: d }">{{ utils.formatter.money(d.sampleFee, { currency: row.currency }) }}</template>
                  </el-table-column>
                  <el-table-column label="小批量上机费" width="100" align="right">
                    <template #default="{ row: d }">{{ utils.formatter.money(d.smallBatchMachineFee, { currency: row.currency }) }}</template>
                  </el-table-column>
                  <el-table-column label="染色小缸费" width="100" align="right">
                    <template #default="{ row: d }">{{ utils.formatter.money(d.dyeingSmallVatFee, { currency: row.currency }) }}</template>
                  </el-table-column>
                  <el-table-column label="版费" width="80" align="right">
                    <template #default="{ row: d }">{{ utils.formatter.money(d.patternFee, { currency: row.currency }) }}</template>
                  </el-table-column>
                  <el-table-column label="其它费用" width="80" align="right">
                    <template #default="{ row: d }">{{ utils.formatter.money(d.otherFee, { currency: row.currency }) }}</template>
                  </el-table-column>
                  <el-table-column label="其它费用说明" prop="otherFeeDescription" width="120" show-overflow-tooltip />
                  <el-table-column label="样品费总计" width="100" align="right">
                    <template #default="{ row: d }">{{ utils.formatter.money(d.sampleFeeTotal, { currency: row.currency }) }}</template>
                  </el-table-column>
                  <el-table-column label="减免金额" width="80" align="right">
                    <template #default="{ row: d }">{{ utils.formatter.money(d.savedAmount, { currency: row.currency }) }}</template>
                  </el-table-column>
                  <el-table-column label="样品费申请总额" width="120" align="right">
                    <template #default="{ row: d }">{{ utils.formatter.money(d.sampleFeeApplicationAmount, { currency: row.currency }) }}</template>
                  </el-table-column>
                </el-table>
                <div v-if="!row.details?.length" class="text-center py-4 text-gray-400">暂无样料明细</div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="申请单号" prop="no" width="140" />
          <el-table-column label="样品类别" prop="sampleCategory" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.SampleCategory)" />
          <el-table-column label="申请类别" prop="applicationCategory" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.ApplicationCategory)" />
          <el-table-column label="供应商" prop="supplierName" min-width="120" />
          <el-table-column label="采购担当" prop="purchaseManager" width="100" />
          <el-table-column label="币种" prop="currency" width="80" align="center" :formatter="appGridFormatter.dict(BizDictionary.Currency)" />
          <el-table-column label="申请金额" prop="totalAmount" width="120" align="right" :formatter="appGridFormatter.money()" />
          <el-table-column v-if="detail.data?.$action?.edit" label="操作" width="80" align="center" fixed="right">
            <template #default="{ row }">
              <el-button :icon="Delete" link type="danger" @click="handleRemoveSampleApplication(row)" />
            </template>
          </el-table-column>
        </el-table>
        <div v-if="!detail.data?.sampleApplications?.length" class="text-center py-8 text-gray-400">暂无调放样申请</div>
        <div class="mt-2 text-right font-semibold">
          申请金额合计: {{ utils.formatter.money(detail.data?.totalAmount ?? 0, { currency: detail.data?.currency }) }}
        </div>
      </app-panel>

      <app-panel v-if="isTariffSettlementPayment" :icon="List" title="关税结算单">
        <template v-if="detail.data?.$action?.edit" #buttons>
          <el-button :icon="Plus" type="primary" @click="openTariffSettlementSelector">添加关税结算单</el-button>
        </template>
        <el-table :data="detail.data?.tariffSettlements || []" border size="small" row-key="id">
          <el-table-column type="expand">
            <template #default="{ row }">
              <div style="padding: 8px 20px">
                <div class="mb-2 font-semibold text-gray-600">{{ row.no }} - 出货单明细（{{ row.shipments?.length ?? 0 }} 条）</div>
                <el-table :data="row.shipments || []" border size="small" max-height="400">
                  <el-table-column label="成本单号" min-width="130">
                    <template #default="{ row: s }">{{ s.bulkCost?.no || '-' }}</template>
                  </el-table-column>
                  <el-table-column label="走货发票号" prop="invoiceNo" min-width="120">
                    <template #default="{ row: s }">{{ s.invoiceNo || '-' }}</template>
                  </el-table-column>
                  <el-table-column label="大货款号" min-width="100">
                    <template #default="{ row: s }">{{ s.style?.bulkStyleNo || '-' }}</template>
                  </el-table-column>
                  <el-table-column label="PO号" min-width="100">
                    <template #default="{ row: s }">{{ s.bulkOrder?.po || '-' }}</template>
                  </el-table-column>
                  <el-table-column label="船期" prop="shipDate" width="100" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
                  <el-table-column label="成衣走货数量" prop="shipQuantity" width="110" align="center" />
                  <el-table-column label="$清关单价" width="100" align="right">
                    <template #default="{ row: s }">{{ utils.formatter.money(s.clearanceUnitPrice, { currency: 'USD' }) }}</template>
                  </el-table-column>
                  <el-table-column label="$出运单价" width="100" align="right">
                    <template #default="{ row: s }">{{ utils.formatter.money(s.shippingUnitPrice, { currency: 'USD' }) }}</template>
                  </el-table-column>
                  <el-table-column label="$结汇总额" width="120" align="right">
                    <template #default="{ row: s }">{{ utils.formatter.money(s.forexExchangeAmount, { currency: 'USD' }) }}</template>
                  </el-table-column>
                  <el-table-column label="关税税率%" width="100" align="right">
                    <template #default="{ row: s }">{{ s.tariffRate ? (s.tariffRate * 100) + '%' : '-' }}</template>
                  </el-table-column>
                  <el-table-column label="$关税" width="120" align="right">
                    <template #default="{ row: s }">{{ utils.formatter.money(s.tariffAmount, { currency: 'USD' }) }}</template>
                  </el-table-column>
                  <el-table-column label="$实际税金" width="120" align="right">
                    <template #default="{ row: s }">
                      <span class="font-semibold">{{ utils.formatter.money(s.tariffSettlementAmount, { currency: row.currency }) }}</span>
                    </template>
                  </el-table-column>
                  <el-table-column align="center" label="扣补款" width="120">
                    <template #default="{ row: s }">
                      <div class="flex items-center justify-between gap-1">
                        <span class="font-semibold">{{ utils.formatter.money(s.tariffFeeAmount, { currency: row.currency }) }}</span>
                        <el-button v-if="s.tariffFeeAmount > 0" :icon="View" size="small" type="info" @click="openTariffShipmentFeeViewer(row, s)" />
                      </div>
                    </template>
                  </el-table-column>
                </el-table>
                <div v-if="!row.shipments?.length" class="text-center py-4 text-gray-400">暂无出货单</div>
                <div class="mt-2 text-right space-x-4">
                  <span class="text-red-600 font-semibold">实际税金合计: {{ utils.formatter.money(row.totalAmount ?? 0, { currency: row.currency }) }}</span>
                  <span class="text-orange-600 font-semibold">扣补款合计: {{ utils.formatter.money(row.totalFeeAmount ?? 0, { currency: row.currency }) }}</span>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="结算单编号" prop="no" min-width="130" />
          <el-table-column label="状态" prop="status" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.TariffSettlementStatus)" />
          <el-table-column label="客户" prop="customerShortName" min-width="120" />
          <el-table-column label="付款方" prop="companyShortName" min-width="120" />
          <el-table-column label="收款方" prop="payeeShortName" min-width="100" />
          <el-table-column label="币种" prop="currency" align="center" width="72" :formatter="appGridFormatter.dict(BizDictionary.Currency)" />
          <el-table-column label="金额" prop="totalAmount" width="120" align="right" :formatter="appGridFormatter.moneyFromRow(r => r.currency)" />
          <el-table-column v-if="detail.data?.$action?.edit" label="操作" width="80" align="center" fixed="right">
            <template #default="{ row }">
              <el-button :icon="Delete" link type="danger" @click="handleRemoveTariffSettlement(row)" />
            </template>
          </el-table-column>
        </el-table>
        <div v-if="!detail.data?.tariffSettlements?.length" class="text-center py-8 text-gray-400">暂无关税结算单</div>
      </app-panel>
    </div>

    <el-dialog v-model="showLogisticsDeptFeeSelector" title="选择部门费用" width="900px">
      <el-table ref="availableLogisticsDeptTableRef" :data="availableLogisticsDeptFees" border row-key="id" @selection-change="handleLogisticsDeptSelectionChange">
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column label="账单编号" prop="logisticsBillRequestNo" width="140" />
        <el-table-column label="部门" prop="deptName" width="120" />
        <el-table-column label="金额" prop="amount" width="120" align="right" :formatter="appGridFormatter.money()" />
      </el-table>
      <template #footer>
        <el-button @click="showLogisticsDeptFeeSelector = false">取消</el-button>
        <el-button :loading="addingLogisticsDeptFee" type="primary" @click="handleAddLogisticsDeptFees">确定</el-button>
      </template>
    </el-dialog>

    <LogisticsSettlementSelectWindowForPayment
      v-if="detail.data?.id"
      v-model="showLogisticsSettlementSelector"
      :payment-request-id="detail.data.id"
      @change="handleSelectLogisticsSettlement"
    />

    <el-dialog v-model="showOtherFeeSelector" title="选择费用登记" width="1200px" top="5vh">
      <div class="mb-2">
        <el-input v-model="otherFeeNoFilter" clearable placeholder="费用单号筛选" style="width: 200px"/>
      </div>
      <el-table
        ref="availableOtherFeeTableRef"
        :data="filteredOtherFees"
        border
        height="480px"
        row-key="id"
        @selection-change="handleOtherFeeSelectionChange"
      >
        <el-table-column type="selection" width="50" align="center"/>
        <el-table-column label="费用单号" prop="no" width="140"/>
        <el-table-column label="费用类型" prop="feeType" width="120" :formatter="appGridFormatter.dict(SysDictionary.FeeType)"/>
        <el-table-column label="金额" width="130" align="right">
          <template #default="{ row }">{{ utils.formatter.money(row.amount ?? 0, { currency: row.currency || 'USD' }) }}</template>
        </el-table-column>
        <el-table-column label="币种" prop="currency" width="80" align="center" :formatter="appGridFormatter.dict(BizDictionary.Currency)"/>
        <el-table-column label="付款方" prop="payerCompanyName" width="120"/>
        <el-table-column label="收款方类型" prop="payeeType" width="100" :formatter="appGridFormatter.dict(SysDictionary.PayeeType)"/>
        <el-table-column label="收款方" prop="payeeName" width="120"/>
        <el-table-column label="备注" prop="remark" min-width="150" show-overflow-tooltip/>
      </el-table>
      <template #footer>
        <el-button @click="showOtherFeeSelector = false">取消</el-button>
        <el-button :loading="addingOtherFee" type="primary" @click="handleAddOtherFees">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showSampleApplicationSelector" title="选择调放样申请" width="900px">
      <el-table
        ref="availableSampleApplicationTableRef"
        :data="availableSampleApplications"
        border
        row-key="id"
        @selection-change="handleSampleApplicationSelectionChange"
      >
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column label="申请单号" prop="no" width="140" />
        <el-table-column label="样品类别" prop="sampleCategory" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.SampleCategory)" />
        <el-table-column label="申请类别" prop="applicationCategory" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.ApplicationCategory)" />
        <el-table-column label="供应商" prop="supplierName" min-width="120" />
        <el-table-column label="采购担当" prop="purchaseManager" width="100" />
        <el-table-column label="币种" prop="currency" width="80" align="center" :formatter="appGridFormatter.dict(BizDictionary.Currency)" />
        <el-table-column label="申请金额" prop="totalAmount" width="120" align="right" :formatter="appGridFormatter.money()" />
      </el-table>
      <template #footer>
        <el-button @click="showSampleApplicationSelector = false">取消</el-button>
        <el-button :loading="addingSampleApplication" type="primary" @click="handleAddSampleApplications">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showTariffSettlementSelector" title="选择关税结算单" width="900px">
      <el-table
        ref="availableTariffSettlementTableRef"
        :data="availableTariffSettlements"
        border
        row-key="id"
        @selection-change="handleTariffSettlementSelectionChange"
      >
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column label="结算单编号" prop="no" width="140" />
        <el-table-column label="客户" prop="customerShortName" min-width="120" />
        <el-table-column label="付款方" prop="companyShortName" min-width="120" />
        <el-table-column label="收款方" prop="payeeShortName" width="100" />
        <el-table-column label="币种" prop="currency" width="80" align="center" :formatter="appGridFormatter.dict(BizDictionary.Currency)" />
        <el-table-column label="金额" prop="totalAmount" width="120" align="right" :formatter="appGridFormatter.money()" />
      </el-table>
      <template #footer>
        <el-button @click="showTariffSettlementSelector = false">取消</el-button>
        <el-button :loading="addingTariffSettlement" type="primary" @click="handleAddTariffSettlements">确定</el-button>
      </template>
    </el-dialog>

    <TariffShipmentFeeEditor
      v-model="tariffShipmentFeeViewerVisible"
      :shipment="currentTariffShipment"
      :settlement-id="currentTariffSettlementId"
      readonly
    />
  </app-page>
</template>

<script lang="ts" setup>
import { computed, ref, useTemplateRef } from "vue";
import { Check, Delete, Edit, Back, RefreshLeft, Money, InfoFilled, Plus, List, View } from "@element-plus/icons-vue";
import type { FormInstance } from "element-plus";
import AppPage from "@/framework/layout/AppPage.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import HeroHeader from "@/application/view/common/HeroHeader.vue";
import HeroStat from "@/application/view/common/HeroStat.vue";
import CompanySelect from "@/application/view/support/select/CompanySelect.vue";
import useDataDetail from "@/framework/util/useDataDetail";
import Notifier from "@/framework/util/Notifier";
import utils from "@/framework/util/Utils";
import appGridFormatter from "@/framework/component/AppGridFormatter";
import SysDictionary from "@/application/dictionary/SysDictionary";
import BizDictionary from "@/application/dictionary/BizDictionary";
import { SystemConsts } from "@/application/common/SystemConsts";
import { expectedAdvanceOffsetTotal, moneyAmountEquals } from "./paymentUtils";
import paymentRequestApi from "@/application/api/paymentRequestApi";
import type { PaymentRequestDto } from "@/application/model/dto/PaymentRequestDto";
import type { PaymentRequestLogisticsDeptDto } from "@/application/model/dto/PaymentRequestLogisticsDeptDto";
import type { LogisticsBillRequestDeptDto } from "@/application/model/dto/LogisticsBillRequestDeptDto";
import type { LogisticsSettlementDto } from "@/application/model/dto/LogisticsSettlementDto";
import type { TariffSettlementDto } from "@/application/model/dto/TariffSettlementDto";
import type { OtherFeeSimpleDto } from "@/application/model/dto/OtherFeeSimpleDto";
import type { PurchaseSampleApplicationSimpleDto } from "@/application/model/dto/PurchaseSampleApplicationSimpleDto";
import PaymentRequestSettlements from "./PaymentRequestSettlements.vue";
import LogisticsSettlementSelectWindowForPayment from "@/application/view/domain/payment/select/LogisticsSettlementSelectWindowForPayment.vue";
import TariffShipmentFeeEditor from "@/application/view/domain/financial/TariffShipmentFeeEditor.vue";
import type { BulkShipmentDto } from "@/application/model/dto/BulkShipmentDto";

const props = defineProps<{ id: number }>();
const emits = defineEmits(['deleted', 'saved']);

const detail = useDataDetail<PaymentRequestDto>();
const formRef = useTemplateRef<FormInstance>('formRef');
const showLogisticsDeptFeeSelector = ref(false);
const availableLogisticsDeptFees = ref<LogisticsBillRequestDeptDto[]>([]);
const selectedLogisticsDeptFeeIds = ref<number[]>([]);
const addingLogisticsDeptFee = ref(false);
const showLogisticsSettlementSelector = ref(false);
const showOtherFeeSelector = ref(false);
const availableOtherFees = ref<OtherFeeSimpleDto[]>([]);
const selectedOtherFeeIds = ref<number[]>([]);
const addingOtherFee = ref(false);
const otherFeeNoFilter = ref('');
const showSampleApplicationSelector = ref(false);
const availableSampleApplications = ref<PurchaseSampleApplicationSimpleDto[]>([]);
const selectedSampleApplicationIds = ref<number[]>([]);
const addingSampleApplication = ref(false);
const showTariffSettlementSelector = ref(false);
const availableTariffSettlements = ref<TariffSettlementDto[]>([]);
const selectedTariffSettlementIds = ref<number[]>([]);
const addingTariffSettlement = ref(false);
const tariffShipmentFeeViewerVisible = ref(false);
const currentTariffShipment = ref<BulkShipmentDto | null>(null);
const currentTariffSettlementId = ref<number | undefined>(undefined);

const payeeDisplayName = computed(() => {
  const partner = detail.data?.supplier ?? detail.data?.factory ?? detail.data?.forwarder;
  if (!partner) return '-';
  const code = 'code' in partner ? partner.code : '';
  return partner.shortName ? `${partner.shortName} (${code ?? ''})` : (partner.name ?? '-');
});

const payeeContactInfo = computed(() => {
  const partner = detail.data?.supplier ?? detail.data?.factory ?? detail.data?.forwarder;
  if (!partner) return '';
  const parts: string[] = [];
  if (partner.bank) parts.push(`收款银行: ${partner.bank}`);
  if (partner.bankAccount) parts.push(`银行账号: ${partner.bankAccount}`);
  if (partner.swiftCode) parts.push(`Swift Code: ${partner.swiftCode}`);
  if ('contactName' in partner && partner.contactName) parts.push(`联系人: ${partner.contactName}`);
  if ('contactPhone' in partner && partner.contactPhone) parts.push(`电话: ${partner.contactPhone}`);
  return parts.join('\n');
});

const settlementsCount = computed(() => {
  const material = detail.data?.materialSettlements?.length ?? 0;
  const production = detail.data?.productionSettlements?.length ?? 0;
  const logisticsSettlement = detail.data?.logisticsSettlements?.length ?? 0;
  const tariff = detail.data?.tariffSettlements?.length ?? 0;
  return material + production + logisticsSettlement + tariff;
});

const isAdvancePayment = computed(() => {
  return detail.data?.biz === 'PURCHASE_ADVANCE' || detail.data?.biz === 'PRODUCTION_ADVANCE';
});

const isLogisticsPayment = computed(() => {
  return detail.data?.biz === 'LOGISTICS';
});

const isOtherFeePayment = computed(() => {
  return detail.data?.biz === 'OTHER_FEE';
});

const isSampleFeePayment = computed(() => {
  return detail.data?.biz === 'SAMPLE_FEE';
});

const isTariffSettlementPayment = computed(() => {
  return detail.data?.biz === 'TARIFF_SETTLEMENT';
});

const filteredOtherFees = computed(() => {
  if (!otherFeeNoFilter.value) return availableOtherFees.value;
  const keyword = otherFeeNoFilter.value.toLowerCase();
  return availableOtherFees.value.filter(f =>
    f.no?.toLowerCase().includes(keyword)
  );
});

const isLogisticsSettlementPayment = computed(() => {
  return detail.data?.biz === 'LOGISTICS_ACCEPTANCE_SETTLEMENT';
});

const showAdvanceOffsetSummary = computed(() => {
  return detail.data?.biz === 'PURCHASE' || detail.data?.biz === 'PRODUCTION';
});

const roundMoney = (n: number): number => Math.round(Number(n) * 100) / 100;

const advanceOffsetTotalAmount = computed(() => {
  const raw = detail.data?.advanceOffsetTotalAmount;
  if (raw != null && raw !== undefined) return Number(raw);
  return (detail.data?.advanceOffsets ?? []).reduce((s, o) => s + roundMoney(Number(o.amount ?? 0)), 0);
});

const contractNo = computed(() => {
  return detail.data?.purchaseOrder?.no ?? detail.data?.productionContract?.no ?? '';
});

const load = async () => {
  try {
    detail.startLoading();
    const data = await paymentRequestApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const handleSave = async () => {
  await formRef.value?.validate();
  try {
    detail.startWriting();
    const saved = await paymentRequestApi.save(detail.data!);
    detail.merge(saved);
    detail.endEdit();
    formRef.value?.clearValidate();
    Notifier.messageSuccess('已保存');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleCancelEdit = () => {
  detail.cancelEdit();
  formRef.value?.clearValidate();
};

const handleSubmit = async () => {
  if (!isAdvancePayment.value && !isLogisticsPayment.value && !isLogisticsSettlementPayment.value && !isOtherFeePayment.value && !isSampleFeePayment.value && !settlementsCount.value) {
    Notifier.messageWarning("请添加结算单");
    return;
  }
  if (isLogisticsPayment.value && !detail.data?.logisticsDepts?.length) {
    Notifier.messageWarning('请添加部门费用而非物流账单');
    return;
  }
  if (isLogisticsSettlementPayment.value && !detail.data?.logisticsSettlements?.length) {
    Notifier.messageWarning('请添加船务结算单');
    return;
  }
  if (isOtherFeePayment.value && !detail.data?.otherFees?.length) {
    Notifier.messageWarning("请添加费用登记");
    return;
  }
  if (isSampleFeePayment.value && !detail.data?.sampleApplications?.length) {
    Notifier.messageWarning("请添加调放样申请");
    return;
  }
  if (isTariffSettlementPayment.value && !detail.data?.tariffSettlements?.length) {
    Notifier.messageWarning("请添加关税结算单");
    return;
  }
  if (detail.data?.biz === "PURCHASE" || detail.data?.biz === "PRODUCTION") {
    await load();
    const groups = await paymentRequestApi.listContractAdvanceGroups(props.id);
    for (const g of groups) {
      if (!g.eligibleAdvances?.length) continue;
      const need = Number(g.settlementTotalAmount ?? 0);
      const poolFromAdvances = (g.eligibleAdvances ?? []).reduce((s, a) => s + roundMoney(Number(a.advanceRemainingAmount ?? a.totalAmount) || 0), 0);
      const pool = g.eligiblePrepaymentTotalAmount ?? poolFromAdvances;
      const expected = g.expectedOffsetTotalAmount ?? expectedAdvanceOffsetTotal(need, pool);
      const biz = detail.data?.biz;
      const sum = (detail.data?.advanceOffsets ?? []).filter(o => (biz === 'PURCHASE' ? o.advancePurchaseOrderId === g.contractId : o.advanceProductionContractId === g.contractId)).reduce((s, r) => s + roundMoney(Number(r.amount) || 0), 0);
      if (!moneyAmountEquals(sum, expected)) {
        const zeroHint = expected === 0 ? '。应抵扣为 0 时，表示本合同下「已付款」预付款的剩余可抵扣合计为 0（或无可抵预付），此时已抵扣也应为 0' : '';
        Notifier.messageWarning(`合同「${g.contractNo ?? g.contractId}」预付款抵扣须满足规则（应抵扣 ${expected}）${zeroHint}，请保存后再提交`);
        return;
      }
    }
  }
  await Notifier.messageConfirm('确定提交该付款申请吗？');
  try {
    detail.startWriting();
    const saved = await paymentRequestApi.submit(props.id);
    detail.merge(saved);
    Notifier.messageSuccess('已提交');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleRevoke = async () => {
  await Notifier.messageConfirm('确定撤销该付款申请吗？撤销后可重新编辑和提交。');
  try {
    detail.startWriting();
    const saved = await paymentRequestApi.revoke(props.id);
    detail.merge(saved);
    Notifier.messageSuccess('已撤销');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleConfirmPayment = async () => {
  await Notifier.messageConfirm(Number(detail.data?.totalAmount ?? 0) <= 0 ? '本单预付款已足额冲抵结算（核销），无需再付。确认后将标记结算单为已付款，是否继续？' : '确认付款吗？确认后将标记结算单为已付款。');
  try {
    detail.startWriting();
    const saved = await paymentRequestApi.confirmPayment(props.id);
    detail.merge(saved);
    Notifier.messageSuccess('已确认付款');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  await Notifier.messageConfirm('确定删除该付款申请吗？删除后不可恢复。');
  try {
    detail.startWriting();
    await paymentRequestApi.delete(props.id);
    Notifier.messageSuccess('已删除');
    emits('deleted');
  } finally {
    detail.finishWriting();
  }
};

const handleRemoveLogisticsDeptFee = async (deptFee: PaymentRequestLogisticsDeptDto) => {
  if (!deptFee.logisticsBillRequestDeptId) return;
  try {
    detail.startWriting();
    const saved = await paymentRequestApi.removeLogisticsDeptFee(props.id, deptFee.logisticsBillRequestDeptId);
    detail.merge(saved);
    Notifier.messageSuccess('已移除');
  } finally {
    detail.finishWriting();
  }
};

const handleLogisticsDeptSelectionChange = (selection: LogisticsBillRequestDeptDto[]) => {
  selectedLogisticsDeptFeeIds.value = selection.map(s => s.id!);
};

const handleAddLogisticsDeptFees = async () => {
  if (!selectedLogisticsDeptFeeIds.value.length) {
    Notifier.messageWarning('请选择部门费用');
    return;
  }
  try {
    addingLogisticsDeptFee.value = true;
    for (const deptFeeId of selectedLogisticsDeptFeeIds.value) {
      const saved = await paymentRequestApi.addLogisticsDeptFee(props.id, deptFeeId);
      detail.merge(saved);
    }
    showLogisticsDeptFeeSelector.value = false;
    selectedLogisticsDeptFeeIds.value = [];
    Notifier.messageSuccess('已添加');
  } finally {
    addingLogisticsDeptFee.value = false;
  }
};

const openLogisticsDeptFeeSelector = async () => {
  const companyId = detail.data?.companyId;
  const forwarderId = detail.data?.forwarderId;
  const currency = detail.data?.currency;
  const deptFees = await paymentRequestApi.listAvailableLogisticsDeptFees(companyId!, forwarderId, currency);
  availableLogisticsDeptFees.value = deptFees;
  showLogisticsDeptFeeSelector.value = true;
};

const handleSelectLogisticsSettlement = async (settlements: LogisticsSettlementDto[]) => {
  if (!settlements?.length) {
    Notifier.messageWarning('请至少选择一个结算单');
    return;
  }
  
  try {
    detail.startWriting();
    const settlementIds = settlements.map(s => s.id!);
    const saved = await paymentRequestApi.addLogisticsSettlements(props.id, settlementIds);
    detail.merge(saved);
    Notifier.messageSuccess(`已添加 ${settlements.length} 个结算单`);
  } catch (error) {
    Notifier.notifyError(error instanceof Error ? error.message : '添加失败');
  } finally {
    detail.finishWriting();
  }
};

const handleRemoveLogisticsSettlement = async (settlement: LogisticsSettlementDto) => {
  if (!settlement.id) return;
  await Notifier.messageConfirm('确定移除该船务结算单吗？');
  try {
    detail.startWriting();
    const saved = await paymentRequestApi.removeLogisticsSettlement(props.id, settlement.id);
    detail.merge(saved);
    Notifier.messageSuccess('已移除');
  } finally {
    detail.finishWriting();
  }
};

const openOtherFeeSelector = async () => {
  const fees = await paymentRequestApi.listAvailableOtherFees(props.id);
  availableOtherFees.value = fees;
  selectedOtherFeeIds.value = [];
  otherFeeNoFilter.value = '';
  showOtherFeeSelector.value = true;
};

const handleOtherFeeSelectionChange = (selection: OtherFeeSimpleDto[]) => {
  selectedOtherFeeIds.value = selection.map(f => f.id!);
};

const handleAddOtherFees = async () => {
  if (!selectedOtherFeeIds.value.length) {
    Notifier.messageWarning("请选择费用登记");
    return;
  }
  try {
    addingOtherFee.value = true;
    for (const otherFeeId of selectedOtherFeeIds.value) {
      const saved = await paymentRequestApi.addOtherFee(props.id, otherFeeId);
      detail.merge(saved);
    }
    showOtherFeeSelector.value = false;
    selectedOtherFeeIds.value = [];
    otherFeeNoFilter.value = '';
    Notifier.messageSuccess("已添加");
  } finally {
    addingOtherFee.value = false;
  }
};

const handleRemoveOtherFee = async (fee: OtherFeeSimpleDto) => {
  if (!fee.id) return;
  await Notifier.messageConfirm("确定移除该费用登记吗？");
  try {
    detail.startWriting();
    const saved = await paymentRequestApi.removeOtherFee(props.id, fee.id);
    detail.merge(saved);
    Notifier.messageSuccess("已移除");
  } finally {
    detail.finishWriting();
  }
};

const openSampleApplicationSelector = async () => {
  const applications = await paymentRequestApi.listAvailableSampleApplications(props.id);
  availableSampleApplications.value = applications;
  selectedSampleApplicationIds.value = [];
  showSampleApplicationSelector.value = true;
};

const handleSampleApplicationSelectionChange = (selection: PurchaseSampleApplicationSimpleDto[]) => {
  selectedSampleApplicationIds.value = selection.map(a => a.id!);
};

const handleAddSampleApplications = async () => {
  if (!selectedSampleApplicationIds.value.length) {
    Notifier.messageWarning("请选择调放样申请");
    return;
  }
  try {
    addingSampleApplication.value = true;
    for (const applicationId of selectedSampleApplicationIds.value) {
      const saved = await paymentRequestApi.addSampleApplication(props.id, applicationId);
      detail.merge(saved);
    }
    showSampleApplicationSelector.value = false;
    selectedSampleApplicationIds.value = [];
    Notifier.messageSuccess("已添加");
  } finally {
    addingSampleApplication.value = false;
  }
};

const handleRemoveSampleApplication = async (application: PurchaseSampleApplicationSimpleDto) => {
  if (!application.id) return;
  await Notifier.messageConfirm("确定移除该调放样申请吗？");
  try {
    detail.startWriting();
    const saved = await paymentRequestApi.removeSampleApplication(props.id, application.id);
    detail.merge(saved);
    Notifier.messageSuccess("已移除");
  } finally {
    detail.finishWriting();
  }
};

const openTariffSettlementSelector = async () => {
  const settlements = await paymentRequestApi.listAvailableTariffSettlements(props.id);
  availableTariffSettlements.value = settlements;
  selectedTariffSettlementIds.value = [];
  showTariffSettlementSelector.value = true;
};

const handleTariffSettlementSelectionChange = (selection: TariffSettlementDto[]) => {
  selectedTariffSettlementIds.value = selection.map(s => s.id!);
};

const handleAddTariffSettlements = async () => {
  if (!selectedTariffSettlementIds.value.length) {
    Notifier.messageWarning("请选择关税结算单");
    return;
  }
  try {
    addingTariffSettlement.value = true;
    for (const settlementId of selectedTariffSettlementIds.value) {
      const saved = await paymentRequestApi.addTariffSettlement(props.id, settlementId);
      detail.merge(saved);
    }
    showTariffSettlementSelector.value = false;
    selectedTariffSettlementIds.value = [];
    Notifier.messageSuccess("已添加");
  } finally {
    addingTariffSettlement.value = false;
  }
};

const handleRemoveTariffSettlement = async (settlement: TariffSettlementDto) => {
  if (!settlement.id) return;
  await Notifier.messageConfirm("确定移除该关税结算单吗？");
  try {
    detail.startWriting();
    const saved = await paymentRequestApi.removeTariffSettlement(props.id, settlement.id);
    detail.merge(saved);
    Notifier.messageSuccess("已移除");
  } finally {
    detail.finishWriting();
  }
};

const openTariffShipmentFeeViewer = (settlement: TariffSettlementDto, shipment: BulkShipmentDto) => {
  currentTariffShipment.value = shipment;
  currentTariffSettlementId.value = settlement.id;
  tariffShipmentFeeViewerVisible.value = true;
};

load();
</script>
