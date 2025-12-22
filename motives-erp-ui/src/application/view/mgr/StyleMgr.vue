<template>
  <app-page>
    <app-grid-view :grid="styleGrid" @query="queryStyle" query-form-label-width="5em" pagination show-query-form>

      <template #form>
        <app-grid-params-field label="客户">
          <customer-select v-model="styleGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model="styleGridParams.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
        <app-grid-params-field label="款式名称">
          <el-input v-model="styleGridParams.query.styleName" clearable placeholder="请输入款式名称"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="styleGridParams.query.status" :dictionary="SysDictionary.StyleStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #title>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryStyle()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryStyle(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="styleGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="客户" prop="customer.shortName" width="150"/>
          <el-table-column label="款号" prop="styleNo" width="120"/>
          <el-table-column label="款式名称" prop="styleName" width="200"/>
          <el-table-column label="款式描述" prop="styleDescription" min-width="200" show-overflow-tooltip/>
          <el-table-column label="备注" prop="remark" min-width="200" show-overflow-tooltip/>
          <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.StyleStatus)"/>
          <el-table-column label="操作" width="150" align="center" fixed="right" v-slot="{row}">
            <el-button-group>
              <el-button :icon="CheckOne" @click="handleEnable(row)" :disabled="row.status === StyleStatus.ENABLED.name">启用</el-button>
              <el-button :icon="Close" @click="handleDisable(row)" :disabled="row.status === StyleStatus.DISABLED.name">禁用</el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>


  </app-page>
</template>

<script setup lang="ts">
import {CheckOne, Close, Search, Undo} from "@icon-park/vue-next";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import CustomerSelect from "@/application/view/component/select/CustomerSelect.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import styleApi from "@/application/api/styleApi.ts";
import type StyleDto from "@/application/model/dto/StyleDto";
import type StyleQuery from "@/application/model/query/StyleQuery";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import StyleStatus from "@/application/model/enums/StyleStatus.ts";

const styleGrid = useDataGrid<StyleDto>();
const styleGridParams = useDataGridParams<StyleQuery>({});

const queryStyle = async (reset: boolean = false) => {
  try {
    reset && styleGridParams.reset();
    styleGrid.startLoading();
    const result = await styleApi.query(styleGridParams.query, styleGrid.pagination);
    styleGrid.updatePage(result);
  } finally {
    styleGrid.finishLoading();
  }
};

const handleEnable = async (style: StyleDto) => {
  if (!style?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要启用该款式吗？')
  try {
    await styleApi.enable(style.id);
    Notifier.messageSuccess("已启用");
    await queryStyle();
  } catch (e) {
    Notifier.messageError((e as Error).message);
  }
};

const handleDisable = async (style: StyleDto) => {
  if (!style?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要禁用该款式吗？')
  try {
    await styleApi.disable(style.id);
    Notifier.messageSuccess("已禁用");
    await queryStyle();
  } catch (e) {
    Notifier.messageError((e as Error).message);
  }
};

queryStyle();
</script>
