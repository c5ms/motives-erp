-- 供应商物料表(com_supplier_material)完整开发测试数据
-- 生成时间: 2025-12-23
-- 说明: 为com_material表中所有物料生成多个供应商实例，version字段固定为1

INSERT INTO com_supplier_material (
    name, category, material_id, subcategory, supplier_id, supplier_product_no, 
    internal_product_no, unit, invoice_name, customs_name, specification, 
    composition, color, width, gram_weight, conversion_rate, status, latest_price, 
    version, create_by, create_at, update_by, update_at
) VALUES

-- ========================== 物料ID: 1, 尼龙防水拉链（3#） ==========================
('尼龙防水拉链（3#）', 'ACCESSORY', 1, 'zip', 1, 'SP-ZIP-01-001', 'INT-ZIP-001', '米', '尼龙防水拉链', 'Nylon Waterproof Zip', '3# 黑色 100cm', '100%尼龙', '黑色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 3.50, "date": "2025-12-01"}', 1, 1, NOW(), 1, NOW()),
('尼龙防水拉链（3#）', 'ACCESSORY', 1, 'zip', 2, 'SP-ZIP-02-001', 'INT-ZIP-001', '米', '尼龙防水拉链', 'Nylon Waterproof Zip', '3# 白色 100cm', '100%尼龙', '白色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 3.80, "date": "2025-11-28"}', 1, 1, NOW(), 1, NOW()),
('尼龙防水拉链（3#）', 'ACCESSORY', 1, 'zip', 3, 'SP-ZIP-03-001', 'INT-ZIP-001', '米', '尼龙防水拉链', 'Nylon Waterproof Zip', '3# 蓝色 100cm', '100%尼龙', '蓝色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 3.60, "date": "2025-12-03"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 2, 纯棉斜纹面料（16安） ==========================
('纯棉斜纹面料（16安）', 'FABRIC', 2, 'main', 4, 'SP-FAB-04-002', 'INT-FAB-002', '平方米', '纯棉斜纹面料', '100% Cotton Twill Fabric', '16安 280g/m²', '100%棉', '藏青色', '150cm', 280.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 28.50, "date": "2025-12-05"}', 1, 1, NOW(), 1, NOW()),
('纯棉斜纹面料（16安）', 'FABRIC', 2, 'main', 5, 'SP-FAB-05-002', 'INT-FAB-002', '平方米', '纯棉斜纹面料', '100% Cotton Twill Fabric', '16安 290g/m²', '100%棉', '卡其色', '155cm', 290.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 29.80, "date": "2025-11-20"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 3, 金属D扣（20mm）+ 羽绒填充物（90白鸭绒） ==========================
('金属D扣（20mm）', 'ACCESSORY', 3, 'hw-fill', 6, 'SP-HW-06-003', 'INT-HW-003', '个', '金属D扣', 'Metal D-Ring', '20mm 银色', '锌合金', '银色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 0.85, "date": "2025-12-10"}', 1, 1, NOW(), 1, NOW()),
('羽绒填充物（90白鸭绒）', 'ACCESSORY', 3, 'hw-fill', 7, 'SP-FILL-07-003', 'INT-FILL-003', '千克', '白鸭绒填充物', '90% White Duck Down', '90白鸭绒 清洁度1000', '90%白鸭绒10%羽毛', NULL, NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 420.00, "date": "2025-11-15"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 4, 牛津布口袋面料（420D） ==========================
('牛津布口袋面料（420D）', 'FABRIC', 4, 'pocket', 8, 'SP-FAB-08-004', 'INT-FAB-004', '码', '牛津布面料', 'Oxford Fabric', '420D 防水', '100%涤纶', '黑色', '60英寸', 120.00, 0.9144, 'ENABLED', '{"currency": "CNY", "unitPrice": 18.50, "date": "2025-12-03"}', 1, 1, NOW(), 1, NOW()),
('牛津布口袋面料（420D）', 'FABRIC', 4, 'pocket', 9, 'SP-FAB-09-004', 'INT-FAB-004', '码', '牛津布面料', 'Oxford Fabric', '420D 防水', '100%涤纶', '军绿色', '60英寸', 120.00, 0.9144, 'ENABLED', '{"currency": "CNY", "unitPrice": 19.20, "date": "2025-11-25"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 5, 金属自锁拉链（5#） ==========================
('金属自锁拉链（5#）', 'ACCESSORY', 5, 'zip', 10, 'SP-ZIP-10-005', 'INT-ZIP-005', '米', '金属自锁拉链', 'Metal Self-locking Zip', '5# 古铜色 120cm', '锌合金', '古铜色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 8.50, "date": "2025-12-08"}', 1, 1, NOW(), 1, NOW()),
('金属自锁拉链（5#）', 'ACCESSORY', 5, 'zip', 1, 'SP-ZIP-01-005', 'INT-ZIP-005', '米', '金属自锁拉链', 'Metal Self-locking Zip', '5# 银色 120cm', '锌合金', '银色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 8.80, "date": "2025-11-30"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 6, 树脂隐形拉链（2#） ==========================
('树脂隐形拉链（2#）', 'ACCESSORY', 6, 'zip', 2, 'SP-ZIP-02-006', 'INT-ZIP-006', '米', '树脂隐形拉链', 'Resin Invisible Zip', '2# 肤色 80cm', '树脂', '肤色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 4.20, "date": "2025-12-02"}', 1, 1, NOW(), 1, NOW()),
('树脂隐形拉链（2#）', 'ACCESSORY', 6, 'zip', 3, 'SP-ZIP-03-006', 'INT-ZIP-006', '米', '树脂隐形拉链', 'Resin Invisible Zip', '2# 黑色 80cm', '树脂', '黑色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 4.00, "date": "2025-11-22"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 7, 尼龙开尾拉链（8#） ==========================
('尼龙开尾拉链（8#）', 'ACCESSORY', 7, 'zip', 4, 'SP-ZIP-04-007', 'INT-ZIP-007', '米', '尼龙开尾拉链', 'Nylon Separating Zip', '8# 红色 150cm', '100%尼龙', '红色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 6.80, "date": "2025-12-06"}', 1, 1, NOW(), 1, NOW()),
('尼龙开尾拉链（8#）', 'ACCESSORY', 7, 'zip', 5, 'SP-ZIP-05-007', 'INT-ZIP-007', '米', '尼龙开尾拉链', 'Nylon Separating Zip', '8# 蓝色 150cm', '100%尼龙', '蓝色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 6.50, "date": "2025-11-18"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 8, 天然牛角纽扣（20mm） ==========================
('天然牛角纽扣（20mm）', 'ACCESSORY', 8, 'button', 6, 'SP-BTN-06-008', 'INT-BTN-008', '颗', '牛角纽扣', 'Natural Horn Button', '20mm 原色', '天然牛角', '原色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 2.20, "date": "2025-12-04"}', 1, 1, NOW(), 1, NOW()),
('天然牛角纽扣（20mm）', 'ACCESSORY', 8, 'button', 7, 'SP-BTN-07-008', 'INT-BTN-008', '颗', '牛角纽扣', 'Natural Horn Button', '20mm 黑色', '天然牛角', '黑色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 2.50, "date": "2025-11-26"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 9, 金属四合扣（15mm） ==========================
('金属四合扣（15mm）', 'ACCESSORY', 9, 'button', 8, 'SP-BTN-08-009', 'INT-BTN-009', '套', '金属四合扣', 'Metal Snap Fastener', '15mm 古铜色', '锌合金', '古铜色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 0.45, "date": "2025-12-09"}', 1, 1, NOW(), 1, NOW()),
('金属四合扣（15mm）', 'ACCESSORY', 9, 'button', 9, 'SP-BTN-09-009', 'INT-BTN-009', '套', '金属四合扣', 'Metal Snap Fastener', '15mm 银色', '锌合金', '银色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 0.40, "date": "2025-11-21"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 10, 塑料按扣（10mm） ==========================
('塑料按扣（10mm）', 'ACCESSORY', 10, 'button', 10, 'SP-BTN-10-010', 'INT-BTN-010', '颗', '塑料按扣', 'Plastic Press Button', '10mm 白色', '塑料', '白色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 0.15, "date": "2025-12-07"}', 1, 1, NOW(), 1, NOW()),
('塑料按扣（10mm）', 'ACCESSORY', 10, 'button', 1, 'SP-BTN-01-010', 'INT-BTN-010', '颗', '塑料按扣', 'Plastic Press Button', '10mm 黑色', '塑料', '黑色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 0.12, "date": "2025-11-16"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 11, 高强涤纶缝纫线（402#） ==========================
('高强涤纶缝纫线（402#）', 'ACCESSORY', 11, 'thread', 2, 'SP-THD-02-011', 'INT-THD-011', '轴', '涤纶缝纫线', 'High Strength Polyester Thread', '402# 黑色 5000米', '100%涤纶', '黑色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 8.50, "date": "2025-12-05"}', 1, 1, NOW(), 1, NOW()),
('高强涤纶缝纫线（402#）', 'ACCESSORY', 11, 'thread', 3, 'SP-THD-03-011', 'INT-THD-011', '轴', '涤纶缝纫线', 'High Strength Polyester Thread', '402# 白色 5000米', '100%涤纶', '白色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 8.20, "date": "2025-11-29"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 12, 纯棉彩色缝纫线（603#） ==========================
('纯棉彩色缝纫线（603#）', 'ACCESSORY', 12, 'thread', 4, 'SP-THD-04-012', 'INT-THD-012', '轴', '纯棉缝纫线', '100% Cotton Thread', '603# 红色 3000米', '100%棉', '红色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 12.80, "date": "2025-12-03"}', 1, 1, NOW(), 1, NOW()),
('纯棉彩色缝纫线（603#）', 'ACCESSORY', 12, 'thread', 5, 'SP-THD-05-012', 'INT-THD-012', '轴', '纯棉缝纫线', '100% Cotton Thread', '603# 蓝色 3000米', '100%棉', '蓝色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 12.50, "date": "2025-11-24"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 13, 尼龙缝纫线（202#） ==========================
('尼龙缝纫线（202#）', 'ACCESSORY', 13, 'thread', 6, 'SP-THD-06-013', 'INT-THD-013', '轴', '尼龙缝纫线', 'Nylon Thread', '202# 透明 2000米', '100%尼龙', '透明', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 15.50, "date": "2025-12-10"}', 1, 1, NOW(), 1, NOW()),
('尼龙缝纫线（202#）', 'ACCESSORY', 13, 'thread', 7, 'SP-THD-07-013', 'INT-THD-013', '轴', '尼龙缝纫线', 'Nylon Thread', '202# 黑色 2000米', '100%尼龙', '黑色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 15.00, "date": "2025-11-27"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 14, 无纺粘合衬布（40g/㎡） ==========================
('无纺粘合衬布（40g/㎡）', 'ACCESSORY', 14, 'small', 8, 'SP-LIN-08-014', 'INT-LIN-014', '米', '无纺粘合衬布', 'Non-woven Fusible Interlining', '40g/㎡ 白色 150cm', '涤纶', '白色', '150cm', 40.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 3.20, "date": "2025-12-08"}', 1, 1, NOW(), 1, NOW()),
('无纺粘合衬布（40g/㎡）', 'ACCESSORY', 14, 'small', 9, 'SP-LIN-09-014', 'INT-LIN-014', '米', '无纺粘合衬布', 'Non-woven Fusible Interlining', '40g/㎡ 黑色 150cm', '涤纶', '黑色', '150cm', 40.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 3.50, "date": "2025-11-23"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 15, 硅胶防滑条（10mm宽） ==========================
('硅胶防滑条（10mm宽）', 'ACCESSORY', 15, 'small', 10, 'SP-SLIP-10-015', 'INT-SLIP-015', '米', '硅胶防滑条', 'Silicone Anti-slip Tape', '10mm 透明', '硅胶', '透明', '10mm', NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 1.80, "date": "2025-12-06"}', 1, 1, NOW(), 1, NOW()),
('硅胶防滑条（10mm宽）', 'ACCESSORY', 15, 'small', 1, 'SP-SLIP-01-015', 'INT-SLIP-015', '米', '硅胶防滑条', 'Silicone Anti-slip Tape', '10mm 黑色', '硅胶', '黑色', '10mm', NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 2.00, "date": "2025-11-19"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 16, 金属鸡眼（8mm） ==========================
('金属鸡眼（8mm）', 'ACCESSORY', 16, 'small', 2, 'SP-EYE-02-016', 'INT-EYE-016', '个', '金属鸡眼', 'Metal Eyelet', '8mm 银色', '铁', '银色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 0.35, "date": "2025-12-04"}', 1, 1, NOW(), 1, NOW()),
('金属鸡眼（8mm）', 'ACCESSORY', 16, 'small', 3, 'SP-EYE-03-016', 'INT-EYE-016', '个', '金属鸡眼', 'Metal Eyelet', '8mm 黑色', '铁', '黑色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 0.38, "date": "2025-11-21"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 17, 牛皮纸包装袋（25*35cm） ==========================
('牛皮纸包装袋（25*35cm）', 'ACCESSORY', 17, 'pack', 4, 'SP-PACK-04-017', 'INT-PACK-017', '个', '牛皮纸包装袋', 'Kraft Paper Bag', '25*35cm 原色', '牛皮纸', '原色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 0.65, "date": "2025-12-02"}', 1, 1, NOW(), 1, NOW()),
('牛皮纸包装袋（25*35cm）', 'ACCESSORY', 17, 'pack', 5, 'SP-PACK-05-017', 'INT-PACK-017', '个', '牛皮纸包装袋', 'Kraft Paper Bag', '25*35cm 白色', '牛皮纸', '白色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 0.70, "date": "2025-11-25"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 18, 防水防潮袋（PE材质） ==========================
('防水防潮袋（PE材质）', 'ACCESSORY', 18, 'pack', 6, 'SP-PACK-06-018', 'INT-PACK-018', '个', 'PE防水袋', 'PE Waterproof Bag', '30*40cm 透明', 'PE材质', '透明', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 0.45, "date": "2025-12-09"}', 1, 1, NOW(), 1, NOW()),
('防水防潮袋（PE材质）', 'ACCESSORY', 18, 'pack', 7, 'SP-PACK-07-018', 'INT-PACK-018', '个', 'PE防水袋', 'PE Waterproof Bag', '30*40cm 黑色', 'PE材质', '黑色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 0.50, "date": "2025-11-28"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 19, PVC吊牌（5*8cm） ==========================
('PVC吊牌（5*8cm）', 'ACCESSORY', 19, 'pack', 8, 'SP-TAG-08-019', 'INT-TAG-019', '张', 'PVC吊牌', 'PVC Hang Tag', '5*8cm 透明', 'PVC', '透明', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 0.32, "date": "2025-12-07"}', 1, 1, NOW(), 1, NOW()),
('PVC吊牌（5*8cm）', 'ACCESSORY', 19, 'pack', 9, 'SP-TAG-09-019', 'INT-TAG-019', '张', 'PVC吊牌', 'PVC Hang Tag', '5*8cm 白色', 'PVC', '白色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 0.30, "date": "2025-11-20"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 20, 尼龙织带（2cm宽） ==========================
('尼龙织带（2cm宽）', 'ACCESSORY', 20, 'strap', 10, 'SP-STRAP-10-020', 'INT-STRAP-020', '米', '尼龙织带', 'Nylon Webbing', '2cm 黑色', '100%尼龙', '黑色', '2cm', NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 1.80, "date": "2025-12-05"}', 1, 1, NOW(), 1, NOW()),
('尼龙织带（2cm宽）', 'ACCESSORY', 20, 'strap', 1, 'SP-STRAP-01-020', 'INT-STRAP-020', '米', '尼龙织带', 'Nylon Webbing', '2cm 红色', '100%尼龙', '红色', '2cm', NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 1.90, "date": "2025-11-17"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 21, 纯棉抽绳（8mm粗） ==========================
('纯棉抽绳（8mm粗）', 'ACCESSORY', 21, 'strap', 2, 'SP-STRAP-02-021', 'INT-STRAP-021', '米', '纯棉抽绳', 'Cotton Drawstring', '8mm 米色', '100%棉', '米色', '8mm', NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 2.20, "date": "2025-12-03"}', 1, 1, NOW(), 1, NOW()),
('纯棉抽绳（8mm粗）', 'ACCESSORY', 21, 'strap', 3, 'SP-STRAP-03-021', 'INT-STRAP-021', '米', '纯棉抽绳', 'Cotton Drawstring', '8mm 黑色', '100%棉', '黑色', '8mm', NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 2.30, "date": "2025-11-26"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 22, 涤纶挂绳（1cm宽） ==========================
('涤纶挂绳（1cm宽）', 'ACCESSORY', 22, 'strap', 4, 'SP-STRAP-04-022', 'INT-STRAP-022', '米', '涤纶挂绳', 'Polyester Lanyard', '1cm 蓝色', '100%涤纶', '蓝色', '1cm', NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 1.50, "date": "2025-12-01"}', 1, 1, NOW(), 1, NOW()),
('涤纶挂绳（1cm宽）', 'ACCESSORY', 22, 'strap', 5, 'SP-STRAP-05-022', 'INT-STRAP-022', '米', '涤纶挂绳', 'Polyester Lanyard', '1cm 红色', '100%涤纶', '红色', '1cm', NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 1.45, "date": "2025-11-23"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 23, 不锈钢铆钉（6mm）+ 高弹海绵（30密度） ==========================
('不锈钢铆钉（6mm）', 'ACCESSORY', 23, 'hw-fill', 6, 'SP-RIVET-06-023', 'INT-RIVET-023', '个', '不锈钢铆钉', 'Stainless Steel Rivet', '6mm 银色', '不锈钢', '银色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 0.25, "date": "2025-12-08"}', 1, 1, NOW(), 1, NOW()),
('高弹海绵（30密度）', 'ACCESSORY', 23, 'hw-fill', 7, 'SP-SPONGE-07-023', 'INT-SPONGE-023', '立方米', '高弹海绵', 'High Elastic Sponge', '30密度 白色', '聚氨酯', '白色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 850.00, "date": "2025-11-30"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 24, 金属气眼（10mm）+ 珍珠棉（20mm厚） ==========================
('金属气眼（10mm）', 'ACCESSORY', 24, 'hw-fill', 8, 'SP-EYE-08-024', 'INT-EYE-024', '个', '金属气眼', 'Metal Eyelet', '10mm 古铜色', '铁', '古铜色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 0.42, "date": "2025-12-06"}', 1, 1, NOW(), 1, NOW()),
('珍珠棉（20mm厚）', 'ACCESSORY', 24, 'hw-fill', 9, 'SP-EPE-09-024', 'INT-EPE-024', '平方米', '珍珠棉', 'EPE Foam', '20mm 白色', '聚乙烯', '白色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 18.50, "date": "2025-11-27"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 25, 锌合金D扣（30mm）+ 劣质棉絮 ==========================
('锌合金D扣（30mm）', 'ACCESSORY', 25, 'hw-fill', 10, 'SP-HW-10-025', 'INT-HW-025', '个', '锌合金D扣', 'Zinc Alloy D-Ring', '30mm 金色', '锌合金', '金色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 1.20, "date": "2025-12-04"}', 1, 1, NOW(), 1, NOW()),
('劣质棉絮', 'ACCESSORY', 25, 'hw-fill', 1, 'SP-FILL-01-025', 'INT-FILL-025', '千克', '棉絮填充物', 'Low Quality Cotton Filling', '普通棉絮', '100%棉', '白色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 15.00, "date": "2025-11-22"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 26, 三防冲锋衣面料（20D尼龙） ==========================
('三防冲锋衣面料（20D尼龙）', 'FABRIC', 26, 'main', 2, 'SP-FAB-02-026', 'INT-FAB-026', '平方米', '冲锋衣面料', '3 Layer Waterproof Fabric', '20D尼龙 防水透气', '100%尼龙', '藏青色', '148cm', 85.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 85.00, "date": "2025-12-02"}', 1, 1, NOW(), 1, NOW()),
('三防冲锋衣面料（20D尼龙）', 'FABRIC', 26, 'main', 3, 'SP-FAB-03-026', 'INT-FAB-026', '平方米', '冲锋衣面料', '3 Layer Waterproof Fabric', '20D尼龙 防水透气', '100%尼龙', '军绿色', '148cm', 85.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 82.00, "date": "2025-11-19"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 27, 头层牛皮面料（1.2mm厚） ==========================
('头层牛皮面料（1.2mm厚）', 'FABRIC', 27, 'main', 4, 'SP-FAB-04-027', 'INT-FAB-027', '平方英尺', '头层牛皮', 'Full Grain Leather', '1.2mm 黑色', '头层牛皮', '黑色', NULL, 1200.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 120.00, "date": "2025-12-09"}', 1, 1, NOW(), 1, NOW()),
('头层牛皮面料（1.2mm厚）', 'FABRIC', 27, 'main', 5, 'SP-FAB-05-027', 'INT-FAB-027', '平方英尺', '头层牛皮', 'Full Grain Leather', '1.2mm 棕色', '头层牛皮', '棕色', NULL, 1200.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 115.00, "date": "2025-11-28"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 28, 仿麂皮面料（涤纶） ==========================
('仿麂皮面料（涤纶）', 'FABRIC', 28, 'main', 6, 'SP-FAB-06-028', 'INT-FAB-028', '米', '仿麂皮面料', 'Suede Imitation Fabric', '1.0mm 灰色', '100%涤纶', '灰色', '150cm', 220.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 38.50, "date": "2025-12-07"}', 1, 1, NOW(), 1, NOW()),
('仿麂皮面料（涤纶）', 'FABRIC', 28, 'main', 7, 'SP-FAB-07-028', 'INT-FAB-028', '米', '仿麂皮面料', 'Suede Imitation Fabric', '1.0mm 黑色', '100%涤纶', '黑色', '150cm', 220.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 36.80, "date": "2025-11-25"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 29, 纯棉里布（60支） ==========================
('纯棉里布（60支）', 'FABRIC', 29, 'lining', 8, 'SP-FAB-08-029', 'INT-FAB-029', '米', '纯棉里布', '100% Cotton Lining', '60支 白色', '100%棉', '白色', '145cm', 100.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 18.20, "date": "2025-12-05"}', 1, 1, NOW(), 1, NOW()),
('纯棉里布（60支）', 'FABRIC', 29, 'lining', 9, 'SP-FAB-09-029', 'INT-FAB-029', '米', '纯棉里布', '100% Cotton Lining', '60支 米色', '100%棉', '米色', '145cm', 100.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 17.80, "date": "2025-11-21"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 30, 防静电里布（涤纶） ==========================
('防静电里布（涤纶）', 'FABRIC', 30, 'lining', 10, 'SP-FAB-10-030', 'INT-FAB-030', '平方米', '防静电里布', 'Anti-static Lining', '120g/m² 灰色', '100%涤纶', '灰色', '150cm', 120.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 22.50, "date": "2025-12-03"}', 1, 1, NOW(), 1, NOW()),
('防静电里布（涤纶）', 'FABRIC', 30, 'lining', 1, 'SP-FAB-01-030', 'INT-FAB-030', '平方米', '防静电里布', 'Anti-static Lining', '120g/m² 蓝色', '100%涤纶', '蓝色', '150cm', 120.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 23.00, "date": "2025-11-18"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 31, 化纤里布（低支） ==========================
('化纤里布（低支）', 'FABRIC', 31, 'lining', 2, 'SP-FAB-02-031', 'INT-FAB-031', '米', '化纤里布', 'Polyester Lining', '80g/m² 白色', '100%涤纶', '白色', '150cm', 80.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 8.50, "date": "2025-12-01"}', 1, 1, NOW(), 1, NOW()),
('化纤里布（低支）', 'FABRIC', 31, 'lining', 3, 'SP-FAB-03-031', 'INT-FAB-031', '米', '化纤里布', 'Polyester Lining', '80g/m² 黑色', '100%涤纶', '黑色', '150cm', 80.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 8.20, "date": "2025-11-26"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 32, 帆布口袋面料（12安） ==========================
('帆布口袋面料（12安）', 'FABRIC', 32, 'pocket', 4, 'SP-FAB-04-032', 'INT-FAB-032', '码', '帆布面料', 'Canvas Fabric', '12安 棕色', '100%棉', '棕色', '60英寸', 240.00, 0.9144, 'ENABLED', '{"currency": "CNY", "unitPrice": 28.50, "date": "2025-12-08"}', 1, 1, NOW(), 1, NOW()),
('帆布口袋面料（12安）', 'FABRIC', 32, 'pocket', 5, 'SP-FAB-05-032', 'INT-FAB-032', '码', '帆布面料', 'Canvas Fabric', '12安 黑色', '100%棉', '黑色', '60英寸', 240.00, 0.9144, 'ENABLED', '{"currency": "CNY", "unitPrice": 27.80, "date": "2025-11-24"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 33, 防水牛津布口袋面料（600D） ==========================
('防水牛津布口袋面料（600D）', 'FABRIC', 33, 'pocket', 6, 'SP-FAB-06-033', 'INT-FAB-033', '平方米', '防水牛津布', 'Waterproof Oxford Fabric', '600D 黑色', '100%涤纶', '黑色', '155cm', 180.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 25.50, "date": "2025-12-06"}', 1, 1, NOW(), 1, NOW()),
('防水牛津布口袋面料（600D）', 'FABRIC', 33, 'pocket', 7, 'SP-FAB-07-033', 'INT-FAB-033', '平方米', '防水牛津布', 'Waterproof Oxford Fabric', '600D 灰色', '100%涤纶', '灰色', '155cm', 180.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 24.80, "date": "2025-11-20"}', 1, 1, NOW(), 1, NOW()),

-- ========================== 物料ID: 34, 备用纱线（纯棉） ==========================
('备用纱线（纯棉）', 'FABRIC', 34, 'yarn', 8, 'SP-YARN-08-034', 'INT-YARN-034', '千克', '纯棉纱线', '100% Cotton Yarn', '40s 白色', '100%棉', '白色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 58.00, "date": "2025-12-04"}', 1, 1, NOW(), 1, NOW()),
('备用纱线（纯棉）', 'FABRIC', 34, 'yarn', 9, 'SP-YARN-09-034', 'INT-YARN-034', '千克', '纯棉纱线', '100% Cotton Yarn', '40s 黑色', '100%棉', '黑色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 56.00, "date": "2025-11-17"}', 1, 1, NOW(), 1, NOW());
