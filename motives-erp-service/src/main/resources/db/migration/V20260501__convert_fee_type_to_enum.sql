-- 规则：历史 FeeType 数据映射到新的 FeeType enum
-- 说明：系统未上线，历史数据为测试数据，明确映射历史值

-- 规则：运费映射
UPDATE other_fee SET fee_type = 'OCEAN_FREIGHT' WHERE fee_type IN ('海运费', '海运', 'OCEAN_FREIGHT');
UPDATE other_fee SET fee_type = 'AIR_FREIGHT' WHERE fee_type IN ('空运费', '空运', 'AIR_FREIGHT');
UPDATE other_fee SET fee_type = 'INTERNATIONAL_LAND_FREIGHT' WHERE fee_type IN ('国际陆运费', '陆运', 'INTERNATIONAL_LAND_FREIGHT');
UPDATE other_fee SET fee_type = 'CONTAINER_MODIFICATION_FEE' WHERE fee_type IN ('改箱费', '改箱', 'CONTAINER_MODIFICATION_FEE');

-- 规则：起运港费用映射
UPDATE other_fee SET fee_type = 'ORIGIN_PORT_MISC_FEE' WHERE fee_type IN ('起运港杂费', '启运港杂费', '起运港费用', '启运港费用', '港杂费', 'ORIGIN_PORT_MISC_FEE');
UPDATE other_fee SET fee_type = 'CUSTOMS_CLEARANCE_FEE' WHERE fee_type IN ('报关费', '报关', 'CUSTOMS', 'CUSTOMS_CLEARANCE_FEE');
UPDATE other_fee SET fee_type = 'INSURANCE_FEE' WHERE fee_type IN ('保险费', '保险', 'INSURANCE_FEE');
UPDATE other_fee SET fee_type = 'YARD_LOADING_FEE' WHERE fee_type IN ('场地装箱费', '装箱费', 'YARD_LOADING_FEE');
UPDATE other_fee SET fee_type = 'INLAND_TRUCKING_FEE' WHERE fee_type IN ('内陆拖车费', '拖车费', 'INLAND_TRUCKING_FEE');
UPDATE other_fee SET fee_type = 'ABNORMAL_FEE' WHERE fee_type IN ('非正常费用', '非正常', 'ABNORMAL_FEE');
UPDATE other_fee SET fee_type = 'OTHER_MISC_FEE' WHERE fee_type IN ('其它杂费', '其他杂费', 'OTHER_MISC_FEE');

-- 规则：目的港费用映射
UPDATE other_fee SET fee_type = 'DEMURRAGE_FEE' WHERE fee_type IN ('滞箱费', '滞箱', 'DEMURRAGE_FEE');
UPDATE other_fee SET fee_type = 'DEST_STORAGE_FEE' WHERE fee_type IN ('目的港堆存费', '堆存费', 'DEST_STORAGE_FEE');
UPDATE other_fee SET fee_type = 'DEST_PORT_MISC_FEE' WHERE fee_type IN ('目的港费用', '目的港杂费', 'DEST_PORT_MISC_FEE');
UPDATE other_fee SET fee_type = 'CHASSIS_FEE' WHERE fee_type IN ('底盘费', '底盘', 'CHASSIS_FEE');

-- 规则：其他费用映射
UPDATE other_fee SET fee_type = 'INSPECTION_FEE' WHERE fee_type IN ('检品费', '检品', 'INSPECTION');
UPDATE other_fee SET fee_type = 'TESTING_FEE' WHERE fee_type IN ('测试费', '测试', 'TESTING');
UPDATE other_fee SET fee_type = 'EXPRESS_FEE' WHERE fee_type IN ('快递费', '快递', 'EXPRESS', 'EXPRESS_FEE');

-- 规则：其他类费用映射（兜底逻辑）
UPDATE other_fee SET fee_type = 'OTHER' WHERE fee_type IS NOT NULL 
  AND fee_type NOT IN (
    'OCEAN_FREIGHT', 'AIR_FREIGHT', 'INTERNATIONAL_LAND_FREIGHT', 'CONTAINER_MODIFICATION_FEE',
    'ORIGIN_PORT_MISC_FEE', 'CUSTOMS_CLEARANCE_FEE', 'INSURANCE_FEE', 'YARD_LOADING_FEE', 'INLAND_TRUCKING_FEE', 'ABNORMAL_FEE', 'OTHER_MISC_FEE',
    'DEMURRAGE_FEE', 'DEST_STORAGE_FEE', 'DEST_PORT_MISC_FEE', 'CHASSIS_FEE',
    'INSPECTION_FEE', 'TESTING_FEE', 'EXPRESS_FEE'
  );

-- 规则：历史 FeeType 数据映射到新的 FeeType enum（delivery_booking_fee 表）
UPDATE delivery_booking_fee SET fee_type = 'OCEAN_FREIGHT' WHERE fee_type IN ('海运费', '海运', 'OCEAN_FREIGHT');
UPDATE delivery_booking_fee SET fee_type = 'AIR_FREIGHT' WHERE fee_type IN ('空运费', '空运', 'AIR_FREIGHT');
UPDATE delivery_booking_fee SET fee_type = 'INTERNATIONAL_LAND_FREIGHT' WHERE fee_type IN ('国际陆运费', '陆运', 'INTERNATIONAL_LAND_FREIGHT');
UPDATE delivery_booking_fee SET fee_type = 'CONTAINER_MODIFICATION_FEE' WHERE fee_type IN ('改箱费', '改箱', 'CONTAINER_MODIFICATION_FEE');
UPDATE delivery_booking_fee SET fee_type = 'ORIGIN_PORT_MISC_FEE' WHERE fee_type IN ('起运港杂费', '启运港杂费', '起运港费用', '启运港费用', '港杂费', 'ORIGIN_PORT_MISC_FEE');
UPDATE delivery_booking_fee SET fee_type = 'CUSTOMS_CLEARANCE_FEE' WHERE fee_type IN ('报关费', '报关', 'CUSTOMS', 'CUSTOMS_CLEARANCE_FEE');
UPDATE delivery_booking_fee SET fee_type = 'INSURANCE_FEE' WHERE fee_type IN ('保险费', '保险', 'INSURANCE_FEE');
UPDATE delivery_booking_fee SET fee_type = 'YARD_LOADING_FEE' WHERE fee_type IN ('场地装箱费', '装箱费', 'YARD_LOADING_FEE');
UPDATE delivery_booking_fee SET fee_type = 'INLAND_TRUCKING_FEE' WHERE fee_type IN ('内陆拖车费', '拖车费', 'INLAND_TRUCKING_FEE');
UPDATE delivery_booking_fee SET fee_type = 'ABNORMAL_FEE' WHERE fee_type IN ('非正常费用', '非正常', 'ABNORMAL_FEE');
UPDATE delivery_booking_fee SET fee_type = 'OTHER_MISC_FEE' WHERE fee_type IN ('其它杂费', '其他杂费', 'OTHER_MISC_FEE');
UPDATE delivery_booking_fee SET fee_type = 'DEMURRAGE_FEE' WHERE fee_type IN ('滞箱费', '滞箱', 'DEMURRAGE_FEE');
UPDATE delivery_booking_fee SET fee_type = 'DEST_STORAGE_FEE' WHERE fee_type IN ('目的港堆存费', '堆存费', 'DEST_STORAGE_FEE');
UPDATE delivery_booking_fee SET fee_type = 'DEST_PORT_MISC_FEE' WHERE fee_type IN ('目的港费用', '目的港杂费', 'DEST_PORT_MISC_FEE');
UPDATE delivery_booking_fee SET fee_type = 'CHASSIS_FEE' WHERE fee_type IN ('底盘费', '底盘', 'CHASSIS_FEE');
UPDATE delivery_booking_fee SET fee_type = 'INSPECTION_FEE' WHERE fee_type IN ('检品费', '检品', 'INSPECTION');
UPDATE delivery_booking_fee SET fee_type = 'TESTING_FEE' WHERE fee_type IN ('测试费', '测试', 'TESTING');
UPDATE delivery_booking_fee SET fee_type = 'EXPRESS_FEE' WHERE fee_type IN ('快递费', '快递', 'EXPRESS', 'EXPRESS_FEE');
UPDATE delivery_booking_fee SET fee_type = 'OTHER' WHERE fee_type IS NOT NULL 
  AND fee_type NOT IN (
    'OCEAN_FREIGHT', 'AIR_FREIGHT', 'INTERNATIONAL_LAND_FREIGHT', 'CONTAINER_MODIFICATION_FEE',
    'ORIGIN_PORT_MISC_FEE', 'CUSTOMS_CLEARANCE_FEE', 'INSURANCE_FEE', 'YARD_LOADING_FEE', 'INLAND_TRUCKING_FEE', 'ABNORMAL_FEE', 'OTHER_MISC_FEE',
    'DEMURRAGE_FEE', 'DEST_STORAGE_FEE', 'DEST_PORT_MISC_FEE', 'CHASSIS_FEE',
    'INSPECTION_FEE', 'TESTING_FEE', 'EXPRESS_FEE'
  );