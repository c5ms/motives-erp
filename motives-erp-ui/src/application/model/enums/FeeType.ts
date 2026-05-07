export default {
  // 运费（财务科目：FREIGHT）
  OCEAN_FREIGHT: { name: 'OCEAN_FREIGHT', label: '海运费', costType: 'FREIGHT' },
  AIR_FREIGHT: { name: 'AIR_FREIGHT', label: '空运费', costType: 'FREIGHT' },
  INTERNATIONAL_LAND_FREIGHT: { name: 'INTERNATIONAL_LAND_FREIGHT', label: '国际陆运费', costType: 'FREIGHT' },
  CONTAINER_MODIFICATION_FEE: { name: 'CONTAINER_MODIFICATION_FEE', label: '改箱费', costType: 'FREIGHT' },

  // 起运港费用（财务科目：ORIGIN_PORT_FEE）
  ORIGIN_PORT_MISC_FEE: { name: 'ORIGIN_PORT_MISC_FEE', label: '起运港杂费', costType: 'ORIGIN_PORT_FEE' },
  CUSTOMS_CLEARANCE_FEE: { name: 'CUSTOMS_CLEARANCE_FEE', label: '报关费', costType: 'ORIGIN_PORT_FEE' },
  INSURANCE_FEE: { name: 'INSURANCE_FEE', label: '保险费', costType: 'ORIGIN_PORT_FEE' },
  YARD_LOADING_FEE: { name: 'YARD_LOADING_FEE', label: '场地装箱费', costType: 'ORIGIN_PORT_FEE' },
  INLAND_TRUCKING_FEE: { name: 'INLAND_TRUCKING_FEE', label: '内陆拖车费', costType: 'ORIGIN_PORT_FEE' },
  ABNORMAL_FEE: { name: 'ABNORMAL_FEE', label: '非正常费用', costType: 'ORIGIN_PORT_FEE' },
  OTHER_MISC_FEE: { name: 'OTHER_MISC_FEE', label: '其它杂费', costType: 'ORIGIN_PORT_FEE' },

  // 目的港费用（财务科目：DEST_PORT_FEE）
  DEMURRAGE_FEE: { name: 'DEMURRAGE_FEE', label: '滞箱费', costType: 'DEST_PORT_FEE' },
  DEST_STORAGE_FEE: { name: 'DEST_STORAGE_FEE', label: '目的港堆存费', costType: 'DEST_PORT_FEE' },
  DEST_PORT_MISC_FEE: { name: 'DEST_PORT_MISC_FEE', label: '目的港费用', costType: 'DEST_PORT_FEE' },
  CHASSIS_FEE: { name: 'CHASSIS_FEE', label: '底盘费', costType: 'DEST_PORT_FEE' },

  // 其他费用（财务科目：OTHER）
  INSPECTION_FEE: { name: 'INSPECTION_FEE', label: '检品费', costType: 'OTHER' },
  EXPRESS_FEE: { name: 'EXPRESS_FEE', label: '快递费', costType: 'OTHER' },
  OTHER: { name: 'OTHER', label: '其他费用', costType: 'OTHER' },

  // 采购检测费用（财务科目：OTHER）
  GARMENT_TESTING_FEE: { name: 'GARMENT_TESTING_FEE', label: '成衣检测费', costType: 'OTHER' },
  FABRIC_TESTING_FEE: { name: 'FABRIC_TESTING_FEE', label: '面料检测费', costType: 'OTHER' },
  ACCESSORY_TESTING_FEE: { name: 'ACCESSORY_TESTING_FEE', label: '辅料检测费', costType: 'OTHER' },
};