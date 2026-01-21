import {Dictionary} from "@/framework/util/Dictionary.ts";

const BizDictionary = {
  FabricType: Dictionary.fromSchema({
    code: 'FabricType',
    label: '面料类型',
    extension: []
  }),
  AccessoryType: Dictionary.fromSchema({
    code: 'AccessoryType',
    label: '辅料类型',
    extension: []
  }),
  Incoterms: Dictionary.fromSchema({
    code: 'Incoterms',
    label: '国际贸易术语',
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
  })
}

export default BizDictionary;
