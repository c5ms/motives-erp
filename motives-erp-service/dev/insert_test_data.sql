-- 插入测试数据到客户表 com_customer
INSERT INTO com_customer (
    create_at, create_by, update_at, update_by, version,
    account_number, account_period, address, address_en,
    bank_address, bank_name, code, country, development_date,
    disable_time, email, establishment_date, insurance_buyer_code,
    insurance_limit, insurance_ratio, is_insured, name, name_en,
    payment_method, payment_term, phone, remark, short_name,
    status, swift_code
) VALUES
-- 测试数据1：启用状态的国内客户
(
    '2025-01-10 09:30:00.000000', 1001, '2025-01-10 09:30:00.000000', 1001, 1,
    '6222081234567890', 12, '北京市朝阳区建国路88号', 'No.88 Jianguo Road, Chaoyang District, Beijing',
    '北京市朝阳区金融大街', '中国工商银行北京分行', 'CUST-CN-001', '中国', '2024-01-15',
    NULL, 'customer01@example.com', '2010-05-20', 'INS-BUY-001',
    5000000.00, 90.00, b'1', '北京华信科技有限公司', 'Beijing Huaxin Technology Co., Ltd.',
    'BANK_TRANSFER', 'NET_30', '010-88888888', '核心大客户，主营信息技术服务', '华信科技',
    'ENABLED', 'ICBKCNBJBJM'
),
-- 测试数据2：草稿状态的海外客户
(
    '2025-02-15 14:20:00.000000', 1002, NULL, NULL, 0,
    'GB29NWBK60161331926819', 6, '伦敦金融城利物浦街25号', '25 Liverpool Street, London EC2M 2QD, UK',
    '伦敦金融城Threadneedle街', '巴克莱银行', 'CUST-UK-002', '英国', '2024-03-20',
    NULL, 'customer02@example.co.uk', '2015-08-10', 'INS-BUY-002',
    800000.00, 85.50, b'1', '英国环球贸易有限公司', 'UK Global Trading Limited',
    'TT', 'NET_60', '+442079250918', '待审核的海外客户', '环球贸易',
    'DRAFT', 'BARBGB2L'
),
-- 测试数据3：禁用状态的客户
(
    '2024-11-05 10:10:00.000000', 1001, '2025-03-01 09:00:00.000000', 1003, 2,
    'DE89370400440532013000', 18, '上海市浦东新区张江高科技园区科苑路88号', 'No.88 Keyuan Road, Zhangjiang Hi-Tech Park, Pudong New Area, Shanghai',
    '上海市浦东新区陆家嘴金融大道', '德意志银行上海分行', 'CUST-CN-003', '中国', '2023-12-01',
    '2025-03-01 09:00:00.000000', 'customer03@example.com', '2008-06-15', 'INS-BUY-003',
    3000000.00, 75.00, b'0', '上海德盛实业有限公司', 'Shanghai Desheng Industrial Co., Ltd.',
    'LC', 'NET_45', '021-68889999', '因合作终止禁用', '德盛实业',
    'DISABLED', 'DEUTDEDB上海'
),
-- 测试数据4：启用状态的东南亚客户
(
    '2025-01-20 16:40:00.000000', 1004, '2025-01-20 16:45:00.000000', 1004, 1,
    'SG5880881000002345678', 12, '新加坡滨海湾金沙中心塔1楼', 'Tower 1, Marina Bay Sands, 10 Bayfront Avenue, Singapore 018956',
    '新加坡滨海湾金融中心', '星展银行新加坡总行', 'CUST-SG-004', '新加坡', '2024-02-10',
    NULL, 'customer04@example.sg', '2012-09-25', 'INS-BUY-004',
    1200000.00, 95.00, b'1', '新加坡新航物流有限公司', 'Singapore Air Logistics Pte. Ltd.',
    'GIRO', 'NET_15', '+6568887777', '物流合作客户', '新航物流',
    'ENABLED', 'DBSBSGSG'
),
-- 测试数据5：启用状态的小微企业
(
    '2025-03-10 09:00:00.000000', 1002, NULL, NULL, 1,
    '6217003810006688999', 6, '广州市天河区天河路385号太古汇1座', 'Tower 1, Taikoo Hui, 385 Tianhe Road, Tianhe District, Guangzhou',
    '广州市天河区体育西路', '中国建设银行广州天河支行', 'CUST-CN-005', '中国', '2024-05-05',
    NULL, 'customer05@example.com', '2020-01-10', 'INS-BUY-005',
    500000.00, 80.00, b'0', '广州新锐广告有限公司', 'Guangzhou Xinxui Advertising Co., Ltd.',
    'ALIPAY', 'NET_7', '020-38886666', '小微企业，按月结算', '新锐广告',
    'ENABLED', 'PCBCCNBJGDG'
),
-- 测试数据6：草稿状态的无保险客户
(
    '2025-04-01 11:30:00.000000', 1003, NULL, NULL, 0,
    'FR7630001007941234567890185', 24, '深圳市南山区科技园南区粤兴二道6号', 'No.6 Yuexing 2nd Road, Nanshan Science Park South District, Shenzhen',
    '深圳市南山区深南大道', '法国巴黎银行深圳分行', 'CUST-CN-006', '中国', '2024-04-18',
    NULL, 'customer06@example.com', '2018-03-22', NULL,
    NULL, NULL, b'0', '深圳中法合资电子有限公司', 'Shenzhen Sino-French Electronic Co., Ltd.',
    'WIRE_TRANSFER', 'NET_90', '0755-26668888', '无保险，待完善信息', '中法电子',
    'DRAFT', 'BNPAPFRPPZX'
),
-- 测试数据7：启用状态的欧洲客户
(
    '2025-02-28 15:15:00.000000', 1004, '2025-03-05 10:20:00.000000', 1004, 2,
    'IT60X0542811101000000123456', 12, '意大利米兰Via Monte Napoleone 20', 'Via Monte Napoleone 20, 20121 Milan, Italy',
    '米兰Via della Spiga', '意大利联合圣保罗银行', 'CUST-IT-007', '意大利', '2024-01-25',
    NULL, 'customer07@example.it', '2005-11-10', 'INS-BUY-007',
    2000000.00, 88.80, b'1', '意大利时尚品牌运营公司', 'Italy Fashion Brand Operation S.r.l.',
    'BANK_WIRE', 'NET_30', '+390276008888', '奢侈品行业客户', '意式时尚',
    'ENABLED', 'BCITITMMXXX'
),
-- 测试数据8：禁用状态的过期客户
(
    '2024-05-12 08:40:00.000000', 1001, '2025-01-10 11:00:00.000000', 1003, 3,
    'JP940001000123456789012345', 18, '杭州市西湖区文三路478号华星时代广场', 'Huaxing Times Square, No.478 Wensan Road, Xihu District, Hangzhou',
    '杭州市西湖区天目山路', '三菱UFJ银行杭州代表处', 'CUST-CN-008', '中国', '2023-08-15',
    '2025-01-10 11:00:00.000000', 'customer08@example.com', '2016-07-30', 'INS-BUY-008',
    1500000.00, 70.00, b'0', '杭州日昇贸易有限公司', 'Hangzhou Risheng Trading Co., Ltd.',
    'REMITTANCE', 'NET_45', '0571-87776666', '合作期限到期，禁用', '日昇贸易',
    'DISABLED', 'BOTKJPJTXXX'
),
-- 测试数据9：启用状态的大型集团客户
(
    '2025-01-05 13:00:00.000000', 1002, '2025-02-10 14:00:00.000000', 1002, 2,
    '6226680200001234567', 24, '成都市锦江区东大街下东大街段99号', 'No.99 Lower East Street, East Street, Jinjiang District, Chengdu',
    '成都市锦江区人民南路', '招商银行成都分行', 'CUST-CN-009', '中国', '2024-06-01',
    NULL, 'customer09@example.com', '2000-01-01', 'INS-BUY-009',
    10000000.00, 92.50, b'1', '四川国投集团有限公司', 'Sichuan Guotou Group Co., Ltd.',
    'BANK_TRANSFER', 'NET_60', '028-86669999', '国企客户，年采购额超亿', '四川国投',
    'ENABLED', 'CMBCCNBSCDU'
),
-- 测试数据10：草稿状态的初创客户
(
    '2025-04-10 10:00:00.000000', 1003, NULL, NULL, 0,
    NULL, 3, '西安市雁塔区高新区唐延路1号', 'No.1 Tangyan Road, Hi-Tech Zone, Yanta District, Xi\'an',
    NULL, NULL, 'CUST-CN-010', '中国', '2024-07-01',
    NULL, 'customer10@example.com', '2024-01-15', NULL,
    NULL, NULL, b'0', '西安未来科技创业有限公司', 'Xi\'an Future Technology Startup Co., Ltd.',
    NULL, NULL, '029-89998888', '初创公司，信息待补充', '未来科技',
    'DRAFT', NULL
);


-- 插入测试数据到企业档案表 com_company_profile
INSERT INTO com_company_profile (
    create_at, create_by, update_at, update_by, version,
    address, address_en, bank_account, bank_address, bank_name,
    contact_person, email, fax, name, name_en,
    phone, signing_location, status, swift_code, unified_code
) VALUES
-- 测试数据1：启用状态的国内大型制造企业
(
    '2025-01-12 09:15:00.000000', 1001, '2025-01-12 09:20:00.000000', 1001, 1,
    '江苏省苏州市工业园区星海街188号', 'No.188 Xinghai Street, Suzhou Industrial Park, Suzhou, Jiangsu',
    '6228480402564890018', '苏州市工业园区旺墩路188号', '中国农业银行苏州工业园区支行',
    '张三', 'zhangsan@szmanufacture.com', '0512-62889999', '苏州精工制造有限公司', 'Suzhou Seiko Manufacturing Co., Ltd.',
    '0512-62888888', '苏州市工业园区', 'ENABLED', 'ABOCCNBJSUZ', '91320594MA1M987654'
),
-- 测试数据2：草稿状态的海外贸易企业
(
    '2025-02-20 15:30:00.000000', 1002, NULL, NULL, 0,
    '广东省深圳市南山区蛇口太子路18号自贸大厦', 'No.18 Taizi Road, Shekou Free Trade Building, Nanshan District, Shenzhen, Guangdong',
    'HK08HSBC00001234567890', '香港中环皇后大道中1号', '香港上海汇丰银行有限公司',
    '李四', 'lisi@hktrade.com', '+85229876543', '香港环球贸易有限公司', 'Hong Kong Global Trading Co., Ltd.',
    '+86755-26887777', NULL, 'DRAFT', 'HSBCHKHHHKH', NULL
),
-- 测试数据3：禁用状态的本地服务企业
(
    '2024-10-08 11:20:00.000000', 1001, '2025-03-15 10:00:00.000000', 1003, 2,
    '浙江省杭州市拱墅区湖墅南路271号', 'No.271 Hushu South Road, Gongshu District, Hangzhou, Zhejiang',
    '6226987654321098765', '杭州市拱墅区体育场路439号', '招商银行杭州湖墅支行',
    '王五', 'wangwu@hzserv.com', '0571-85886666', '杭州乐享生活服务有限公司', 'Hangzhou Lexiang Life Service Co., Ltd.',
    '0571-85885555', '杭州市拱墅区', 'DISABLED', 'CMBCCNBSHGH', '91330105MA2CE12345'
),
-- 测试数据4：启用状态的初创科技企业
(
    '2025-04-05 14:40:00.000000', 1004, NULL, NULL, 1,
    '北京市海淀区中关村南大街5号', 'No.5 South Zhongguancun Street, Haidian District, Beijing',
    NULL, NULL, NULL,
    '赵六', 'zhaoliu@bjtechstart.com', '010-82669999', '北京星云科技有限公司', 'Beijing Nebula Technology Co., Ltd.',
    '010-82668888', '北京市海淀区', 'ENABLED', NULL, '91110108MA018XYZ78'
);




-- 插入测试数据到客户联系人表 com_customer_contact
-- 插入测试数据到工厂表 com_factory
INSERT INTO com_factory (
    create_at, create_by, update_at, update_by, version,
    address, address_en, bank, bank_account, bank_address,
    cooperation_date, country, email, fax, import_export_right,
    is_oversea, legal_representative, name, name_en,
    payment_method, payment_term, phone, region, remark,
    short_name, status, swift_code, type, unified_code
) VALUES
-- 测试数据1：启用状态的国内大型制造工厂（全信息）
(
    '2025-01-18 08:30:00.000000', 1001, '2025-01-18 09:00:00.000000', 1001, 1,
    '山东省青岛市黄岛区前湾港路579号', 'No.579 Qianwan Gang Road, Huangdao District, Qingdao, Shandong',
    '中国工商银行青岛黄岛支行', '6222083803006789012', '青岛市黄岛区长江中路1号',
    '2020-05-10', '中国', 'qdmanufacture@factory.com', '0532-86889999', b'1',
    b'0', '张明', '青岛恒信精密制造工厂', 'Qingdao Hengxin Precision Manufacturing Factory',
    '银行转账', '月结30天（NET 30）', '0532-86888888', '华东',
    '核心生产工厂，主营汽车零部件加工，年产能500万件，具备完整进出口资质',
    '恒信制造', 'ENABLED', 'ICBKCNBJQDG', '生产制造', '91370211MA3C789012'
),
-- 测试数据2：草稿状态的海外代工工厂（部分信息缺失）
(
    '2025-03-05 14:20:00.000000', 1002, NULL, NULL, 0,
    '越南胡志明市平新郡阮文灵大道1200号', '1200 Nguyen Van Linh Boulevard, Binh Tan District, Ho Chi Minh City, Vietnam',
    '越南外贸股份商业银行(VCB)', 'VN01VCB0000123456789', '胡志明市第一郡黎利街88号',
    '2025-04-01', '越南', 'vnfactory@factory.com', '+842838889999', b'1',
    b'1', 'Nguyen Van A', '越南胡志明市立强代工工厂', 'Ho Chi Minh City Li Qiang OEM Factory',
    'TT电汇', '季结90天（NET 90）', '+842838888888', '东南亚',
    '拟合作的海外代工工厂，主要承接电子配件组装，待审核完善信息',
    '立强代工', 'DRAFT', 'VCBHVNVTXXX', '代工组装', NULL
),
-- 测试数据3：禁用状态的本地小型加工厂（有更新记录）
(
    '2024-08-10 10:15:00.000000', 1001, '2025-02-20 11:00:00.000000', 1003, 2,
    '四川省成都市郫都区现代工业港北片区港通北二路219号', 'No.219 North Gangtong 2nd Road, North Area, Modern Industrial Port, Pidu District, Chengdu, Sichuan',
    '成都农村商业银行郫都支行', '6210956500008765432', '成都市郫都区望丛中路1088号',
    '2019-03-15', '中国', 'cdworkshop@factory.com', '028-87996666', b'0',
    b'0', '李强', '成都郫都宏利小型加工厂', 'Chengdu Pidu Hongli Small Processing Workshop',
    '现金支付', '现结', '028-87995555', '西南',
    '因环保不达标，2025年2月终止合作，禁用该工厂信息',
    '宏利加工', 'DISABLED', 'NOCCCNBJSCN', '小型加工', '91510124MA61Y78901'
),
-- 测试数据4：启用状态的初创配套工厂（部分信息未完善）
(
    '2025-04-12 16:00:00.000000', 1004, NULL, NULL, 1,
    '浙江省宁波市鄞州区姜山镇科技园区8号', 'No.8 Science and Technology Park, Jiangshan Town, Yinzhou District, Ningbo, Zhejiang',
    NULL, NULL, NULL,
    '2025-01-20', '中国', 'nbpeitao@factory.com', '0574-88776666', b'0',
    b'0', '王芳', '宁波鄞州新锐配套工厂', 'Ningbo Yinzhou Xinxui Supporting Factory',
    NULL, NULL, '0574-88775555', '华东',
    '初创工厂，主要为大型设备提供配件配套，银行信息待完善',
    '新锐配套', 'ENABLED', NULL, '配套生产', '91330212MA7F123456'
);


-- 插入测试数据到物流公司表 com_logistics_company
-- 插入测试数据到物流公司表 com_logistics_company
INSERT INTO com_logistics_company (
    create_at, create_by, update_at, update_by, version,
    address, address_en, bank_account, bank_address, bank_name,
    country, email, fax, legal_representative, name, name_en,
    phone, region, registered_capital, remark, short_name,
    status, swift_code, unified_code
) VALUES
-- 测试数据1：启用状态的国内大型综合物流企业（全信息）
(
    '2025-01-20 09:00:00.000000', 1001, '2025-01-20 09:30:00.000000', 1001, 1,
    '上海市浦东新区张杨路828号华都大厦28层', '28/F, Huadu Building, No.828 Zhangyang Road, Pudong New Area, Shanghai',
    '6228490010008899776', '上海市浦东新区陆家嘴环路958号', '中国建设银行上海浦东分行',
    '中国', 'shlogistics@chinalog.com', '021-58889999', '刘强',
    '上海华通国际物流有限公司', 'Shanghai Huatong International Logistics Co., Ltd.',
    '021-58888888', '华东', '5000万人民币',
    '核心合作物流商，主营海运、陆运、空运综合物流，覆盖全国及东南亚航线',
    '华通物流', 'ENABLED', 'PCBCCNBJSHX', '91310115MA1K432167'
),
-- 测试数据2：草稿状态的海外物流分公司（部分信息缺失）
(
    '2025-03-10 15:00:00.000000', 1002, NULL, NULL, 0,
    '德国北莱茵-威斯特法伦州杜塞尔多夫市哈芬街10号', 'No.10 Hafenstraße, 40221 Düsseldorf, North Rhine-Westphalia, Germany',
    'DE75500105170123456789', '杜塞尔多夫市国王大道50号', '德意志银行杜塞尔多夫分行',
    '德国', 'delog@euro-log.com', '+4921188776655', 'Max Müller',
    '德国欧陆物流有限公司杜塞尔多夫分公司', 'Euro Logistics GmbH Düsseldorf Branch',
    '+4921188776666', '欧洲', '200万欧元',
    '拟合作的海外物流商，负责欧洲境内货物配送，待审核完善资质信息',
    '欧陆物流（德）', 'DRAFT', 'DEUTDEDDDUS', NULL
),
-- 测试数据3：禁用状态的本地小型物流商（有更新记录）
(
    '2024-09-05 11:20:00.000000', 1001, '2025-02-15 10:00:00.000000', 1003, 2,
    '广东省广州市白云区太和镇锦邦物流园A12栋', 'Building A12, Jinbang Logistics Park, Taihe Town, Baiyun District, Guangzhou, Guangdong',
    '6222033602088765432', '广州市白云区广园中路171号', '中国工商银行广州白云支行',
    '中国', 'gzhwlog@163.com', '020-86337777', '陈华',
    '广州市恒旺物流有限公司', 'Guangzhou Hengwang Logistics Co., Ltd.',
    '020-86338888', '华南', '500万人民币',
    '因多次配送延误，2025年2月终止合作，禁用该物流商信息',
    '恒旺物流', 'DISABLED', 'ICBKCNBJGDG', '91440111MA59X87654'
),
-- 测试数据4：启用状态的初创物流服务商（部分信息未完善）
(
    '2025-04-18 14:30:00.000000', 1004, NULL, NULL, 1,
    '四川省成都市双流区航空港物流园区5号', 'No.5, Airport Logistics Park, Shuangliu District, Chengdu, Sichuan',
    NULL, NULL, NULL,
    '中国', 'cdxinlog@163.com', '028-85886666', '王丽',
    '成都新锐物流服务有限公司', 'Chengdu Xinxui Logistics Service Co., Ltd.',
    '028-85887777', '西南', NULL,
    '初创物流服务商，主营成都及周边同城配送，银行及注册资本信息待完善',
    '新锐物流（蓉）', 'ENABLED', NULL, '91510116MA6B789012'
);


-- 插入测试数据到供应商表 com_supplier
INSERT INTO com_supplier (
    create_at, create_by, update_at, update_by, version,
    address, address_en, annual_sales, category, company_area,
    country, email, employee_number, fax, is_accessory,
    is_fabric, is_grs_certification, is_oversea, legal_representative,
    name, name_en, nature, payment_method, phone,
    region, register_date, registered_capital, remark,
    short_name, source, status, swift_code, unified_code
) VALUES
-- 测试数据1：启用状态的国内大型面料供应商（有GRS认证）
(
    '2025-01-15 09:20:00.000000', 1001, '2025-01-15 09:40:00.000000', 1001, 1,
    '江苏省苏州市吴江区盛泽镇东方丝绸市场88号', 'No.88 Oriental Silk Market, Shengze Town, Wujiang District, Suzhou, Jiangsu',
    85000000.00, '面料', 12000.00, '中国',
    'szfabric@supplier.com', 350, '0512-63589999', b'0',
    b'1', b'1', b'0', '周明',
    '苏州盛泽恒泰面料有限公司', 'Suzhou Shengze Hengtai Fabric Co., Ltd.',
    '民营', '银行转账（月结30天）', '0512-63588888',
    '华东', '2010-06-20', 50000000.00, '核心面料供应商，主营再生涤纶面料，具备GRS认证，年供货量超5000吨',
    '恒泰面料', '招标', 'ENABLED', 'ICBKCNBJSUZ', '91320509MA12345678'
),
-- 测试数据2：草稿状态的海外配件供应商（部分信息缺失）
(
    '2025-03-08 14:10:00.000000', 1002, NULL, NULL, 0,
    '韩国首尔特别市江南区狎鸥亭路42号', '42 Apgujeong-ro, Gangnam-gu, Seoul, South Korea',
    12000000.00, '配件', 8000.00, '韩国',
    'krparts@supplier.com', 180, '+82254887777', b'1',
    b'0', b'0', b'1', '김민준 (金敏俊)',
    '韩国首尔精工配件有限公司', 'Seoul Precision Parts Co., Ltd., South Korea',
    '外资', 'TT电汇（季结90天）', '+8225488888',
    '东北亚', '2015-09-15', 3000000000.00, '拟合作的海外配件供应商，主营纺织机械配件，待审核资质文件',
    '首尔精工配件', '引荐', 'DRAFT', 'KEBHH首尔', NULL
),
-- 测试数据3：禁用状态的本地小型供应商（无GRS认证）
(
    '2024-10-12 10:30:00.000000', 1001, '2025-02-28 11:00:00.000000', 1003, 2,
    '浙江省杭州市萧山区瓜沥镇党山工业园区15号', 'No.15 Dangshan Industrial Park, Guali Town, Xiaoshan District, Hangzhou, Zhejiang',
    15000000.00, '辅料', 3000.00, '中国',
    'hzfule@supplier.com', 60, '0571-82586666', b'1',
    b'0', b'0', b'0', '李华',
    '杭州萧山华丰辅料有限公司', 'Hangzhou Xiaoshan Huafeng Auxiliary Material Co., Ltd.',
    '个体', '现金（现结）', '0571-82585555',
    '华东', '2018-04-10', 5000000.00, '因产品质量不达标，2025年2月终止合作，禁用该供应商信息',
    '华丰辅料', '自荐', 'DISABLED', 'CMBCCNBSHGH', '91330109MA98765432'
),
-- 测试数据4：启用状态的初创混合型供应商（部分信息未完善）
(
    '2025-04-20 16:20:00.000000', 1004, NULL, NULL, 1,
    '广东省佛山市南海区西樵镇轻纺城A区23号', 'No.23, Area A, Xiqiao Textile City, Nanhai District, Foshan, Guangdong',
    NULL, '混合型', NULL, '中国',
    'fsmixed@supplier.com', 85, '0757-86887777', b'1',
    b'1', b'0', b'0', '王芳',
    '佛山南海新锐纺织供应商有限公司', 'Foshan Nanhai Xinxui Textile Supplier Co., Ltd.',
    '民营', NULL, '0757-86888888',
    '华南', '2024-08-01', NULL, '初创供应商，主营面料+配件混合型供应，年销售额、厂区面积等信息待完善',
    '新锐纺织', '拓客', 'ENABLED', NULL, '91440605MA87654321'
);

-- 插入测试数据到第三方公司表 com_third_company
INSERT INTO com_third_company (
    create_at, create_by, update_at, update_by, version,
    address, address_en, bank_account, bank_address, bank_name,
    country, email, fax, legal_representative, name, name_en,
    phone, region, remark, short_name, status, swift_code, unified_code
) VALUES
-- 测试数据1：启用状态的国内第三方检测机构（全信息）
(
    '2025-01-25 09:10:00.000000', 1001, '2025-01-25 09:30:00.000000', 1001, 1,
    '上海市闵行区紫星路1000号漕河泾科技绿洲8号楼', 'Building 8, Caohejing Tech Oasis, No.1000 Zixing Road, Minhang District, Shanghai',
    '6228480010009876543', '上海市闵行区莘松路855号', '中国农业银行上海闵行支行',
    '中国', 'sh_test@3party.com', '021-64889999', '赵伟',
    '上海华测检测技术有限公司', 'Shanghai Huace Testing Technology Co., Ltd.',
    '021-64888888', '华东',
    '核心合作第三方检测机构，主营纺织品、工业品质量检测，具备CNAS认证资质',
    '华测检测', 'ENABLED', 'ABOCCNBJSHM', '91310112MA1GB87654'
),
-- 测试数据2：草稿状态的海外报关行（部分信息缺失）
(
    '2025-03-15 15:20:00.000000', 1002, NULL, NULL, 0,
    '新加坡丹戎巴葛路18号国际商务中心25层', '25/F, International Business Centre, 18 Tanjong Pagar Road, Singapore 088542',
    'SG96UOBK80888012345678', '新加坡莱佛士坊10号', '大华银行新加坡总行',
    '新加坡', 'sg_customs@3party.com', '+6562287777', 'Lee Hock Seng',
    '新加坡环球报关行有限公司', 'Singapore Global Customs Brokerage Pte. Ltd.',
    '+6562288888', '东南亚',
    '拟合作的海外报关行，负责东南亚地区进出口报关业务，待审核资质文件',
    '环球报关行（新）', 'DRAFT', 'UOVBSGSGXXX', NULL
),
-- 测试数据3：禁用状态的本地认证代理公司（有更新记录）
(
    '2024-09-20 11:00:00.000000', 1001, '2025-02-10 10:00:00.000000', 1003, 2,
    '广东省深圳市福田区深南大道6008号特区报业大厦15层', '15/F, Special Zone Press Tower, No.6008 Shennan Avenue, Futian District, Shenzhen',
    '6222024403007654321', '深圳市福田区福华三路188号', '中国工商银行深圳福田支行',
    '中国', 'sz_cert@3party.com', '0755-82886666', '陈明',
    '深圳市恒信认证代理有限公司', 'Shenzhen Hengxin Certification Agency Co., Ltd.',
    '0755-82885555', '华南',
    '因多次违规操作导致认证失败，2025年2月终止合作，禁用该第三方公司信息',
    '恒信认证', 'DISABLED', 'ICBKCNBJSZN', '91440300MA5D876543'
),
-- 测试数据4：启用状态的初创第三方物流代理（部分信息未完善）
(
    '2025-04-25 14:40:00.000000', 1004, NULL, NULL, 1,
    '四川省成都市锦江区东大街99号晶融汇2期12层', '12/F, Crystal融汇 Phase 2, No.99 East Street, Jinjiang District, Chengdu',
    NULL, NULL, NULL,
    '中国', 'cd_log_agent@3party.com', '028-86667777', '刘芳',
    '成都新锐物流代理有限公司', 'Chengdu Xinxui Logistics Agency Co., Ltd.',
    '028-86668888', '西南',
    '初创第三方物流代理公司，主营西南地区陆运代理业务，银行信息待完善',
    '新锐物流代理', 'ENABLED', NULL, '91510104MA6B987654'
);

-- 插入测试数据到物料表 com_material
INSERT INTO com_material (
    create_at, create_by, update_at, update_by, version,
    category, name, remark, status, subcategory, unit
) VALUES
-- 测试数据1：启用状态的拉链类辅料（ACCESSORY）
(
    '2025-01-10 09:00:00.000000', 1001, '2025-01-10 09:10:00.000000', 1001, 1,
    'ACCESSORY', '尼龙防水拉链（3#）', '主营户外产品用防水拉链，抗拉强度≥100N', 'ENABLED', 'zip', '米'
),
-- 测试数据2：草稿状态的外层核心面料（FABRIC）
(
    '2025-02-15 14:30:00.000000', 1002, NULL, NULL, 0,
    'FABRIC', '纯棉斜纹面料（16安）', '拟采购的箱包外层主料，克重400g/㎡，待确认供应商', 'DRAFT', 'main', '平方米'
),
-- 测试数据3：禁用状态的五金&填充物类辅料（ACCESSORY）
(
    '2024-11-05 10:20:00.000000', 1001, '2025-03-01 11:00:00.000000', 1003, 2,
    'ACCESSORY', '金属D扣（20mm）+ 羽绒填充物（90白鸭绒）', 'D扣镀层易氧化，羽绒含绒量不达标，终止采购', 'DISABLED', 'hw-fill', '个/千克'
),
-- 测试数据4：启用状态的口袋专用面料（FABRIC）
(
    '2025-04-20 16:00:00.000000', 1004, NULL, NULL, 1,
    'FABRIC', '牛津布口袋面料（420D）', '耐磨抗撕裂，适配箱包口袋部位，库存充足', 'ENABLED', 'pocket', '码'
);

-- 批量插入物料表测试数据（30条）
INSERT INTO com_material (
    create_at, create_by, update_at, update_by, version,
    category, name, remark, status, subcategory, unit
) VALUES
-- ------------- ACCESSORY 品类（辅料）-------------
-- 1. zip（拉链）- 启用
('2025-01-05 08:30:00.000000', 1001, '2025-01-05 08:40:00.000000', 1001, 1,
 'ACCESSORY', '金属自锁拉链（5#）', '服装主拉链，黄铜材质，抗氧化处理', 'ENABLED', 'zip', '米'),
-- 2. zip（拉链）- 草稿
('2025-02-10 10:15:00.000000', 1002, NULL, NULL, 0,
 'ACCESSORY', '树脂隐形拉链（2#）', '女装裙装用隐形拉链，待确认颜色批次', 'DRAFT', 'zip', '米'),
-- 3. zip（拉链）- 禁用
('2024-12-18 14:20:00.000000', 1001, '2025-03-02 09:00:00.000000', 1003, 2,
 'ACCESSORY', '尼龙开尾拉链（8#）', '拉链齿易断裂，质检不合格，禁用', 'DISABLED', 'zip', '米'),
-- 4. button（纽扣）- 启用
('2025-01-12 09:10:00.000000', 1004, '2025-01-12 09:15:00.000000', 1004, 1,
 'ACCESSORY', '天然牛角纽扣（20mm）', '高端服装用纽扣，纹理自然，环保材质', 'ENABLED', 'button', '颗'),
-- 5. button（纽扣）- 草稿
('2025-03-08 15:30:00.000000', 1002, NULL, NULL, 0,
 'ACCESSORY', '金属四合扣（15mm）', '箱包用四合扣，待测试抗拉力参数', 'DRAFT', 'button', '套'),
-- 6. button（纽扣）- 禁用
('2024-11-25 11:00:00.000000', 1001, '2025-02-20 10:30:00.000000', 1003, 2,
 'ACCESSORY', '塑料按扣（10mm）', '易老化脆裂，替换为环保ABS材质款', 'DISABLED', 'button', '颗'),
-- 7. thread（缝纫线）- 启用
('2025-01-20 16:40:00.000000', 1004, NULL, NULL, 1,
 'ACCESSORY', '高强涤纶缝纫线（402#）', '抗拉强度高，适配厚面料缝纫，库存充足', 'ENABLED', 'thread', '轴'),
-- 8. thread（缝纫线）- 草稿
('2025-04-05 13:20:00.000000', 1005, NULL, NULL, 0,
 'ACCESSORY', '纯棉彩色缝纫线（603#）', '手工缝纫用彩线，待确认色卡批次', 'DRAFT', 'thread', '轴'),
-- 9. thread（缝纫线）- 禁用
('2024-10-10 09:00:00.000000', 1001, '2025-01-15 11:00:00.000000', 1003, 2,
 'ACCESSORY', '尼龙缝纫线（202#）', '色牢度不达标，不符合出口标准', 'DISABLED', 'thread', '轴'),
-- 10. small（零散辅助用料）- 启用
('2025-02-05 11:10:00.000000', 1004, '2025-02-05 11:15:00.000000', 1004, 1,
 'ACCESSORY', '无纺粘合衬布（40g/㎡）', '服装领口定型用，耐水洗，粘合力强', 'ENABLED', 'small', '米'),
-- 11. small（零散辅助用料）- 草稿
('2025-03-15 14:00:00.000000', 1002, NULL, NULL, 0,
 'ACCESSORY', '硅胶防滑条（10mm宽）', '鞋材用防滑条，待测试耐磨系数', 'DRAFT', 'small', '米'),
-- 12. small（零散辅助用料）- 禁用
('2024-09-30 16:00:00.000000', 1001, '2025-02-10 08:30:00.000000', 1003, 2,
 'ACCESSORY', '金属鸡眼（8mm）', '孔径偏差超标，无法适配现有模具', 'DISABLED', 'small', '个'),
-- 13. pack（包装物料）- 启用
('2025-01-28 10:20:00.000000', 1005, NULL, NULL, 1,
 'ACCESSORY', '牛皮纸包装袋（25*35cm）', '环保可降解，适配服饰产品包装', 'ENABLED', 'pack', '个'),
-- 14. pack（包装物料）- 草稿
('2025-04-10 09:40:00.000000', 1002, NULL, NULL, 0,
 'ACCESSORY', '防水防潮袋（PE材质）', '箱包运输用防潮袋，待确认厚度规格', 'DRAFT', 'pack', '个'),
-- 15. pack（包装物料）- 禁用
('2024-11-05 15:00:00.000000', 1001, '2025-03-05 10:00:00.000000', 1003, 2,
 'ACCESSORY', 'PVC吊牌（5*8cm）', '含邻苯二甲酸酯，不符合环保新规', 'DISABLED', 'pack', '张'),
-- 16. strap（绳带）- 启用
('2025-02-18 14:30:00.000000', 1004, '2025-02-18 14:35:00.000000', 1004, 1,
 'ACCESSORY', '尼龙织带（2cm宽）', '箱包背带用，断裂强度≥5000N', 'ENABLED', 'strap', '米'),
-- 17. strap（绳带）- 草稿
('2025-03-20 11:00:00.000000', 1005, NULL, NULL, 0,
 'ACCESSORY', '纯棉抽绳（8mm粗）', '卫衣用抽绳，待确认染色牢度', 'DRAFT', 'strap', '米'),
-- 18. strap（绳带）- 禁用
('2024-12-05 10:30:00.000000', 1001, '2025-01-25 09:10:00.000000', 1003, 2,
 'ACCESSORY', '涤纶挂绳（1cm宽）', '起毛起球严重，客户投诉率高', 'DISABLED', 'strap', '米'),
-- 19. hw-fill（五金&填充物）- 启用
('2025-01-15 13:00:00.000000', 1005, NULL, NULL, 1,
 'ACCESSORY', '不锈钢铆钉（6mm）+ 高弹海绵（30密度）', '家具配件用铆钉+坐垫填充物，适配性好', 'ENABLED', 'hw-fill', '个/立方米'),
-- 20. hw-fill（五金&填充物）- 草稿
('2025-04-01 16:10:00.000000', 1002, NULL, NULL, 0,
 'ACCESSORY', '金属气眼（10mm）+ 珍珠棉（20mm厚）', '包装缓冲用，待确认珍珠棉密度参数', 'DRAFT', 'hw-fill', '个/平方米'),
-- 21. hw-fill（五金&填充物）- 禁用
('2024-10-20 14:00:00.000000', 1001, '2025-02-05 11:20:00.000000', 1003, 2,
 'ACCESSORY', '锌合金D扣（30mm）+ 劣质棉絮', 'D扣易生锈，棉絮含杂质量超标', 'DISABLED', 'hw-fill', '个/千克'),

-- ------------- FABRIC 品类（面料）-------------
-- 22. main（外层核心面料）- 启用
('2025-01-08 09:40:00.000000', 1004, '2025-01-08 09:45:00.000000', 1004, 1,
 'FABRIC', '三防冲锋衣面料（20D尼龙）', '防水透气，适配户外服装外层', 'ENABLED', 'main', '平方米'),
-- 23. main（外层核心面料）- 草稿
('2025-03-05 15:10:00.000000', 1002, NULL, NULL, 0,
 'FABRIC', '头层牛皮面料（1.2mm厚）', '箱包外层用料，待确认皮料等级', 'DRAFT', 'main', '平方英尺'),
-- 24. main（外层核心面料）- 禁用
('2024-11-12 10:00:00.000000', 1001, '2025-03-10 08:40:00.000000', 1003, 2,
 'FABRIC', '仿麂皮面料（涤纶）', '掉毛严重，不符合成品质量要求', 'DISABLED', 'main', '米'),
-- 25. lining（内层贴合面料）- 启用
('2025-02-10 12:20:00.000000', 1005, NULL, NULL, 1,
 'FABRIC', '纯棉里布（60支）', '亲肤透气，适配高端服装内层', 'ENABLED', 'lining', '米'),
-- 26. lining（内层贴合面料）- 草稿
('2025-04-15 13:00:00.000000', 1002, NULL, NULL, 0,
 'FABRIC', '防静电里布（涤纶）', '电子防护服内层，待测试防静电系数', 'DRAFT', 'lining', '平方米'),
-- 27. lining（内层贴合面料）- 禁用
('2024-09-15 11:30:00.000000', 1001, '2025-01-30 10:10:00.000000', 1003, 2,
 'FABRIC', '化纤里布（低支）', '透气性差，客户反馈穿着不适', 'DISABLED', 'lining', '米'),
-- 28. pocket（口袋专用面料）- 启用
('2025-01-25 16:00:00.000000', 1004, '2025-01-25 16:05:00.000000', 1004, 1,
 'FABRIC', '帆布口袋面料（12安）', '耐磨抗撕，适配工装裤口袋', 'ENABLED', 'pocket', '码'),
-- 29. pocket（口袋专用面料）- 草稿
('2025-03-25 10:20:00.000000', 1005, NULL, NULL, 0,
 'FABRIC', '防水牛津布口袋面料（600D）', '箱包口袋用料，待确认防水等级', 'DRAFT', 'pocket', '平方米'),
-- 30. yarn（无用字典）- 启用（特殊场景，无实际业务意义）
('2025-02-28 14:40:00.000000', 1001, NULL, NULL, 1,
 'FABRIC', '备用纱线（纯棉）', '无实际业务用途，仅字典占位用', 'ENABLED', 'yarn', '千克');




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
