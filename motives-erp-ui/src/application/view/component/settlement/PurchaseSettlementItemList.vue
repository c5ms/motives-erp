<template>
  <app-panel :icon="List">
    <template #title>
      <span>结算单</span>
    </template>
   <div class="relative inline-block">
    <el-table :data="orders" border empty-text="暂无结算单" native-scrollbar row-key="id" show-overflow-tooltip>
      <el-table-column label="结算单编号" prop="no" width="160"   v-slot="{row}">
        <span v-if="row.no">{{ row.no }}</span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="结算金额" prop="amount" width="140" align="right" v-slot="{row}">
        <span>{{ utils.formatter.money(row.amount || 0, {currency: row.currency || currency}) }}</span>
      </el-table-column>
      <el-table-column label="结算币种" prop="currency" width="80" align="center" :formatter="appGridFormatter.dict(bizDictionary.Currency)"/>
      <el-table-column label="结算状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.SettlementOrderStatus)"/>
      <el-table-column label="备注" prop="remark" min-width="200"   v-slot="{row}">
        <span v-if="row.remark">{{ row.remark }}</span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="结算时间" prop="createAt" width="160"  :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
    </el-table>
   </div>
  </app-panel>
</template>

<script setup lang="ts">
import {List} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type SettlementOrderDto from "@/application/model/dto/SettlementOrderDto";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import {SystemFormats} from "@/application/common/const.ts";

const props = defineProps<{
  orders: SettlementOrderDto[];
  settlementStatus?: string;
  currency?: string;
}>()
</script>

