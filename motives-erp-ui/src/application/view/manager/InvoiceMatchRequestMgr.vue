<template>
  <app-page v-show="!showDetail">
    <app-grid-view :grid="grid" pagination query-form-label-width="4.5em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="单据编号">
          <el-input v-model="params.query.no" clearable placeholder="单据编号" size="small" />
        </app-grid-param>
        <app-grid-param label="供应商">
          <supplier-select-v2 v-model="params.query.supplierId" class="w-[160px]" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select
            v-model="params.query.status"
            :dictionary="SysDictionary.InvoiceMatchRequestStatus"
            clearable
            placeholder="全部"
            size="small"
          />
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" size="small" type="primary" @click="openCreate">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" size="small" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" size="small" type="primary" @click="query(true)">重置</el-button>
      </template>

      <template #data>
        <el-table
          :data="grid.rows"
          :fit="false"
          border
          height="100%"
          highlight-current-row
          row-key="id"
          show-overflow-tooltip
          size="small"
        >
          <el-table-column
            label="单据编号"
            prop="no"
            width="140"
            :formatter="appGridFormatter.link(handleRowClick)"
          />
          <el-table-column
            label="状态"
            prop="status"
            width="100"
            align="center"
            :formatter="appGridFormatter.dict(SysDictionary.InvoiceMatchRequestStatus)"
          />
          <el-table-column label="供应商" min-width="115">
            <template #default="{ row }">
              {{ row.supplier?.shortName || row.supplier?.name || "-" }}
            </template>
          </el-table-column>
          <el-table-column align="right" label="发票金额汇总" prop="invoiceTotalAmount" width="120">
            <template #default="{ row }">
              {{ utils.formatter.money(row.invoiceTotalAmount ?? 0, SystemConsts.invoice_cny_money) }}
            </template>
          </el-table-column>
          <el-table-column align="right" label="结算金额汇总" prop="settlementTotalAmount" width="120">
            <template #default="{ row }">
              {{ utils.formatter.money(row.settlementTotalAmount ?? 0, SystemConsts.invoice_cny_money) }}
            </template>
          </el-table-column>
          <el-table-column align="right" label="已分配发票总额" prop="matchedInvoiceTotalAmount" width="120">
            <template #default="{ row }">
              {{ utils.formatter.money(row.matchedInvoiceTotalAmount ?? 0, SystemConsts.invoice_cny_money) }}
            </template>
          </el-table-column>
          <el-table-column
            label="创建时间"
            prop="createAt"
            width="150"
            :formatter="appGridFormatter.date(SystemConsts.format_datetime)"
          />
          <el-table-column align="center" fixed="right" label="操作" width="130">
            <template #default="{ row }">
              <el-button
                v-if="InvoiceMatchRequestService.canRevoke(row)"
                :icon="RefreshLeft"
                size="small"
                type="warning"
                @click="handleRevoke(row)"
              />
              <el-button
                v-if="InvoiceMatchRequestService.canDelete(row)"
                :icon="Delete"
                size="small"
                type="danger"
                @click="handleDelete(row)"
              />
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <el-dialog v-model="createVisible" destroy-on-close title="新建发票登记" width="480px" @closed="resetCreateForm">
      <el-form label-width="5em">
        <el-form-item label="供应商" required>
          <supplier-select-v2 v-model="createForm.supplierId" class="w-full" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button :loading="createSaving" type="primary" @click="submitCreate">保存</el-button>
      </template>
    </el-dialog>
  </app-page>

  <invoice-match-request-edit v-if="showDetail" :key="detailId" :id="detailId" />
</template>

<script lang="ts" setup>
import { computed, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { Delete, Plus, RefreshLeft, Search } from "@element-plus/icons-vue";
import AppPage from "@/framework/layout/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import invoiceMatchRequestApi from "@/application/api/invoiceMatchRequestApi.ts";
import type { InvoiceMatchRequestDto } from "@/application/model/dto/InvoiceMatchRequestDto.ts";
import type { InvoiceMatchRequestQuery } from "@/application/api/invoiceMatchRequestApi.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import { SystemConsts } from "@/application/common/SystemConsts";
import utils from "@/framework/util/Utils.ts";
import Notifier from "@/framework/util/Notifier.ts";
import InvoiceMatchRequestEdit from "@/application/view/domain/financial/InvoiceMatchRequestEdit.vue";
import InvoiceMatchRequestService from "@/application/service/InvoiceMatchRequestService.ts";

const route = useRoute();
const router = useRouter();

const grid = useDataGrid<InvoiceMatchRequestDto>();
const params = useDataGridParams<InvoiceMatchRequestQuery>({});

const rawDetailQueryId = computed(() => {
  const q = route.query.id;
  if (q === undefined || q === null) return undefined;
  return Array.isArray(q) ? q[0] : q;
});
const showDetail = computed(() => {
  const v = rawDetailQueryId.value;
  if (v === undefined || v === null || String(v) === "") return false;
  const n = parseInt(String(v), 10);
  return !Number.isNaN(n) && n > 0;
});
const detailId = computed(() => String(rawDetailQueryId.value!));

const createVisible = ref(false);
const createSaving = ref(false);
const createForm = ref<{ supplierId?: number }>({});

const resetCreateForm = () => {
  createForm.value = {};
};

const query = async (reset = false) => {
  try {
    reset && params.reset();
    grid.startLoading();
    const result = await invoiceMatchRequestApi.query(params.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const openCreate = () => {
  resetCreateForm();
  createVisible.value = true;
};

const submitCreate = async () => {
  if (!createForm.value.supplierId) {
    Notifier.messageWarning("请选择供应商");
    return;
  }
  createSaving.value = true;
  try {
    const saved = await invoiceMatchRequestApi.save({
      supplierId: createForm.value.supplierId,
    });
    createVisible.value = false;
    Notifier.messageSuccess("保存成功");
    await router.push({ path: route.path, query: { id: String(saved.id) } });
  } finally {
    createSaving.value = false;
  }
};

const openDetail = (id: number) => {
  router.push({ query: { id: String(id) } });
};

const handleRowClick = (row: InvoiceMatchRequestDto) => {
  if (row?.id) openDetail(row.id);
};

const handleDelete = async (row: InvoiceMatchRequestDto) => {
  if (!row?.id) return;
  await Notifier.messageConfirm("确认删除该发票登记单？");
  await invoiceMatchRequestApi.delete(row.id);
  Notifier.messageSuccess("已删除");
  await query();
};

const handleRevoke = async (row: InvoiceMatchRequestDto) => {
  if (!row?.id) return;
  await Notifier.messageConfirm("确认撤销该发票登记单？撤销后可重新提交。");
  await invoiceMatchRequestApi.revoke(row.id);
  Notifier.messageSuccess("已撤销");
  await query();
};

onMounted(query);
</script>
