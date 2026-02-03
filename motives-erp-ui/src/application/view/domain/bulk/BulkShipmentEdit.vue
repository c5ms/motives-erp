<template>
  <app-page :is-loading="shipmentDetail.isLoading">
    <div v-if="shipmentDetail.isReady" class="space-y-1">
      <app-panel :icon="FileText" :is-loading="shipmentDetail.isLoading" title="大货出运单信息">
        <template #title>
          <span v-if="shipmentDetail.data!.no" class="ml-2">{{ shipmentDetail.data!.no }}</span>
          <app-dict-render v-if="shipmentDetail.data?.status" :dictionary="SysDictionary.BulkShipmentStatus" :value="shipmentDetail.data.status" class="ml-2"/>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button :icon="Back" type="primary" @click="handleBack()">返回</el-button>
            <el-button v-if="shipmentDetail.isEditing" :icon="Check" :loading="shipmentDetail.isWriting" type="primary" @click="handleSaveShipment()">保存</el-button>
            <el-button v-if="permissions.canStartEdit()" :icon="Edit" :loading="shipmentDetail.isWriting" type="primary" @click="shipmentDetail.startEdit()">修改</el-button>
            <el-button v-if="shipmentDetail.isEditing" :icon="Back" :loading="shipmentDetail.isWriting" type="primary" @click="shipmentDetail.cancelEdit()">取消</el-button>
            <el-button v-if="permissions.submit()" :icon="Check" :loading="shipmentDetail.isWriting" type="success" @click="handleSubmit()">提交</el-button>
            <el-button v-if="permissions.revoke()" :icon="Close" :loading="shipmentDetail.isWriting" type="warning" @click="handleRevoke()">撤销</el-button>
            <el-button v-if="permissions.canCreateMaterialRemain()" :icon="Notes" :loading="isCreatingMaterialRemain" type="success" @click="handleCreateMaterialRemains()">核料</el-button>
            <el-button v-if="permissions.delete()" :icon="Delete" :loading="shipmentDetail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="shipmentDetail.isReady" class="px-2 py-2 compact-form">
          <el-form ref="shipmentForm" :model="shipmentDetail.data" label-width="8em" @submit.prevent>
            <div class="pr-24">
              <el-divider class="!mt-1 !mb-3" content-position="left">基本信息</el-divider>
              <div class="grid grid-cols-4 gap-x-4">
                <el-form-item label="出运单号" prop="no">
                  <span>{{ shipmentDetail.data.no || '-' }}</span>
                </el-form-item>
                <el-form-item :rules="[{required:true,message:'客户必填'}]" label="客户" prop="customerId">
                  <customer-select-v2 v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.customerId" :disabled="true" placeholder="请选择客户"/>
                  <span v-else>{{ shipmentDetail.data.customer?.shortName || '-' }}</span>
                </el-form-item>
                <el-form-item label="发票号" prop="invoiceNo">
                  <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.invoiceNo" clearable maxlength="100"/>
                  <span v-else>{{ shipmentDetail.data.invoiceNo || '-' }}</span>
                </el-form-item>
                <el-form-item label="类别" prop="category">
                  <span>{{ categoryLabel(shipmentDetail.data.category) }}</span>
                </el-form-item>
              </div>

              <el-divider class="!mt-4 !mb-3" content-position="left">货物信息</el-divider>
              <div class="grid grid-cols-4 gap-x-4">
                <el-form-item label="品名(中)" prop="productNameCn">
                  <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.productNameCn" clearable maxlength="100"/>
                  <span v-else>{{ shipmentDetail.data.productNameCn || '-' }}</span>
                </el-form-item>
                <el-form-item label="品名(英)" prop="productNameEn">
                  <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.productNameEn" clearable maxlength="200"/>
                  <span v-else>{{ shipmentDetail.data.productNameEn || '-' }}</span>
                </el-form-item>
                <el-form-item label="起运地" prop="originPort">
                  <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.originPort" clearable maxlength="100"/>
                  <span v-else>{{ shipmentDetail.data.originPort || '-' }}</span>
                </el-form-item>
                <el-form-item label="目的地" prop="destinationPort">
                  <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.destinationPort" clearable maxlength="100"/>
                  <span v-else>{{ shipmentDetail.data.destinationPort || '-' }}</span>
                </el-form-item>
              </div>

              <el-divider class="!mt-4 !mb-3" content-position="left">发货人信息</el-divider>
              <div class="grid grid-cols-4 gap-x-4">
                <el-form-item label="发货人类型" prop="shipper.type">
                  <el-select v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.shipper!.type" clearable placeholder="请选择" @change="onShipperTypeChange">
                    <el-option v-for="o in partnerTypeOptions" :key="o.value" :label="o.label" :value="o.value"/>
                  </el-select>
                  <span v-else>{{ partnerTypeLabel(shipmentDetail.data.shipper?.type) }}</span>
                </el-form-item>
                <el-form-item label="发货人" prop="shipper.id">
                  <template v-if="shipmentDetail.isEditing">
                    <company-profile-select v-if="shipmentDetail.data.shipper?.type === 'SELF'" v-model="shipmentDetail.data.shipper!.id" @change="onShipperSelect"/>
                    <supplier-select v-else-if="shipmentDetail.data.shipper?.type === 'SUPPLIER'" v-model="shipmentDetail.data.shipper!.id" @change="onShipperSelect"/>
                    <factory-select v-else-if="shipmentDetail.data.shipper?.type === 'FACTORY'" v-model="shipmentDetail.data.shipper!.id" @change="onShipperSelect"/>
                    <customer-select v-else-if="shipmentDetail.data.shipper?.type === 'CUSTOMER'" v-model="shipmentDetail.data.shipper!.id" @change="onShipperSelect"/>
                    <el-input v-else disabled placeholder="请先选择发货人类型"/>
                  </template>
                  <span v-else>{{ getPartnerDisplayName(shipmentDetail.data.shipper) }}</span>
                </el-form-item>
                <el-form-item label="发货人姓名" prop="shipper.name">
                  <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.shipper!.name" clearable maxlength="100"/>
                  <span v-else>{{ shipmentDetail.data.shipper?.name || '-' }}</span>
                </el-form-item>
                <el-form-item label="发货人电话" prop="shipper.phone">
                  <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.shipper!.phone" clearable maxlength="50"/>
                  <span v-else>{{ shipmentDetail.data.shipper?.phone || '-' }}</span>
                </el-form-item>
                <el-form-item label="发货人地址" prop="shipper.address" class="col-span-2">
                  <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.shipper!.address" type="textarea" :rows="2" maxlength="500"/>
                  <span v-else class="whitespace-pre-wrap">{{ shipmentDetail.data.shipper?.address || '-' }}</span>
                </el-form-item>
              </div>

              <el-divider class="!mt-4 !mb-3" content-position="left">收货人信息</el-divider>
              <div class="grid grid-cols-4 gap-x-4">
                <el-form-item label="收货人类型" prop="consignee.type">
                  <el-select v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.consignee!.type" clearable placeholder="请选择" @change="onConsigneeTypeChange">
                    <el-option v-for="o in partnerTypeOptions" :key="o.value" :label="o.label" :value="o.value"/>
                  </el-select>
                  <span v-else>{{ partnerTypeLabel(shipmentDetail.data.consignee?.type) }}</span>
                </el-form-item>
                <el-form-item label="收货人" prop="consignee.id">
                  <template v-if="shipmentDetail.isEditing">
                    <company-profile-select v-if="shipmentDetail.data.consignee?.type === 'SELF'" v-model="shipmentDetail.data.consignee!.id" @change="onConsigneeSelect"/>
                    <supplier-select v-else-if="shipmentDetail.data.consignee?.type === 'SUPPLIER'" v-model="shipmentDetail.data.consignee!.id" @change="onConsigneeSelect"/>
                    <factory-select v-else-if="shipmentDetail.data.consignee?.type === 'FACTORY'" v-model="shipmentDetail.data.consignee!.id" @change="onConsigneeSelect"/>
                    <customer-select v-else-if="shipmentDetail.data.consignee?.type === 'CUSTOMER'" v-model="shipmentDetail.data.consignee!.id" @change="onConsigneeSelect"/>
                    <el-input v-else disabled placeholder="请先选择收货人类型"/>
                  </template>
                  <span v-else>{{ getPartnerDisplayName(shipmentDetail.data.consignee) }}</span>
                </el-form-item>
                <el-form-item label="收货人姓名" prop="consignee.name">
                  <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.consignee!.name" clearable maxlength="100"/>
                  <span v-else>{{ shipmentDetail.data.consignee?.name || '-' }}</span>
                </el-form-item>
                <el-form-item label="收货人电话" prop="consignee.phone">
                  <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.consignee!.phone" clearable maxlength="50"/>
                  <span v-else>{{ shipmentDetail.data.consignee?.phone || '-' }}</span>
                </el-form-item>
                <el-form-item label="收货人地址" prop="consignee.address" class="col-span-2">
                  <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.consignee!.address" type="textarea" :rows="2" maxlength="500"/>
                  <span v-else class="whitespace-pre-wrap">{{ shipmentDetail.data.consignee?.address || '-' }}</span>
                </el-form-item>
              </div>

              <el-divider class="!mt-4 !mb-3" content-position="left">通知人信息</el-divider>
              <div class="grid grid-cols-4 gap-x-4">
                <el-form-item label="通知人类型" prop="notifier.type">
                  <el-select v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.notifier!.type" clearable placeholder="请选择" @change="onNotifierTypeChange">
                    <el-option v-for="o in partnerTypeOptions" :key="o.value" :label="o.label" :value="o.value"/>
                  </el-select>
                  <span v-else>{{ partnerTypeLabel(shipmentDetail.data.notifier?.type) }}</span>
                </el-form-item>
                <el-form-item label="通知人" prop="notifier.id">
                  <template v-if="shipmentDetail.isEditing">
                    <company-profile-select v-if="shipmentDetail.data.notifier?.type === 'SELF'" v-model="shipmentDetail.data.notifier!.id" @change="onNotifierSelect"/>
                    <supplier-select v-else-if="shipmentDetail.data.notifier?.type === 'SUPPLIER'" v-model="shipmentDetail.data.notifier!.id" @change="onNotifierSelect"/>
                    <factory-select v-else-if="shipmentDetail.data.notifier?.type === 'FACTORY'" v-model="shipmentDetail.data.notifier!.id" @change="onNotifierSelect"/>
                    <customer-select v-else-if="shipmentDetail.data.notifier?.type === 'CUSTOMER'" v-model="shipmentDetail.data.notifier!.id" @change="onNotifierSelect"/>
                    <el-input v-else disabled placeholder="请先选择通知人类型"/>
                  </template>
                  <span v-else>{{ getPartnerDisplayName(shipmentDetail.data.notifier) }}</span>
                </el-form-item>
                <el-form-item label="通知人姓名" prop="notifier.name">
                  <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.notifier!.name" clearable maxlength="100"/>
                  <span v-else>{{ shipmentDetail.data.notifier?.name || '-' }}</span>
                </el-form-item>
                <el-form-item label="通知人电话" prop="notifier.phone">
                  <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.notifier!.phone" clearable maxlength="50"/>
                  <span v-else>{{ shipmentDetail.data.notifier?.phone || '-' }}</span>
                </el-form-item>
                <el-form-item label="通知人地址" prop="notifier.address" class="col-span-2">
                  <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.notifier!.address" type="textarea" :rows="2" maxlength="500"/>
                  <span v-else class="whitespace-pre-wrap">{{ shipmentDetail.data.notifier?.address || '-' }}</span>
                </el-form-item>
              </div>

              <el-divider class="!mt-4 !mb-3" content-position="left">其他信息</el-divider>
              <div class="grid grid-cols-4 gap-x-4">
                <el-form-item label="装货联系人" prop="loadingContact">
                  <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.loadingContact" clearable maxlength="100"/>
                  <span v-else>{{ shipmentDetail.data.loadingContact || '-' }}</span>
                </el-form-item>
                <el-form-item label="装货联系电话" prop="loadingPhone">
                  <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.loadingPhone" clearable maxlength="50"/>
                  <span v-else>{{ shipmentDetail.data.loadingPhone || '-' }}</span>
                </el-form-item>
                <el-form-item label="费用承担方" prop="costBearer">
                  <el-select v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.costBearer" clearable placeholder="请选择">
                    <el-option v-for="o in roleOptions" :key="o.value" :label="o.label" :value="o.value"/>
                  </el-select>
                  <span v-else>{{ roleLabel(shipmentDetail.data.costBearer) }}</span>
                </el-form-item>
              </div>

              <el-divider class="!mt-4 !mb-3" content-position="left">运输信息</el-divider>
              <div class="grid grid-cols-4 gap-x-4">
                <el-form-item label="运输方式" prop="transportType">
                  <el-select v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.transportType" clearable placeholder="请选择">
                    <el-option v-for="o in transportOptions" :key="o.value" :label="o.label" :value="o.value"/>
                  </el-select>
                  <span v-else>{{ transportLabel(shipmentDetail.data.transportType) }}</span>
                </el-form-item>
                <el-form-item label="付款方式" prop="paymentMethod">
                  <app-dict-select v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.paymentMethod" :dictionary="BizDictionary.PaymentMethod" clearable placeholder="请选择"/>
                  <app-dict-render v-else :dictionary="BizDictionary.PaymentMethod" :value="shipmentDetail.data.paymentMethod"/>
                </el-form-item>
                <el-form-item label="价格条款" prop="incoterms">
                  <app-dict-select v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.incoterms" :dictionary="BizDictionary.Incoterms" clearable placeholder="请选择"/>
                  <app-dict-render v-else :dictionary="BizDictionary.Incoterms" :value="shipmentDetail.data.incoterms"/>
                </el-form-item>
                <el-form-item label="到仓日期" prop="departureDate">
                  <el-date-picker v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.departureDate" style="width: 100%" type="date" value-format="YYYY-MM-DD"/>
                  <span v-else>{{ shipmentDetail.data.departureDate || '-' }}</span>
                </el-form-item>
                <el-form-item label="装箱日期" prop="packingDate">
                  <el-date-picker v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.packingDate" style="width: 100%" type="date" value-format="YYYY-MM-DD"/>
                  <span v-else>{{ shipmentDetail.data.packingDate || '-' }}</span>
                </el-form-item>
              </div>

              <el-divider class="!mt-4 !mb-3" content-position="left">集装箱信息</el-divider>
              <div class="grid grid-cols-4 gap-x-4">
                <el-form-item label="集装箱规格" prop="packingType">
                  <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.packingType" clearable maxlength="100"/>
                  <span v-else>{{ shipmentDetail.data.packingType || '-' }}</span>
                </el-form-item>
                <el-form-item label="集装箱数量" prop="packingQuantity">
                  <el-input-number v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.packingQuantity" :controls="false" :min="0" :precision="0" style="width: 100%"/>
                  <span v-else>{{ shipmentDetail.data.packingQuantity ?? '-' }}</span>
                </el-form-item>
                <el-form-item label="装箱方式" prop="packingMethod">
                  <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.packingMethod" clearable maxlength="100"/>
                  <span v-else>{{ shipmentDetail.data.packingMethod || '-' }}</span>
                </el-form-item>
                <el-form-item label="包装方式" prop="packingPacking">
                  <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.packingPacking" clearable maxlength="100"/>
                  <span v-else>{{ shipmentDetail.data.packingPacking || '-' }}</span>
                </el-form-item>
              </div>

              <el-divider class="!mt-4 !mb-3" content-position="left">报关信息</el-divider>
              <div class="grid grid-cols-4 gap-x-4">
                <el-form-item label="是否分票报关" prop="isSplitDeclaration">
                  <el-checkbox v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.isSplitDeclaration">是</el-checkbox>
                  <span v-else>{{ shipmentDetail.data.isSplitDeclaration ? '是' : '否' }}</span>
                </el-form-item>
                <el-form-item label="是否合票出单" prop="isCombinedBill">
                  <el-checkbox v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.isCombinedBill">是</el-checkbox>
                  <span v-else>{{ shipmentDetail.data.isCombinedBill ? '是' : '否' }}</span>
                </el-form-item>
              </div>

              <el-divider class="!mt-4 !mb-3" content-position="left">汇总信息</el-divider>
              <div class="grid grid-cols-4 gap-x-4">
                <el-form-item label="币种" prop="currency">
                  <app-dict-render v-if="shipmentDetail.data?.currency" :dictionary="BizDictionary.Currency" :value="shipmentDetail.data.currency"/>
                  <span v-else>-</span>
                </el-form-item>
                <el-form-item label="总金额" prop="totalAmount">
                  <span>{{ shipmentDetail.data.totalAmount != null ? utils.formatter.money(shipmentDetail.data.totalAmount, {currency: shipmentDetail.data.currency}) : '-' }}</span>
                </el-form-item>
                <el-form-item label="总件数" prop="quantity">
                  <span>{{ shipmentDetail.data.quantity != null ? utils.formatter.number(shipmentDetail.data.quantity) : '-' }}</span>
                </el-form-item>
                <el-form-item label="总毛重" prop="grossWeight">
                  <span>{{ shipmentDetail.data.grossWeight != null ? utils.formatter.number(shipmentDetail.data.grossWeight, {digits: 3}) : '-' }}</span>
                </el-form-item>
                <el-form-item label="总箱数" prop="totalBoxes">
                  <span>{{ shipmentDetail.data.totalBoxes ?? '-' }}</span>
                </el-form-item>
                <el-form-item label="体积" prop="volume">
                  <span>{{ shipmentDetail.data.volume != null ? utils.formatter.number(shipmentDetail.data.volume) : '-' }}</span>
                </el-form-item>
              </div>

              <el-divider class="!mt-4 !mb-3" content-position="left">其他信息</el-divider>
              <el-form-item label="备注" prop="remark">
                <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.remark" :rows="4" clearable maxlength="1000" type="textarea"/>
                <span v-else>{{ shipmentDetail.data.remark || '-' }}</span>
              </el-form-item>
            </div>
          </el-form>
        </div>
      </app-panel>

      <app-panel :icon="TableFile" title="出运明细">
        <template #buttons>
          <el-button v-if="isAnyEditing && permissions.canEditItems()" :icon="Check" :loading="isSavingItems" type="success" @click="handleSaveItems()">保存</el-button>
          <el-button v-if="!isAnyEditing && permissions.canEditItems()" :icon="Edit" :loading="isSavingItems" type="primary" @click="startEditAll()">编辑</el-button>
          <el-button v-if="isAnyEditing && permissions.canEditItems()" :icon="Back" :loading="isSavingItems" type="primary" @click="handleCancelEdit()">取消</el-button>
          <el-button v-if="permissions.canEditItems()" :icon="Add" type="primary" @click="openAddSchedules()">添加排产</el-button>
        </template>

        <el-table :data="editableItems.filter(item => !item.isDeleted)" border empty-text="暂无出运明细" row-key="item.id" show-overflow-tooltip @row-dblclick="handleRowDblClick">
          <el-table-column label="排产ID" prop="item.productionScheduleId" width="90"/>
          <el-table-column label="订单编号" width="140">
            <template #default="{row}">
              <bulk-order-link v-if="row.item.bulkOrder?.no" :no="row.item.bulkOrder.no"/>
              <span v-else-if="row.item.bulkOrderId">{{ row.item.bulkOrderId }}</span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="客户订单号" width="160">
            <template #default="{row}">
              <span v-if="row.item.bulkOrder?.customerOrderNo">
                {{ row.item.bulkOrder.customerOrderNo }}{{ row.item.bulkOrder.customerOrderItemNo ? '-' + row.item.bulkOrder.customerOrderItemNo : '' }}
              </span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="合同编号" width="160">
            <template #default="{row}">
              <production-contract-link v-if="row.item.productionSchedule?.contractId" :contract-id="row.item.productionSchedule.contractId" :contract-no="row.item.productionSchedule.contractNo">
                {{ row.item.productionSchedule.contractNo || '-' }}
              </production-contract-link>
              <span v-else class="text-gray-400">-</span>
            </template>
          </el-table-column>
          <el-table-column label="工厂" width="140">
            <template #default="{row}">
              <span>{{ row.item.factory?.shortName || row.item.factory?.name || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="交期" width="110" align="center">
            <template #default="{row}">
              <span>{{ row.item.deliveryDate || row.item.productionSchedule?.deliveryDate || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="排产数量" width="100" align="right">
            <template #default="{row}">
              <span>{{ row.item.productionSchedule?.quantity != null ? utils.formatter.number(row.item.productionSchedule.quantity) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="已出运" width="90" align="right">
            <template #default="{row}">
              <span>{{ row.item.productionSchedule?.deliveredQty != null ? utils.formatter.number(row.item.productionSchedule.deliveredQty) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="出运数量" width="100" align="right">
            <template #default="{row}">
              <el-input-number v-if="row.isEditing" v-model="row.item.quantity" :controls="false" :min="0" :precision="0"  @change="markChanged(row)"/>
              <span v-else>{{ row.item.quantity != null ? utils.formatter.number(row.item.quantity) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="数量占比" width="110" align="right">
            <template #default="{row}">
              <span v-if="row.item.quantity != null && totalQuantity > 0">{{ quantityRatio(row.item) }}</span>
              <span v-else class="text-gray-400">-</span>
            </template>
          </el-table-column>

          <el-table-column label="商标" min-width="120">
            <template #default="{row}">
              <el-input v-if="row.isEditing" v-model.trim="row.item.trademark" clearable @change="markChanged(row)"/>
              <span v-else>{{ row.item.trademark || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="毛重" width="110" align="right">
            <template #default="{row}">
              <el-input-number v-if="row.isEditing" v-model="row.item.grossWeight" :controls="false" :min="0" :precision="3"  @change="markChanged(row)"/>
              <span v-else>{{ row.item.grossWeight != null ? utils.formatter.number(row.item.grossWeight, {digits: 3}) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="净重" width="110" align="right">
            <template #default="{row}">
              <el-input-number v-if="row.isEditing" v-model="row.item.netWeight" :controls="false" :min="0" :precision="3"  @change="markChanged(row)"/>
              <span v-else>{{ row.item.netWeight != null ? utils.formatter.number(row.item.netWeight, {digits: 3}) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="箱数" width="100" align="right">
            <template #default="{row}">
              <el-input-number v-if="row.isEditing" v-model="row.item.boxes" :controls="false" :min="0" :precision="0"  @change="markChanged(row)"/>
              <span v-else>{{ row.item.boxes ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="长" width="100" align="right">
            <template #default="{row}">
              <el-input-number v-if="row.isEditing" v-model="row.item.length" :controls="false" :min="0" :precision="3"  @change="markChanged(row)"/>
              <span v-else>{{ row.item.length != null ? utils.formatter.number(row.item.length, {digits: 3}) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="宽" width="100" align="right">
            <template #default="{row}">
              <el-input-number v-if="row.isEditing" v-model="row.item.width" :controls="false" :min="0" :precision="3"  @change="markChanged(row)"/>
              <span v-else>{{ row.item.width != null ? utils.formatter.number(row.item.width, {digits: 3}) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="高" width="100" align="right">
            <template #default="{row}">
              <el-input-number v-if="row.isEditing" v-model="row.item.height" :controls="false" :min="0" :precision="3"  @change="markChanged(row)"/>
              <span v-else>{{ row.item.height != null ? utils.formatter.number(row.item.height, {digits: 3}) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="体积" width="110" align="right">
            <template #default="{row}">
              <el-input-number v-if="row.isEditing" v-model="row.item.volume" :controls="false" :min="0" :precision="3" @change="markChanged(row)"/>
              <span v-else>{{ row.item.volume != null ? utils.formatter.number(row.item.volume, {digits: 3}) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="备注" min-width="160">
            <template #default="{row}">
              <el-input v-if="row.isEditing" v-model.trim="row.item.remark" clearable @change="markChanged(row)"/>
              <span v-else>{{ row.item.remark || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column v-if="permissions.canEditItems()" label="操作" width="160" align="center" fixed="right">
            <template #default="{row}">
              <el-button-group>
                <el-button :disabled="row.isEditing" :icon="Edit" type="primary" @click="startEdit(row)"/>
                <el-button :icon="Delete" :loading="isSavingItems" type="danger" @click="handleRemoveItem(row)">删除</el-button>
              </el-button-group>
            </template>
          </el-table-column>
        </el-table>
        <div class="mt-2 text-right bg-white p-2">
          <div class="text-red-600 font-bold text-lg">
            <span>总出运数量：{{ utils.formatter.number(totalQuantity) }}</span>
          </div>
        </div>
      </app-panel>

      <el-dialog v-model="addDialogVisible" :close-on-click-modal="false" :close-on-press-escape="false" title="选择排产" width="1200px">
        <div class="mb-4 flex items-center justify-between gap-4">
          <div class="text-gray-600">
            <span v-if="shipmentDetail.data?.currency">当前出运单币种：</span>
            <app-dict-render v-if="shipmentDetail.data?.currency" :dictionary="BizDictionary.Currency" :value="shipmentDetail.data.currency"/>
            <span v-if="shipmentDetail.data?.currency" class="ml-1">，仅可添加同币种（订单成衣币种）排产。</span>
            <span v-else>请选择排产，所选排产对应的订单须为相同成衣币种。</span>
          </div>
          <el-button :icon="Refresh" :loading="scheduleGrid.isLoading" type="primary" @click="loadSchedulesForSelector">刷新</el-button>
        </div>
        <el-table ref="scheduleTable" :data="scheduleGrid.rows" border empty-text="暂无可选择的排产" row-key="id" show-overflow-tooltip @selection-change="(selection: ProductionScheduleDto[])=>scheduleGrid.select(selection)" @row-click="handleScheduleRowClick">
          <el-table-column align="center" type="selection" width="55"/>
          <el-table-column label="ID" prop="id" width="80"/>
          <el-table-column v-slot="{row}" label="订单编号" prop="bulkOrder.no" width="120">
            <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="客户订单号" width="150">
            {{ row.bulkOrder?.customerOrderNo }}{{ row.bulkOrder?.customerOrderItemNo ? '-' + row.bulkOrder.customerOrderItemNo : '' }}
          </el-table-column>
          <el-table-column label="款号" prop="bulkOrder.styleNo" width="100"/>
          <el-table-column label="工厂" prop="factory.shortName" width="140"/>
          <el-table-column align="right" label="数量" prop="quantity" width="100"/>
          <el-table-column align="right" label="已出运" prop="deliveredQty" width="90">
            <template #default="{row}">
              <span>{{ row.deliveredQty != null ? utils.formatter.number(row.deliveredQty) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" align="center" label="交期" prop="deliveryDate" width="100"/>
          <el-table-column label="订单币种" width="90" align="center">
            <template #default="{row}">
              <app-dict-render v-if="row.bulkOrder?.currency" :dictionary="BizDictionary.Currency" :value="row.bulkOrder.currency"/>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="合同编号" prop="contractNo" width="160"/>
        </el-table>
        <template #footer>
          <div class="flex justify-between items-center">
            <span class="text-gray-600">已选择 {{ scheduleGrid.selection.length }} 个排产</span>
            <div class="flex gap-2">
              <el-button @click="addDialogVisible = false">取消</el-button>
              <el-button :disabled="scheduleGrid.selection.length === 0" :loading="isAddingSchedules" type="primary" @click="handleConfirmAddSchedules">确定 ({{ scheduleGrid.selection.length }})</el-button>
            </div>
          </div>
        </template>
      </el-dialog>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {computed, ref, watch} from "vue";
import {get} from "@vueuse/core";
import {Add, Back, Check, Close, Delete, Edit, FileText, Notes, Refresh, TableFile} from "@icon-park/vue-next";
import type {FormInstance} from "element-plus";
import {useTemplateRef} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import CustomerSelect from "@/application/view/support/select/CustomerSelect.vue";
import SupplierSelect from "@/application/view/support/select/SupplierSelect.vue";
import FactorySelect from "@/application/view/support/select/FactorySelect.vue";
import CompanyProfileSelect from "@/application/view/support/select/CompanyProfileSelect.vue";
import bulkShipmentApi from "@/application/api/bulkShipmentApi.ts";
import type {PartnerInfo} from "@/application/model/dto/BulkShipmentDto.ts";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import notifier from "@/framework/util/Notifier.ts";
import utils from "@/framework/util/Utils.ts";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import ProductionContractLink from "@/application/view/support/link/ProductionContractLink.vue";
import type BulkShipmentDto from "@/application/model/dto/BulkShipmentDto.ts";
import type BulkShipmentItemDto from "@/application/model/dto/BulkShipmentItemDto.ts";
import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import {SystemFormats} from "@/application/common/const.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import BulkShipmentStatus from "@/application/model/enums/BulkShipmentStatus.ts";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'deleted', 'back'])

const shipmentDetail = useDataDetail<BulkShipmentDto>()
const shipmentForm = useTemplateRef<FormInstance>('shipmentForm')

const permissions = {
  canStartEdit() {
    return !shipmentDetail.isEditing && shipmentDetail.data?.status === BulkShipmentStatus.DRAFT.name;
  },
  canEditItems() {
    return shipmentDetail.data?.status === BulkShipmentStatus.DRAFT.name;
  },
  submit() {
    return !!shipmentDetail.data?.id && shipmentDetail.data?.status === BulkShipmentStatus.DRAFT.name && !shipmentDetail.isEditing;
  },
  revoke() {
    return !!shipmentDetail.data?.id && shipmentDetail.data?.status === BulkShipmentStatus.EFFECTIVE.name && !shipmentDetail.isEditing;
  },
  delete() {
    return !!shipmentDetail.data?.id && shipmentDetail.data?.status === BulkShipmentStatus.DRAFT.name;
  },
  canCreateMaterialRemain() {
    // 仅提交后、且核料状态为待核料时才能创建核料单
    return !!shipmentDetail.data?.id
      && !shipmentDetail.isEditing
      && shipmentDetail.data?.status === BulkShipmentStatus.EFFECTIVE.name
      && shipmentDetail.data?.materialRemainStatus === 'PENDING'
      && shipmentDetail.data?.items
      && shipmentDetail.data.items.length > 0;
  }
}

const ensurePartnerInfo = (data: BulkShipmentDto) => {
  if (!data.shipper) data.shipper = {};
  if (!data.consignee) data.consignee = {};
  if (!data.notifier) data.notifier = {};
};

// Partner selection handlers
const clearPartnerFields = (partner: PartnerInfo) => {
  partner.id = undefined;
  partner.name = undefined;
  partner.phone = undefined;
  partner.address = undefined;
};

const fillPartnerFromSelected = (partner: PartnerInfo, selected: any) => {
  if (!selected) return;
  const type = partner.type;
  if (type === 'SELF') {
    // CompanyProfile: contactPerson, phone, address
    partner.name = selected.contactPerson || '';
    partner.phone = selected.phone || '';
    partner.address = selected.address || '';
  } else if (type === 'SUPPLIER') {
    // Supplier: contactName, contactPhone, address
    partner.name = selected.contactName || '';
    partner.phone = selected.contactPhone || '';
    partner.address = selected.address || '';
  } else if (type === 'FACTORY') {
    // Factory: productionContact, productionContactPhone, address
    partner.name = selected.productionContact || '';
    partner.phone = selected.productionContactPhone || '';
    partner.address = selected.address || '';
  } else if (type === 'CUSTOMER') {
    // Customer: contactName, contactPhone, address
    partner.name = selected.contactName || '';
    partner.phone = selected.contactPhone || '';
    partner.address = selected.address || '';
  }
};

const onShipperTypeChange = () => {
  if (shipmentDetail.data?.shipper) {
    clearPartnerFields(shipmentDetail.data.shipper);
  }
};
const onConsigneeTypeChange = () => {
  if (shipmentDetail.data?.consignee) {
    clearPartnerFields(shipmentDetail.data.consignee);
  }
};
const onNotifierTypeChange = () => {
  if (shipmentDetail.data?.notifier) {
    clearPartnerFields(shipmentDetail.data.notifier);
  }
};

const onShipperSelect = (selected: any) => {
  if (shipmentDetail.data?.shipper) {
    fillPartnerFromSelected(shipmentDetail.data.shipper, selected);
  }
};
const onConsigneeSelect = (selected: any) => {
  if (shipmentDetail.data?.consignee) {
    fillPartnerFromSelected(shipmentDetail.data.consignee, selected);
  }
};
const onNotifierSelect = (selected: any) => {
  if (shipmentDetail.data?.notifier) {
    fillPartnerFromSelected(shipmentDetail.data.notifier, selected);
  }
};

const getPartnerDisplayName = (partner?: PartnerInfo) => {
  if (!partner || !partner.id) return '-';
  return partner.name || `ID: ${partner.id}`;
};

const loadShipment = async () => {
  try {
    shipmentDetail.startLoading();
    const shipment = await bulkShipmentApi.getById(props.id);
    if (shipment) {
      ensurePartnerInfo(shipment);
      shipmentDetail.load(shipment);
    } else {
      notifier.messageError('大货出运单不存在');
    }
  } catch (e) {
    notifier.messageError('加载大货出运单失败');
  } finally {
    shipmentDetail.finishLoading();
  }
};

function handleBack() {
  emits('back');
}

const isSavingItems = ref(false);
const isAddingSchedules = ref(false);
const isCreatingMaterialRemain = ref(false);
const addDialogVisible = ref(false);
const scheduleGrid = useDataGrid<ProductionScheduleDto>();

const {
  markChanged,
  restore,
  getChangedItems,
  merge,
  initial,
  editableItems,
  isAnyChange,
  startEditAll,
  startEdit,
  isAnyEditing
} = useArrayEditor<BulkShipmentItemDto>(shipmentDetail.data?.items || [])

watch(
  () => shipmentDetail.data?.items,
  (newItems) => {
    initial(newItems || []);
  },
  {deep: true, immediate: true}
);

const totalQuantity = computed(() => {
  return editableItems
    .filter((item: EditableItem<BulkShipmentItemDto>) => !item.isDeleted)
    .reduce((sum: number, editableItem: EditableItem<BulkShipmentItemDto>) => sum + (editableItem.item.quantity || 0), 0);
});

function quantityRatio(row: BulkShipmentItemDto) {
  const total = totalQuantity.value;
  const q = row.quantity || 0;
  if (!total) return "-";
  const ratio = (q / total) * 100;
  return `${utils.formatter.number(ratio, {digits: 2})}%`;
}

const handleRowDblClick = (row: EditableItem<BulkShipmentItemDto>) => {
  if (!row.isEditing && permissions.canEditItems()) {
    startEdit(row);
  }
};

const handleCancelEdit = async () => {
  if (isAnyChange.value) {
    await notifier.messageConfirm('您有未保存的修改，确认要取消吗？');
  }
  restore();
};

const handleSaveShipment = async () => {
  try {
    await get(shipmentForm)?.validate();
    shipmentDetail.startWriting();
    const savedShipment = await bulkShipmentApi.save(shipmentDetail.data);
    shipmentDetail.merge(savedShipment);
    shipmentDetail.endEdit();
    notifier.messageSuccess("大货出运单信息已保存");
    emits('saved');
  } catch (e) {
    notifier.messageError('保存失败');
  } finally {
    shipmentDetail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await notifier.messageConfirm('确认删除该大货出运单吗？');
    shipmentDetail.startWriting();
    await bulkShipmentApi.delete(shipmentDetail.data!.id!);
    notifier.messageSuccess('大货出运单删除成功');
    emits('deleted');
  } finally {
    shipmentDetail.finishWriting();
  }
};

const handleSubmit = async () => {
  if (!shipmentDetail.data?.id) return;
  try {
    await notifier.messageConfirm('确认提交该大货出运单吗？');
    shipmentDetail.startWriting();
    const submitted = await bulkShipmentApi.submit(shipmentDetail.data.id);
    shipmentDetail.merge(submitted);
    notifier.messageSuccess('大货出运单提交成功');
    emits('saved');
  } finally {
    shipmentDetail.finishWriting();
  }
};

const handleRevoke = async () => {
  if (!shipmentDetail.data?.id) return;
  try {
    await notifier.messageConfirm('确认撤销该大货出运单吗？');
    shipmentDetail.startWriting();
    const revoked = await bulkShipmentApi.revoke(shipmentDetail.data.id);
    shipmentDetail.merge(revoked);
    notifier.messageSuccess('大货出运单撤销成功');
    emits('saved');
  } finally {
    shipmentDetail.finishWriting();
  }
};

const handleCreateMaterialRemains = async () => {
  if (!shipmentDetail.data?.id) return;
  try {
    await notifier.messageConfirm('确认为该出运单创建生产核料单吗？将按照工厂+款号分组创建核料单。');
    isCreatingMaterialRemain.value = true;
    const remains = await bulkShipmentApi.createMaterialRemains(shipmentDetail.data.id);
    notifier.messageSuccess(`已成功创建 ${remains.length} 个核料单`);
    // 重新加载出运单数据以更新核料状态
    await loadShipment();
    emits('saved');
  } catch (e) {
    // 错误由全局处理
  } finally {
    isCreatingMaterialRemain.value = false;
  }
};

async function handleSaveItems() {
  if (!shipmentDetail.data?.id) {
    notifier.messageWarning('请先保存大货出运单');
    return;
  }
  const {changed, deleted} = getChangedItems();
  if (changed.length === 0 && deleted.length === 0) {
    notifier.messageWarning('没有需要保存的修改');
    return;
  }
  isSavingItems.value = true;
  try {
    if (deleted.length > 0) {
      const scheduleIdsToRemove = deleted
        .map(item => item.productionScheduleId)
        .filter(id => id != null) as number[];
      if (scheduleIdsToRemove.length > 0) {
        await bulkShipmentApi.removeSchedules(shipmentDetail.data.id, scheduleIdsToRemove);
      }
    }
    if (changed.length > 0) {
      const payload = changed.map(i => ({
        id: i.id,
        productionScheduleId: i.productionScheduleId,
        quantity: i.quantity,
        trademark: i.trademark,
        grossWeight: i.grossWeight,
        netWeight: i.netWeight,
        boxes: i.boxes,
        length: i.length,
        width: i.width,
        height: i.height,
        volume: i.volume,
        remark: i.remark,
      })) as BulkShipmentItemDto[];
      await bulkShipmentApi.updateItems(shipmentDetail.data.id, payload);
    }
    await loadShipment();
    merge();
    notifier.messageSuccess("明细已保存");
    emits('saved');
  } catch (e) {
    notifier.messageError('保存明细失败');
  } finally {
    isSavingItems.value = false;
  }
}

async function handleRemoveItem(row: EditableItem<BulkShipmentItemDto>) {
  if (!shipmentDetail.data?.id) {
    notifier.messageWarning('请先保存大货出运单');
    return;
  }
  if (!row.item.productionScheduleId) return;
  try {
    await notifier.messageConfirm('确认删除该出运明细吗？');
    isSavingItems.value = true;
    const updatedShipment = await bulkShipmentApi.removeSchedules(shipmentDetail.data.id, [row.item.productionScheduleId]);
    shipmentDetail.merge(updatedShipment);
    if (updatedShipment?.items) {
      initial(updatedShipment.items);
    }
    notifier.messageSuccess("已删除");
    emits('saved');
  } catch (e) {
    notifier.messageError('删除失败');
  } finally {
    isSavingItems.value = false;
  }
}

async function openAddSchedules() {
  if (!shipmentDetail.data?.id) {
    notifier.messageWarning('请先保存大货出运单');
    return;
  }
  addDialogVisible.value = true;
  await loadSchedulesForSelector();
}

const loadSchedulesForSelector = async () => {
  if (!shipmentDetail.data?.id) return;
  try {
    scheduleGrid.startLoading();
    const rows = await bulkShipmentApi.listAvailableSchedules(shipmentDetail.data.id);
    scheduleGrid.updateRows(rows || []);
  } catch (error) {
    console.error('加载排产失败:', error);
    notifier.messageError('加载排产失败');
  } finally {
    scheduleGrid.finishLoading();
  }
};

function handleScheduleRowClick(row: ProductionScheduleDto) {
  const table = document.querySelector('.el-dialog .el-table') as HTMLElement & { toggleRowSelection?: (row: unknown, selected?: boolean) => void };
  if (table?.toggleRowSelection && row) {
    const selected = scheduleGrid.selection.some((s: ProductionScheduleDto) => s.id === row.id);
    scheduleGrid.select(selected ? scheduleGrid.selection.filter((s: ProductionScheduleDto) => s.id !== row.id) : [...scheduleGrid.selection, row]);
  }
}

async function handleConfirmAddSchedules() {
  if (!shipmentDetail.data?.id || scheduleGrid.selection.length === 0) return;
  const selected = scheduleGrid.selection as ProductionScheduleDto[];
  const orderCurrencies = [...new Set(selected.map(s => s.bulkOrder?.currency).filter(Boolean))];
  if (orderCurrencies.length > 1) {
    notifier.messageWarning('所选排产对应的订单币种不一致，仅可添加同币种排产');
    return;
  }
  if (shipmentDetail.data.currency && selected.some(s => s.bulkOrder?.currency !== shipmentDetail.data?.currency)) {
    notifier.messageWarning('所选排产与当前出运单币种（订单币种）不一致，仅可添加同币种排产');
    return;
  }
  isAddingSchedules.value = true;
  try {
    const scheduleIds = selected.map((s: ProductionScheduleDto) => s.id!).filter(Boolean);
    const updated = await bulkShipmentApi.addSchedules(shipmentDetail.data.id, scheduleIds);
    shipmentDetail.merge(updated);
    if (updated?.items) {
      initial(updated.items);
    }
    addDialogVisible.value = false;
    scheduleGrid.clear();
    notifier.messageSuccess('已添加');
    emits('saved');
  } catch (e) {
    notifier.messageError('添加失败');
  } finally {
    isAddingSchedules.value = false;
  }
}

const roleOptions = [
  {label: "我司", value: "OUR_SELF"},
  {label: "供应商", value: "SUPPLIER"},
  {label: "加工厂", value: "FACTORY"},
  {label: "客户", value: "CUSTOMER"},
  {label: "银行", value: "BANK"},
];
const partnerTypeOptions = [
  {label: "我司", value: "SELF"},
  {label: "供应商", value: "SUPPLIER"},
  {label: "加工厂", value: "FACTORY"},
  {label: "客户", value: "CUSTOMER"},
];
const categoryOptions = [
  {label: "大货", value: "BULK"},
  {label: "物料", value: "MATERIAL"},
];
const transportOptions = [
  {label: "快递", value: "EXPRESS"},
  {label: "国内陆运", value: "DOMESTIC_LAND"},
  {label: "国际陆运", value: "INTERNATIONAL_LAND"},
  {label: "空运", value: "AIR_FREIGHT"},
  {label: "海运", value: "SEA_FREIGHT"},
];

function roleLabel(v?: string) {
  return roleOptions.find(o => o.value === v)?.label || (v || "-");
}
function partnerTypeLabel(v?: string) {
  return partnerTypeOptions.find(o => o.value === v)?.label || (v || "-");
}
function categoryLabel(v?: string) {
  return categoryOptions.find(o => o.value === v)?.label || (v || "-");
}
function transportLabel(v?: string) {
  return transportOptions.find(o => o.value === v)?.label || (v || "-");
}

loadShipment();
</script>

<style scoped>
.compact-form :deep(.el-form-item) {
  margin-bottom: 14px;
}
.compact-form :deep(.el-form-item__label) {
  padding-right: 8px;
}
.compact-form :deep(.el-divider__text) {
  font-weight: 600;
  color: #409eff;
}
</style>
