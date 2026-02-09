<template>
  <app-page :is-loading="orderDetail.isLoading">
    <div v-if="orderDetail.isReady" class="space-y-1">
      <app-panel :icon="FileText" :is-loading="orderDetail.isLoading" title="货运单信息">
        <template #title>
          <span v-if="displayNo(orderDetail.data!.no)" class="ml-2">{{ displayNo(orderDetail.data!.no) }}</span>
          <app-dict-render v-if="orderDetail.data?.status" :dictionary="SysDictionary.DeliveryOrderStatus" :value="orderDetail.data.status" class="ml-2"/>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button :icon="Back" type="primary" @click="handleBack()">返回</el-button>
            <el-button v-if="orderDetail.isEditing" :icon="Check" :loading="orderDetail.isWriting" type="primary" @click="handleSaveOrder()">保存</el-button>
            <el-button v-if="permissions.canStartEdit()" :icon="Edit" :loading="orderDetail.isWriting" type="primary" @click="orderDetail.startEdit()">修改</el-button>
            <el-button v-if="orderDetail.isEditing" :icon="Back" :loading="orderDetail.isWriting" type="primary" @click="orderDetail.cancelEdit()">取消</el-button>
            <el-button v-if="permissions.submit()" :icon="Check" :loading="orderDetail.isWriting" type="success" @click="handleSubmit()">提交</el-button>
            <el-button :disabled="!permissions.revoke()" :icon="Close" :loading="orderDetail.isWriting" type="warning" @click="handleRevoke()">撤销</el-button>
            <el-button :disabled="!permissions.markBooked()" :loading="orderDetail.isWriting" type="primary" @click="handleMarkBooked()">已订舱</el-button>
            <el-button :disabled="!permissions.markCargoReady()" :loading="orderDetail.isWriting" type="primary" @click="handleMarkCargoReady()">已齐货</el-button>
            <el-button :disabled="!permissions.markShipped()" :loading="orderDetail.isWriting" type="primary" @click="handleMarkShipped()">已出运</el-button>
            <el-button :disabled="!permissions.markDelivered()" :loading="orderDetail.isWriting" type="primary" @click="handleMarkDelivered()">已送达</el-button>
            <el-button :disabled="!permissions.delete()" :icon="Delete" :loading="orderDetail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="orderDetail.isReady" class="px-2 py-2 compact-form">
          <el-form ref="orderForm" :model="orderDetail.data" label-width="8em" @submit.prevent>
            <div class="pr-24">
              <el-divider class="!mt-1 !mb-3" content-position="left">基本信息</el-divider>
              <div class="grid grid-cols-4 gap-x-4">
                <el-form-item label="货运单号" prop="no">
                  <span>{{ displayNo(orderDetail.data.no) || '-' }}</span>
                </el-form-item>
                <el-form-item label="客户" prop="customerId">
                  <customer-select-v2 v-if="orderDetail.isEditing" v-model="orderDetail.data.customerId" :disabled="true" placeholder="请选择客户"/>
                  <span v-else>{{ orderDetail.data.customer?.shortName || '-' }}</span>
                </el-form-item>
                <el-form-item label="发票号" prop="invoiceNos">
                  <span v-if="!(orderDetail.data.invoiceNos?.length)">-</span>
                  <el-tag v-else v-for="(no, idx) in orderDetail.data.invoiceNos" :key="idx" class="mr-1 mb-1" size="small">{{ no }}</el-tag>
                </el-form-item>
                <el-form-item label="分类" prop="deliveryType">
                  <app-dict-render v-if="orderDetail.data?.deliveryType" :dictionary="SysDictionary.DeliveryType" :value="orderDetail.data.deliveryType"/>
                  <span v-else>-</span>
                </el-form-item>
                <el-form-item label="品名(中文)" prop="productNameCn">
                  <el-input v-if="orderDetail.isEditing" v-model.trim="orderDetail.data.productNameCn" clearable maxlength="100"/>
                  <span v-else>{{ orderDetail.data.productNameCn || '-' }}</span>
                </el-form-item>
                <el-form-item label="品名(英文)" prop="productNameEn">
                  <el-input v-if="orderDetail.isEditing" v-model.trim="orderDetail.data.productNameEn" clearable maxlength="200"/>
                  <span v-else>{{ orderDetail.data.productNameEn || '-' }}</span>
                </el-form-item>
                <el-form-item label="起运地" prop="originPort">
                  <el-input v-if="orderDetail.isEditing" v-model.trim="orderDetail.data.originPort" clearable maxlength="100"/>
                  <span v-else>{{ orderDetail.data.originPort || '-' }}</span>
                </el-form-item>
                <el-form-item label="目的港" prop="destinationPort">
                  <el-input v-if="orderDetail.isEditing" v-model.trim="orderDetail.data.destinationPort" clearable maxlength="100"/>
                  <span v-else>{{ orderDetail.data.destinationPort || '-' }}</span>
                </el-form-item>
              </div>

              <el-divider class="!mt-4 !mb-3" content-position="left">运输与条款</el-divider>
              <div class="grid grid-cols-4 gap-x-4">
                <el-form-item label="运输方式" prop="transportType">
                  <app-dict-select v-if="orderDetail.isEditing" v-model="orderDetail.data.transportType" :dictionary="SysDictionary.TransportType" clearable placeholder="请选择" style="width:100%"/>
                  <app-dict-render v-else :dictionary="SysDictionary.TransportType" :value="orderDetail.data.transportType"/>
                </el-form-item>
                <el-form-item label="付款方式" prop="paymentMethod">
                  <app-dict-select v-if="orderDetail.isEditing" v-model="orderDetail.data.paymentMethod" :dictionary="BizDictionary.PaymentMethod" clearable placeholder="请选择"/>
                  <app-dict-render v-else :dictionary="BizDictionary.PaymentMethod" :value="orderDetail.data.paymentMethod"/>
                </el-form-item>
                <el-form-item label="价格条款" prop="incoterms">
                  <app-dict-select v-if="orderDetail.isEditing" v-model="orderDetail.data.incoterms" :dictionary="BizDictionary.Incoterms" clearable placeholder="请选择"/>
                  <app-dict-render v-else :dictionary="BizDictionary.Incoterms" :value="orderDetail.data.incoterms"/>
                </el-form-item>
              </div>

              <el-divider class="!mt-4 !mb-3" content-position="left">发货人/收货人/通知人</el-divider>
              <div class="grid grid-cols-4 gap-x-4">
                <el-form-item label="发货人" prop="shipper">
                  <span>{{ orderDetail.data.shipper?.name || '-' }}</span>
                </el-form-item>
                <el-form-item label="收货人" prop="consignee">
                  <span>{{ orderDetail.data.consignee?.name || '-' }}</span>
                </el-form-item>
                <el-form-item label="通知人" prop="notifier">
                  <span>{{ orderDetail.data.notifier?.name || '-' }}</span>
                </el-form-item>
              </div>

              <el-divider class="!mt-4 !mb-3" content-position="left">日期与装箱</el-divider>
              <div class="grid grid-cols-4 gap-x-4">
                <el-form-item label="抵运日期" prop="arrivalDate">
                  <el-date-picker v-if="orderDetail.isEditing" v-model="orderDetail.data.arrivalDate" style="width:100%" type="date" value-format="YYYY-MM-DD"/>
                  <span v-else>{{ orderDetail.data.arrivalDate || '-' }}</span>
                </el-form-item>
                <el-form-item label="到仓日期" prop="departureDate">
                  <el-date-picker v-if="orderDetail.isEditing" v-model="orderDetail.data.departureDate" style="width:100%" type="date" value-format="YYYY-MM-DD"/>
                  <span v-else>{{ orderDetail.data.departureDate || '-' }}</span>
                </el-form-item>
                <el-form-item label="装箱时间" prop="packingDate">
                  <el-date-picker v-if="orderDetail.isEditing" v-model="orderDetail.data.packingDate" style="width:100%" type="date" value-format="YYYY-MM-DD"/>
                  <span v-else>{{ orderDetail.data.packingDate || '-' }}</span>
                </el-form-item>
                <el-form-item label="集装箱规格" prop="packingType">
                  <el-input v-if="orderDetail.isEditing" v-model.trim="orderDetail.data.packingType" clearable maxlength="100"/>
                  <span v-else>{{ orderDetail.data.packingType || '-' }}</span>
                </el-form-item>
                <el-form-item label="集装箱数量" prop="packingQuantity">
                  <el-input-number v-if="orderDetail.isEditing" v-model="orderDetail.data.packingQuantity" :min="0" :precision="0" controls-position="right" style="width:100%"/>
                  <span v-else>{{ orderDetail.data.packingQuantity != null ? orderDetail.data.packingQuantity : '-' }}</span>
                </el-form-item>
                <el-form-item label="货物装箱方式" prop="packingMethod">
                  <el-input v-if="orderDetail.isEditing" v-model.trim="orderDetail.data.packingMethod" clearable maxlength="100"/>
                  <span v-else>{{ orderDetail.data.packingMethod || '-' }}</span>
                </el-form-item>
                <el-form-item label="货物包装方式" prop="packingPacking">
                  <el-input v-if="orderDetail.isEditing" v-model.trim="orderDetail.data.packingPacking" clearable maxlength="100"/>
                  <span v-else>{{ orderDetail.data.packingPacking || '-' }}</span>
                </el-form-item>
                <el-form-item label="装货联系人" prop="loadingContact">
                  <el-input v-if="orderDetail.isEditing" v-model.trim="orderDetail.data.loadingContact" clearable maxlength="100"/>
                  <span v-else>{{ orderDetail.data.loadingContact || '-' }}</span>
                </el-form-item>
                <el-form-item label="装货联系电话" prop="loadingPhone">
                  <el-input v-if="orderDetail.isEditing" v-model.trim="orderDetail.data.loadingPhone" clearable maxlength="20"/>
                  <span v-else>{{ orderDetail.data.loadingPhone || '-' }}</span>
                </el-form-item>
              </div>

              <el-divider class="!mt-4 !mb-3" content-position="left">费用与金额</el-divider>
              <div class="grid grid-cols-4 gap-x-4">
                <el-form-item label="费用承担方" prop="costBearer">
                  <app-dict-render v-if="orderDetail.data?.costBearer" :dictionary="SysDictionary.PartnerType" :value="orderDetail.data.costBearer"/>
                  <span v-else>-</span>
                </el-form-item>
                <el-form-item label="币种" prop="currency">
                  <app-dict-render v-if="orderDetail.data?.currency" :dictionary="BizDictionary.Currency" :value="orderDetail.data.currency"/>
                  <span v-else>-</span>
                </el-form-item>
                <el-form-item label="总金额" prop="totalAmount">
                  <span>{{ orderDetail.data.totalAmount != null ? utils.formatter.money(orderDetail.data.totalAmount, {currency: orderDetail.data.currency}) : '-' }}</span>
                </el-form-item>
                <el-form-item label="是否分票报关" prop="isSplitDeclaration">
                  <el-switch v-if="orderDetail.isEditing" v-model="orderDetail.data.isSplitDeclaration"/>
                  <span v-else>{{ orderDetail.data.isSplitDeclaration ? '是' : '否' }}</span>
                </el-form-item>
                <el-form-item label="是否合票出单" prop="isCombinedBill">
                  <el-switch v-if="orderDetail.isEditing" v-model="orderDetail.data.isCombinedBill"/>
                  <span v-else>{{ orderDetail.data.isCombinedBill ? '是' : '否' }}</span>
                </el-form-item>
              </div>

              <el-divider class="!mt-4 !mb-3" content-position="left">汇总信息</el-divider>
              <div class="grid grid-cols-4 gap-x-4">
                <el-form-item label="总件数" prop="quantity">
                  <span>{{ orderDetail.data.quantity != null ? utils.formatter.number(orderDetail.data.quantity) : '-' }}</span>
                </el-form-item>
                <el-form-item label="总箱数" prop="boxes">
                  <span>{{ orderDetail.data.boxes != null ? utils.formatter.number(orderDetail.data.boxes) : '-' }}</span>
                </el-form-item>
                <el-form-item label="总毛重" prop="grossWeight">
                  <span>{{ orderDetail.data.grossWeight != null ? utils.formatter.number(orderDetail.data.grossWeight, {digits: 3}) : '-' }}</span>
                </el-form-item>
                <el-form-item label="体积" prop="volume">
                  <span>{{ orderDetail.data.volume != null ? utils.formatter.number(orderDetail.data.volume, {digits: 3}) : '-' }}</span>
                </el-form-item>
              </div>

              <el-divider class="!mt-4 !mb-3" content-position="left">备注</el-divider>
              <el-form-item label="备注" prop="remark">
                <el-input v-if="orderDetail.isEditing" v-model.trim="orderDetail.data.remark" :rows="4" clearable maxlength="1000" type="textarea"/>
                <span v-else>{{ orderDetail.data.remark || '-' }}</span>
              </el-form-item>
            </div>
          </el-form>
        </div>
      </app-panel>

      <el-tabs type="border-card">
        <el-tab-pane label="出运明细">
          <div class="flex flex-col gap-2">
            <div class="flex justify-end gap-2">
              <el-button v-if="isAnyEditing && permissions.canEditItems()" :icon="Check" :loading="isSavingItems" type="success" @click="handleSaveItems()">保存</el-button>
              <el-button v-if="!isAnyEditing && permissions.canEditItems()" :icon="Edit" :loading="isSavingItems" type="primary" @click="startEditAll()">编辑</el-button>
              <el-button v-if="isAnyEditing && permissions.canEditItems()" :icon="Back" :loading="isSavingItems" type="primary" @click="handleCancelEdit()">取消</el-button>
              <el-button v-if="permissions.canEditItems()" type="primary" @click="openAddDeliveryRequests()">添加出运申请</el-button>
            </div>
            <el-table :data="editableItems.filter(item => !item.isDeleted)" border empty-text="暂无出运明细" row-key="item.id" show-overflow-tooltip @row-dblclick="handleRowDblClick">
          <el-table-column label="出运申请" width="120">
            <template #default="{row}">
              <span>{{ row.item.deliveryRequestNo || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="大货出运单号" width="160">
            <template #default="{row}">
              <el-link v-if="row.item.bulkShipmentId" type="primary" @click="openBulkShipment(row.item.bulkShipmentId)">
                {{ row.item.bulkShipmentNo || row.item.bulkShipmentId || '-' }}
              </el-link>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="发票号" width="120" show-overflow-tooltip>
            <template #default="{row}">{{ row.item.invoiceNo || '-' }}</template>
          </el-table-column>
          <el-table-column label="品名" width="120" show-overflow-tooltip>
            <template #default="{row}">{{ formatProductNames(row.item.productNames) }}</template>
          </el-table-column>
          <el-table-column label="款号" width="140" show-overflow-tooltip>
            <template #default="{row}">{{ formatStyleNos(row.item.styleNos) }}</template>
          </el-table-column>
          <el-table-column label="实际走货船期" width="118" align="center">
            <template #default="{row}">{{ row.item.actualShipDate ? utils.formatter.date(row.item.actualShipDate) : '-' }}</template>
          </el-table-column>
          <el-table-column label="运输方式" width="95" align="center">
            <template #default="{row}">
              <app-dict-render v-if="row.item.transportType" :dictionary="SysDictionary.TransportType" :value="row.item.transportType"/>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="价格条款" width="100" align="center">
            <template #default="{row}">{{ row.item.incoterms || '-' }}</template>
          </el-table-column>
          <el-table-column label="数量" width="100" align="right">
            <template #default="{row}">
              <el-input-number v-if="row.isEditing" v-model="row.item.quantity" :controls="false" :min="0" :precision="0" @change="markChanged(row)"/>
              <span v-else>{{ row.item.quantity != null ? utils.formatter.number(row.item.quantity) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="数量占比" width="100" align="right">
            <template #default="{row}">
              <span v-if="row.item.quantity != null && totalQuantity > 0">{{ quantityRatio(row.item) }}</span>
              <span v-else class="text-gray-400">-</span>
            </template>
          </el-table-column>
          <el-table-column label="毛重" width="110" align="right">
            <template #default="{row}">
              <el-input-number v-if="row.isEditing" v-model="row.item.grossWeight" :controls="false" :min="0" :precision="3" @change="markChanged(row)"/>
              <span v-else>{{ row.item.grossWeight != null ? utils.formatter.number(row.item.grossWeight, {digits: 3}) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="净重" width="110" align="right">
            <template #default="{row}">
              <el-input-number v-if="row.isEditing" v-model="row.item.netWeight" :controls="false" :min="0" :precision="3" @change="markChanged(row)"/>
              <span v-else>{{ row.item.netWeight != null ? utils.formatter.number(row.item.netWeight, {digits: 3}) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="箱数" width="90" align="right">
            <template #default="{row}">
              <el-input-number v-if="row.isEditing" v-model="row.item.boxes" :controls="false" :min="0" :precision="0" @change="markChanged(row)"/>
              <span v-else>{{ row.item.boxes != null ? utils.formatter.number(row.item.boxes) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="长" width="90" align="right">
            <template #default="{row}">
              <el-input-number v-if="row.isEditing" v-model="row.item.length" :controls="false" :min="0" :precision="3" @change="markChanged(row)"/>
              <span v-else>{{ row.item.length != null ? utils.formatter.number(row.item.length, {digits: 3}) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="宽" width="90" align="right">
            <template #default="{row}">
              <el-input-number v-if="row.isEditing" v-model="row.item.width" :controls="false" :min="0" :precision="3" @change="markChanged(row)"/>
              <span v-else>{{ row.item.width != null ? utils.formatter.number(row.item.width, {digits: 3}) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="高" width="90" align="right">
            <template #default="{row}">
              <el-input-number v-if="row.isEditing" v-model="row.item.height" :controls="false" :min="0" :precision="3" @change="markChanged(row)"/>
              <span v-else>{{ row.item.height != null ? utils.formatter.number(row.item.height, {digits: 3}) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="体积" width="100" align="right">
            <template #default="{row}">
              <el-input-number v-if="row.isEditing" v-model="row.item.volume" :controls="false" :min="0" :precision="3" @change="markChanged(row)"/>
              <span v-else>{{ row.item.volume != null ? utils.formatter.number(row.item.volume, {digits: 3}) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="备注" min-width="120">
            <template #default="{row}">
              <el-input v-if="row.isEditing" v-model.trim="row.item.remark" clearable @change="markChanged(row)"/>
              <span v-else>{{ row.item.remark || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column v-if="permissions.canEditItems()" label="操作" width="100" align="center" fixed="right">
            <template #default="{row}">
              <el-button-group>
                <el-button :disabled="row.isEditing" :icon="Edit" type="primary" @click="startEdit(row)"/>
                <el-button :icon="Delete" :loading="isSavingItems" type="danger" @click="handleRemoveItem(row)">删除</el-button>
              </el-button-group>
            </template>
          </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
        <el-tab-pane label="预计费用">
          <div class="py-8">
            <el-empty description="暂无预计费用"/>
          </div>
        </el-tab-pane>
        <el-tab-pane label="发票">
          <div class="py-8">
            <el-empty description="暂无发票"/>
          </div>
        </el-tab-pane>
        <el-tab-pane label="箱单">
          <div class="py-8">
            <el-empty description="暂无箱单"/>
          </div>
        </el-tab-pane>
        <el-tab-pane label="合同">
          <div class="py-8">
            <el-empty description="暂无合同"/>
          </div>
        </el-tab-pane>
        <el-tab-pane label="报关单">
          <div class="py-8">
            <el-empty description="暂无报关单"/>
          </div>
        </el-tab-pane>
      </el-tabs>

      <el-dialog v-model="addDeliveryRequestDialogVisible" :close-on-click-modal="false" title="选择出运申请" width="900px">
        <div class="mb-4 flex items-center justify-between gap-4">
          <span class="text-gray-600">仅展示待受理且与当前货运单同客户的出运申请，已添加的不会出现在列表中。</span>
          <el-button :icon="Refresh" :loading="deliveryRequestGrid.isLoading" type="primary" @click="loadDeliveryRequestsForSelector">刷新</el-button>
        </div>
        <el-table :data="deliveryRequestGrid.rows" border empty-text="暂无可选的出运申请" row-key="id" show-overflow-tooltip @selection-change="(selection: DeliveryRequestDto[])=>deliveryRequestGrid.select(selection)">
          <el-table-column type="selection" width="55" align="center"/>
          <el-table-column label="ID" prop="id" width="100"/>
          <el-table-column label="出运编号" prop="bulkShipmentNo" width="140"/>
          <el-table-column label="出运类型" prop="deliveryType" width="90" align="center">
            <template #default="{row}">
              <app-dict-render v-if="row.deliveryType" :dictionary="SysDictionary.DeliveryType" :value="row.deliveryType"/>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" prop="status" width="95" align="center">
            <template #default="{row}">
              <app-dict-render v-if="row.status" :dictionary="SysDictionary.DeliveryRequestStatus" :value="row.status"/>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="创建时间" width="158" align="center">
            <template #default="{row}">{{ row.createAt ? utils.formatter.date(row.createAt, 'YYYY-MM-DD HH:mm:ss') : '-' }}</template>
          </el-table-column>
        </el-table>
        <template #footer>
          <div class="flex justify-between items-center">
            <span class="text-gray-600">已选择 {{ deliveryRequestGrid.selection.length }} 个出运申请</span>
            <div class="flex gap-2">
              <el-button @click="addDeliveryRequestDialogVisible = false">取消</el-button>
              <el-button :disabled="deliveryRequestGrid.selection.length === 0" :loading="isAddingDeliveryRequests" type="primary" @click="handleConfirmAddDeliveryRequests">确定 ({{ deliveryRequestGrid.selection.length }})</el-button>
            </div>
          </div>
        </template>
      </el-dialog>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {computed, ref, useTemplateRef, watch} from "vue";
import {useRouter} from "vue-router";
import {get} from "@vueuse/core";
import {Back, Check, Close, Delete, Edit, FileText, Refresh} from "@icon-park/vue-next";
import type {FormInstance} from "element-plus";
import AppPage from "@/framework/component/AppPage.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import deliveryOrderApi from "@/application/api/deliveryOrderApi.ts";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import notifier from "@/framework/util/Notifier.ts";
import utils from "@/framework/util/Utils.ts";
import type DeliveryOrderDto from "@/application/model/dto/DeliveryOrderDto.ts";
import type DeliveryOrderItemDto from "@/application/model/dto/DeliveryOrderItemDto.ts";
import type DeliveryRequestDto from "@/application/model/dto/DeliveryRequestDto.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import DeliveryOrderStatus from "@/application/model/enums/DeliveryOrderStatus.ts";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";

const props = defineProps<{
  id: number;
}>();

const emits = defineEmits(['saved', 'deleted', 'back']);
const router = useRouter();

const orderDetail = useDataDetail<DeliveryOrderDto>();
const orderForm = useTemplateRef<FormInstance>('orderForm');

function displayNo(no: string | { value?: string } | undefined) {
  if (no == null) return '';
  return typeof no === 'string' ? no : (no as { value?: string }).value ?? '';
}

const permissions = {
  canStartEdit() {
    return !orderDetail.isEditing && orderDetail.data?.status === DeliveryOrderStatus.DRAFT.name;
  },
  canEditItems() {
    return orderDetail.data?.status === DeliveryOrderStatus.DRAFT.name;
  },
  submit() {
    return !!orderDetail.data?.id && orderDetail.data?.status === DeliveryOrderStatus.DRAFT.name && !orderDetail.isEditing;
  },
  revoke() {
    return !!orderDetail.data?.id && orderDetail.data?.status === DeliveryOrderStatus.EFFECTIVE.name && !orderDetail.isEditing;
  },
  markBooked() {
    return !!orderDetail.data?.id && orderDetail.data?.status === DeliveryOrderStatus.EFFECTIVE.name && !orderDetail.isEditing;
  },
  markCargoReady() {
    return !!orderDetail.data?.id && orderDetail.data?.status === DeliveryOrderStatus.BOOKED.name && !orderDetail.isEditing;
  },
  markShipped() {
    return !!orderDetail.data?.id && orderDetail.data?.status === DeliveryOrderStatus.CARGO_READY.name && !orderDetail.isEditing;
  },
  markDelivered() {
    return !!orderDetail.data?.id && orderDetail.data?.status === DeliveryOrderStatus.SHIPPED.name && !orderDetail.isEditing;
  },
  delete() {
    return !!orderDetail.data?.id && orderDetail.data?.status === DeliveryOrderStatus.DRAFT.name;
  },
};

const loadOrder = async () => {
  try {
    orderDetail.startLoading();
    const order = await deliveryOrderApi.getById(props.id);
    if (order) {
      orderDetail.load(order);
    } else {
      notifier.messageError('货运单不存在');
    }
  } catch (e) {
    notifier.messageError('加载货运单失败');
  } finally {
    orderDetail.finishLoading();
  }
};

function handleBack() {
  emits('back');
}

function openBulkShipment(bulkShipmentId: number | undefined) {
  if (!bulkShipmentId) return;
  router.push({ path: '/BulkShipmentMgr', query: { id: String(bulkShipmentId) } });
}

const isSavingItems = ref(false);
const isAddingDeliveryRequests = ref(false);
const addDeliveryRequestDialogVisible = ref(false);
const deliveryRequestGrid = useDataGrid<DeliveryRequestDto>();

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
} = useArrayEditor<DeliveryOrderItemDto>(orderDetail.data?.items || []);

watch(
  () => orderDetail.data?.items,
  (newItems) => {
    initial(newItems || []);
  },
  { deep: true, immediate: true }
);

const totalQuantity = computed(() => {
  return editableItems
    .filter((item: EditableItem<DeliveryOrderItemDto>) => !item.isDeleted)
    .reduce((sum: number, editableItem: EditableItem<DeliveryOrderItemDto>) => sum + (editableItem.item.quantity || 0), 0);
});

const totalGrossWeight = computed(() => {
  return editableItems
    .filter((item: EditableItem<DeliveryOrderItemDto>) => !item.isDeleted)
    .reduce((sum: number, e: EditableItem<DeliveryOrderItemDto>) => sum + (e.item.grossWeight ?? 0), 0);
});

const totalNetWeight = computed(() => {
  return editableItems
    .filter((item: EditableItem<DeliveryOrderItemDto>) => !item.isDeleted)
    .reduce((sum: number, e: EditableItem<DeliveryOrderItemDto>) => sum + (e.item.netWeight ?? 0), 0);
});

const totalBoxes = computed(() => {
  return editableItems
    .filter((item: EditableItem<DeliveryOrderItemDto>) => !item.isDeleted)
    .reduce((sum: number, e: EditableItem<DeliveryOrderItemDto>) => sum + (e.item.boxes ?? 0), 0);
});

const totalVolume = computed(() => {
  return editableItems
    .filter((item: EditableItem<DeliveryOrderItemDto>) => !item.isDeleted)
    .reduce((sum: number, e: EditableItem<DeliveryOrderItemDto>) => sum + (e.item.volume ?? 0), 0);
});

function quantityRatio(item: DeliveryOrderItemDto) {
  const total = totalQuantity.value;
  const q = item.quantity ?? 0;
  if (!total) return '-';
  const ratio = (q / total) * 100;
  return `${utils.formatter.number(ratio, { digits: 2 })}%`;
}

function formatStyleNos(arr?: string[]) {
  return arr?.length ? arr.join('、') : '-';
}

function formatProductNames(arr?: string[]) {
  return arr?.length ? arr.join('、') : '-';
}

const handleRowDblClick = (row: EditableItem<DeliveryOrderItemDto>) => {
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

const handleSaveOrder = async () => {
  try {
    await get(orderForm)?.validate();
    orderDetail.startWriting();
    const saved = await deliveryOrderApi.save(orderDetail.data!);
    orderDetail.merge(saved);
    orderDetail.endEdit();
    notifier.messageSuccess('货运单信息已保存');
    emits('saved');
  } catch (e) {
    notifier.messageError('保存失败');
  } finally {
    orderDetail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await notifier.messageConfirm('确认删除该货运单吗？');
    orderDetail.startWriting();
    await deliveryOrderApi.delete(orderDetail.data!.id!);
    notifier.messageSuccess('货运单已删除');
    emits('deleted');
  } finally {
    orderDetail.finishWriting();
  }
};

const handleSubmit = async () => {
  if (!orderDetail.data?.id) return;
  try {
    await notifier.messageConfirm('确认提交该货运单吗？');
    orderDetail.startWriting();
    const submitted = await deliveryOrderApi.submit(orderDetail.data.id);
    orderDetail.merge(submitted);
    notifier.messageSuccess('货运单提交成功');
    emits('saved');
  } finally {
    orderDetail.finishWriting();
  }
};

const handleRevoke = async () => {
  if (!orderDetail.data?.id) return;
  try {
    await notifier.messageConfirm('确认撤销该货运单吗？');
    orderDetail.startWriting();
    const revoked = await deliveryOrderApi.revoke(orderDetail.data.id);
    orderDetail.merge(revoked);
    notifier.messageSuccess('货运单撤销成功');
    emits('saved');
  } finally {
    orderDetail.finishWriting();
  }
};

const handleMarkBooked = async () => {
  if (!orderDetail.data?.id) return;
  try {
    orderDetail.startWriting();
    const updated = await deliveryOrderApi.markBooked(orderDetail.data.id);
    orderDetail.merge(updated);
    notifier.messageSuccess('已标记已订舱');
    emits('saved');
  } finally {
    orderDetail.finishWriting();
  }
};

const handleMarkCargoReady = async () => {
  if (!orderDetail.data?.id) return;
  try {
    orderDetail.startWriting();
    const updated = await deliveryOrderApi.markCargoReady(orderDetail.data.id);
    orderDetail.merge(updated);
    notifier.messageSuccess('已标记已齐货');
    emits('saved');
  } finally {
    orderDetail.finishWriting();
  }
};

const handleMarkShipped = async () => {
  if (!orderDetail.data?.id) return;
  try {
    orderDetail.startWriting();
    const updated = await deliveryOrderApi.markShipped(orderDetail.data.id);
    orderDetail.merge(updated);
    notifier.messageSuccess('已标记已出运');
    emits('saved');
  } finally {
    orderDetail.finishWriting();
  }
};

const handleMarkDelivered = async () => {
  if (!orderDetail.data?.id) return;
  try {
    orderDetail.startWriting();
    const updated = await deliveryOrderApi.markDelivered(orderDetail.data.id);
    orderDetail.merge(updated);
    notifier.messageSuccess('已标记已送达');
    emits('saved');
  } finally {
    orderDetail.finishWriting();
  }
};

async function openAddDeliveryRequests() {
  if (!orderDetail.data?.id) {
    notifier.messageWarning('请先保存货运单');
    return;
  }
  addDeliveryRequestDialogVisible.value = true;
  await loadDeliveryRequestsForSelector();
}

async function loadDeliveryRequestsForSelector() {
  if (!orderDetail.data?.id) return;
  try {
    deliveryRequestGrid.startLoading();
    const rows = await deliveryOrderApi.listAvailableDeliveryRequests(orderDetail.data.id);
    deliveryRequestGrid.updateRows(rows || []);
  } catch (e) {
    notifier.messageError('加载出运申请失败');
  } finally {
    deliveryRequestGrid.finishLoading();
  }
}

async function handleConfirmAddDeliveryRequests() {
  if (!orderDetail.data?.id || deliveryRequestGrid.selection.length === 0) return;
  const selected = deliveryRequestGrid.selection as DeliveryRequestDto[];
  const ids = selected.map(r => r.id!).filter((id): id is number => id != null);
  isAddingDeliveryRequests.value = true;
  try {
    const updated = await deliveryOrderApi.addDeliveryRequests(orderDetail.data.id, ids);
    orderDetail.merge(updated);
    if (updated?.items) {
      initial(updated.items);
    }
    addDeliveryRequestDialogVisible.value = false;
    deliveryRequestGrid.clear();
    notifier.messageSuccess('已添加出运申请并记录大货出运');
    emits('saved');
  } catch (e) {
    notifier.messageError('添加失败');
  } finally {
    isAddingDeliveryRequests.value = false;
  }
}

async function handleSaveItems() {
  if (!orderDetail.data?.id) {
    notifier.messageWarning('请先保存货运单');
    return;
  }
  const { changed, deleted } = getChangedItems();
  if (changed.length === 0 && deleted.length === 0) {
    notifier.messageWarning('没有需要保存的修改');
    return;
  }
  isSavingItems.value = true;
  try {
    if (deleted.length > 0) {
      const itemIdsToRemove = deleted.map(item => item.id).filter((id): id is number => id != null);
      if (itemIdsToRemove.length > 0) {
        await deliveryOrderApi.removeItems(orderDetail.data.id, itemIdsToRemove);
      }
    }
    if (changed.length > 0) {
      const payload = changed.map(i => ({
        id: i.id,
        version: i.version,
        deliveryOrderId: i.deliveryOrderId,
        bulkShipmentId: i.bulkShipmentId,
        quantity: i.quantity,
        grossWeight: i.grossWeight,
        netWeight: i.netWeight,
        boxes: i.boxes,
        length: i.length,
        width: i.width,
        height: i.height,
        volume: i.volume,
        remark: i.remark,
      })) as DeliveryOrderItemDto[];
      await deliveryOrderApi.updateItems(orderDetail.data.id, payload);
    }
    await loadOrder();
    merge();
    notifier.messageSuccess('明细已保存');
    emits('saved');
  } catch (e) {
    notifier.messageError('保存明细失败');
  } finally {
    isSavingItems.value = false;
  }
}

async function handleRemoveItem(row: EditableItem<DeliveryOrderItemDto>) {
  if (!orderDetail.data?.id) {
    notifier.messageWarning('请先保存货运单');
    return;
  }
  if (!row.item.id) return;
  try {
    await notifier.messageConfirm('确认删除该明细吗？');
    isSavingItems.value = true;
    const updated = await deliveryOrderApi.removeItems(orderDetail.data.id, [row.item.id]);
    orderDetail.merge(updated);
    if (updated?.items) {
      initial(updated.items);
    }
    notifier.messageSuccess('已删除');
    emits('saved');
  } catch (e) {
    notifier.messageError('删除失败');
  } finally {
    isSavingItems.value = false;
  }
}

loadOrder();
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
