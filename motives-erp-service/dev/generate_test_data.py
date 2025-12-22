#!/usr/bin/env python3
# -*- coding: utf-8 -*-
import json
import random
from datetime import datetime, timedelta

# 产品类型
PRODUCTS = [
    ("T恤", "T-Shirt"),
    ("衬衫", "Shirt"),
    ("短裤", "Shorts"),
    ("长裤", "Pants"),
    ("牛仔裤", "Jeans"),
    ("外套", "Jacket"),
    ("风衣", "Windbreaker"),
    ("连衣裙", "Dress"),
    ("半身裙", "Skirt"),
    ("毛衣", "Sweater"),
    ("羊毛衫", "Wool Sweater"),
    ("运动服", "Sportswear"),
    ("POLO衫", "Polo Shirt"),
    ("卫衣", "Hoodie"),
    ("马甲", "Vest")
]

# 颜色
COLORS_CN = ["白色", "黑色", "灰色", "红色", "蓝色", "绿色", "黄色", "粉色", "紫色", "橙色", "卡其色", "深蓝色", "浅蓝色", "米白色", "咖啡色", "军绿色", "藏青色", "驼色", "酒红色", "天蓝色"]
COLORS_EN = ["White", "Black", "Gray", "Red", "Blue", "Green", "Yellow", "Pink", "Purple", "Orange", "Khaki", "Navy Blue", "Light Blue", "Beige", "Brown", "Army Green", "Navy", "Camel", "Wine Red", "Sky Blue"]

# 尺码
SIZES_CLOTHING = ["XS", "S", "M", "L", "XL", "XXL"]
SIZES_PANTS = ["28", "30", "32", "34", "36", "38"]
SIZES_JEANS = ["28", "30", "32", "34", "36"]

# 季节
SEASONS = ["2024春夏", "2024秋冬", "2024春季", "2024夏季", "2024秋季", "2024冬季", "2025春夏"]

# 币种
CURRENCIES = ["USD", "CNY", "EUR"]

# 价格条款
INCOTERMS = ["FOB", "CIF", "EXW", "DDP"]

# 结汇方式
PAYMENT_METHODS = ["T/T", "L/C", "D/P", "D/A", "现金", "银行转账"]

# 地址
ADDRESSES = [
    "上海市浦东新区外高桥保税区",
    "广东省广州市白云区",
    "浙江省宁波市北仑区",
    "江苏省苏州市工业园区",
    "山东省青岛市黄岛区",
    "福建省厦门市海沧区",
    "天津市滨海新区",
    "北京市朝阳区",
    "深圳市南山区",
    "杭州市余杭区"
]

def generate_color_code(color_cn, index):
    """生成色号"""
    color_map = {
        "白色": "WHT", "黑色": "BLK", "灰色": "GRY", "红色": "RED", "蓝色": "BLU",
        "绿色": "GRN", "黄色": "YLW", "粉色": "PNK", "紫色": "PRP", "橙色": "ORG",
        "卡其色": "KHK", "深蓝色": "DBL", "浅蓝色": "LBL", "米白色": "BGE", "咖啡色": "BRN",
        "军绿色": "AGN", "藏青色": "NVY", "驼色": "CAM", "酒红色": "WNR", "天蓝色": "SKY"
    }
    prefix = color_map.get(color_cn, "COL")
    return f"{prefix}{index:03d}"

def generate_quotation(index):
    """生成报价单"""
    product_cn, product_en = random.choice(PRODUCTS)
    season = random.choice(SEASONS)
    style_no = f"STYLE-2024-{index:03d}"
    
    num_items = random.randint(2, 5)
    items = []
    used_colors = set()
    
    for i in range(num_items):
        # 确保颜色不重复
        color_cn = random.choice(COLORS_CN)
        while color_cn in used_colors:
            color_cn = random.choice(COLORS_CN)
        used_colors.add(color_cn)
        
        color_en = COLORS_EN[COLORS_CN.index(color_cn)]
        currency = random.choice(CURRENCIES)
        incoterms = random.choice(INCOTERMS)
        
        qty = random.randint(300, 2000)
        unit_cost = round(random.uniform(15.0, 100.0), 2)
        unit_price = round(unit_cost * random.uniform(1.2, 1.8), 2)
        is_return = random.choice([True, False]) if i > 0 else False
        
        items.append({
            "color": color_cn,
            "qty": qty,
            "unitCost": unit_cost,
            "unitPrice": unit_price,
            "currency": currency,
            "isReturn": is_return,
            "incoterms": incoterms,
            "remark": f"{color_cn}款"
        })
    
    return {
        "styleNo": style_no,
        "season": season,
        "productName": product_cn,
        "attachment": f"https://example.com/attachment{index}.pdf",
        "remark": f"测试报价单数据 - {product_cn}系列",
        "quotationRound": random.randint(1, 3),
        "items": items
    }

def generate_sales_order(index):
    """生成订单"""
    product_cn, product_en = random.choice(PRODUCTS)
    season = random.choice(SEASONS)
    style_no = f"STYLE-2024-{index:03d}"
    order_type = random.choice(["DOMESTIC", "FOREIGN"])
    
    # 根据订单类型选择币种和地址
    if order_type == "DOMESTIC":
        currency = "CNY"
        address = random.choice(ADDRESSES[:5])  # 国内地址
        payment_method = random.choice(["现金", "银行转账", "T/T"])
    else:
        currency = random.choice(["USD", "EUR"])
        address = random.choice(ADDRESSES)  # 可以是任何地址
        payment_method = random.choice(["T/T", "L/C", "D/P"])
    
    # 生成日期
    base_date = datetime(2024, 1, 1)
    order_date = base_date + timedelta(days=random.randint(0, 180))
    delivery_date = order_date + timedelta(days=random.randint(60, 120))
    
    # 选择尺码
    if "裤" in product_cn or "牛仔裤" in product_cn:
        sizes = random.sample(SIZES_PANTS, k=random.randint(3, 5))
    else:
        sizes = random.sample(SIZES_CLOTHING, k=random.randint(3, 6))
    
    # 生成颜色
    num_colors = random.randint(2, 4)
    selected_colors = random.sample(list(zip(COLORS_CN, COLORS_EN)), k=num_colors)
    colors_cn = [c[0] for c in selected_colors]
    
    # 生成预算
    unit_price = round(random.uniform(30.0, 150.0), 2)
    processing_fee = round(unit_price * random.uniform(0.2, 0.4), 2)
    material_fee = round(unit_price * random.uniform(0.3, 0.5), 2)
    shipping_fee = round(unit_price * random.uniform(0.05, 0.1), 2)
    management_fee = round(unit_price * random.uniform(0.05, 0.1), 2)
    other_fee = round(unit_price * random.uniform(0.02, 0.05), 2)
    budget_unit_price = round(processing_fee + material_fee + shipping_fee + management_fee + other_fee, 2)
    
    # 生成订单明细
    items = []
    color_index = 0
    for color_cn, color_en in selected_colors:
        color_code = generate_color_code(color_cn, color_index)
        color_index += 1
        
        # 每个颜色选择部分尺码
        color_sizes = random.sample(sizes, k=random.randint(2, len(sizes)))
        
        for size in color_sizes:
            original_quantity = random.randint(100, 800)
            cutting_quantity = random.randint(original_quantity // 20, original_quantity // 10)
            
            items.append({
                "color": color_cn,
                "colorEn": color_en,
                "colorCode": color_code,
                "size": size,
                "originalQuantity": original_quantity,
                "cuttingQuantity": cutting_quantity,
                "remark": f"{color_cn}{size}码"
            })
    
    incoterms = random.choice(INCOTERMS)
    
    return {
        "orderDate": order_date.strftime("%Y-%m-%d"),
        "styleNo": style_no,
        "styleDescription": f"{product_cn} - {season}款",
        "orderType": order_type,
        "customerOrderNo": f"CUST-ORD-2024-{index:03d}",
        "customerOrderItemNo": f"ITEM-{random.randint(1, 3):03d}",
        "budget": {
            "processingFee": processing_fee,
            "materialFee": material_fee,
            "shippingFee": shipping_fee,
            "managementFee": management_fee,
            "otherFee": other_fee,
            "unitPrice": budget_unit_price
        },
        "unitPrice": unit_price,
        "deliveryDate": delivery_date.strftime("%Y-%m-%d"),
        "deliveryAddress": address,
        "image": f"https://example.com/image{index}.jpg",
        "productName": product_cn,
        "currency": currency,
        "unit": "件" if "裤" not in product_cn else "条",
        "sizes": sizes,
        "colors": colors_cn,
        "season": season,
        "incoterms": incoterms,
        "paymentMethod": payment_method,
        "remark": f"测试订单数据 - {product_cn}大货订单",
        "items": items
    }

def main():
    """生成50条测试数据"""
    import os
    random.seed(42)  # 设置随机种子以便结果可重现
    
    # 获取脚本所在目录
    script_dir = os.path.dirname(os.path.abspath(__file__))
    
    # 生成30个报价单和20个订单
    quotation_count = 30
    order_count = 20
    
    # 生成报价单
    for i in range(1, quotation_count + 1):
        data = generate_quotation(i)
        filename = os.path.join(script_dir, f"quotation_{i:03d}.json")
        with open(filename, 'w', encoding='utf-8') as f:
            json.dump(data, f, ensure_ascii=False, indent=2)
        print(f"生成: {os.path.basename(filename)}")
    
    # 生成订单
    for i in range(1, order_count + 1):
        data = generate_sales_order(i + 100)  # 使用不同的编号避免冲突
        filename = os.path.join(script_dir, f"sales_order_{i:03d}.json")
        with open(filename, 'w', encoding='utf-8') as f:
            json.dump(data, f, ensure_ascii=False, indent=2)
        print(f"生成: {os.path.basename(filename)}")
    
    print(f"\n完成！共生成 {quotation_count} 个报价单和 {order_count} 个订单，总计 {quotation_count + order_count} 条数据。")

if __name__ == "__main__":
    main()
