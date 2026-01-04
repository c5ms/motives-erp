package com.motiveschina.erp.domain.plan.material;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * MaterialPlan 单元测试
 * <p>
 * 采用 BDD 风格，体现业务测试用例
 * <p>
 * 注意：必须使用 setItems() 方法来初始化 plan，才能正确计算需求总量和更新状态
 */
@DisplayName("物料计划领域模型测试")
class MaterialPlanTest {

    private Material material;
    private Supplier supplier;
    private Customer customer;

    @BeforeEach
    void setUp() {
        supplier = new Supplier();
        supplier.setId(1L);
        supplier.setName("供应商A");

        material = new Material();
        material.setId(1L);
        material.setName("物料A");
        material.setSupplier(supplier);

        customer = new Customer();
        customer.setId(1L);
        customer.setName("客户A");
    }

    @Test
    @DisplayName("用例1：设置计划项 - 替换所有现有项")
    void testSetItems_ReplaceAllItems() {
        // Given: 已有计划包含订单项A，需求100
        var plan = MaterialPlan.create(material, "红色", "M")
            .setBulkOrder(1L, 1L, customer, "STYLE001")
            .setItems(List.of(
                MaterialPlanItem.create(material, "红色", "M", new BigDecimal("100"))
                    .setConsumptionAndLoss(new BigDecimal("1.2"), BigDecimal.ZERO)
            ));

        // When: 设置新计划项[订单项B: 需求200, 订单项C: 需求300]
        plan.setItems(List.of(
            MaterialPlanItem.create(material, "红色", "M", new BigDecimal("200"))
                .setConsumptionAndLoss(new BigDecimal("1.2"), BigDecimal.ZERO),
            MaterialPlanItem.create(material, "红色", "M", new BigDecimal("300"))
                .setConsumptionAndLoss(new BigDecimal("1.2"), BigDecimal.ZERO)
        ));

        // Then: 计划包含订单项B和C，需求总量=500，状态=EFFECTIVE，原有订单项A被替换
        assertEquals(2, plan.getItems().size());
        assertEquals(new BigDecimal("500"), plan.getQuantity().getDemandQty());
        assertEquals(MaterialPlanStatus.EFFECTIVE, plan.getStatus());
        assertFalse(plan.isEmpty());
    }

    @Test
    @DisplayName("用例2：设置计划项 - 设置空列表")
    void testSetItems_EmptyList() {
        // Given: 已有计划包含订单项A，需求100
        var plan = MaterialPlan.create(material, "红色", "M")
            .setBulkOrder(1L, 1L, customer, "STYLE001")
            .setItems(List.of(
                MaterialPlanItem.create(material, "红色", "M", new BigDecimal("100"))
                    .setConsumptionAndLoss(new BigDecimal("1.2"), BigDecimal.ZERO)
            ));

        // When: 设置空列表
        plan.setItems(new ArrayList<>());

        // Then: 计划为空，需求总量=0，状态=INVALID
        assertTrue(plan.getItems().isEmpty());
        assertEquals(BigDecimal.ZERO, plan.getQuantity().getDemandQty());
        assertEquals(MaterialPlanStatus.INVALID, plan.getStatus());
        assertTrue(plan.isEmpty());
    }

    @Test
    @DisplayName("用例3：设置计划项 - 自动计算需求总量")
    void testSetItems_AutoCalculateDemandQty() {
        // Given: 空计划
        var plan = MaterialPlan.create(material, "红色", "M")
            .setBulkOrder(1L, 1L, customer, "STYLE001");

        // When: 设置计划项[需求100, 需求200, 需求300]
        plan.setItems(List.of(
            MaterialPlanItem.create(material, "红色", "M", new BigDecimal("100"))
                .setConsumptionAndLoss(new BigDecimal("1.2"), BigDecimal.ZERO),
            MaterialPlanItem.create(material, "红色", "M", new BigDecimal("200"))
                .setConsumptionAndLoss(new BigDecimal("1.2"), BigDecimal.ZERO),
            MaterialPlanItem.create(material, "红色", "M", new BigDecimal("300"))
                .setConsumptionAndLoss(new BigDecimal("1.2"), BigDecimal.ZERO)
        ));

        // Then: 需求总量=600，状态=EFFECTIVE
        assertEquals(3, plan.getItems().size());
        assertEquals(new BigDecimal("600"), plan.getQuantity().getDemandQty());
        assertEquals(MaterialPlanStatus.EFFECTIVE, plan.getStatus());
    }

    @Test
    @DisplayName("用例4：设置计划项 - 自动关联计划")
    void testSetItems_AutoSetPlan() {
        // Given: 空计划
        var plan = MaterialPlan.create(material, "红色", "M")
            .setBulkOrder(1L, 1L, customer, "STYLE001");

        var item = MaterialPlanItem.create(material, "红色", "M", new BigDecimal("100"))
            .setConsumptionAndLoss(new BigDecimal("1.2"), BigDecimal.ZERO);

        // When: 设置计划项
        plan.setItems(List.of(item));

        // Then: 计划项自动关联到计划
        assertEquals(plan, item.getPlan());
        assertEquals(plan.getBulkOrderId(), item.getBulkOrderId());
        assertEquals(plan.getBulkMaterialId(), item.getBulkMaterialId());
    }

    @Test
    @DisplayName("用例5：设置计划项 - 过滤无效项（需求为0）")
    void testSetItems_FilterInvalidItems() {
        // Given: 空计划
        var plan = MaterialPlan.create(material, "红色", "M")
            .setBulkOrder(1L, 1L, customer, "STYLE001");

        // When: 设置计划项[需求100, 需求0, 需求200]
        plan.setItems(List.of(
            MaterialPlanItem.create(material, "红色", "M", new BigDecimal("100"))
                .setConsumptionAndLoss(new BigDecimal("1.2"), BigDecimal.ZERO),
            MaterialPlanItem.create(material, "红色", "M", BigDecimal.ZERO)
                .setConsumptionAndLoss(new BigDecimal("1.2"), BigDecimal.ZERO),
            MaterialPlanItem.create(material, "红色", "M", new BigDecimal("200"))
                .setConsumptionAndLoss(new BigDecimal("1.2"), BigDecimal.ZERO)
        ));

        // Then: 需求总量=300（只计算有效项），状态=EFFECTIVE
        assertEquals(3, plan.getItems().size());
        assertEquals(new BigDecimal("300"), plan.getQuantity().getDemandQty());
        assertEquals(MaterialPlanStatus.EFFECTIVE, plan.getStatus());
    }

    @Test
    @DisplayName("用例6：清空计划 - 无已获取数量")
    void testClear_NoAcquiredQuantity() {
        // Given: 计划包含订单项A，需求100，已获取数量=0
        var plan = MaterialPlan.create(material, "红色", "M")
            .setBulkOrder(1L, 1L, customer, "STYLE001")
            .setItems(List.of(
                MaterialPlanItem.create(material, "红色", "M", new BigDecimal("100"))
                    .setConsumptionAndLoss(new BigDecimal("1.2"), BigDecimal.ZERO)
            ));

        // When: 清空计划
        plan.clear();

        // Then: 计划为空，需求总量=0，状态=INVALID
        assertTrue(plan.getItems().isEmpty());
        assertEquals(BigDecimal.ZERO, plan.getQuantity().getDemandQty());
        assertEquals(MaterialPlanStatus.INVALID, plan.getStatus());
        assertTrue(plan.isEmpty());
    }

    @Test
    @DisplayName("用例7：清空计划 - 有已获取数量")
    void testClear_WithAcquiredQuantity() {
        // Given: 计划包含订单项A，需求100，已获取数量=50
        var plan = MaterialPlan.create(material, "红色", "M")
            .setBulkOrder(1L, 1L, customer, "STYLE001")
            .setItems(List.of(
                MaterialPlanItem.create(material, "红色", "M", new BigDecimal("100"))
                    .setConsumptionAndLoss(new BigDecimal("1.2"), BigDecimal.ZERO)
            ));

        plan.setQuantity(plan.getQuantity().withAcquiredQty(new BigDecimal("50")));

        // When: 清空计划
        plan.clear();

        // Then: 计划为空，需求总量=0，已获取数量=50，状态=INVALID
        assertTrue(plan.getItems().isEmpty());
        assertEquals(BigDecimal.ZERO, plan.getQuantity().getDemandQty());
        assertEquals(new BigDecimal("50"), plan.getQuantity().getAcquiredQty());
        assertEquals(MaterialPlanStatus.INVALID, plan.getStatus());
        assertTrue(plan.isEmpty());
    }

    @Test
    @DisplayName("用例8：更新数量 - 添加采购计划")
    void testUpdateQuantity_AddSchedule() {
        // Given: 计划需求100，已获取0
        var plan = MaterialPlan.create(material, "红色", "M")
            .setBulkOrder(1L, 1L, customer, "STYLE001")
            .setItems(List.of(
                MaterialPlanItem.create(material, "红色", "M", new BigDecimal("100"))
                    .setConsumptionAndLoss(new BigDecimal("1.2"), BigDecimal.ZERO)
            ));

        // When: 添加采购计划，数量=30
        var schedule = new MaterialSchedule();
        schedule.setQuantity(new BigDecimal("30"));
        plan.updateQuantity(List.of(schedule));

        // Then: 已获取数量=30，待获取数量=70
        assertEquals(new BigDecimal("30"), plan.getQuantity().getAcquiredQty());
        assertEquals(new BigDecimal("70"), plan.getQuantity().getPendingQty());
    }

    @Test
    @DisplayName("用例9：更新数量 - 删除采购计划")
    void testUpdateQuantity_RemoveSchedule() {
        // Given: 计划需求100，已获取50（包含数量20的采购计划）
        var plan = MaterialPlan.create(material, "红色", "M")
            .setBulkOrder(1L, 1L, customer, "STYLE001")
            .setItems(List.of(
                MaterialPlanItem.create(material, "红色", "M", new BigDecimal("100"))
                    .setConsumptionAndLoss(new BigDecimal("1.2"), BigDecimal.ZERO)
            ));

        var schedule1 = new MaterialSchedule();
        schedule1.setQuantity(new BigDecimal("30"));
        var schedule2 = new MaterialSchedule();
        schedule2.setQuantity(new BigDecimal("20"));
        plan.updateQuantity(List.of(schedule1, schedule2));

        // When: 删除数量=20的采购计划
        plan.updateQuantity(List.of(schedule1));

        // Then: 已获取数量=30，待获取数量=70
        assertEquals(new BigDecimal("30"), plan.getQuantity().getAcquiredQty());
        assertEquals(new BigDecimal("70"), plan.getQuantity().getPendingQty());
    }

    @Test
    @DisplayName("用例10：判断是否为空 - 有需求")
    void testIsEmpty_WithDemand() {
        // Given: 计划需求100，已获取0
        var plan = MaterialPlan.create(material, "红色", "M")
            .setBulkOrder(1L, 1L, customer, "STYLE001")
            .setItems(List.of(
                MaterialPlanItem.create(material, "红色", "M", new BigDecimal("100"))
                    .setConsumptionAndLoss(new BigDecimal("1.2"), BigDecimal.ZERO)
            ));

        // When & Then: 判断是否为空
        assertFalse(plan.isEmpty());
    }

    @Test
    @DisplayName("用例11：判断是否为空 - 无需求")
    void testIsEmpty_NoDemand() {
        // Given: 计划需求0，已获取0
        var plan = MaterialPlan.create(material, "红色", "M")
            .setBulkOrder(1L, 1L, customer, "STYLE001");

        // When & Then: 判断是否为空
        assertTrue(plan.isEmpty());
    }

    @Test
    @DisplayName("用例12：判断是否有效 - 有效状态")
    void testIsEffective_EffectiveStatus() {
        // Given: 计划包含订单项，需求100
        var plan = MaterialPlan.create(material, "红色", "M")
            .setBulkOrder(1L, 1L, customer, "STYLE001")
            .setItems(List.of(
                MaterialPlanItem.create(material, "红色", "M", new BigDecimal("100"))
                    .setConsumptionAndLoss(new BigDecimal("1.2"), BigDecimal.ZERO)
            ));

        // When & Then: 判断是否有效
        assertTrue(plan.isEffective());
        assertEquals(MaterialPlanStatus.EFFECTIVE, plan.getStatus());
    }

    @Test
    @DisplayName("用例13：判断是否有效 - 无效状态")
    void testIsEffective_InvalidStatus() {
        // Given: 空计划
        var plan = MaterialPlan.create(material, "红色", "M")
            .setBulkOrder(1L, 1L, customer, "STYLE001")
            .setItems(new ArrayList<>());

        // When & Then: 判断是否有效
        assertFalse(plan.isEffective());
        assertEquals(MaterialPlanStatus.INVALID, plan.getStatus());
    }

    @Test
    @DisplayName("用例14：链式调用 - setItems返回自身")
    void testSetItems_ChainCall() {
        // Given: 空计划
        var plan = MaterialPlan.create(material, "红色", "M")
            .setBulkOrder(1L, 1L, customer, "STYLE001");

        // When: 链式调用 setItems
        var result = plan.setItems(List.of(
            MaterialPlanItem.create(material, "红色", "M", new BigDecimal("100"))
                .setConsumptionAndLoss(new BigDecimal("1.2"), BigDecimal.ZERO)
        ));

        // Then: 返回自身，可以继续链式调用
        assertEquals(plan, result);
        assertEquals(1, plan.getItems().size());
        assertEquals(new BigDecimal("100"), plan.getQuantity().getDemandQty());
    }
}
