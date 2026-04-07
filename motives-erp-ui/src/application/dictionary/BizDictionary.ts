import {Dictionary} from "@/framework/util/Dictionary.ts";

/** 物料库存列表筛选用（普通物料 / 余料物料） */
const BizDictionary = {
  MaterialStockType: Dictionary.fromEntries([
    { code: 'NORMAL_MATERIAL', label: '普通物料', type: 'success' },
    { code: 'LEFTOVER_MATERIAL', label: '余料物料', type: 'warning' },
  ]),
  Incoterms: Dictionary.fromSchema({
    code: 'Incoterms',
    label: '贸易术语',
    extension: [],
  }),
  Country: Dictionary.fromSchema({
    code: 'Country',
    label: '国家',
    extension: [],
  }),
  MaterialUnit: Dictionary.fromSchema({
    code: 'MaterialUnit',
    label: '物料单位',
    extension: [],
  }),
  PaymentMethod: Dictionary.fromSchema({
    code: 'PaymentMethod',
    label: '支付方式',
    extension: [],
  }),
  Currency: Dictionary.fromSchema({
    code: 'Currency',
    label: '币种',
    extension: [],
  }),
  GarmentUnit: Dictionary.fromSchema({
    code: 'GarmentUnit',
    label: '成衣单位',
    extension: [],
  }),
  FeeType: Dictionary.fromSchema({
    code: 'FeeType',
    label: '费用类型',
    extension: [],
  }),
  SupplierNature: Dictionary.fromSchema({
    code: 'SupplierNature',
    label: '供应商性质',
    extension: [],
  }),
  Port: Dictionary.fromSchema({
    code: 'Port',
    label: '口岸',
    extension: [],
  }),
  SampleType: Dictionary.fromSchema({
    code: 'SampleType',
    label: '样品类型',
    extension: [],
  }),
}

export default BizDictionary;
