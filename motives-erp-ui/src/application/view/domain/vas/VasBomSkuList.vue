<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import { Check, Close, Refresh } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import type { VasBomDto } from '@/application/model/dto/VasBomDto';
import type { VasBomItemStatus, VasBomSkuDto } from '@/application/model/dto/VasBomSkuDto';
import type { VasBomItemDto } from '@/application/model/dto/VasBomItemDto';
import type { MaterialDto } from '@/application/model/dto/MaterialDto';
import vasBomApi from '@/application/api/vasBomApi';
import Notifier from '@/framework/util/Notifier';
import { useLoading } from '@/framework/util/UseLoading';
import MaterialSelectWindow from '@/application/view/support/select/MaterialSelectWindow.vue';
import RichCellEditor from '@/application/view/common/RichCellEditor.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SysDictionary from '@/application/dictionary/SysDictionary';
import BizDictionary from '@/application/dictionary/BizDictionary';
import AppTag from '@/framework/component/AppTag.vue';

const props = defineProps<{ vasBom: VasBomDto }>();
const emit = defineEmits<{ saved: [vasBom: VasBomDto] }>();

const loading = useLoading();
const skus = ref<VasBomSkuDto[]>([]);
const showMaterialSelect = ref(false);
const currentSku = ref<VasBomSkuDto | null>(null);
const editingItemId = ref<number | null>(null);
const editingData = ref<{ materialId?: number; purpose: string; quantity: number; remark: string }>({
  purpose: '',
  quantity: 1,
  remark: ''
});

const syncItemsToSkus = (vasBom: VasBomDto) => {
  if (!vasBom.items) return;

  const itemsBySkuCode: Record<string, VasBomItemDto[]> = {};
  for (const item of vasBom.items) {
    if (item.skuCode) {
      if (!itemsBySkuCode[item.skuCode]) itemsBySkuCode[item.skuCode] = [];
      itemsBySkuCode[item.skuCode].push(item);
    }
  }

  for (const sku of skus.value) {
    const items = itemsBySkuCode[sku.code!];
    if (items) {
      sku.configuredMaterials = items.map(item => ({
        vasBomItemId: item.id,
        materialId: item.materialId,
        material: item.material as MaterialDto,
        status: item.status,
        purpose: item.purpose,
        quantity: item.quantity,
        isPurchased: item.isPurchased,
        remark: item.remark
      }));
    } else {
      sku.configuredMaterials = [];
    }
  }
};

interface TreeNode {
  id: string;
  code?: string;
  po?: string;
  garmentColor?: string;
  garmentSize?: string;
  totalQuantity?: number;
  materialCount?: number;
  isSku: boolean;
  material?: MaterialDto;
  status?: VasBomItemStatus;
  purpose?: string;
  quantity?: number;
  remark?: string;
  isPurchased?: boolean;
  vasBomItemId?: number;
  isEditing?: boolean;
}

const canConfirm = (material?: MaterialDto, status?: VasBomItemStatus) => {
  return material && status !== 'CONFIRMED';
};

const canRevoke = (status?: VasBomItemStatus, isPurchased?: boolean) => {
  return status === 'CONFIRMED' && !isPurchased;
};

const canModify = (status?: VasBomItemStatus, isPurchased?: boolean) => {
  return !isPurchased && status !== 'CONFIRMED';
};

const canDelete = (status?: VasBomItemStatus, isPurchased?: boolean) => {
  return !isPurchased && status !== 'CONFIRMED';
};

const formatNumber = (num: number | undefined) => {
  if (num === undefined || num === null) return '';
  return num.toLocaleString('zh-CN');
};

const getRowClassName = ({ row }: { row: TreeNode }) => {
  if (row.isSku) return 'sku-row bg-sky-50';
  return '';
};

const treeData = computed<TreeNode[]>(() => {
  return skus.value.map(sku => {
    const skuNode: TreeNode = {
      id: sku.code!,
      code: sku.code,
      po: sku.po,
      garmentColor: sku.garmentColor,
      garmentSize: sku.garmentSize,
      totalQuantity: sku.totalQuantity,
      materialCount: sku.configuredMaterials?.length || 0,
      isSku: true
    };

    if (sku.configuredMaterials && sku.configuredMaterials.length > 0) {
      const materialNodes: TreeNode[] = sku.configuredMaterials.map(m => ({
        id: `item-${m.vasBomItemId}`,
        material: m.material,
        status: m.status,
        purpose: m.purpose,
        quantity: m.quantity,
        remark: m.remark,
        isPurchased: m.isPurchased,
        vasBomItemId: m.vasBomItemId,
        isSku: false,
        isEditing: editingItemId.value === m.vasBomItemId
      }));
      return { ...skuNode, children: materialNodes };
    }

    return skuNode;
  });
});

const loadSkus = async () => {
  try {
    loading.startLoading();
    skus.value = await vasBomApi.listSkus(props.vasBom.id!);
  } finally {
    loading.finishLoading();
  }
};

const handleAddMaterial = (sku: VasBomSkuDto) => {
  currentSku.value = sku;
  editingItemId.value = null;
  editingData.value = { purpose: '', quantity: sku.totalQuantity || 1, remark: '' };
  showMaterialSelect.value = true;
};

const handleMaterialSelected = async (material: MaterialDto | null) => {
  if (!material) return;
  try {
    loading.startLoading();
    const updated = await vasBomApi.addItem({
      vasBomId: props.vasBom.id!,
      skuCode: currentSku.value!.code!,
      materialId: material.id!,
      purpose: editingData.value.purpose,
      quantity: editingData.value.quantity
    });
    Notifier.messageSuccess('已添加');
    showMaterialSelect.value = false;
    syncItemsToSkus(updated);
    emit('saved', updated);
  } finally {
    loading.finishLoading();
  }
};

const handleStartEdit = (node: TreeNode) => {
  editingItemId.value = node.vasBomItemId!;
  editingData.value = {
    materialId: node.material?.id,
    purpose: node.purpose || '',
    quantity: node.quantity || 0,
    remark: node.remark || ''
  };
};

const handleCancelEdit = () => {
  editingItemId.value = null;
};

const handleSaveEdit = async (node: TreeNode) => {
  try {
    loading.startLoading();
    const updated = await vasBomApi.updateItem({
      id: node.vasBomItemId!,
      materialId: editingData.value.materialId,
      purpose: editingData.value.purpose,
      quantity: editingData.value.quantity,
      remark: editingData.value.remark
    });
    Notifier.messageSuccess('已保存');
    editingItemId.value = null;
    syncItemsToSkus(updated);
    emit('saved', updated);
  } finally {
    loading.finishLoading();
  }
};

const handleConfirmItem = async (node: TreeNode) => {
  await Notifier.messageConfirm('确认该物料配置？确认后将参与物料需求计算。');
  try {
    loading.startLoading();
    const updated = await vasBomApi.confirmItem(props.vasBom.id!, node.vasBomItemId!);
    Notifier.messageSuccess('已确认');
    syncItemsToSkus(updated);
    emit('saved', updated);
  } finally {
    loading.finishLoading();
  }
};

const handleRevokeItem = async (node: TreeNode) => {
  await Notifier.messageConfirm('撤销该物料配置？撤销后将不再参与物料需求计算。');
  try {
    loading.startLoading();
    const updated = await vasBomApi.revokeItem(props.vasBom.id!, node.vasBomItemId!);
    Notifier.messageSuccess('已撤销');
    syncItemsToSkus(updated);
    emit('saved', updated);
  } finally {
    loading.finishLoading();
  }
};

const handleRemoveMaterial = async (node: TreeNode) => {
  await Notifier.messageConfirm('确定删除该物料配置？');
  try {
    loading.startLoading();
    const updated = await vasBomApi.removeItem(props.vasBom.id!, node.vasBomItemId!);
    Notifier.messageSuccess('已删除');
    syncItemsToSkus(updated);
    emit('saved', updated);
  } finally {
    loading.finishLoading();
  }
};

const handleClearSku = async (sku: VasBomSkuDto) => {
  await Notifier.messageConfirm(`确定清空SKU ${sku.code} 的所有物料配置吗？`);
  try {
    loading.startLoading();
    const updated = await vasBomApi.clearSku(props.vasBom.id!, sku.code!);
    Notifier.messageSuccess('已清空');
    syncItemsToSkus(updated);
    emit('saved', updated);
  } finally {
    loading.finishLoading();
  }
};

watch(() => props.vasBom.version, loadSkus, { immediate: true });
</script>

<template>
  <app-panel title="物料配置">
    <template #buttons>
      <el-button :icon="Refresh" :loading="loading.isLoading" size="small" @click="loadSkus">刷新</el-button>
    </template>

    <el-table v-loading="loading.isLoading"
              :data="treeData"
              :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
              row-key="id"
              :row-class-name="getRowClassName"
              border
              default-expand-all
              empty-text="请先添加订单并配置SKU维度">
      <el-table-column label="SKU编码">
        <template #default="{row}">
          <span v-if="row.isSku" class="font-semibold">{{ row.code }}</span>
        </template>
      </el-table-column>

      <!--      <el-table-column label="成衣颜色" width="80">
              <template #default="{row}">
                <span v-if="row.isSku">{{ row.garmentColor }}</span>
              </template>
            </el-table-column>

            <el-table-column label="成衣尺码" width="80">
              <template #default="{row}">
                <span v-if="row.isSku">{{ row.garmentSize }}</span>
              </template>
            </el-table-column>-->

      <el-table-column label="用途" width="100">
        <template #default="{row}">
          <rich-cell-editor
            v-if="!row.isSku && row.isEditing"
            v-model="editingData.purpose"
            :is-editing="true"
            type="text"
          />
          <span v-else-if="!row.isSku" class="cursor-pointer" @dblclick="handleStartEdit(row)">{{ row.purpose }}</span>
        </template>
      </el-table-column>

      <el-table-column label="物料ID" width="70" align="right">
        <template #default="{row}">
          <span v-if="!row.isSku">{{ row.material?.id }}</span>
        </template>
      </el-table-column>

      <el-table-column label="供应商品号" width="100">
        <template #default="{row}">
          <span v-if="!row.isSku">{{ row.material?.supplierArticle }}</span>
        </template>
      </el-table-column>

      <el-table-column label="物料颜色" width="80">
        <template #default="{row}">
          <span v-if="!row.isSku">{{ row.material?.color }}</span>
        </template>
      </el-table-column>

      <el-table-column label="品名" width="120">
        <template #default="{row}">
          <span v-if="!row.isSku">{{ row.material?.invoiceName }}</span>
        </template>
      </el-table-column>

      <el-table-column label="规格" width="80">
        <template #default="{row}">
          <span v-if="!row.isSku">{{ row.material?.specification }}</span>
        </template>
      </el-table-column>

      <el-table-column label="成分" width="100">
        <template #default="{row}">
          <span v-if="!row.isSku">{{ row.material?.composition }}</span>
        </template>
      </el-table-column>

      <el-table-column label="价格" width="90">
        <template #default="{row}">
          <span v-if="!row.isSku && row.material">
            {{ row.material.price }} {{ BizDictionary.Currency.findLabel(row.material.purchaseCurrency) }}
          </span>
        </template>
      </el-table-column>


      <el-table-column align="right" label="数量" width="100">
        <template #default="{row}">
          <span v-if="row.isSku" class="text-blue-600 font-semibold">{{ formatNumber(row.totalQuantity) }}</span>
          <rich-cell-editor
            v-else-if="row.isEditing"
            v-model="editingData.quantity"
            :is-editing="true"
            type="number"
            :precision="0"
          />
          <span v-else-if="!row.isSku" class="cursor-pointer font-semibold" @dblclick="handleStartEdit(row)">{{ formatNumber(row.quantity) }}</span>
        </template>
      </el-table-column>

      <el-table-column label="确认状态" width="80">
        <template #default="{row}">
          <app-dict-render v-if="!row.isSku" :dictionary="SysDictionary.VasBomItemStatus" :value="row.status" />
        </template>
      </el-table-column>

      <el-table-column label="采购状态" width="70">
        <template #default="{row}">
          <app-tag v-if="!row.isSku" :type="row.isPurchased ? 'success' : 'info'" size="small">
            {{ row.isPurchased ? '已采购' : '待采购' }}
          </app-tag>
        </template>
      </el-table-column>

      <el-table-column label="备注" min-width="80">
        <template #default="{row}">
          <rich-cell-editor
            v-if="!row.isSku && row.isEditing"
            v-model="editingData.remark"
            :is-editing="true"
            type="text"
          />
          <span v-else-if="!row.isSku" class="cursor-pointer" @dblclick="handleStartEdit(row)">{{ row.remark }}</span>
        </template>
      </el-table-column>

      <el-table-column v-if="vasBom.$action?.addItem" label="操作" width="150" fixed="right">
        <template #default="{row}">
          <template v-if="row.isSku">
            <el-button-group size="small">
              <el-button type="primary" @click="handleAddMaterial(skus.find(s => s.code === row.code)!)">添加</el-button>
              <el-button :disabled="row.materialCount === 0" type="danger" @click="handleClearSku(skus.find(s => s.code === row.code)!)">清空</el-button>
            </el-button-group>
          </template>
          <template v-else-if="row.isEditing">
            <el-button-group size="small">
              <el-button type="primary" @click="handleSaveEdit(row)">
                <el-icon>
                  <Check />
                </el-icon>
                保存
              </el-button>
              <el-button @click="handleCancelEdit">
                <el-icon>
                  <Close />
                </el-icon>
                取消
              </el-button>
            </el-button-group>
          </template>
          <template v-else>
            <el-button-group size="small">
              <el-button v-if="canConfirm(row.material, row.status)" type="success" @click="handleConfirmItem(row)">确认</el-button>
              <el-button v-if="canRevoke(row.status, row.isPurchased)" type="warning" @click="handleRevokeItem(row)">撤销</el-button>
              <el-button :disabled="!canModify(row.status, row.isPurchased)" type="primary" @click="handleStartEdit(row)">编辑</el-button>
              <el-button :disabled="!canDelete(row.status, row.isPurchased)" type="danger" @click="handleRemoveMaterial(row)">删除</el-button>
            </el-button-group>
          </template>
        </template>
      </el-table-column>
    </el-table>

    <material-select-window
      v-model="showMaterialSelect"
      @change="handleMaterialSelected"
    />
  </app-panel>
</template>
