-- 删除 export_order 表的物流相关字段和报关相关字段
-- 物流字段：shipper、consignee、consignee_address、notifier、loading_contact、transport_type、container_type、container_quantity、packing_description、packing_sequence、container_mode、pre_packing_no、actual_packing_no
-- 报关字段：need_customs、customs_type

ALTER TABLE export_order
    DROP COLUMN shipper,
    DROP COLUMN consignee,
    DROP COLUMN consignee_address,
    DROP COLUMN notifier,
    DROP COLUMN loading_contact,
    DROP COLUMN transport_type,
    DROP COLUMN container_type,
    DROP COLUMN container_quantity,
    DROP COLUMN packing_description,
    DROP COLUMN packing_sequence,
    DROP COLUMN container_mode,
    DROP COLUMN pre_packing_no,
    DROP COLUMN actual_packing_no,
    DROP COLUMN need_customs,
    DROP COLUMN customs_type;
