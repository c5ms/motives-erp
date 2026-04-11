<script setup lang="ts">
import { onMounted, ref, useTemplateRef } from 'vue'
import { Plus, Delete, Search, RefreshLeft, CircleCheck, VideoPlay, CircleClose, Finished } from '@element-plus/icons-vue'
import type { FormInstance } from 'element-plus'
import AppPage from '@/framework/layout/AppPage.vue'
import AppGridView from '@/framework/component/AppGridView.vue'
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue'
import AppEditorView from '@/framework/component/AppEditorView.vue'
import AppGridParam from '@/framework/component/AppGridParam.vue'
import AppDictSelect from '@/framework/component/AppDictSelect.vue'
import useDataGrid from '@/framework/util/useDataGrid'
import useDataGridParams from '@/framework/util/useDataGridParams'
import useDataEditor from '@/framework/util/useDataEditor'
import Notifier from '@/framework/util/Notifier'
import appGridFormatter from '@/framework/component/AppGridFormatter'
import SysDictionary from '@/application/dictionary/SysDictionary'
import MaterialTestType from '@/application/model/enums/MaterialTestType'
import MaterialTestRequestStatus from '@/application/model/enums/MaterialTestRequestStatus'
import materialTestRequestApi from '@/application/api/materialTestRequestApi'
import type { MaterialTestRequestDto } from '@/application/model/dto/MaterialTestRequestDto'
import type { MaterialTestRequestQuery } from '@/application/model/query/MaterialTestRequestQuery'
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue'
import BulkOrderSelect from '@/application/view/support/select/BulkOrderSelect.vue'
import MaterialSelectV2 from '@/application/view/support/select/MaterialSelectV2.vue'
import ThirdCompanySelect from '@/application/view/support/select/ThirdCompanySelect.vue'

const formRef = useTemplateRef<FormInstance>('formRef')
const grid = useDataGrid<MaterialTestRequestDto>()
const editor = useDataEditor<MaterialTestRequestDto>()
const params = useDataGridParams<MaterialTestRequestQuery>({})

const query = async (reset = false) => {
  try {
    reset && params.reset()
    grid.startLoading()
    const result = await materialTestRequestApi.query(params.query, grid.pagination)
    grid.updatePage(result)
  } finally {
    grid.finishLoading()
  }
}

const handleCreate = () => {
  editor.edit({ status: MaterialTestRequestStatus.DRAFT.name, isUrgent: false })
}

const handleEdit = async (row: MaterialTestRequestDto) => {
  editor.open()
  try {
    const detail = await materialTestRequestApi.getById(row.id!)
    editor.edit(detail)
  } catch (error) {
    editor.close()
  }
}

const save = async () => {
  await formRef.value?.validate()
  try {
    editor.startWriting()
    const res = await materialTestRequestApi.save(editor.data!)
    editor.merge(res)
    editor.addSuccess('已保存')
    await query()
  } finally {
    editor.finishWriting()
  }
}

const handleDelete = async (row: MaterialTestRequestDto) => {
  await Notifier.messageConfirm('确定删除？')
  try {
    editor.startWriting()
    await materialTestRequestApi.delete(row.id!)
    await query()
    editor.addWarning('已删除')
    editor.close()
  } finally {
    editor.finishWriting()
  }
}

const handleSubmit = async (row: MaterialTestRequestDto) => {
  await Notifier.messageConfirm('确定提交？')
  try {
    editor.startWriting()
    const res = await materialTestRequestApi.submit(row.id!)
    editor.merge(res)
    editor.addSuccess('已提交')
    await query()
  } finally {
    editor.finishWriting()
  }
}

const handleStart = async (row: MaterialTestRequestDto) => {
  await Notifier.messageConfirm('确定开始测试？')
  try {
    editor.startWriting()
    const res = await materialTestRequestApi.start(row.id!)
    editor.merge(res)
    editor.addSuccess('已开始测试')
    await query()
  } finally {
    editor.finishWriting()
  }
}

const handleRevoke = async (row: MaterialTestRequestDto) => {
  await Notifier.messageConfirm('确定撤销？')
  try {
    editor.startWriting()
    const res = await materialTestRequestApi.revoke(row.id!)
    editor.merge(res)
    editor.addWarning('已撤销')
    await query()
  } finally {
    editor.finishWriting()
  }
}

const completionDialog = ref(false)
const completionForm = ref<{ id: number, reportNo: string, reportDate: string }>({ id: 0, reportNo: '', reportDate: '' })

const handleComplete = (row: MaterialTestRequestDto) => {
  completionForm.value = { id: row.id!, reportNo: '', reportDate: '' }
  completionDialog.value = true
}

const submitCompletion = async () => {
  if (!completionForm.value.reportNo) {
    Notifier.messageError('报告号不能为空')
    return
  }
  if (!completionForm.value.reportDate) {
    Notifier.messageError('报告日期不能为空')
    return
  }
  
  await Notifier.messageConfirm(`确定完成测试？测试项：${grid.rows.find(r => r.id === completionForm.value.id)?.testItem || ''}`)
  
  try {
    editor.startWriting()
    const res = await materialTestRequestApi.complete(
      completionForm.value.id,
      completionForm.value.reportNo,
      completionForm.value.reportDate
    )
    completionDialog.value = false
    editor.merge(res)
    editor.addSuccess('已完成测试')
    await query()
  } finally {
    editor.finishWriting()
  }
}

onMounted(query)
</script>

<template>
  <app-page>
    <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="测试种类">
          <app-dict-select v-model="params.query.testType" :dictionary="SysDictionary.MaterialTestType" placeholder="全部" clearable/>
        </app-grid-param>
        <app-grid-param label="测试类别">
          <app-dict-select v-model="params.query.testCategory" :dictionary="SysDictionary.MaterialTestCategory" placeholder="全部" clearable/>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.MaterialTestRequestStatus" placeholder="全部" clearable/>
        </app-grid-param>
        <app-grid-param label="单据号">
          <el-input v-model="params.query.no" clearable placeholder="输入单据号"/>
        </app-grid-param>
      </template>
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>
      <template #data>
        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="单据号" prop="no" width="150" :formatter="appGridFormatter.link(handleEdit)"/>
          <el-table-column label="测试种类" prop="testType" width="100" :formatter="appGridFormatter.dict(SysDictionary.MaterialTestType)"/>
          <el-table-column label="测试类别" prop="testCategory" width="120" :formatter="appGridFormatter.dict(SysDictionary.MaterialTestCategory)"/>
          <el-table-column label="测试项" prop="testItem" width="150"/>
          <el-table-column label="测试机构" prop="testOrg.shortName" width="150"/>
          <el-table-column label="客户" prop="customer.shortName" width="150"/>
          <el-table-column label="报告号" prop="reportNo" width="120"/>
          <el-table-column label="结算金额" prop="settlementAmount" width="120" align="right" :formatter="appGridFormatter.money()"/>
          <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialTestRequestStatus)"/>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="200">
            <el-button-group>
              <el-button v-if="row.$action?.submit" :icon="CircleCheck" @click="handleSubmit(row)"/>
              <el-button v-if="row.$action?.start" :icon="VideoPlay" @click="handleStart(row)"/>
              <el-button v-if="row.$action?.complete" :icon="Finished" @click="handleComplete(row)"/>
              <el-button v-if="row.$action?.revoke" :icon="CircleClose" @click="handleRevoke(row)"/>
              <el-button :disabled="!row.$action?.delete" :icon="Delete" @click="handleDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
    <app-editor-window :editor="editor" title="物料测试申请" width="1200px">
      <app-editor-view :editor="editor" @save="save">
        <template #buttons>
          <el-button-group>
            <el-button :disabled="editor.data?.id && !editor.data?.$action?.edit" :loading="editor.isLoading" type="primary" @click="save">保存</el-button>
            <el-button v-if="editor.data?.$action?.submit" :loading="editor.isLoading" :icon="CircleCheck" @click="handleSubmit(editor.data!)">提交</el-button>
            <el-button v-if="editor.data?.$action?.start" :loading="editor.isLoading" :icon="VideoPlay" @click="handleStart(editor.data!)">开始测试</el-button>
            <el-button v-if="editor.data?.$action?.complete" :loading="editor.isLoading" :icon="Finished" @click="handleComplete(editor.data!)">完成</el-button>
            <el-button v-if="editor.data?.$action?.revoke" :loading="editor.isLoading" :icon="CircleClose" @click="handleRevoke(editor.data!)">撤销</el-button>
            <el-button v-if="editor.data?.$action?.delete" :loading="editor.isLoading" :icon="Delete" @click="handleDelete(editor.data!)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <div class="px-1">
            <el-form ref="formRef" :model="editor.data" label-width="10em" @submit.prevent>
              <div class="space-y-1">
                <el-divider content-position="left">基本信息</el-divider>
                <div class="grid grid-cols-2">
                  <el-form-item :rules="[{required:true,message:'测试种类必填'}]" label="测试种类" prop="testType">
                    <app-dict-select v-model="editor.data.testType" :dictionary="SysDictionary.MaterialTestType" placeholder="请选择"/>
                  </el-form-item>
                  <el-form-item :rules="[{required:true,message:'测试类别必填'}]" label="测试类别" prop="testCategory">
                    <app-dict-select v-model="editor.data.testCategory" :dictionary="SysDictionary.MaterialTestCategory" placeholder="请选择"/>
                  </el-form-item>
                  <el-form-item :rules="[{required:true,message:'测试性质必填'}]" label="测试性质" prop="testNature">
                    <app-dict-select v-model="editor.data.testNature" :dictionary="SysDictionary.MaterialTestNature" placeholder="请选择"/>
                  </el-form-item>
                  <el-form-item :rules="[{required:true,message:'测试项必填'}]" label="测试项" prop="testItem">
                    <el-input v-model="editor.data.testItem" maxlength="200"/>
                  </el-form-item>
                  <el-form-item label="是否加急" prop="isUrgent">
                    <el-switch v-model="editor.data.isUrgent"/>
                  </el-form-item>
                  <el-form-item :rules="[{required:true,message:'费用承担方必填'}]" label="费用承担方" prop="feeBearer">
                    <app-dict-select v-model="editor.data.feeBearer" :dictionary="SysDictionary.FeeBearer" placeholder="请选择"/>
                  </el-form-item>
<el-form-item label="测试机构" prop="testOrgId">
                     <third-company-select v-model="editor.data.testOrgId" @select="item => editor.data.testOrg=item"/>
                   </el-form-item>
                  <el-form-item label="客户" prop="customerId">
                    <customer-select-v2 v-model="editor.data.customerId" clearable placeholder="请选择客户"/>
                  </el-form-item>
                </div>
                <el-divider content-position="left">关联信息</el-divider>
                <div class="grid grid-cols-2">
                  <el-form-item v-if="editor.data.testType === MaterialTestType.GARMENT.name" :rules="[{required:true,message:'大货订单必填'}]" label="大货订单" prop="bulkOrderId">
                    <bulk-order-select v-model="editor.data.bulkOrderId"/>
                  </el-form-item>
                  <el-form-item v-if="editor.data.testType === MaterialTestType.FABRIC.name || editor.data.testType === MaterialTestType.ACCESSORY.name" :rules="[{required:true,message:'物料必填'}]" label="物料" prop="materialId">
                    <material-select-v2 v-model="editor.data.materialId"/>
                  </el-form-item>
                </div>
                <el-form-item label="备注" prop="remark">
                  <el-input v-model="editor.data.remark" type="textarea" :rows="3" maxlength="500"/>
                </el-form-item>
              </div>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>
    
    <el-dialog v-model="completionDialog" title="完成测试" width="500px">
      <el-form label-width="8em">
        <el-form-item label="报告号" required>
          <el-input v-model="completionForm.reportNo" maxlength="100" placeholder="请输入报告号"/>
        </el-form-item>
        <el-form-item label="报告日期" required>
          <el-date-picker v-model="completionForm.reportDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width: 100%"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="completionDialog = false">取消</el-button>
        <el-button type="primary" @click="submitCompletion">确定</el-button>
      </template>
    </el-dialog>
  </app-page>
</template>
