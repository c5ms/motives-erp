<template>
  <app-page v-show="!showDetail">
    <app-grid-view :grid="grid" pagination query-form-label-width="4.5em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="单据编号">
          <el-input v-model="params.query.no" clearable placeholder="单据编号" size="small" />
        </app-grid-param>
        <app-grid-param label="往来账户">
          <company-select v-model="params.query.companyId" class="w-[160px]" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="收款工厂">
          <factory-select-v2 v-model="params.query.paymentFactoryId" class="w-[160px]" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select
            v-model="params.query.status"
            :dictionary="SysDictionary.MaterialInvoiceCounterpartRegisterStatus"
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
            :formatter="appGridFormatter.dict(SysDictionary.MaterialInvoiceCounterpartRegisterStatus)"
          />
          <el-table-column label="往来账户" min-width="115">
            <template #default="{ row }">
              {{ row.company?.shortName || row.company?.name || "-" }}
            </template>
          </el-table-column>
          <el-table-column label="收款工厂" min-width="115">
            <template #default="{ row }">
              {{ row.paymentFactory?.shortName || row.paymentFactory?.name || "-" }}
            </template>
          </el-table-column>
          <el-table-column align="right" label="物料发票金额" prop="materialInvoiceAmount" width="120">
            <template #default="{ row }">
              {{ utils.formatter.money(row.materialInvoiceAmount ?? 0, SystemConsts.invoice_cny_money) }}
            </template>
          </el-table-column>
          <el-table-column align="right" label="加工费发票金额" prop="processingInvoiceAmount" width="120">
            <template #default="{ row }">
              {{ utils.formatter.money(row.processingInvoiceAmount ?? 0, SystemConsts.invoice_cny_money) }}
            </template>
          </el-table-column>
          <el-table-column align="right" label="成衣发票金额" prop="garmentInvoiceAmount" width="120">
            <template #default="{ row }">
              {{ utils.formatter.money(row.garmentInvoiceAmount ?? 0, SystemConsts.invoice_cny_money) }}
            </template>
          </el-table-column>
          <el-table-column label="校验状态" prop="validationStatus" width="100" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.validationStatus === 'BALANCED'" type="success">匹配</el-tag>
              <el-tag v-else-if="row.validationStatus === 'SURPLUS'" type="warning">差额</el-tag>
              <el-tag v-else-if="row.validationStatus === 'DEFICIT'" type="danger">不足</el-tag>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column
            label="登记日期"
            prop="registerDate"
            width="100"
            :formatter="appGridFormatter.date(SystemConsts.format_date)"
          />
          <el-table-column align="center" fixed="right" label="操作" width="130">
            <template #default="{ row }">
              <el-button
                v-if="canRevoke(row)"
                :icon="RefreshLeft"
                size="small"
                type="warning"
                @click="handleRevoke(row)"
              />
              <el-button
                v-if="canDelete(row)"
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

    <el-dialog v-model="createVisible" destroy-on-close title="新建对开登记单" width="480px" @closed="resetCreateForm">
      <el-form label-width="5em">
        <el-form-item label="往来账户" required>
          <company-select v-model="createForm.companyId" class="w-full" />
        </el-form-item>
        <el-form-item label="收款工厂" required>
          <factory-select-v2 v-model="createForm.paymentFactoryId" class="w-full" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button :loading="createSaving" type="primary" @click="submitCreate">保存</el-button>
      </template>
    </el-dialog>
  </app-page>

  <material-invoice-counterpart-register-edit v-if="showDetail" :key="detailId" :id="detailId" />
</template>

<script lang="ts" setup>
import { computed, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { Delete, Plus, RefreshLeft, Search } from "@element-plus/icons-vue";
import AppPage from "@/framework/layout/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import CompanySelect from "@/application/view/support/select/CompanySelect.vue";
import FactorySelectV2 from "@/application/view/support/select/FactorySelectV2.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import materialInvoiceCounterpartRegisterApi from "@/application/api/materialInvoiceCounterpartRegisterApi.ts";
import type { MaterialInvoiceCounterpartRegisterDto } from "@/application/model/dto/MaterialInvoiceCounterpartRegisterDto.ts";
import type { MaterialInvoiceCounterpartRegisterQuery } from "@/application/model/query/MaterialInvoiceCounterpartRegisterQuery.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import { SystemConsts } from "@/application/common/SystemConsts";
import utils from "@/framework/util/Utils.ts";
import Notifier from "@/framework/util/Notifier.ts";
import MaterialInvoiceCounterpartRegisterEdit from "@/application/view/domain/financial/MaterialInvoiceCounterpartRegisterEdit.vue";

const route = useRoute();
const router = useRouter();

const grid = useDataGrid<MaterialInvoiceCounterpartRegisterDto>();
const params = useDataGridParams<MaterialInvoiceCounterpartRegisterQuery>({});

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
const createForm = ref<{ companyId?: number; paymentFactoryId?: number }>({});

const resetCreateForm = () => {
  createForm.value = {};
};

const query = async (reset = false) => {
  try {
    reset && params.reset();
    grid.startLoading();
    const result = await materialInvoiceCounterpartRegisterApi.query(params.query, grid.pagination);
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
  if (!createForm.value.companyId) {
    Notifier.messageWarning("请选择往来账户");
    return;
  }
  if (!createForm.value.paymentFactoryId) {
    Notifier.messageWarning("请选择收款工厂");
    return;
  }
  createSaving.value = true;
  try {
    const saved = await materialInvoiceCounterpartRegisterApi.save({
      companyId: createForm.value.companyId,
      paymentFactoryId: createForm.value.paymentFactoryId,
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

const handleRowClick = (row: MaterialInvoiceCounterpartRegisterDto) => {
  if (row?.id) openDetail(row.id);
};

const canDelete = (row: MaterialInvoiceCounterpartRegisterDto) => {
  return row?.status === "DRAFT";
};

const canRevoke = (row: MaterialInvoiceCounterpartRegisterDto) => {
  return row?.status === "EFFECTIVE";
};

const handleDelete = async (row: MaterialInvoiceCounterpartRegisterDto) => {
  if (!row?.id) return;
  await Notifier.messageConfirm("确认删除该对开登记单？");
  await materialInvoiceCounterpartRegisterApi.delete(row.id);
  Notifier.messageSuccess("已删除");
  await query();
};

const handleRevoke = async (row: MaterialInvoiceCounterpartRegisterDto) => {
  if (!row?.id) return;
  await Notifier.messageConfirm("确认撤销该对开登记单？撤销后可重新提交。");
  await materialInvoiceCounterpartRegisterApi.revoke(row.id);
  Notifier.messageSuccess("已撤销");
  await query();
};

onMounted(query);
</script>