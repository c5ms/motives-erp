import json
import requests
import os
import time
from datetime import datetime

SCRIPT_DIR = os.path.dirname(__file__)
CONFIG_FILE = os.path.join(SCRIPT_DIR, 'config.json')
DATA_DIR = os.path.join(SCRIPT_DIR, 'data', 'generated')
LOG_DIR = os.path.join(SCRIPT_DIR, 'data', 'logs')

os.makedirs(DATA_DIR, exist_ok=True)
os.makedirs(LOG_DIR, exist_ok=True)

def setup_logging():
    log_file = os.path.join(LOG_DIR, f'generate-materials-{datetime.now().strftime("%Y%m%d-%H%M%S")}.log')
    def log(message):
        timestamp = datetime.now().strftime('%Y-%m-%d %H:%M:%S')
        log_line = f'[{timestamp}] {message}'
        print(log_line)
        with open(log_file, 'a', encoding='utf-8') as f:
            f.write(log_line + '\n')
    return log

def read_config():
    with open(CONFIG_FILE, 'r', encoding='utf-8') as f:
        return json.load(f)

def generate_materials(config):
    suppliers = config['suppliers']
    customers = config['customers']
    material_types = config['material_types']
    settings = config['settings']
    materials_per_combination = settings.get('materials_per_combination', 2)
    max_materials = settings.get('max_materials', 100)
    
    materials = []
    code_counter = 1
    
    for supplier_id in suppliers:
        for customer_id in customers:
            for material_type_code in material_types:
                category = "FABRIC" if material_type_code.startswith("1-") else "ACCESSORY"
                nature = "CUTTING" if category == "FABRIC" else "PRODUCTION"
                
                for i in range(materials_per_combination):
                    if len(materials) >= max_materials:
                        return materials
                    
                    code = f"MAT{code_counter:03d}"
                    code_counter += 1
                    
                    material = {
                        "code": code,
                        "category": category,
                        "type": material_type_code,
                        "path": material_type_code,
                        "nature": nature,
                        "supplierId": supplier_id,
                        "customerId": customer_id,
                        "source": "SELF",
                        "purchaseCurrency": "CNY",
                        "conversionRate": 1,
                        "specialPrice": False,
                        "exclusivePrice": False,
                        "status": "ENABLED"
                    }
                    
                    if category == "FABRIC":
                        is_chemical_fiber = "1-4" in material_type_code
                        material.update({
                            "purchaseUnit": "米",
                            "baseUnit": "米",
                            "invoiceName": f"{material_type_code}面料",
                            "technique": "梭织" if i % 2 == 0 else "针织",
                            "construction": "100%涤纶" if is_chemical_fiber else "100%羊毛",
                            "density": "150g/m²" if is_chemical_fiber else "200g/m²",
                            "composition": "100%涤纶" if is_chemical_fiber else "100%羊毛",
                            "compositionEn": "100%POLYESTER" if is_chemical_fiber else "100%WOOL",
                            "invoiceNameEn": f"{material_type_code} Fabric",
                            "specification": "幅宽150cm",
                            "weight": 0.15 if is_chemical_fiber else 0.2,
                            "minimumOrderQuantity": 300,
                            "productionCycleDays": 10 if "1-4-6" in material_type_code else 7,
                            "remark": f"适用于{material_type_code}类服装",
                            "color": "白色" if i % 2 == 0 else "黑色",
                            "colorEn": "White" if i % 2 == 0 else "Black",
                            "price": 35.0 if is_chemical_fiber else 65.0
                        })
                    else:
                        if "2-7" in material_type_code:
                            is_full_acetate = "2-7-8" in material_type_code
                            material.update({
                                "purchaseUnit": "米",
                                "baseUnit": "米",
                                "invoiceName": f"{material_type_code}里料",
                                "technique": "平纹织造",
                                "construction": "100%醋酸" if is_full_acetate else "70%醋酸30%粘胶",
                                "density": "",
                                "composition": "100%醋酸" if is_full_acetate else "70%醋酸30%粘胶",
                                "compositionEn": "100%ACETATE" if is_full_acetate else "70%ACETATE 30%RAYON",
                                "invoiceNameEn": f"{material_type_code} Lining",
                                "specification": "幅宽150cm",
                                "weight": 0.1,
                                "minimumOrderQuantity": 200,
                                "productionCycleDays": 3,
                                "remark": "适用于服装内衬",
                                "color": "米色" if i % 2 == 0 else "灰色",
                                "colorEn": "Beige" if i % 2 == 0 else "Gray",
                                "price": 15.0 if is_full_acetate else 8.0
                            })
                        elif "2-17" in material_type_code:
                            is_metal = "2-17-19" in material_type_code
                            material.update({
                                "purchaseUnit": "个",
                                "baseUnit": "个",
                                "invoiceName": f"{material_type_code}纽扣",
                                "technique": "压铸工艺" if is_metal else "打磨工艺",
                                "construction": "金属" if is_metal else "贝壳",
                                "density": "",
                                "composition": "锌合金" if is_metal else "贝壳",
                                "compositionEn": "ZINC ALLOY" if is_metal else "SHELL",
                                "invoiceNameEn": f"{material_type_code} Button",
                                "specification": "直径15mm",
                                "weight": 0.003 if is_metal else 0.002,
                                "minimumOrderQuantity": 1000,
                                "productionCycleDays": 5 if is_metal else 7,
                                "remark": "适用于衬衫、西装等",
                                "color": "金色" if is_metal else "天然色",
                                "colorEn": "Gold" if is_metal else "Natural",
                                "price": 0.5 if is_metal else 1.2
                            })
                        elif "2-14" in material_type_code:
                            is_metal = "2-14-16" in material_type_code
                            material.update({
                                "purchaseUnit": "条",
                                "baseUnit": "条",
                                "invoiceName": f"{material_type_code}拉链",
                                "technique": "压铸工艺" if is_metal else "注塑工艺",
                                "construction": "金属" if is_metal else "树脂",
                                "density": "",
                                "composition": "铜" if is_metal else "聚甲醛",
                                "compositionEn": "COPPER" if is_metal else "POM",
                                "invoiceNameEn": f"{material_type_code} Zipper",
                                "specification": "长度20cm",
                                "weight": 0.02 if is_metal else 0.015,
                                "minimumOrderQuantity": 1000,
                                "productionCycleDays": 5,
                                "remark": "适用于夹克、外套等",
                                "color": "古铜色" if is_metal else "黑色",
                                "colorEn": "Antique Brass" if is_metal else "Black",
                                "price": 3.5 if is_metal else 2.5
                            })
                        elif "2-10" in material_type_code:
                            if "2-10-13" in material_type_code:
                                material.update({
                                    "purchaseUnit": "个",
                                    "baseUnit": "个",
                                    "invoiceName": f"{material_type_code}胸杯",
                                    "technique": "模压工艺",
                                    "construction": "海绵",
                                    "density": "",
                                    "composition": "海绵",
                                    "compositionEn": "SPONGE",
                                    "invoiceNameEn": f"{material_type_code} Bra Cup",
                                    "specification": "B杯" if i % 2 == 0 else "C杯",
                                    "weight": 0.02,
                                    "minimumOrderQuantity": 500,
                                    "productionCycleDays": 5,
                                    "remark": "适用于女装、内衣等",
                                    "color": "白色" if i % 2 == 0 else "肤色",
                                    "colorEn": "White" if i % 2 == 0 else "Skin",
                                    "price": 0.8
                                })
                            else:
                                is_standard_pad = "2-10-12" in material_type_code
                                material.update({
                                    "purchaseUnit": "个",
                                    "baseUnit": "个",
                                    "invoiceName": f"{material_type_code}垫肩",
                                    "technique": "粘合工艺",
                                    "construction": "海绵",
                                    "density": "",
                                    "composition": "海绵",
                                    "compositionEn": "SPONGE",
                                    "invoiceNameEn": f"{material_type_code} Shoulder Pad",
                                    "specification": "10x8cm" if is_standard_pad else "8x6cm",
                                    "weight": 0.01 if is_standard_pad else 0.008,
                                    "minimumOrderQuantity": 1000,
                                    "productionCycleDays": 3,
                                    "remark": f"适用于{material_type_code}类服装",
                                    "color": "白色",
                                    "colorEn": "White",
                                    "price": 0.15 if is_standard_pad else 0.1
                                })
                    
                    material["supplierArticle"] = f"{material_type_code.replace('-', '')}-{supplier_id}-{i+1}"
                    material["internalArticle"] = f"{material_type_code.replace('-', '')}-{code_counter}"
                    material["customerArticle"] = f"CUST{customer_id}-{material_type_code.replace('-', '')}-{i+1}"
                    
                    materials.append(material)
    
    return materials

def save_materials(materials):
    timestamp = datetime.now().strftime('%Y%m%d-%H%M%S')
    filename = os.path.join(DATA_DIR, f'materials-{timestamp}.json')
    with open(filename, 'w', encoding='utf-8') as f:
        json.dump(materials, f, ensure_ascii=False, indent=2)
    return filename

def send_materials(materials, config, log):
    api_url = config['settings']['api_url']
    request_interval = config['settings'].get('request_interval', 2)
    batch_size = config['settings'].get('batch_size', 10)
    
    success_count = 0
    failure_count = 0
    
    for idx, material in enumerate(materials, 1):
        try:
            log(f'发送物料 {idx}/{len(materials)}: {material["code"]} - {material["category"]}/{material["type"]} (供应商:{material["supplierId"]}, 客户:{material["customerId"]})')
            response = requests.post(api_url, json=material, timeout=30)
            if response.status_code == 200:
                success_count += 1
                log(f'成功: {material["code"]}')
            else:
                failure_count += 1
                log(f'失败: {material["code"]}, HTTP {response.status_code}: {response.text[:100]}')
        except Exception as e:
            failure_count += 1
            log(f'失败: {material["code"]}, 错误: {str(e)}')
        
        if idx % batch_size == 0 and idx < len(materials):
            log(f'已发送 {idx} 个物料...')
         
    
    log(f'物料发送完成')
    log(f'成功: {success_count} 个')
    log(f'失败: {failure_count} 个')
    
    return success_count, failure_count

def main():
    log = setup_logging()
    log('开始生成物料数据')
    
    config = read_config()
    log(f'读取配置: {len(config["suppliers"])} 个供应商, {len(config["customers"])} 个客户, {len(config["material_types"])} 个物料类型')
    
    materials = generate_materials(config)
    log(f'生成 {len(materials)} 个物料')
    
    filename = save_materials(materials)
    log(f'保存物料数据到: {filename}')
    
    send_materials(materials, config, log)
    
    log('物料生成和发送完成')

if __name__ == '__main__':
    main()