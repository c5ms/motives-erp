#!/bin/bash

# 测试环境URL
BASE_URL="http://localhost:9000"

# 不同的客户ID列表
CUSTOMER_IDS=(1 2 3 4 5)

# 有限的款号列表，用于重复使用
STYLE_NOS=("STYLE001" "STYLE002" "STYLE003" "STYLE004" "STYLE005")

# 创建报价单函数
create_quotation() {
    local index=$1
    local customer_index=$((index % ${#CUSTOMER_IDS[@]}))
    local customer_id=${CUSTOMER_IDS[$customer_index]}
    local style_index=$((index % ${#STYLE_NOS[@]}))
    local style_no=${STYLE_NOS[$style_index]}
    local customer_order_no="T$(printf "%02d" $index)"
    local season="2025 Winter"
    local product_name="冬季产品$index"
    
    echo "创建报价单 $index：客户ID=$customer_id, 款号=$style_no, 客户单号=$customer_order_no"
    
    curl -X POST "$BASE_URL/dev.createTestQuotation" \
    -H "Content-Type: application/json" \
    -d "{
        \"customerId\": $customer_id,
        \"styleNo\": \"$style_no\",
        \"season\": \"$season\",
        \"productName\": \"$product_name\",
        \"quotationRound\": 1,
        \"remark\": \"冬季测试报价单 $index\",
        \"items\": [
            {
                \"color\": \"黑色\",
                \"qty\": 300,
                \"unitCost\": 40.00,
                \"unitPrice\": 70.00,
                \"currency\": \"CNY\",
                \"isReturn\": false,
                \"incoterms\": \"CIF\",
                \"remark\": \"黑色款 $index\" 
            }
        ]
    }"
    
    echo -e "\n-----------------------------------\n"
}

# 创建大货订单函数
create_sales_order() {
    local index=$1
    local customer_index=$((index % ${#CUSTOMER_IDS[@]}))
    local customer_id=${CUSTOMER_IDS[$customer_index]}
    local style_index=$((index % ${#STYLE_NOS[@]}))
    local style_no=${STYLE_NOS[$style_index]}
    local customer_order_no="S$(printf "%02d" $index)"
    local season="2025 Winter"
    local product_name="冬季产品$index"
    local order_date=$(date +"%Y-%m-%d")
    local delivery_date=$(date -v+45d +"%Y-%m-%d")
    
    echo "创建大货订单 $index：客户ID=$customer_id, 款号=$style_no, 客户单号=$customer_order_no"
    
    curl -X POST "$BASE_URL/dev.createTestSalesOrder" \
    -H "Content-Type: application/json" \
    -d "{
        \"customerId\": $customer_id,
        \"orderDate\": \"$order_date\",
        \"styleNo\": \"$style_no\",
        \"styleDescription\": \"冬季保暖系列 $index\",
        \"orderType\": \"DOMESTIC\",
        \"customerOrderNo\": \"$customer_order_no\",
        \"customerOrderItemNo\": \"$customer_order_no-001\",
        \"unitPrice\": 75.00,
        \"deliveryDate\": \"$delivery_date\",
        \"deliveryAddress\": \"上海市浦东新区张江高科技园区博云路2号\",
        \"productName\": \"$product_name\",
        \"currency\": \"CNY\",
        \"unit\": \"件\",
        \"sizes\": [\"M\", \"L\", \"XL\"],
        \"colors\": [\"黑色\"],
        \"season\": \"$season\",
        \"incoterms\": \"CIF\",
        \"paymentMethod\": \"L/C\",
        \"remark\": \"冬季测试大货订单 $index\",
        \"budget\": {
            \"processingFee\": 20.00,
            \"materialFee\": 35.00,
            \"shippingFee\": 3.00,
            \"managementFee\": 2.00,
            \"otherFee\": 2.00,
            \"unitPrice\": 62.00
        },
        \"items\": [
            {
                \"color\": \"黑色\",
                \"colorEn\": \"Black\",
                \"colorCode\": \"BK-001\",
                \"size\": \"M\",
                \"originalQuantity\": 150,
                \"cuttingQuantity\": 158
            },
            {
                \"color\": \"黑色\",
                \"colorEn\": \"Black\",
                \"colorCode\": \"BK-001\",
                \"size\": \"L\",
                \"originalQuantity\": 200,
                \"cuttingQuantity\": 210
            },
            {
                \"color\": \"黑色\",
                \"colorEn\": \"Black\",
                \"colorCode\": \"BK-001\",
                \"size\": \"XL\",
                \"originalQuantity\": 100,
                \"cuttingQuantity\": 105
            }
        ]
    }"
    
    echo -e "\n-----------------------------------\n"
}

# 执行测试：创建15个报价单
echo "=== 创建15个报价单 ==="
for i in {1..15}
do
    create_quotation $i
    sleep 1
done

# 执行测试：创建15个大货订单
echo "=== 创建15个大货订单 ==="
for i in {1..15}
do
    create_sales_order $i
    sleep 1
done

echo "所有数据创建完成！"
