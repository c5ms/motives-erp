<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady" use-scrollbar>
    <template #buttons>
      <el-button :icon="Back" @click="emit('back')">返回列表</el-button>
    </template>
    <div class="space-y-4">
      <app-panel title="核注清单表头">
        <template #default>
          <el-descriptions :column="4" border>
            <el-descriptions-item label="预录入统一编号">{{ detail.data?.seqNo ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="清单编号">{{ detail.data?.bondInvtNo ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="清单类型">{{ detail.data?.invtType ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="手(账)册编号">{{ detail.data?.putrecNo ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="经营单位编码">{{ detail.data?.bizopEtpsno ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="经营单位社会信用代码">{{ detail.data?.bizopEtpsSccd ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="经营单位名称">{{ detail.data?.bizopEtpsNm ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="企业内部编号">{{ detail.data?.etpsInnerInvtNo ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="加工单位编码">{{ detail.data?.rcvgdEtpsno ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="加工单位社会信用代码">{{ detail.data?.rvsngdEtpsSccd ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="加工单位名称">{{ detail.data?.rcvgdEtpsNm ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="核扣标志">{{ detail.data?.vrfdedMark ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="申报单位编码">{{ detail.data?.dclEtpsno ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="申报单位社会信用代码">{{ detail.data?.dclEtpsSccd ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="申报单位名称">{{ detail.data?.dclEtpsNm ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="申报日期">{{ detail.data?.invtDclTime ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="录入单位编码">{{ detail.data?.inputCode ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="录入单位社会信用代码">{{ detail.data?.inputCreditCode ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="录入单位名称">{{ detail.data?.inputName ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="录入日期">{{ detail.data?.inputTime ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="进出境关别">{{ detail.data?.impexpPort ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="主管海关">{{ detail.data?.dclPlcCus ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="运抵国(地区)/启运国(地区)">{{ detail.data?.stshipTrsarvNat ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="清单进出卡口状态">{{ detail.data?.invtIochkptStu ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="料件、成品标志">
              <app-dict-render :dictionary="SysDictionary.InvtHeadListType" :value="detail.data?.mtpckEndprdMark"/>
            </el-descriptions-item>
            <el-descriptions-item label="监管方式">{{ detail.data?.supvMode ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="运输方式">{{ detail.data?.trspMode ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="申报表编号">{{ detail.data?.applyNo ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="报关标志">{{ detail.data?.dclcusFlag ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="报关类型">{{ detail.data?.dclcusType ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="报关单类型">{{ detail.data?.decType ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="流转类型">{{ detail.data?.listType ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="操作员卡号">{{ detail.data?.icCardNo ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="关联清单编号">{{ detail.data?.rltInvtNo ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="对应报关单编号">{{ detail.data?.entryNo ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="关联手(账)册备案号">{{ detail.data?.rltPutrecNo ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="对应报关申报单位代码">{{ detail.data?.corrEntryDclEtpsNo ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="对应报关申报单位社会信用代码">{{ detail.data?.corrEntryDclEtpsSccd ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="对应报关申报单位名称" :span="2">{{ detail.data?.corrEntryDclEtpsNm ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="清单用途">{{ detail.data?.param1 ?? '' }}</el-descriptions-item>
            <el-descriptions-item label="备注" :span="3">{{ detail.data?.rmk ?? '' }}</el-descriptions-item>
          </el-descriptions>
        </template>
      </app-panel>

      <app-panel title="核注清单表体">
        <el-table :data="detail.data?.listItems ?? []" border empty-text="暂无表体数据" row-key="id" show-overflow-tooltip>
          <el-table-column label="商品序号" prop="gdsSeqNo" width="88" align="right"/>
          <el-table-column label="报关单商品序号" prop="entryGdsSeqNo" width="110" align="right"/>
          <el-table-column label="备案序号" prop="putrecSeqNo" width="88" align="right"/>
          <el-table-column label="商品料号" prop="gdsMtno" width="100"/>
          <el-table-column label="商品编码" prop="gdeCd" width="100"/>
          <el-table-column label="商品名称" prop="gdsNm" min-width="120"/>
          <el-table-column label="规格型号" prop="gdsSpcfModelDesc" min-width="140"/>
          <el-table-column label="原产国(地区)" prop="nat" width="100"/>
          <el-table-column label="最终目的国(地区)" prop="destinationNat" width="110"/>
          <el-table-column label="申报单位" prop="dclUnit" width="88"/>
          <el-table-column label="申报数量" prop="dclQty" width="95" align="right" :formatter="appGridFormatter.number(5)"/>
          <el-table-column label="申报单价" prop="dclUprcAmt" width="95" align="right" :formatter="appGridFormatter.number(5)"/>
          <el-table-column label="申报总价" prop="dclTotalAmt" width="100" align="right" :formatter="appGridFormatter.number(5)"/>
          <el-table-column label="币制" prop="dclCurr" width="72"/>
          <el-table-column label="法定数量" prop="lawfQty" width="88" align="right" :formatter="appGridFormatter.number(5)"/>
          <el-table-column label="法定单位" prop="lawfUnit" width="88"/>
          <el-table-column label="法定第二数量" prop="secdLawfQty" width="100" align="right" :formatter="appGridFormatter.number(5)"/>
          <el-table-column label="法定第二单位" prop="secdLawfUnit" width="100"/>
          <el-table-column label="征免方式" prop="lvrylfMode" width="88"/>
          <el-table-column label="单耗版本号" prop="ucnsVerno" width="95"/>
          <el-table-column label="来源标识" prop="param1" width="88"/>
        </el-table>
      </app-panel>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { watch } from 'vue';
import { Back } from '@icon-park/vue-next';
import invtHeadTypeApi from '@/application/api/invtHeadTypeApi.ts';
import type { InvtHeadTypeDto } from '@/application/model/dto/InvtHeadTypeDto.ts';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import SysDictionary from '@/application/model/dictionary/SysDictionary.ts';
import Notifier from '@/framework/util/Notifier.ts';

const props = defineProps<{ id: number }>();
const emit = defineEmits<{ (e: 'back'): void }>();

const detail = useDataDetail<InvtHeadTypeDto>();

const loadDetail = async () => {
  if (!props.id) return;
  detail.startLoading();
  try {
    const data = await invtHeadTypeApi.getById(props.id);
    if (data == null) {
      Notifier.messageWarning('核注清单不存在');
      emit('back');
      return;
    }
    detail.load(data);
  } catch {
    Notifier.messageWarning('核注清单不存在或加载失败');
    emit('back');
  } finally {
    detail.finishLoading();
  }
};

watch(() => props.id, loadDetail, { immediate: true });
</script>

