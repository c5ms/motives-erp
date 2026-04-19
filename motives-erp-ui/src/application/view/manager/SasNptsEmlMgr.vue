<template>
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="8em" show-query-form @query="query">
      <template #title>
        <span class="font-medium">加贸手册</span>
      </template>
      <template #form>
        <app-grid-param label="预录入统一编号">
          <el-input v-model="gridParams.query.seqNo" clearable placeholder="预录入统一编号"/>
        </app-grid-param>
        <app-grid-param label="手册编号">
          <el-input v-model="gridParams.query.emlNo" clearable placeholder="手册编号"/>
        </app-grid-param>
        <app-grid-param label="经营企业名称">
          <el-input v-model="gridParams.query.bizopEtpsNm" clearable placeholder="经营企业名称"/>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="gridParams.query.status" :dictionary="SysDictionary.SasNptsEmlHeadStatus" clearable placeholder="全部"/>
        </app-grid-param>
      </template>

      <template #buttons>
        <el-button :icon="Plus" type="primary" @click="openFactorySelect()">新建</el-button>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>

      <template #data>
        <el-table
          :data="grid.rows"
          border
          height="100%"
          highlight-current-row
          row-key="id"
          show-overflow-tooltip
        >
          <el-table-column label="预录入统一编号" prop="seqNo" width="160" show-overflow-tooltip/>
          <el-table-column label="手册编号" prop="emlNo" width="140" show-overflow-tooltip :formatter="appGridFormatter.link((row: SasNptsEmlHeadDto) => row.id != null && openById(row.id))"/>
          <el-table-column label="手册类型" prop="emlType" width="90"/>
          <el-table-column label="加工厂" prop="factory" width="140" show-overflow-tooltip>
            <template #default="{ row }">
              {{ row.factory?.shortName || row.factory?.name || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="经营企业名称" prop="bizopEtpsNm" min-width="160" show-overflow-tooltip/>
          <el-table-column label="收发货企业名称" prop="rcvgdEtpsNm" min-width="160" show-overflow-tooltip/>
          <el-table-column label="申报企业名称" prop="dclEtpsNm" min-width="160" show-overflow-tooltip/>
          <el-table-column label="申报时间" prop="dclTime" width="110" :formatter="appGridFormatter.date(SystemConsts.format_date)"/>
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemConsts.format_datetime)"/>
          <el-table-column label="状态" prop="status" width="100">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.SasNptsEmlHeadStatus" :value="row.status"/>
            </template>
          </el-table-column>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="90">
            <el-button
              :icon="Delete"
              :disabled="row.status !== SasNptsEmlHeadStatus.DRAFT.name"
              type="danger"
              @click.stop="handleDelete(row)"
            >
              删除
            </el-button>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <sas-npts-eml-edit v-if="id" :id="id" @back="backToList"/>

  <factory-select-window v-model="factorySelectVisible" @change="handleFactorySelected"/>
</template>

<script lang="ts" setup>
import {onMounted, ref} from 'vue';
import {Delete, Plus, RefreshLeft, Search} from "@element-plus/icons-vue";
import sasNptsEmlApi from '@/application/api/sasNptsEmlApi.ts';
import type {SasNptsEmlHeadDto} from '@/application/model/dto/SasNptsEmlHeadDto.ts';
import type {SasNptsEmlQuery} from '@/application/model/query/SasNptsEmlQuery.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import {useOpenById} from '@/framework/util/useOpenById.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import SasNptsEmlEdit from '@/application/view/domain/customs/SasNptsEmlEdit.vue';
import Notifier from '@/framework/util/Notifier.ts';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import SasNptsEmlHeadStatus from '@/application/model/enums/SasNptsEmlHeadStatus.ts';
import FactorySelectWindow from '@/application/view/support/select/FactorySelectWindow.vue';
import type {FactoryDto} from '@/application/model/dto/FactoryDto.ts';

const grid = useDataGrid<SasNptsEmlHeadDto>();
const gridParams = useDataGridParams<SasNptsEmlQuery>({});
const {id, backToList, openById, onBackToList} = useOpenById();
const factorySelectVisible = ref(false);

const query = async (reset = false) => {
  if (reset) gridParams.reset();
  grid.startLoading();
  try {
    const result = await sasNptsEmlApi.query(gridParams.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const openFactorySelect = () => {
  factorySelectVisible.value = true;
};

const handleDelete = async (row: SasNptsEmlHeadDto) => {
  if (row.id == null) return;
  if (row.status !== SasNptsEmlHeadStatus.DRAFT.name) {
    Notifier.messageWarning('仅草稿状态的手册可删除');
    return;
  }
  await Notifier.messageConfirm('确认删除该加贸手册吗？删除后表体数据一并清除。');
  try {
    await sasNptsEmlApi.delete(row.id);
    Notifier.messageSuccess('删除成功');
    await query();
  } catch (err) {
    Notifier.messageError((err as Error).message || '删除失败');
  }
};

const handleFactorySelected = async (factory: FactoryDto | null) => {
  if (!factory || !factory.id) return;
  try {
    await Notifier.messageConfirm(`确认以加工厂【${factory.shortName || factory.name}】创建加贸手册吗？`);
  } catch {
    // 取消
    return;
  }
  try {
    const dto = await sasNptsEmlApi.createByFactory(factory.id);
    if (dto?.id != null) {
      openById(dto.id);
    } else {
      await query();
    }
  } catch (err) {
    Notifier.messageError((err as Error).message || '创建加贸手册失败');
  }
};

onBackToList(() => query());
onMounted(query);
</script>
