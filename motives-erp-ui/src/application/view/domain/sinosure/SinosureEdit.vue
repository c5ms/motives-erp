<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">
    <hero-header :title="detail.data?.no">
      <template #meta>
        <div class="space-x-1">
          <span>保单号：{{ detail.data?.policyNo ?? '-' }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.SinosureStatus" :value="detail.data?.status" text />
        </hero-stat>
        <hero-stat label="启运日期从">{{ detail.data?.departureDateFrom ?? '-' }}</hero-stat>
        <hero-stat label="启运日期至">{{ detail.data?.departureDateTo ?? '-' }}</hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button v-if="detail.data?.status === 'DRAFT'" :disabled="!canEffective" :icon="Check" :loading="isEffectiving" type="success" @click="handleEffective">生效</el-button>
        <el-button v-if="detail.data?.status === 'EFFECTIVE'" :disabled="!canRevoke" :icon="RefreshLeft" :loading="isRevoking" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button v-if="detail.data?.status === 'DRAFT'" :disabled="!canDelete" :icon="Delete" :loading="isDeleting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>

    <div class="space-y-2">
      <app-panel title="基本信息">
        <template #buttons>
          <el-button v-if="!detail.isEditing && detail.data?.$action?.edit" :icon="Edit" @click="detail.startEdit()">编辑</el-button>
          <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="primary" @click="handleSave">保存</el-button>
          <el-button v-if="detail.isEditing" :icon="Close" @click="handleCancelEdit">取消</el-button>
        </template>

        <el-form ref="formRef" :model="detail.data" class="pr-24" label-width="8em">
          <div class="grid grid-cols-3">
            <el-form-item label="单号" prop="no">
              <span>{{ detail.data?.no ?? '-' }}</span>
            </el-form-item>
            <el-form-item label="状态" prop="status">
              <app-dict-render :dictionary="SysDictionary.SinosureStatus" :value="detail.data?.status" text />
            </el-form-item>
            <el-form-item label="创建人" prop="creator">
              <span>{{ detail.data?.creator ?? '-' }}</span>
            </el-form-item>
          </div>
          <div class="grid grid-cols-3">
            <el-form-item label="创建部门" prop="createDeptName">
              <span>{{ detail.data?.createDeptName ?? '-' }}</span>
            </el-form-item>
            <el-form-item label="保单号" prop="policyNo">
              <el-select v-if="detail.isEditing && canEdit" v-model="detail.data!.policyNo" placeholder="请选择保单号">
                <el-option v-for="item in SysDictionary.SinosurePolicyNo.entries" :key="item.code" :label="item.label" :value="item.code" />
              </el-select>
              <span v-else>{{ detail.data?.policyNo ?? '-' }}</span>
            </el-form-item>
          </div>
          <div class="grid grid-cols-3">
            <el-form-item label="启运日期从" prop="departureDateFrom">
              <el-date-picker v-model="detail.data!.departureDateFrom" type="date" value-format="YYYY-MM-DD" :disabled="!detail.isEditing || !canEdit" />
            </el-form-item>
            <el-form-item label="启运日期至" prop="departureDateTo">
              <el-date-picker v-model="detail.data!.departureDateTo" type="date" value-format="YYYY-MM-DD" :disabled="!detail.isEditing || !canEdit" />
            </el-form-item>
          </div>
        </el-form>
      </app-panel>

<app-panel title="成衣走货计划列表">
        <template #buttons>
          <el-button v-if="canLinkBulkShipments" :icon="Plus" type="primary" @click="showLinkDialog">新增</el-button>
          <el-button :icon="Download" :loading="isExporting" @click="handleExport">导出</el-button>
        </template>

        <el-table :data="detail.data?.bulkShipments ?? []" border height="300" row-key="id" show-overflow-tooltip>
<el-table-column label="出货单号" prop="no" width="150">
          <template #default="{ row }">
            <bulk-shipment-link v-if="row.id" :id="row.id" :no="row.no" />
            <span v-else>{{ row.no ?? '-' }}</span>
          </template>
        </el-table-column>
          <el-table-column label="客户名称" prop="customerVo.shortName" width="150">
            <template #default="{ row }">
              <span>{{ row.customerVo?.shortName ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="中信保买方代码" prop="insuranceBuyerCode" width="150">
            <template #default="{ row }">
              <span>{{ row.insuranceBuyerCode ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="合同付款方式" prop="paymentMethod" width="120">
            <template #default="{ row }">
              <span>{{ row.paymentMethod ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="账期天数" prop="creditDays" width="80" align="center">
            <template #default="{ row }">
              <span>{{ row.creditDays ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="离港时间" prop="departureDate" width="110" align="center">
            <template #default="{ row }">
              <span>{{ row.departureDate ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="运输方式" prop="transportType" width="100">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.TransportType" :value="row.transportType" text />
            </template>
          </el-table-column>
          <el-table-column label="发票号" prop="invoiceNo" width="150">
            <template #default="{ row }">
              <span>{{ row.invoiceNo ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="货币代码" prop="currency" width="80" align="center">
            <template #default="{ row }">
              <span>{{ row.currency ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="投保金额" prop="insuredAmount" width="120" align="right">
            <template #default="{ row }">
              <span>{{ row.insuredAmount ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="海关商品代码" prop="hsCode" width="120">
            <template #default="{ row }">
              <span>{{ row.hsCode ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80" align="center" fixed="right">
            <template #default="{ row }">
              <el-button v-if="row.action?.unlink" :icon="Delete" link type="danger" @click="handleUnlinkBulkShipment(row)">移除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </app-panel>
    </div>

    <el-dialog v-model="linkDialogVisible" title="成衣走货计划列表" width="1200px">
      <div class="mb-2">
        <el-form inline>
          <el-form-item label="离港日期从">
            <el-date-picker 
              v-model="filterDepartureDateFrom" 
              type="date" 
              value-format="YYYY-MM-DD" 
              placeholder="选择开始日期"
              disabled
            />
          </el-form-item>
          <el-form-item label="离港日期至">
            <el-date-picker 
              v-model="filterDepartureDateTo" 
              type="date" 
              value-format="YYYY-MM-DD" 
              placeholder="选择结束日期"
              disabled
            />
          </el-form-item>
        </el-form>
      </div>
      
      <el-table :data="filteredBulkShipments" border height="400" row-key="id" show-overflow-tooltip @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="出货单号" prop="no" width="150">
        <template #default="{ row }">
          <bulk-shipment-link v-if="row.id" :id="row.id" :no="row.no" />
          <span v-else>{{ row.no ?? '-' }}</span>
        </template>
      </el-table-column>
        <el-table-column label="客户名称" prop="customerVo.shortName" width="150">
          <template #default="{ row }">
            <span>{{ row.customerVo?.shortName ?? '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="中信保买方代码" prop="insuranceBuyerCode" width="150">
          <template #default="{ row }">
            <span>{{ row.insuranceBuyerCode ?? '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="合同付款方式" prop="paymentMethod" width="120">
          <template #default="{ row }">
            <span>{{ row.paymentMethod ?? '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="账期天数" prop="creditDays" width="80" align="center">
          <template #default="{ row }">
            <span>{{ row.creditDays ?? '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="离港时间" prop="departureDate" width="110" align="center">
          <template #default="{ row }">
            <span>{{ row.departureDate ?? '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="运输方式" prop="transportType" width="100">
          <template #default="{ row }">
            <app-dict-render :dictionary="SysDictionary.TransportType" :value="row.transportType" text />
          </template>
        </el-table-column>
        <el-table-column label="发票号" prop="invoiceNo" width="150">
          <template #default="{ row }">
            <span>{{ row.invoiceNo ?? '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="货币代码" prop="currency" width="80" align="center">
          <template #default="{ row }">
            <span>{{ row.currency ?? '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="投保金额" prop="insuredAmount" width="120" align="right">
          <template #default="{ row }">
            <span>{{ row.insuredAmount ?? '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="海关商品代码" prop="hsCode" width="120">
          <template #default="{ row }">
            <span>{{ row.hsCode ?? '-' }}</span>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="linkDialogVisible = false">取消</el-button>
        <el-button :loading="isLinking" type="primary" @click="handleLinkBulkShipments">确认添加</el-button>
      </template>
    </el-dialog>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, useTemplateRef } from 'vue';
import { Check, Close, Delete, Download, Edit, Plus, RefreshLeft } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import BulkShipmentLink from '@/application/view/support/link/BulkShipmentLink.vue';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import notifier from '@/framework/util/Notifier.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import sinosureApi from '@/application/api/sinosureApi.ts';
import type { SinosureDto, SinosureBulkShipmentDto } from '@/application/model/dto/SinosureDto';

const props = defineProps<{ id: number }>();
const emit = defineEmits<{ deleted: [] }>();

const formRef = useTemplateRef<FormInstance>('formRef');
const detail = useDataDetail<SinosureDto>();
const isDeleting = ref(false);
const isEffectiving = ref(false);
const isRevoking = ref(false);
const linkDialogVisible = ref(false);
const availableBulkShipments = ref<SinosureBulkShipmentDto[]>([]);
const selectedBulkShipments = ref<SinosureBulkShipmentDto[]>([]);
const isLinking = ref(false);
const isExporting = ref(false);
const filterDepartureDateFrom = ref<string | undefined>(undefined);
const filterDepartureDateTo = ref<string | undefined>(undefined);

const canEdit = computed(() => !!detail.data?.$action?.edit);
const canDelete = computed(() => !!detail.data?.$action?.delete);
const canEffective = computed(() => !!detail.data?.$action?.effective);
const canRevoke = computed(() => !!detail.data?.$action?.revoke);
const canLinkBulkShipments = computed(() => !!detail.data?.$action?.linkBulkShipments);

const load = async () => {
  try {
    detail.startLoading();
    const data = await sinosureApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const handleSave = async () => {
  await formRef.value?.validate();
  try {
    detail.startWriting();
    const saved = await sinosureApi.save(detail.data!);
    detail.merge(saved);
    detail.endEdit();
    notifier.messageSuccess('保存成功');
  } finally {
    detail.finishWriting();
  }
};

const handleCancelEdit = () => {
  detail.cancelEdit();
};

const handleDelete = async () => {
  await notifier.messageConfirm('确定删除？');
  try {
    isDeleting.value = true;
    await sinosureApi.delete(props.id);
    notifier.messageSuccess('删除成功');
    emit('deleted');
  } finally {
    isDeleting.value = false;
  }
};

const handleEffective = async () => {
  await notifier.messageConfirm('确定生效？');
  try {
    isEffectiving.value = true;
    const result = await sinosureApi.effective(props.id);
    detail.merge(result);
    notifier.messageSuccess('生效成功');
  } finally {
    isEffectiving.value = false;
  }
};

const handleRevoke = async () => {
  await notifier.messageConfirm('确定撤销？');
  try {
    isRevoking.value = true;
    const result = await sinosureApi.revoke(props.id);
    detail.merge(result);
    notifier.messageSuccess('撤销成功');
  } finally {
    isRevoking.value = false;
  }
};

const showLinkDialog = async () => {
  try {
    const shipments = await sinosureApi.listAvailableBulkShipments(props.id);
    availableBulkShipments.value = shipments ?? [];
    selectedBulkShipments.value = [];
    
    filterDepartureDateFrom.value = detail.data?.departureDateFrom;
    filterDepartureDateTo.value = detail.data?.departureDateTo;
    
    linkDialogVisible.value = true;
  } catch (error) {
    notifier.messageError('加载可关联成衣走货计划失败');
  }
};

const handleSelectionChange = (rows: SinosureBulkShipmentDto[]) => {
  selectedBulkShipments.value = rows;
};

const handleLinkBulkShipments = async () => {
  if (selectedBulkShipments.value.length === 0) {
    notifier.messageWarning('请选择要关联的成衣走货计划');
    return;
  }
  try {
    isLinking.value = true;
    const ids = selectedBulkShipments.value.map(s => s.id!);
    await sinosureApi.linkBulkShipments(props.id, ids);
    await load();
    linkDialogVisible.value = false;
    notifier.messageSuccess('关联成功');
  } finally {
    isLinking.value = false;
  }
};

const handleUnlinkBulkShipment = async (row: SinosureBulkShipmentDto) => {
  await notifier.messageConfirm('确定移除该成衣走货计划？');
  try {
    await sinosureApi.unlinkBulkShipments(props.id, [row.id!]);
    await load();
    notifier.messageSuccess('移除成功');
  } catch (error) {
    notifier.messageError('移除失败');
  }
};

const filteredBulkShipments = computed(() => {
  let shipments = availableBulkShipments.value;
  
  if (filterDepartureDateFrom.value || filterDepartureDateTo.value) {
    shipments = shipments.filter(shipment => {
      if (!shipment.departureDate) return false;
      
      if (filterDepartureDateFrom.value && shipment.departureDate < filterDepartureDateFrom.value) {
        return false;
      }
      
      if (filterDepartureDateTo.value && shipment.departureDate > filterDepartureDateTo.value) {
        return false;
      }
      
      return true;
    });
  }
  
  return shipments;
});

const handleExport = async () => {
  try {
    isExporting.value = true;
    await sinosureApi.exportBulkShipments(props.id);
  } finally {
    isExporting.value = false;
  }
};

onMounted(load);
</script>
