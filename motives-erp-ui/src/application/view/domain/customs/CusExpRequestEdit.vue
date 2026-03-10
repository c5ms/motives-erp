<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady" use-scrollbar>
    <template #buttons>
      <el-button-group>
        <el-button v-if="canSubmit" :disabled="detail.isEditing" :icon="Upload" :loading="isSubmitting" type="primary" @click="handleSubmit">提交</el-button>
        <el-button v-if="canRevoke" :disabled="detail.isEditing" :icon="RefreshLeft" :loading="isRevoking" @click="handleRevoke">撤销</el-button>
        <el-button v-if="canDelete" :icon="Delete" :loading="isDeleting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>
    <div class="space-y-1">
      <app-panel :icon="Document" :is-loading="detail.isLoading" title="出口报关申请信息">
        <template #title>
          <span v-if="detail.data?.no" class="ml-2">{{ detail.data.no }}</span>
          <app-dict-render v-if="detail.data?.status" :dictionary="SysDictionary.CusExpRequestStatus" :value="detail.data.status" class="ml-2"/>
        </template>
        <template #buttons>
          <el-button :icon="Back" type="primary" @click="handleBack">返回</el-button>
          <el-button :disabled="!detail.isEditing" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSave">保存</el-button>
          <el-button :disabled="detail.isEditing || !canEdit" :icon="Edit" :loading="detail.isWriting" type="primary" @click="detail.startEdit()">编辑</el-button>
          <el-button :disabled="!detail.isEditing" :icon="Back" :loading="detail.isWriting" type="primary" @click="handleCancelEdit">取消</el-button>
        </template>
        <div class="px-2 py-2">
          <el-form ref="formRef" :disabled="!detail.isEditing" :model="detail.data" class="grid grid-cols-4 gap-x-4 gap-y-2 pr-24" label-width="8em">
            <el-form-item label="申请编号"><span>{{ detail.data?.no }}</span></el-form-item>
            <el-form-item label="往来帐户"><span>{{ detail.data?.companyVo?.name }}</span></el-form-item>
            <!-- 币种独立于 form-item，避免被表单 disabled 继承导致无法修改 -->
            <div class="el-form-item flex items-center gap-x-4">
              <label class="el-form-item__label text-right shrink-0" style="width: 8em;">币种</label>
              <div class="el-form-item__content flex-1 min-w-0">
                <div v-show="!detail.isEditing">
                  <app-dict-render :dictionary="bizDictionary.Currency" :value="detail.data?.currency"/>
                </div>
                <div v-show="detail.isEditing">
                  <app-dict-select v-model="detail.data!.currency" :dictionary="bizDictionary.Currency" class="w-full" clearable placeholder="请选择币种"/>
                </div>
              </div>
            </div>
            <el-form-item label="汇率" prop="exchangeRate">
              <el-input-number v-model="detail.data!.exchangeRate" :controls="false" :min="0" :precision="6" class="w-full"/>
            </el-form-item>
            <el-form-item class="col-span-4" label="发票号">
              <div>{{ invoiceNosDisplay }}</div>
            </el-form-item>
          </el-form>
        </div>
      </app-panel>

      <cus-exp-request-bulks v-if="detail.data?.id" :can-edit="canEdit" :request-id="detail.data.id" @updated="(dto) => detail.merge(dto)"/>

      <app-panel :icon="List" title="货物明细">
        <template #buttons>
          <el-button v-if="canEdit && goodsEditing" :icon="Check" :loading="goodsSaving" size="small" type="success" @click="handleSaveGoods">保存</el-button>
          <el-button v-if="canEdit && !goodsEditing" :icon="Edit" size="small" type="primary" @click="handleStartEditGoods">编辑</el-button>
          <el-button v-if="canEdit && goodsEditing" :icon="Back" size="small" type="primary" @click="handleCancelEditGoods">取消</el-button>
        </template>
        <div class="relative overflow-x-auto">
          <el-table :data="goodsList" :row-key="getGoodRowKey" border show-overflow-tooltip size="small">
            <el-table-column label="#" type="index" width="44"/>
            <el-table-column label="客户" width="90">
              <template #default="{ row }">{{ row.customerVo?.shortName ?? "-" }}</template>
            </el-table-column>
            <el-table-column label="工厂" width="90">
              <template #default="{ row }">{{ row.factoryVo?.shortName ?? "-" }}</template>
            </el-table-column>
            <el-table-column label="报关品名" min-width="140">
              <template #default="{ row }">
                <rich-cell-editor v-model="row.customsProductName" :is-editing="goodsEditing && canEdit" type="text"/>
              </template>
            </el-table-column>
            <el-table-column label="英文品名" min-width="120">
              <template #default="{ row }">
                <rich-cell-editor v-model="row.englishProductName" :is-editing="goodsEditing && canEdit" type="text"/>
              </template>
            </el-table-column>
            <el-table-column align="right" label="报关数量" width="90">
              <template #default="{ row }">
                <rich-cell-editor v-model="row.customsQuantity" :is-editing="goodsEditing && canEdit" :precision="4" type="number"/>
              </template>
            </el-table-column>
            <el-table-column label="单位" width="60">
              <template #default="{ row }">
                <rich-cell-editor v-if="goodsEditing && canEdit" v-model="row.unit" :is-editing="true" type="text"/>
                <app-dict-render v-else :dictionary="bizDictionary.GarmentUnit" :value="row.unit"/>
              </template>
            </el-table-column>
            <el-table-column align="right" label="净重(kg)" width="88">
              <template #default="{ row }">
                <rich-cell-editor v-model="row.netWeight" :is-editing="goodsEditing && canEdit" :precision="3" type="number"/>
              </template>
            </el-table-column>
            <el-table-column align="right" label="毛重(kg)" width="88">
              <template #default="{ row }">
                <rich-cell-editor v-model="row.grossWeight" :is-editing="goodsEditing && canEdit" :precision="3" type="number"/>
              </template>
            </el-table-column>
            <el-table-column align="right" label="总体积" width="88">
              <template #default="{ row }">
                <rich-cell-editor v-model="row.totalVolume" :is-editing="goodsEditing && canEdit" :precision="4" type="number"/>
              </template>
            </el-table-column>
            <el-table-column align="right" label="箱数" width="68">
              <template #default="{ row }">
                <rich-cell-editor v-model="row.boxCount" :is-editing="goodsEditing && canEdit" :precision="0" type="number"/>
              </template>
            </el-table-column>
            <el-table-column label="包装方式" min-width="100">
              <template #default="{ row }">
                <rich-cell-editor v-model="row.packingMethod" :is-editing="goodsEditing && canEdit" type="text"/>
              </template>
            </el-table-column>
            <el-table-column label="HS编码" width="100">
              <template #default="{ row }">
                <rich-cell-editor v-model="row.hsCode" :is-editing="goodsEditing && canEdit" type="text"/>
              </template>
            </el-table-column>
            <el-table-column label="报关公司" min-width="100">
              <template #default="{ row }">
                <rich-cell-editor v-model="row.customsCompany" :is-editing="goodsEditing && canEdit" type="text"/>
              </template>
            </el-table-column>
            <el-table-column label="国内货源地" min-width="100">
              <template #default="{ row }">
                <rich-cell-editor v-model="row.domesticSource" :is-editing="goodsEditing && canEdit" type="text"/>
              </template>
            </el-table-column>
            <el-table-column label="仓库编号" width="90">
              <template #default="{ row }">
                <rich-cell-editor v-model="row.warehouseNo" :is-editing="goodsEditing && canEdit" type="text"/>
              </template>
            </el-table-column>
            <el-table-column label="卷号/箱号" min-width="90">
              <template #default="{ row }">
                <rich-cell-editor v-model="row.rollOrBoxNo" :is-editing="goodsEditing && canEdit" type="text"/>
              </template>
            </el-table-column>
            <el-table-column label="付款方式" width="90">
              <template #default="{ row }">
                <rich-cell-editor v-if="goodsEditing && canEdit" v-model="row.paymentMethod" :is-editing="true" type="text"/>
                <app-dict-render v-else :dictionary="bizDictionary.PaymentMethod" :value="row.paymentMethod"/>
              </template>
            </el-table-column>
            <el-table-column align="right" label="出口单价" width="95">
              <template #default="{ row }">
                <rich-cell-editor v-model="row.exportUnitPrice" :is-editing="goodsEditing && canEdit" :precision="2" type="number"/>
              </template>
            </el-table-column>
            <el-table-column align="right" label="出口总金额" width="100">
              <template #default="{ row }">
                <rich-cell-editor v-model="row.exportTotalAmount" :is-editing="goodsEditing && canEdit" :precision="2" type="number"/>
              </template>
            </el-table-column>
            <el-table-column align="right" label="退税率" width="78">
              <template #default="{ row }">
                <rich-cell-editor v-model="row.exportRebateRate" :is-editing="goodsEditing && canEdit" :precision="2" type="number"/>
              </template>
            </el-table-column>
            <el-table-column label="英文单位" width="78">
              <template #default="{ row }">
                <rich-cell-editor v-model="row.englishUnit" :is-editing="goodsEditing && canEdit" type="text"/>
              </template>
            </el-table-column>
            <el-table-column align="right" label="美元单价" width="88">
              <template #default="{ row }">
                <rich-cell-editor v-model="row.exportUsdUnitPrice" :is-editing="goodsEditing && canEdit" :precision="2" type="number"/>
              </template>
            </el-table-column>
            <el-table-column align="right" label="美元金额" width="88">
              <template #default="{ row }">
                <rich-cell-editor v-model="row.exportUsdAmount" :is-editing="goodsEditing && canEdit" :precision="2" type="number"/>
              </template>
            </el-table-column>
            <el-table-column label="采购方式" width="88">
              <template #default="{ row }">
                <rich-cell-editor v-model="row.purchaseMethod" :is-editing="goodsEditing && canEdit" type="text"/>
              </template>
            </el-table-column>
            <el-table-column label="备注" min-width="100">
              <template #default="{ row }">
                <rich-cell-editor v-model="row.remark" :is-editing="goodsEditing && canEdit" :rows="1" type="textarea"/>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </app-panel>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {computed, onMounted, ref, useTemplateRef} from "vue";
import {Back, Check, Delete, Document, Edit, List, RefreshLeft, Upload} from "@element-plus/icons-vue";
import {get} from "@vueuse/core";
import type {FormInstance} from "element-plus";
import AppPage from "@/framework/layout/AppPage.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import cusExpRequestApi from "@/application/api/cusExpRequestApi.ts";
import type {CusExpRequestDto} from "@/application/model/dto/CusExpRequestDto"
import type {CusExpRequestGoodDto} from "@/application/model/dto/CusExpRequestGoodDto"
import useDataDetail from "@/framework/util/useDataDetail.ts";
import notifier from "@/framework/util/Notifier.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/dictionary/BizDictionary.ts";
import CusExpRequestService from "@/application/service/CusExpRequestService.ts";
import CusExpRequestBulks from "@/application/view/domain/customs/CusExpRequestBulks.vue";
import RichCellEditor from "@/application/view/common/RichCellEditor.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";

const props = defineProps<{ id: number }>();
const emits = defineEmits<{ (e: "deleted"): void; (e: "back"): void }>();

const detail = useDataDetail<CusExpRequestDto>();
const formRef = useTemplateRef<FormInstance>("formRef");
const isDeleting = ref(false);
const isSubmitting = ref(false);
const isRevoking = ref(false);
const goodsEditing = ref(false);
const goodsSaving = ref(false);
const goodsSnapshot = ref<CusExpRequestGoodDto[]>([]);

const canEdit = computed(() => CusExpRequestService.canEdit(detail.data));
const canDelete = computed(() => CusExpRequestService.canDelete(detail.data));
const canSubmit = computed(() => CusExpRequestService.canSubmit(detail.data));
const canRevoke = computed(() => CusExpRequestService.canRevoke(detail.data));

const goodsList = computed(() => {
  const g = detail.data?.goods;
  return Array.isArray(g) ? g : [];
});

function getGoodRowKey(row: CusExpRequestGoodDto) {
  if (row.id != null) return row.id;
  if (row.bulkShipmentId != null) return `bulk-${row.bulkShipmentId}`;
  return `new-${(row as { _key?: number })._key ?? Math.random()}`;
}

function handleStartEditGoods() {
  goodsSnapshot.value = JSON.parse(JSON.stringify(detail.data?.goods ?? []));
  goodsEditing.value = true;
}

function handleCancelEditGoods() {
  if (detail.data) {
    detail.data.goods = JSON.parse(JSON.stringify(goodsSnapshot.value));
  }
  goodsEditing.value = false;
}

async function handleSaveGoods() {
  if (!detail.data) return;
  try {
    goodsSaving.value = true;
    const dto = {...detail.data};
    const saved = await cusExpRequestApi.save(dto as CusExpRequestDto);
    detail.merge(saved);
    goodsEditing.value = false;
    notifier.messageSuccess("货物明细已保存");
  } catch (e) {
  } finally {
    goodsSaving.value = false;
  }
}

const invoiceNosDisplay = computed(() => {
  const nos = detail.data?.invoiceNos;
  return Array.isArray(nos) ? nos.join(" / ") : "";
});

async function load() {
  if (!props.id) return;
  try {
    detail.startLoading();
    const data = await cusExpRequestApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
}

function handleCancelEdit() {
  detail.cancelEdit();
  get(formRef)?.clearValidate();
}

async function handleSave() {
  try {
    detail.startWriting();
    const dto = {...detail.data};
    const saved = await cusExpRequestApi.save(dto as CusExpRequestDto);
    detail.merge(saved);
    detail.endEdit();
    get(formRef)?.clearValidate();
    notifier.messageSuccess("已保存");
  } finally {
    detail.finishWriting();
  }
}

function handleBack() {
  emits("back");
}

async function handleSubmit() {
  if (!props.id || !CusExpRequestService.canSubmit(detail.data)) return;
  try {
    await notifier.messageConfirm("确认提交该报关委托？提交后将变为生效状态。");
    isSubmitting.value = true;
    const saved = await cusExpRequestApi.submit(props.id);
    detail.merge(saved);
    notifier.messageSuccess("已提交");
  } catch (e) {
  } finally {
    isSubmitting.value = false;
  }
}

async function handleRevoke() {
  if (!props.id || !CusExpRequestService.canRevoke(detail.data)) return;
  try {
    await notifier.messageConfirm("确认撤销该报关委托？撤销后变为草稿可继续编辑。");
    isRevoking.value = true;
    const saved = await cusExpRequestApi.revoke(props.id);
    detail.merge(saved);
    notifier.messageSuccess("已撤销");
  } catch (e) {
  } finally {
    isRevoking.value = false;
  }
}

async function handleDelete() {
  if (!props.id || !CusExpRequestService.canDelete(detail.data)) return;
  try {
    await notifier.messageConfirm("确认删除该出口报关申请？删除后不可恢复。");
    isDeleting.value = true;
    await cusExpRequestApi.delete(props.id);
    notifier.messageSuccess("已删除");
    emits("deleted");
  } catch (e) {
  } finally {
    isDeleting.value = false;
  }
}

onMounted(load);
</script>
