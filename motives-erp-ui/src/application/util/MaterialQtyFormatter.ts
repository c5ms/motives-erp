import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import utils from '@/framework/util/Utils.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';

/**
 * 格式化双单位数量显示
 * @param qty 数量值
 * @param material 物料信息
 * @param isBaseUnit true=基本单位数量, false=采购单位数量
 * @returns 格式化后的双单位显示字符串，如 "1500 码 (4500 米)"
 */
export function formatDualUnitQty(
  qty?: number | null,
  material?: Partial<MaterialDto>,
  isBaseUnit: boolean = true
): string {
  if (qty == null) return '—';
  if (qty === 0) return '0';
  
  const baseUnitCode = material?.baseUnit || '';
  const purchaseUnitCode = material?.purchaseUnit || '';
  const conversionRate = material?.conversionRate || 1;
  
  const baseUnit = BizDictionary.MaterialUnit.findLabel(baseUnitCode) || baseUnitCode;
  const purchaseUnit = BizDictionary.MaterialUnit.findLabel(purchaseUnitCode) || purchaseUnitCode;
  
  if (conversionRate === 1 || !purchaseUnitCode || baseUnitCode === purchaseUnitCode) {
    const qtyStr = utils.formatter.number(qty, { digits: 2 });
    return `${qtyStr} ${baseUnit}`;
  }
  
  // 计算双单位数量
  let baseQty: number, purchaseQty: number;
  if (isBaseUnit) {
    // 输入是基本单位数量，需要转换为采购单位
    baseQty = qty;
    purchaseQty = qty / conversionRate;
  } else {
    // 输入是采购单位数量，需要转换为基本单位
    purchaseQty = qty;
    baseQty = qty * conversionRate;
  }
  
  const purchaseQtyStr = utils.formatter.number(purchaseQty, { digits: 2 });
  const baseQtyStr = utils.formatter.number(baseQty, { digits: 2 });
  
  // 展示格式：采购单位优先，附带基本单位
  return `${purchaseQtyStr} ${purchaseUnit} (${baseQtyStr} ${baseUnit})`;
}

/**
 * 格式化双单位数量显示（简化版，只显示数量和单位）
 * @param qty 数量值
 * @param material 物料信息
 * @param isBaseUnit true=基本单位数量, false=采购单位数量
 * @returns 格式化后的字符串，如 "1500 码"
 */
export function formatQtyWithUnit(
  qty?: number | null,
  material?: Partial<MaterialDto>,
  isBaseUnit: boolean = true
): string {
  if (qty == null) return '—';
  if (qty === 0) return '0';
  
  const baseUnitCode = material?.baseUnit || '';
  const purchaseUnitCode = material?.purchaseUnit || '';
  const conversionRate = material?.conversionRate || 1;
  
  const baseUnit = BizDictionary.MaterialUnit.findLabel(baseUnitCode) || baseUnitCode;
  const purchaseUnit = BizDictionary.MaterialUnit.findLabel(purchaseUnitCode) || purchaseUnitCode;
  
  if (conversionRate === 1 || !purchaseUnitCode || baseUnitCode === purchaseUnitCode) {
    const qtyStr = utils.formatter.number(qty, { digits: 2 });
    return `${qtyStr} ${baseUnit}`;
  }
  
  // 计算数量
  let displayQty: number, displayUnit: string;
  if (isBaseUnit) {
    // 基本单位数量 → 显示采购单位
    displayQty = qty / conversionRate;
    displayUnit = purchaseUnit;
  } else {
    // 采购单位数量 → 显示采购单位
    displayQty = qty;
    displayUnit = purchaseUnit;
  }
  
  const qtyStr = utils.formatter.number(displayQty, { digits: 2 });
  return `${qtyStr} ${displayUnit}`;
}