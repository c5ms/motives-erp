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
    label: '成交方式',
    extension: [],
  }),
  Country: Dictionary.fromSchema({
    code: 'Country',
    label: '所属国家',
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
  })
}

export default BizDictionary;
