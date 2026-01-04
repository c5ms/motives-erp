package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.order.*;
import com.motiveschina.erp.domain.plan.material.*;
import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * MaterialPlanManager 单元测试
 * <p>
 * 采用 BDD 风格，体现业务测试用例
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("物料计划管理器测试")
class MaterialPlanManagerTest {

    @Mock
    private BulkMaterialRepository bulkMaterialRepository;

    @Mock
    private MaterialPlanRepository materialPlanRepository;

    @Mock
    private MaterialScheduleRepository materialScheduleRepository;

    @InjectMocks
    private MaterialPlanManager materialPlanManager;

    private BulkMaterial bulkMaterial;
    private BulkOrder bulkOrder;
    private BulkOrderItem orderItem;
    private Material material;
    private Supplier supplier;
    private Customer customer;
    private BulkPlan bulkPlan;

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

        bulkPlan = new BulkPlan();
        bulkPlan.setId(1L);
        bulkPlan.setCustomer(customer);

        bulkMaterial = new BulkMaterial();
        bulkMaterial.setId(1L);
        bulkMaterial.setMaterial(material);
        bulkMaterial.setPlan(bulkPlan);
        bulkMaterial.setStyleNo("STYLE001");
        bulkMaterial.setStatus(BulkMaterialStatus.CONFIRMED);
        bulkMaterial.setAcquireType(BulkMaterialAcquireType.SELF_PURCHASE);
        bulkMaterial.setConsumption(new BigDecimal("1.2"));
        bulkMaterial.setLossRate(new BigDecimal("5"));
        bulkMaterial.setColorSeparated(false);
        bulkMaterial.setSizeSeparated(false);
        bulkMaterial.setColor("红色");
        bulkMaterial.setSize("M");

        bulkOrder = new BulkOrder();
        bulkOrder.setId(1L);
        bulkOrder.setStyleNo("STYLE001");

        orderItem = new BulkOrderItem();
        orderItem.setId(1L);
        orderItem.setBulkOrder(bulkOrder);
        orderItem.setColor("红色");
        orderItem.setSize("M");
        orderItem.setTotalQuantity(100);
    }

    @Test
    @DisplayName("场景1：新订单新物料 - 创建物料计划")
    void testCreateFor_NewOrderNewMaterial() {
        // Given: 新订单包含订单项A（颜色红，尺码M，数量100），物料已确认且可生成计划，单耗=1.2，损耗率=0.05
        bulkOrder.setItems(List.of(orderItem));
        when(materialPlanRepository.findByBulkOrderIdAndBulkMaterialId(1L, 1L)).thenReturn(new ArrayList<>());
        when(materialPlanRepository.save(any(MaterialPlan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When: 创建物料计划
        materialPlanManager.createFor(bulkMaterial, bulkOrder);

        // Then: 创建新的物料计划，需求数量=100*1.2*1.05=126，状态=EFFECTIVE
        ArgumentCaptor<MaterialPlan> planCaptor = ArgumentCaptor.forClass(MaterialPlan.class);
        verify(materialPlanRepository, times(1)).save(planCaptor.capture());

        MaterialPlan savedPlan = planCaptor.getValue();
        assertNotNull(savedPlan);
        assertEquals(1, savedPlan.getItems().size());
        assertEquals(new BigDecimal("126").stripTrailingZeros(), savedPlan.getQuantity().getDemandQty().stripTrailingZeros());
        assertEquals(MaterialPlanStatus.EFFECTIVE, savedPlan.getStatus());
        assertEquals("红色", savedPlan.getMaterialColor());
        assertEquals("M", savedPlan.getMaterialSize());
        assertEquals(1L, savedPlan.getBulkOrderId());
        assertEquals(1L, savedPlan.getBulkMaterialId());
    }

    @Test
    @DisplayName("场景2：更新订单项数量 - 更新已有物料计划")
    void testCreateFor_UpdateOrderItemQuantity() {
        // Given: 已有计划包含订单项A，需求100，订单项A数量从100变为150
        var existingPlan = MaterialPlan.create(material, "红色", "M")
            .setBulkOrder(1L, 1L, customer, "STYLE001");
        existingPlan.setId(1L);

        orderItem.setTotalQuantity(150);
        bulkOrder.setItems(List.of(orderItem));

        when(materialPlanRepository.findByBulkOrderIdAndBulkMaterialId(1L, 1L)).thenReturn(List.of(existingPlan));
        when(materialPlanRepository.save(any(MaterialPlan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When: 创建物料计划
        materialPlanManager.createFor(bulkMaterial, bulkOrder);

        // Then: 更新计划中订单项A的需求数量，需求总量=150*1.2*1.05=189
        ArgumentCaptor<MaterialPlan> planCaptor = ArgumentCaptor.forClass(MaterialPlan.class);
        verify(materialPlanRepository, times(1)).save(planCaptor.capture());

        MaterialPlan savedPlan = planCaptor.getValue();
        assertEquals(1, savedPlan.getItems().size());
        assertEquals(new BigDecimal("189").stripTrailingZeros(), savedPlan.getQuantity().getDemandQty().stripTrailingZeros());
    }

    @Test
    @DisplayName("场景3：删除订单项 - 移除计划项")
    void testCreateFor_RemoveOrderItem() {
        // Given: 已有计划包含订单项A和B，订单项B被删除
        var existingPlan = MaterialPlan.create(material, "红色", "M")
            .setBulkOrder(1L, 1L, customer, "STYLE001");
        existingPlan.setId(1L);

        var orderItemB = new BulkOrderItem();
        orderItemB.setId(2L);
        orderItemB.setBulkOrder(bulkOrder);
        orderItemB.setColor("红色");
        orderItemB.setSize("L");
        orderItemB.setTotalQuantity(200);

        bulkOrder.setItems(List.of(orderItem));

        when(materialPlanRepository.findByBulkOrderIdAndBulkMaterialId(1L, 1L)).thenReturn(List.of(existingPlan));
        when(materialPlanRepository.save(any(MaterialPlan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When: 创建物料计划
        materialPlanManager.createFor(bulkMaterial, bulkOrder);

        // Then: 计划只包含订单项A的计划项
        ArgumentCaptor<MaterialPlan> planCaptor = ArgumentCaptor.forClass(MaterialPlan.class);
        verify(materialPlanRepository, times(1)).save(planCaptor.capture());

        MaterialPlan savedPlan = planCaptor.getValue();
        assertEquals(1, savedPlan.getItems().size());
    }

    @Test
    @DisplayName("场景4：所有订单项被删除 - 删除计划（无已获取数量）")
    void testCreateFor_AllOrderItemsRemoved_NoAcquiredQuantity() {
        // Given: 已有计划包含订单项A，订单的所有订单项被删除，计划无已获取数量
        var existingPlan = MaterialPlan.create(material, "红色", "M")
            .setBulkOrder(1L, 1L, customer, "STYLE001");
        existingPlan.setId(1L);

        bulkOrder.setItems(new ArrayList<>());

        when(materialPlanRepository.findByBulkOrderIdAndBulkMaterialId(1L, 1L)).thenReturn(List.of(existingPlan));

        // When: 创建物料计划
        materialPlanManager.createFor(bulkMaterial, bulkOrder);

        // Then: 删除计划
        verify(materialPlanRepository, times(1)).delete(existingPlan);
        verify(materialPlanRepository, never()).save(any(MaterialPlan.class));
    }

    @Test
    @DisplayName("场景5：所有订单项被删除 - 清空计划（有已获取数量）")
    void testCreateFor_AllOrderItemsRemoved_WithAcquiredQuantity() {
        // Given: 已有计划包含订单项A，订单的所有订单项被删除，计划有已获取数量=50
        var existingPlan = MaterialPlan.create(material, "红色", "M")
            .setBulkOrder(1L, 1L, customer, "STYLE001");
        existingPlan.setId(1L);
        var schedule = MaterialSchedule.create(existingPlan, "CNY", null);
        schedule.setQuantity(new BigDecimal("50"));
        existingPlan.updateQuantity(List.of(schedule));

        bulkOrder.setItems(new ArrayList<>());

        when(materialPlanRepository.findByBulkOrderIdAndBulkMaterialId(1L, 1L)).thenReturn(List.of(existingPlan));
        when(materialPlanRepository.save(any(MaterialPlan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When: 创建物料计划
        materialPlanManager.createFor(bulkMaterial, bulkOrder);

        // Then: 清空计划项，状态=INVALID，保留已获取数量=50
        ArgumentCaptor<MaterialPlan> planCaptor = ArgumentCaptor.forClass(MaterialPlan.class);
        verify(materialPlanRepository, times(1)).save(planCaptor.capture());
        verify(materialPlanRepository, never()).delete(any(MaterialPlan.class));

        MaterialPlan savedPlan = planCaptor.getValue();
        assertTrue(savedPlan.getItems().isEmpty());
        assertEquals(MaterialPlanStatus.INVALID, savedPlan.getStatus());
        assertEquals(new BigDecimal("50"), savedPlan.getQuantity().getAcquiredQty());
    }

    @Test
    @DisplayName("场景6：按物料配色配码分组 - 物料不分色分码创建单个计划")
    void testCreateFor_GroupByMaterialColorAndSize_NotSeparated() {
        // Given: 物料不分色分码，统配颜色"红色物料"，统配尺码"M尺码"
        // 订单包含订单项A（成衣颜色红，成衣尺码M）和订单项B（成衣颜色红，成衣尺码L）
        // 由于物料不分色分码，所有订单项都映射到相同的物料颜色"红色物料"和物料尺码"M尺码"
        bulkMaterial.setColorSeparated(false);
        bulkMaterial.setSizeSeparated(false);
        bulkMaterial.setColor("红色物料");
        bulkMaterial.setSize("M尺码");

        var orderItemB = new BulkOrderItem();
        orderItemB.setId(2L);
        orderItemB.setBulkOrder(bulkOrder);
        orderItemB.setColor("红色");
        orderItemB.setSize("L");
        orderItemB.setTotalQuantity(200);

        bulkOrder.setItems(List.of(orderItem, orderItemB));
        when(materialPlanRepository.findByBulkOrderIdAndBulkMaterialId(1L, 1L)).thenReturn(new ArrayList<>());
        when(materialPlanRepository.save(any(MaterialPlan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When: 创建物料计划
        materialPlanManager.createFor(bulkMaterial, bulkOrder);

        // Then: 创建一个物料计划，包含所有订单项（因为物料颜色和尺码相同）
        ArgumentCaptor<MaterialPlan> planCaptor = ArgumentCaptor.forClass(MaterialPlan.class);
        verify(materialPlanRepository, times(1)).save(planCaptor.capture());

        MaterialPlan savedPlan = planCaptor.getValue();
        assertEquals("红色物料", savedPlan.getMaterialColor());
        assertEquals("M尺码", savedPlan.getMaterialSize());
        assertEquals(2, savedPlan.getItems().size());
    }

    @Test
    @DisplayName("场景7：物料未确认 - 不创建物料计划")
    void testCreateFor_MaterialNotConfirmed() {
        // Given: 订单包含订单项A，物料状态为DRAFT（未确认）
        bulkMaterial.setStatus(BulkMaterialStatus.DRAFT);
        bulkOrder.setItems(List.of(orderItem));
        when(materialPlanRepository.findByBulkOrderIdAndBulkMaterialId(1L, 1L)).thenReturn(new ArrayList<>());

        // When: 创建物料计划
        materialPlanManager.createFor(bulkMaterial, bulkOrder);

        // Then: 不创建物料计划
        verify(materialPlanRepository, never()).save(any(MaterialPlan.class));
    }

    @Test
    @DisplayName("场景8：物料不能生成计划 - 不创建物料计划")
    void testCreateFor_MaterialCannotGeneratePlan() {
        // Given: 订单包含订单项A，物料获取方式为客供（不能生成计划）
        bulkMaterial.setAcquireType(BulkMaterialAcquireType.CUSTOMER_PROVIDED);
        bulkOrder.setItems(List.of(orderItem));
        when(materialPlanRepository.findByBulkOrderIdAndBulkMaterialId(1L, 1L)).thenReturn(new ArrayList<>());

        // When: 创建物料计划
        materialPlanManager.createFor(bulkMaterial, bulkOrder);

        // Then: 不创建物料计划
        verify(materialPlanRepository, never()).save(any(MaterialPlan.class));
    }

    @Test
    @DisplayName("场景9：订单项数量为0 - 不创建计划项")
    void testCreateFor_OrderItemQuantityZero() {
        // Given: 订单包含订单项A，数量为0
        orderItem.setTotalQuantity(0);
        bulkOrder.setItems(List.of(orderItem));
        when(materialPlanRepository.findByBulkOrderIdAndBulkMaterialId(1L, 1L)).thenReturn(new ArrayList<>());

        // When: 创建物料计划
        materialPlanManager.createFor(bulkMaterial, bulkOrder);

        // Then: 不创建物料计划
        verify(materialPlanRepository, never()).save(any(MaterialPlan.class));
    }

    @Test
    @DisplayName("场景10：订单无订单项 - 清理所有已有计划")
    void testCreateFor_OrderHasNoItems() {
        // Given: 订单无订单项，已有两个计划
        var plan1 = MaterialPlan.create(material, "红色", "M")
            .setBulkOrder(1L, 1L, customer, "STYLE001");
        plan1.setId(1L);
        var plan2 = MaterialPlan.create(material, "红色", "L")
            .setBulkOrder(1L, 1L, customer, "STYLE001");
        plan2.setId(2L);

        bulkOrder.setItems(new ArrayList<>());

        when(materialPlanRepository.findByBulkOrderIdAndBulkMaterialId(1L, 1L)).thenReturn(List.of(plan1, plan2));

        // When: 创建物料计划
        materialPlanManager.createFor(bulkMaterial, bulkOrder);

        // Then: 删除所有已有计划
        verify(materialPlanRepository, times(2)).delete(any(MaterialPlan.class));
        verify(materialPlanRepository, never()).save(any(MaterialPlan.class));
    }

    @Test
    @DisplayName("场景11：物料分色分码 - 按不同颜色尺码分组")
    void testCreateFor_MaterialColorAndSizeSeparated() {
        // Given: 物料分色分码，订单包含订单项A（颜色红，尺码M）和订单项B（颜色蓝，尺码L）
        bulkMaterial.setColorSeparated(true);
        bulkMaterial.setSizeSeparated(true);
        var color1 = new BulkMaterialColor();
        color1.setGarmentColor("红色");
        color1.setMaterialColor("红色");
        var color2 = new BulkMaterialColor();
        color2.setGarmentColor("蓝色");
        color2.setMaterialColor("蓝色");
        bulkMaterial.getColors().add(color1);
        bulkMaterial.getColors().add(color2);
        var size1 = new BulkMaterialSize();
        size1.setGarmentSize("M");
        size1.setMaterialSize("M");
        var size2 = new BulkMaterialSize();
        size2.setGarmentSize("L");
        size2.setMaterialSize("L");
        bulkMaterial.getSizes().add(size1);
        bulkMaterial.getSizes().add(size2);

        var orderItemB = new BulkOrderItem();
        orderItemB.setId(2L);
        orderItemB.setBulkOrder(bulkOrder);
        orderItemB.setColor("蓝色");
        orderItemB.setSize("l");
        orderItemB.setTotalQuantity(200);

        bulkOrder.setItems(List.of(orderItem, orderItemB));
        when(materialPlanRepository.findByBulkOrderIdAndBulkMaterialId(1L, 1L)).thenReturn(new ArrayList<>());
        when(materialPlanRepository.save(any(MaterialPlan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When: 创建物料计划
        materialPlanManager.createFor(bulkMaterial, bulkOrder);

        // Then: 创建两个物料计划，分别对应不同的颜色尺码组合
        ArgumentCaptor<MaterialPlan> planCaptor = ArgumentCaptor.forClass(MaterialPlan.class);
        verify(materialPlanRepository, times(2)).save(planCaptor.capture());

        List<MaterialPlan> savedPlans = planCaptor.getAllValues();
        assertEquals(2, savedPlans.size());
        assertTrue(savedPlans.stream().anyMatch(p -> "红色".equals(p.getMaterialColor()) && "M".equals(p.getMaterialSize())));
        assertTrue(savedPlans.stream().anyMatch(p -> "蓝色".equals(p.getMaterialColor()) && "L".equals(p.getMaterialSize())));
    }

    @Test
    @DisplayName("场景12：更新已有计划 - 移除未匹配的计划")
    void testCreateFor_RemoveUnmatchedPlans() {
        // Given: 已有两个计划（红色M和红色L），订单现在只有红色M的订单项
        var planM = MaterialPlan.create(material, "红色", "M")
            .setBulkOrder(1L, 1L, customer, "STYLE001");
        planM.setId(1L);
        var planL = MaterialPlan.create(material, "红色", "L")
            .setBulkOrder(1L, 1L, customer, "STYLE001");
        planL.setId(2L);

        bulkOrder.setItems(List.of(orderItem));

        when(materialPlanRepository.findByBulkOrderIdAndBulkMaterialId(1L, 1L)).thenReturn(List.of(planM, planL));
        when(materialPlanRepository.save(any(MaterialPlan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When: 创建物料计划
        materialPlanManager.createFor(bulkMaterial, bulkOrder);

        // Then: 更新红色M的计划，删除红色L的计划
        ArgumentCaptor<MaterialPlan> saveCaptor = ArgumentCaptor.forClass(MaterialPlan.class);
        verify(materialPlanRepository, times(1)).save(saveCaptor.capture());
        verify(materialPlanRepository, times(1)).delete(planL);
    }

    @Test
    @DisplayName("场景13：需求数量计算为0 - 不创建计划项")
    void testCreateFor_DemandQuantityZero() {
        // Given: 订单项数量为1，单耗为0，损耗率为0，需求数量=1*0*1=0
        bulkMaterial.setConsumption(BigDecimal.ZERO);
        bulkMaterial.setLossRate(BigDecimal.ZERO);
        orderItem.setTotalQuantity(1);
        bulkOrder.setItems(List.of(orderItem));
        when(materialPlanRepository.findByBulkOrderIdAndBulkMaterialId(1L, 1L)).thenReturn(new ArrayList<>());

        // When: 创建物料计划
        materialPlanManager.createFor(bulkMaterial, bulkOrder);

        // Then: 不创建物料计划
        verify(materialPlanRepository, never()).save(any(MaterialPlan.class));
    }
}

