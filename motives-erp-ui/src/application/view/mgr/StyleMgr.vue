<template>
  <app-page>
    <app-grid-view :grid="styleGrid" pagination query-form-label-width="5em" show-query-form @query="queryStyle">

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
        <el-button :icon="Search" type="primary" @click="queryStyle()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryStyle(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="styleGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="客户" prop="customer.shortName" width="150"/>
          <el-table-column label="款号" prop="styleNo" width="120"/>
          <el-table-column label="款式名称" prop="styleName" width="200"/>
          <el-table-column label="款式描述" min-width="200" prop="styleDescription" show-overflow-tooltip/>
          <el-table-column label="备注" min-width="200" prop="remark" show-overflow-tooltip/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.StyleStatus)" align="center" label="状态" prop="status" width="100"/>
          <el-table-column v-slot="{row}" align="center" fixed="right" label="操作" width="150">
            <el-button-group>
              <el-button :disabled="row.status === StyleStatus.ENABLED.name" :icon="CheckOne" @click="handleEnable(row)">启用</el-button>
              <el-button :disabled="row.status === StyleStatus.DISABLED.name" :icon="CloseOne" @click="handleDisable(row)">禁用</el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>


  </app-page>
</template>

<script lang="ts" setup>
import {CheckOne, Search, Undo} from "@icon-park/vue-next";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import CustomerSelect from "@/application/view/component/support/CustomerSelect.vue";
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
