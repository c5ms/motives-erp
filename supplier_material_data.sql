-- 供应商物料表(com_supplier_material)开发测试数据
-- 生成时间: 2025-12-23
-- 说明: 数据基于真实业务场景模拟，version字段固定为1

INSERT INTO com_supplier_material (
    name, category, material_id, subcategory, supplier_id, supplier_product_no, 
    internal_product_no, unit, invoice_name, customs_name, specification, 
    composition, color, width, gram_weight, conversion_rate, status, latest_price, 
    version, create_by, create_at, update_by, update_at
) VALUES

-- 面料类供应商物料
('全棉斜纹布', 'FABRIC', 1, '棉织物', 1, 'SP-FAB-001', 'INT-FAB-001', '米', '全棉斜纹布', '100% Cotton Twill Fabric', '200g/m² 32s×32s 130×70', '100%棉', '藏青色', '150cm', 200.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 15.50, "date": "2025-12-01"}', 1, 1, NOW(), 1, NOW()),
('涤棉混纺布', 'FABRIC', 2, '混纺织物', 1, 'SP-FAB-002', 'INT-FAB-002', '米', '涤棉混纺布', '65% Polyester 35% Cotton Blend Fabric', '180g/m² 45s×45s 110×76', '65%涤纶35%棉', '浅灰色', '145cm', 180.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 12.80, "date": "2025-11-28"}', 1, 1, NOW(), 1, NOW()),
('弹力牛仔布', 'FABRIC', 3, '牛仔布', 2, 'SP-FAB-003', 'INT-FAB-003', '米', '弹力牛仔布', 'Stretch Denim Fabric', '10oz 98%棉2%氨纶', '98%棉2%氨纶', '深蓝色', '152cm', 340.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 28.50, "date": "2025-12-05"}', 1, 1, NOW(), 1, NOW()),
('仿真丝面料', 'FABRIC', 4, '丝绸织物', 3, 'SP-FAB-004', 'INT-FAB-004', '米', '仿真丝面料', 'Polyester Satin Fabric', '120g/m² 19mm', '100%涤纶', '酒红色', '148cm', 120.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 18.20, "date": "2025-11-20"}', 1, 1, NOW(), 1, NOW()),
('摇粒绒面料', 'FABRIC', 5, '针织织物', 4, 'SP-FAB-005', 'INT-FAB-005', '米', '摇粒绒面料', 'Polar Fleece Fabric', '280g/m² 100%涤纶', '100%涤纶', '深灰色', '160cm', 280.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 22.50, "date": "2025-12-10"}', 1, 1, NOW(), 1, NOW()),

-- 辅料类供应商物料
('树脂纽扣', 'ACCESSORY', 6, '纽扣', 5, 'SP-ACC-001', 'INT-ACC-001', '千粒', '树脂纽扣', 'Resin Button', '18L 白色圆形', '树脂', '白色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 35.00, "date": "2025-11-15"}', 1, 1, NOW(), 1, NOW()),
('金属拉链', 'ACCESSORY', 7, '拉链', 6, 'SP-ACC-002', 'INT-ACC-002', '条', '金属拉链', 'Metal Zipper', '#5 古铜色 80cm', '金属', '古铜色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 8.50, "date": "2025-12-03"}', 1, 1, NOW(), 1, NOW()),
('织带', 'ACCESSORY', 8, '织带', 7, 'SP-ACC-003', 'INT-ACC-003', '米', '尼龙织带', 'Nylon Webbing', '25mm 黑色', '尼龙', '黑色', '25mm', NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 2.20, "date": "2025-11-25"}', 1, 1, NOW(), 1, NOW()),
('衬布', 'ACCESSORY', 9, '衬布', 8, 'SP-ACC-004', 'INT-ACC-004', '米', '粘合衬布', 'Fusible Interlining', '120g/m² 白色', '涤纶', '白色', '150cm', 120.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 6.80, "date": "2025-12-08"}', 1, 1, NOW(), 1, NOW()),
('缝纫线', 'ACCESSORY', 10, '缝纫线', 9, 'SP-ACC-005', 'INT-ACC-005', '卷', '涤纶缝纫线', 'Polyester Sewing Thread', '40s/2 黑色', '涤纶', '黑色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 3.20, "date": "2025-11-30"}', 1, 1, NOW(), 1, NOW()),

-- 更多面料类供应商物料
('牛津布', 'FABRIC', 11, '化纤织物', 10, 'SP-FAB-006', 'INT-FAB-006', '米', '牛津布', 'Oxford Fabric', '210D 防水', '100%涤纶', '藏青色', '155cm', 120.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 14.50, "date": "2025-12-02"}', 1, 1, NOW(), 1, NOW()),
('法兰绒面料', 'FABRIC', 12, '绒类织物', 4, 'SP-FAB-007', 'INT-FAB-007', '米', '法兰绒面料', 'Flannel Fabric', '260g/m² 100%棉', '100%棉', '浅粉色', '150cm', 260.00, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 25.80, "date": "2025-11-22"}', 1, 1, NOW(), 1, NOW()),

-- 更多辅料类供应商物料
('魔术贴', 'ACCESSORY', 13, '粘扣带', 7, 'SP-ACC-006', 'INT-ACC-006', '米', '魔术贴', 'Hook and Loop Fastener', '20mm 黑白套装', '尼龙', '黑白', '20mm', NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 1.80, "date": "2025-12-06"}', 1, 1, NOW(), 1, NOW()),
('四合扣', 'ACCESSORY', 14, '纽扣', 5, 'SP-ACC-007', 'INT-ACC-007', '千粒', '四合扣', 'Snap Fastener', '15mm 银色', '金属', '银色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 45.00, "date": "2025-11-18"}', 1, 1, NOW(), 1, NOW()),
('商标', 'ACCESSORY', 15, '商标吊牌', 11, 'SP-ACC-008', 'INT-ACC-008', '个', '织唛商标', 'Woven Label', '5cm×2cm 黑色', '涤纶', '黑色', NULL, NULL, 1.00, 'ENABLED', '{"currency": "CNY", "unitPrice": 0.35, "date": "2025-12-04"}', 1, 1, NOW(), 1, NOW());
