import json
import http.client
import urllib.parse


API_URL = "http://localhost:5173/api/customer.save"

customers = [
    {
        "code": "CUST001",
        "name": "Shanghai Trend Apparel Co., Ltd.",
        "nameEn": "Shanghai Trend Apparel Co., Ltd.",
        "shortName": "Trend Apparel",
        "country": "CN",
        "address": "上海市静安区延安西路 1234 号",
        "addressEn": "No.1234, West Yan'an Road, Jing'an District, Shanghai, China",
        "phone": "+86-21-5555-1001",
        "developmentChannel": "展会",
        "developmentChannelRemark": "上海纺织服装展上接触",
        "incoterms": "FOB Shanghai",
        "paymentMethod": "T/T 30% 预付款，70% 见提单复印件",
        "settlementCurrency": "USD",
        "bank": "Bank of China Shanghai Branch",
        "bankAddress": "No. 200, Yincheng Middle Road, Shanghai, China",
        "bankAccount": "1234567890001",
        "swiftCode": "BKCHCNBJ300",
        "hasOwnBrand": True,
        "ownBrands": "TRENDY WEAR",
        "companyType": "品牌服装公司",
        "inspectionRequirement": "第三方验货，AQL 2.5 / 4.0",
        "auditRequirement": "工厂 BSCI / SEDEX 审核",
        "auditRequirementDetail": "至少一年内有效报告",
        "contactName": "Lily Zhang",
        "contactPhone": "+86-13900000001",
        "contactEmail": "lily.zhang@trend-apparel.com",
        "isInsured": True,
        "insuranceBuyerCode": "PICC-SH-001",
        "insuranceRatio": 0.9,
        "insuranceLimit": 500000,
        "remark": "主做女装快时尚系列",
    },
    {
        "code": "CUST002",
        "name": "Berlin Urban Streetwear GmbH",
        "nameEn": "Berlin Urban Streetwear GmbH",
        "shortName": "Urban Streetwear",
        "country": "DE",
        "address": "Alexanderplatz 5, 10178 Berlin, Germany",
        "addressEn": "Alexanderplatz 5, 10178 Berlin, Germany",
        "phone": "+49-30-5555-2002",
        "developmentChannel": "老客户介绍",
        "developmentChannelRemark": "由德国买手介绍合作",
        "incoterms": "CIF Hamburg",
        "paymentMethod": "L/C at sight",
        "settlementCurrency": "EUR",
        "bank": "Deutsche Bank Berlin Branch",
        "bankAddress": "Unter den Linden 13-15, 10117 Berlin, Germany",
        "bankAccount": "DE11222233334444555555",
        "swiftCode": "DEUTDEBBXXX",
        "hasOwnBrand": True,
        "ownBrands": "URBAN CODE",
        "companyType": "潮牌公司",
        "inspectionRequirement": "在线验货 + 抽检",
        "auditRequirement": "社会责任审核（SMETA）",
        "auditRequirementDetail": "重点关注加班与用工合规",
        "contactName": "Max Müller",
        "contactPhone": "+49-170-2002002",
        "contactEmail": "max.mueller@urbancode.de",
        "isInsured": True,
        "insuranceBuyerCode": "ALLIANZ-DE-002",
        "insuranceRatio": 0.85,
        "insuranceLimit": 800000,
        "remark": "主做卫衣、T恤、工装裤，有稳定补单需求",
    },
    {
        "code": "CUST003",
        "name": "London Classic Menswear Ltd.",
        "nameEn": "London Classic Menswear Ltd.",
        "shortName": "Classic Menswear",
        "country": "GB",
        "address": "221B Baker Street, London NW1 6XE, United Kingdom",
        "addressEn": "221B Baker Street, London NW1 6XE, United Kingdom",
        "phone": "+44-20-7000-3003",
        "developmentChannel": "线上开发",
        "developmentChannelRemark": "通过 LinkedIn 联系并 Zoom 沟通",
        "incoterms": "FOB Ningbo",
        "paymentMethod": "T/T 30% 预付款 + 70% 见提单",
        "settlementCurrency": "GBP",
        "bank": "HSBC London",
        "bankAddress": "8 Canada Square, London E14 5HQ, United Kingdom",
        "bankAccount": "GB33HBUK12345612345678",
        "swiftCode": "HBUKGB4B",
        "hasOwnBrand": True,
        "ownBrands": "LCM",
        "companyType": "男装品牌公司",
        "inspectionRequirement": "在线验货 + 尺寸抽查",
        "auditRequirement": "无硬性审核要求",
        "auditRequirementDetail": "重要款式建议第三方验货",
        "contactName": "James Brown",
        "contactPhone": "+44-7890-300303",
        "contactEmail": "james.brown@lcmenswear.co.uk",
        "isInsured": False,
        "insuranceBuyerCode": "",
        "insuranceRatio": 0,
        "insuranceLimit": 0,
        "remark": "主做西装、衬衫和羊毛大衣，注重版型",
    },
    {
        "code": "CUST004",
        "name": "California Outdoor Sportswear Inc.",
        "nameEn": "California Outdoor Sportswear Inc.",
        "shortName": "CA Outdoor",
        "country": "US",
        "address": "500 Market Street, San Francisco, CA 94105, USA",
        "addressEn": "500 Market Street, San Francisco, CA 94105, USA",
        "phone": "+1-415-555-4004",
        "developmentChannel": "展会",
        "developmentChannelRemark": "拉斯维加斯 MAGIC 展会上接触",
        "incoterms": "FOB Shenzhen",
        "paymentMethod": "T/T 20% 订金 + 80% 见提单",
        "settlementCurrency": "USD",
        "bank": "Bank of America",
        "bankAddress": "100 North Tryon Street, Charlotte, NC 28202, USA",
        "bankAccount": "US998877665544332211",
        "swiftCode": "BOFAUS3N",
        "hasOwnBrand": True,
        "ownBrands": "MOUNTAIN RISE",
        "companyType": "户外运动品牌",
        "inspectionRequirement": "全检关键功能位（拉链、防水、粘合）",
        "auditRequirement": "需要通过户外大牌常用工厂审核",
        "auditRequirementDetail": "关注化学品与环保标准（如 RSL）",
        "contactName": "Emily Johnson",
        "contactPhone": "+1-628-200-4004",
        "contactEmail": "emily.johnson@mountainrise.com",
        "isInsured": True,
        "insuranceBuyerCode": "AIG-US-004",
        "insuranceRatio": 0.8,
        "insuranceLimit": 1000000,
        "remark": "主做冲锋衣、软壳外套，订单单款量较大",
    },
    {
        "code": "CUST005",
        "name": "Sydney Kids Fashion Pty Ltd",
        "nameEn": "Sydney Kids Fashion Pty Ltd",
        "shortName": "Sydney Kids",
        "country": "AU",
        "address": "Level 10, 123 George Street, Sydney NSW 2000, Australia",
        "addressEn": "Level 10, 123 George Street, Sydney NSW 2000, Australia",
        "phone": "+61-2-8005-5005",
        "developmentChannel": "平台开发",
        "developmentChannelRemark": "通过阿里巴巴国际站沟通合作",
        "incoterms": "CIF Sydney",
        "paymentMethod": "T/T 100% 见提单后 30 天",
        "settlementCurrency": "USD",
        "bank": "Commonwealth Bank of Australia",
        "bankAddress": "48 Martin Place, Sydney NSW 2000, Australia",
        "bankAccount": "AU121234567890",
        "swiftCode": "CTBAAU2S",
        "hasOwnBrand": True,
        "ownBrands": "LITTLE KANGAROO",
        "companyType": "童装品牌公司",
        "inspectionRequirement": "重点童装安全标准测试（纽扣、拉链、绳带）",
        "auditRequirement": "需通过儿童用品相关社会责任审核",
        "auditRequirementDetail": "关注安全生产与化学品控制",
        "contactName": "Olivia Wilson",
        "contactPhone": "+61-430-500-505",
        "contactEmail": "olivia.wilson@littlekangaroo.com.au",
        "isInsured": False,
        "insuranceBuyerCode": "",
        "insuranceRatio": 0,
        "insuranceLimit": 0,
        "remark": "主做婴童针织套装和连体衣，要求柔软环保面料",
    },
]


def post_json(url, data):
    parsed = urllib.parse.urlparse(url)
    port = parsed.port or (443 if parsed.scheme == "https" else 80)
    connection_class = http.client.HTTPSConnection if parsed.scheme == "https" else http.client.HTTPConnection
    conn = connection_class(parsed.hostname, port)

    payload = json.dumps(data)
    headers = {"Content-Type": "application/json"}

    conn.request("POST", parsed.path or "/", body=payload, headers=headers)
    response = conn.getresponse()
    body = response.read().decode("utf-8", errors="ignore")

    if 200 <= response.status < 300:
        return response.status, body
    raise RuntimeError(f"HTTP {response.status}: {body}")


if __name__ == "__main__":
    for customer in customers:
        print(f"开始创建客户: {customer['code']} - {customer['shortName']}")
        try:
            status, body = post_json(API_URL, customer)
            print(f"成功: {customer['code']}, 响应: {body}")
        except Exception as exc:
            print(f"失败: {customer['code']}, {exc}")
