#!/bin/bash

# 测试环境URL
BASE_URL="http://localhost:9000"

# 客户ID（使用测试数据）
CUSTOMER_ID=1

# 创建报价单函数
create_quotation() {
    local index=$1
    local style_no="STYLE$(printf "%03d" $index)"
    local customer_order_no="PO$(printf "%03d" $index)"
    local season="2025 Autumn"
    local product_name="测试产品$index"
    
    echo "创建报价单 $index：款号=$style_no, 客户单号=$customer_order_no"
    
    curl -X POST "$BASE_URL/dev.createTestQuotation" \
    -H "Content-Type: application/json" \
    -d "{
        \"customerId\": $CUSTOMER_ID,
        \"styleNo\": \"$style_no\",
        \"season\": \"$season\",
        \"productName\": \"$product_name\",
        \"quotationRound\": 1,
        \"remark\": \"测试报价单 $index\",
        \"items\": [
            {
                \"color\": \"红色\",
                \"qty\": 500,
                \"unitCost\": 30.00,
                \"unitPrice\": 50.00,
                \"currency\": \"CNY\",
                \"isReturn\": false,
                \"incoterms\": \"FOB\",
                \"remark\": \"红色款 $index\" 
            }
        ]
    }"
    
    echo -e "\n-----------------------------------\n"
}

# 创建大货订单函数
create_sales_order() {
    local index=$1
    local style_no="STYLE$(printf "%03d" $index)"
    local customer_order_no="PO$(printf "%03d" $index)"
    local season="2025 Autumn"
    local product_name="测试产品$index"
    local order_date=$(date +"%Y-%m-%d")
    local delivery_date=$(date -v+30d +"%Y-%m-%d")
    
    echo "创建大货订单 $index：款号=$style_no, 客户单号=$customer_order_no"
    
    curl -X POST "$BASE_URL/dev.createTestSalesOrder" \
    -H "Content-Type: application/json" \
    -d "{
        \"customerId\": $CUSTOMER_ID,
        \"orderDate\": \"$order_date\",
        \"styleNo\": \"$style_no\",
        \"styleDescription\": \"测试产品 $index 描述\",
        \"orderType\": \"DOMESTIC\",
        \"customerOrderNo\": \"$customer_order_no\",
        \"customerOrderItemNo\": \"$customer_order_no-001\",
        \"unitPrice\": 52.50,
        \"deliveryDate\": \"$delivery_date\",
        \"deliveryAddress\": \"上海市浦东新区张江高科技园区博云路2号\",
        \"productName\": \"$product_name\",
        \"currency\": \"CNY\",
        \"unit\": \"件\",
        \"sizes\": [\"S\", \"M\", \"L\"],
        \"colors\": [\"红色\"],
        \"season\": \"$season\",
        \"incoterms\": \"FOB\",
        \"paymentMethod\": \"T/T\",
        \"remark\": \"测试大货订单 $index\",
        \"budget\": {
            \"processingFee\": 15.00,
            \"materialFee\": 25.00,
            \"shippingFee\": 2.00,
            \"managementFee\": 1.00,
            \"otherFee\": 1.50,
            \"unitPrice\": 44.50
        },
        \"items\": [
            {
                \"color\": \"红色\",
                \"colorEn\": \"Red\",
                \"colorCode\": \"RD-001\",
                \"size\": \"S\",
                \"originalQuantity\": 100,
                \"cuttingQuantity\": 105
            },
            {
                \"color\": \"红色\",
                \"colorEn\": \"Red\",
                \"colorCode\": \"RD-001\",
                \"size\": \"M\",
                \"originalQuantity\": 200,
                \"cuttingQuantity\": 210
            },
            {
                \"color\": \"红色\",
                \"colorEn\": \"Red\",
                \"colorCode\": \"RD-001\",
                \"size\": \"L\",
                \"originalQuantity\": 150,
                \"cuttingQuantity\": 158
            }
        ]
    }"
    
    echo -e "\n-----------------------------------\n"
}

# 执行测试：创建20个报价单
echo "=== 创建20个报价单 ==="
for i in {1..20}
do
    create_quotation $i
    sleep 1

done

# 执行测试：创建20个大货订单
echo "=== 创建20个大货订单 ==="
for i in {1..20}
do
    create_sales_order $i
    sleep 1
done

echo "所有20个报价单和20个大货订单创建完成！"
