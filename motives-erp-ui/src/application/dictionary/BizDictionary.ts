import { Dictionary } from '@/framework/util/Dictionary.ts';
import MaterialCategory from '@/application/model/enums/MaterialCategory.ts';
import ShipmentResponsibility from '@/application/model/enums/ShipmentResponsibility.ts';
import CustomsResponsibility from '@/application/model/enums/CustomsResponsibility.ts';

const BizDictionary = {
  MaterialCategory: Dictionary.fromObject(MaterialCategory),
  ShipmentResponsibility: Dictionary.fromObject(ShipmentResponsibility),
  CustomsResponsibility: Dictionary.fromObject(CustomsResponsibility),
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
  Customs: Dictionary.fromSchema({
    code: 'Customs',
    label: '关别',
    extension: [],
  }),
  SampleType: Dictionary.fromSchema({
    code: 'SampleType',
    label: '样品类型',
    extension: [],
  }),
};

export default BizDictionary;