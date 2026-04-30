package com.motiveschina.erp.application;

import com.motiveschina.erp.TestCurrentUserReader;
import com.motiveschina.erp.application.model.command.BulkOrderSaveCommand;
import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.service.BulkOrderService;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotation;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationRepository;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationStatus;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.shared.model.CompleteStatus;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.PartnerStatus;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.domain.sys.style.StyleStatus;
import com.motiveschina.erp.framework.core.BusinessException;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@Disabled
@SpringBootTest
@ActiveProfiles("test")
@Import(TestCurrentUserReader.class)
@Transactional
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BulkOrderE2ETest {

    @Autowired
    private BulkOrderService bulkOrderService;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private StyleRepository styleRepository;
    @Autowired
    private BulkQuotationRepository quotationRepository;
    @Autowired
    private BulkOrderRepository bulkOrderRepository;
    @Autowired
    private ProductionScheduleRepository scheduleRepository;

    private Customer customer;
    private Style style;
    private BulkQuotation quotation;

    @BeforeEach
    void setUp() {
        customer = createCustomer();
        style = createStyle(customer);
        quotation = createQuotation(customer, style);
    }

    @Test
    @Order(1)
    @DisplayName("正常流程：创建大货订单 → 提交 → 验证状态和排产记录")
    void should_create_and_submit_bulk_order_successfully() {
        var command = buildSaveCommand(customer, style, quotation);
        var createdOrder = bulkOrderService.save(command);

        assertThat(createdOrder.getId()).isNotNull();
        assertThat(createdOrder.getStatus()).isEqualTo(BulkOrderStatus.DRAFT);
        assertThat(createdOrder.getQuotationStatus()).isEqualTo(CompleteStatus.COMPLETED);

        var submittedOrder = bulkOrderService.submit(createdOrder.getId());

        assertThat(submittedOrder.getStatus()).isEqualTo(BulkOrderStatus.EFFECTIVE);
        assertThat(submittedOrder.getProductionStatus()).isEqualTo(CompleteStatus.PENDING);

        var schedules = scheduleRepository.findByBulkOrderId(submittedOrder.getId());
        assertThat(schedules).hasSize(1);
        assertThat(schedules.get(0).getBulkOrder().getId()).isEqualTo(submittedOrder.getId());
    }

    @Test
    @Order(2)
    @DisplayName("创建订单时不绑定报价，应保持报价状态为PENDING")
    void should_create_order_without_quotation() {
        var command = buildSaveCommand(customer, style, null);
        var createdOrder = bulkOrderService.save(command);

        assertThat(createdOrder.getId()).isNotNull();
        assertThat(createdOrder.getStatus()).isEqualTo(BulkOrderStatus.DRAFT);
        assertThat(createdOrder.getQuotationStatus()).isEqualTo(CompleteStatus.PENDING);
        assertThat(createdOrder.getQuotationId()).isNull();
    }

    @Test
    @Order(3)
    @DisplayName("提交订单时无报价，应抛出异常")
    void should_fail_submit_without_quotation() {
        var command = buildSaveCommand(customer, style, null);
        var createdOrder = bulkOrderService.save(command);

        assertThatThrownBy(() -> bulkOrderService.submit(createdOrder.getId()))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("报价");
    }

    @Test
    @Order(4)
    @DisplayName("提交后验证订单实体状态")
    void should_verify_order_entity_status_after_submit() {
        var command = buildSaveCommand(customer, style, quotation);
        var createdOrder = bulkOrderService.save(command);
        bulkOrderService.submit(createdOrder.getId());

        var orderEntity = bulkOrderRepository.findById(createdOrder.getId()).orElseThrow();
        assertThat(orderEntity.getStatus()).isEqualTo(BulkOrderStatus.EFFECTIVE);
        assertThat(orderEntity.getProductionStatus()).isEqualTo(CompleteStatus.PENDING);
        assertThat(orderEntity.isEffective()).isTrue();
    }

    @Test
    @Order(5)
    @DisplayName("重复提交应幂等（不创建重复排产）")
    void should_be_idempotent_when_submit_twice() {
        var command = buildSaveCommand(customer, style, quotation);
        var createdOrder = bulkOrderService.save(command);

        bulkOrderService.submit(createdOrder.getId());
        bulkOrderService.submit(createdOrder.getId());

        var schedules = scheduleRepository.findByBulkOrderId(createdOrder.getId());
        assertThat(schedules).hasSize(1);
    }

    @Test
    @Order(6)
    @DisplayName("保存订单明细并验证汇总数据")
    void should_save_items_and_calculate_totals() {
        var command = buildSaveCommand(customer, style, quotation);
        var createdOrder = bulkOrderService.save(command);

        var itemDto1 = new BulkOrderDto.BulkOrderItemDto();
        itemDto1.setSize("M");
        itemDto1.setOriginalQuantity(100);
        itemDto1.setAdditionalQuantity(10);

        var itemDto2 = new BulkOrderDto.BulkOrderItemDto();
        itemDto2.setSize("L");
        itemDto2.setOriginalQuantity(150);
        itemDto2.setAdditionalQuantity(15);

        bulkOrderService.saveItems(createdOrder.getId(), List.of(itemDto1, itemDto2));

        var orderEntity = bulkOrderRepository.findById(createdOrder.getId()).orElseThrow();
        assertThat(orderEntity.getTotalOrderQuantity()).isEqualTo(275);
        assertThat(orderEntity.getSizes()).containsExactlyInAnyOrder("M", "L");
    }

    private Customer createCustomer() {
        var c = new Customer();
        c.setCode("TEST-CUST-001");
        c.setName("测试客户");
        c.setShortName("测试");
        c.setStatus(PartnerStatus.ENABLED);
        return customerRepository.save(c);
    }

    private Style createStyle(Customer customer) {
        var s = new Style();
        s.setCustomer(customer);
        s.setStyleNo("TEST-STYLE-001");
        s.setStyleSeason("2024SS");
        s.setStyleYear(2024);
        s.setStyleName("测试款式");
        s.setStatus(StyleStatus.ENABLED);
        return styleRepository.save(s);
    }

    private BulkQuotation createQuotation(Customer customer, Style style) {
        var q = new BulkQuotation();
        q.setCustomer(customer);
        q.setStyle(style);
        q.setProductName("测试产品");
        q.setUnitPrice(BigDecimal.valueOf(100));
        q.setUnitCost(BigDecimal.valueOf(60));
        q.setCurrency("USD");
        q.setQty(100);
        q.setStatus(BulkQuotationStatus.EFFECTIVE);
        q.calculateGp();
        return quotationRepository.save(q);
    }

    private BulkOrderSaveCommand buildSaveCommand(Customer customer, Style style, BulkQuotation quotation) {
        var cmd = new BulkOrderSaveCommand();
        cmd.setOrderDate(LocalDate.now());
        cmd.setStyleId(style.getId());
        cmd.setCustomerId(customer.getId());
        cmd.setPo("TEST-PO-001");
        cmd.setUnitPrice(BigDecimal.valueOf(100));
        cmd.setCurrency("USD");
        cmd.setColor("BLACK");
        cmd.setSizes(List.of("M", "L"));
        if (quotation != null) {
            cmd.setQuotationId(quotation.getId());
        }
        return cmd;
    }
}
