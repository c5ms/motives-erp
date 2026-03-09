<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady" use-scrollbar>
    <template #buttons>
      <el-button-group>
        <el-button :icon="Upload" type="primary" @click="triggerImport">导入</el-button>
        <el-button :icon="Check" :disabled="!canSubmit" type="success" @click="handleSubmit">提交</el-button>
      </el-button-group>
      <input ref="importInputRef" accept=".xls,.xlsx" type="file" style="display: none" @change="handleImportFile"/>
    </template>
    <div class="space-y-4">
      <app-panel title="手册表头信息">
        <template #default>
          <el-descriptions :column="3" border>
            <el-descriptions-item label="预录入统一编号">{{ detail.data?.seqNo ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="手册编号">{{ detail.data?.emlNo ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <app-dict-render :dictionary="SysDictionary.SasNptsEmlHeadStatus" :value="detail.data?.status"/>
            </el-descriptions-item>
            <el-descriptions-item label="手册类型">{{ detail.data?.emlType ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="经营企业名称" :span="2">{{ detail.data?.bizopEtpsNm ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="经营企业社会信用代码">{{ detail.data?.bizopEtpsSccd ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="收发货企业名称" :span="2">{{ detail.data?.rcvgdEtpsNm ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="申报企业名称" :span="2">{{ detail.data?.dclEtpsNm ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="申报时间">{{ detail.data?.dclTime ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="监管方式">{{ detail.data?.supvMode ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="进口合同号">{{ detail.data?.impCtrtNo ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="出口合同号">{{ detail.data?.expCtrtNo ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="有效期">{{ detail.data?.validDate ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="备注" :span="3">{{ detail.data?.rmk ?? '-' }}</el-descriptions-item>
          </el-descriptions>
        </template>
      </app-panel>

      <app-panel title="料件表体">
        <el-table :data="detail.data?.sasNptsEmlImgs ?? []" border empty-text="暂无料件" row-key="id" show-overflow-tooltip>
          <el-table-column label="序号" prop="gdsSeqNo" width="70" align="right"/>
          <el-table-column label="商品料号" prop="gdsMtno" width="120"/>
          <el-table-column label="商品编码" prop="gdeCd" width="100"/>
          <el-table-column label="商品名称" prop="gdsNm" min-width="140"/>
          <el-table-column label="规格型号" prop="endprdGdsSpcfModelDesc" min-width="120"/>
          <el-table-column label="申报数量" prop="dclQty" width="100" align="right" :formatter="appGridFormatter.number(5)"/>
          <el-table-column
            label="已进口数量"
            prop="impQty"
            width="100"
            align="right"
            class-name="text-orange-600 font-semibold"
            :formatter="appGridFormatter.number(5)"
          />
          <el-table-column
            label="理论剩余进口数量"
            prop="theorRemainImpQty"
            width="140"
            align="right"
            class-name="text-orange-600 font-semibold"
            :formatter="appGridFormatter.number(5)"
          />
          <el-table-column
            label="已出口成品消耗数量"
            prop="expConsumeQty"
            width="140"
            align="right"
            class-name="text-orange-600 font-semibold"
            :formatter="appGridFormatter.number(5)"
          />
          <el-table-column
            label="理论剩余可消耗数量"
            prop="theorRemainExpConsumeQty"
            width="160"
            align="right"
            class-name="text-orange-600 font-semibold"
            :formatter="appGridFormatter.number(5)"
          />
          <el-table-column label="申报单价" prop="dclUprcAmt" width="100" align="right" :formatter="appGridFormatter.number(5)"/>
          <el-table-column label="申报总价" prop="dclTotalAmt" width="100" align="right" :formatter="appGridFormatter.number(5)"/>
          <el-table-column label="币制" prop="dclCurr" width="70"/>
          <el-table-column label="原产国" prop="natcd" width="80"/>
        </el-table>
      </app-panel>

      <app-panel title="成品表体">
        <el-table :data="detail.data?.sasNptsEmlExgs ?? []" border empty-text="暂无成品" row-key="id" show-overflow-tooltip>
          <el-table-column label="序号" prop="gdsSeqNo" width="70" align="right"/>
          <el-table-column label="商品料号" prop="gdsMtno" width="120"/>
          <el-table-column label="商品编码" prop="gdeCd" width="100"/>
          <el-table-column label="商品名称" prop="gdsNm" min-width="140"/>
          <el-table-column label="规格型号" prop="endprdGdsSpcfModelDesc" min-width="120"/>
          <el-table-column label="申报数量" prop="dclQty" width="100" align="right" :formatter="appGridFormatter.number(5)"/>
          <el-table-column
            label="已出口数量"
            prop="expQty"
            width="100"
            align="right"
            class-name="text-orange-600 font-semibold"
            :formatter="appGridFormatter.number(5)"
          />
          <el-table-column
            label="理论剩余出口数量"
            prop="theorRemainExpQty"
            width="140"
            align="right"
            class-name="text-orange-600 font-semibold"
            :formatter="appGridFormatter.number(5)"
          />
          <el-table-column label="申报单价" prop="dclUprcAmt" width="100" align="right" :formatter="appGridFormatter.number(5)"/>
          <el-table-column label="申报总价" prop="dclTotalAmt" width="100" align="right" :formatter="appGridFormatter.number(5)"/>
          <el-table-column label="币制" prop="dclCurr" width="70"/>
        </el-table>
      </app-panel>
      <app-panel title="单耗表体">
        <el-table :data="detail.data?.sasNptsEmlConsumes ?? []" border empty-text="暂无单耗" row-key="id" show-overflow-tooltip>
          <el-table-column label="序号" prop="gseqNo" width="70" align="right"/>
          <el-table-column label="成品序号" prop="endprdSeqNo" width="90" align="right"/>
          <el-table-column label="成品料号" prop="endprdGdsMtno" width="120"/>
          <el-table-column label="成品商品名称" prop="endprdGdsNm" min-width="120"/>
          <el-table-column label="料件序号" prop="mtpckSeqNo" width="90" align="right"/>
          <el-table-column label="料件料号" prop="mtpckGdsMtno" width="120"/>
          <el-table-column label="料件商品名称" prop="mtpckGdsNm" min-width="120"/>
          <el-table-column label="净耗数量" prop="netUseupQty" width="100" align="right" :formatter="appGridFormatter.number(9)"/>
          <el-table-column label="有形损耗率" prop="tgblLossRate" width="100" align="right" :formatter="appGridFormatter.number(9)"/>
          <el-table-column label="无形损耗率" prop="intgbLossRate" width="100" align="right" :formatter="appGridFormatter.number(9)"/>
          <el-table-column label="单耗" prop="mtpckUcnsQty" width="100" align="right" :formatter="appGridFormatter.number(9)"/>
        </el-table>
      </app-panel>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, ref, watch } from 'vue';
import sasNptsEmlApi from '@/application/api/sasNptsEmlApi.ts';
import type { SasNptsEmlHeadDto } from '@/application/model/dto/SasNptsEmlHeadDto.ts';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import Notifier from '@/framework/util/Notifier.ts';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SysDictionary from '@/application/model/dictionary/SysDictionary.ts';
import { Check, Upload } from '@icon-park/vue-next';
import factoryApi from '@/application/api/factoryApi.ts';

const props = defineProps<{ id: number }>();
const emit = defineEmits<{ (e: 'back'): void }>();

const detail = useDataDetail<SasNptsEmlHeadDto>();
const importInputRef = ref<HTMLInputElement | null>(null);
const hasImportedSinceLoad = ref(false);

const canSubmit = computed(() => {
  const status = detail.data?.status;
  if (!status || status !== 'EFFECTIVE') {
    return true;
  }
  return hasImportedSinceLoad.value;
});

const loadDetail = async () => {
  if (!props.id) return;
  detail.startLoading();
  try {
    const data = await sasNptsEmlApi.getById(props.id);
    if (data == null) {
      Notifier.messageWarning('手册不存在');
      emit('back');
      return;
    }
    detail.load(data);
    hasImportedSinceLoad.value = false;
  } catch {
    Notifier.messageWarning('手册不存在或加载失败');
    emit('back');
  } finally {
    detail.finishLoading();
  }
};

const triggerImport = () => {
  importInputRef.value?.click();
};

const handleImportFile = async (e: Event) => {
  const target = e.target as HTMLInputElement;
  const file = target.files?.[0];
  if (!file) return;
  target.value = '';
  try {
    const result = await sasNptsEmlApi.importExcel(file, props.id);
    if (result?.success) {
      Notifier.messageSuccess(`导入成功：料件${result.imgCount ?? 0}条，成品${result.exgCount ?? 0}条，单耗${result.consumeCount ?? 0}条`);
      hasImportedSinceLoad.value = true;
      await loadDetail();
    } else {
      Notifier.messageWarning(result?.message || '导入失败');
    }
  } catch (err) {
    Notifier.messageError((err as Error).message || '导入失败');
  }
};

const handleSubmit = async () => {
  if (!detail.data?.id) return;
  if (!detail.data.emlNo) {
    Notifier.messageWarning('手册编号为空，不能提交');
    return;
  }

  // 提示性校验：加工厂名称与收发货企业名称不一致时，先弹 confirm 再提交
  if (detail.data.factoryId && detail.data.rcvgdEtpsNm) {
    try {
      const factory = await factoryApi.getById(detail.data.factoryId);
      const factoryName = factory?.name?.trim();
      const rcvgdName = detail.data.rcvgdEtpsNm.trim();
      if (factoryName && rcvgdName && factoryName !== rcvgdName) {
        try {
          await Notifier.messageConfirm('加工厂名称与收发货企业名称不一致，确认无误请继续提交。');
        } catch {
          // 用户取消
          return;
        }
      }
    } catch {
      // 工厂信息获取失败时，不阻断提交，仅忽略这一步校验
    }
  }

  try {
    const dto = await sasNptsEmlApi.submit(detail.data.id, false);
    detail.load(dto);
    Notifier.messageSuccess('提交成功');
  } catch (err) {
    Notifier.messageError((err as Error).message || '提交失败');
  }
};

watch(() => props.id, loadDetail, { immediate: true });
</script>
