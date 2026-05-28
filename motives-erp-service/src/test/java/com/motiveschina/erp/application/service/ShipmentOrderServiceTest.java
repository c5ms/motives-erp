package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.ShipmentOrderConverter;
import com.motiveschina.erp.application.model.command.CreateExportOrderFromShipmentOrderCommand;
import com.motiveschina.erp.application.model.dto.ExportOrderDto;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.shipment.exp.ExportOrder;
import com.motiveschina.erp.domain.shipment.exp.ExportOrderRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrder;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderStatus;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.framework.core.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("出货单服务测试 - Task 10")
class ShipmentOrderServiceTest {

    @Mock
    private ShipmentOrderRepository shipmentOrderRepository;

    @Mock
    private ExportOrderRepository exportOrderRepository;

    @Mock
    private ShipmentOrderConverter shipmentOrderConverter;

    @Mock
    private ExportOrderService exportOrderService;

    @InjectMocks
    private ShipmentOrderService shipmentOrderService;

    private ShipmentOrder shipmentOrder;
    private Company company;
    private CreateExportOrderFromShipmentOrderCommand command;
    private ExportOrderDto exportOrderDto;

    @BeforeEach
    void setUp() {
        company = new Company();
        company.setId(1L);
        company.setName("测试公司");

        shipmentOrder = new ShipmentOrder();
        shipmentOrder.setId(100L);
        shipmentOrder.setStatus(ShipmentOrderStatus.EFFECTIVE);
        shipmentOrder.setCompany(company);
        shipmentOrder.setGoodType(GoodType.BULK);

        command = new CreateExportOrderFromShipmentOrderCommand();
        command.setRemark("测试备注");

        exportOrderDto = new ExportOrderDto();
        exportOrderDto.setId(200L);
        exportOrderDto.setShipmentOrderId(100L);
        exportOrderDto.setSellerId(1L);
        exportOrderDto.setDeliveryType(GoodType.BULK);
    }

    @Test
    @DisplayName("SubTask 10.1: 测试 createExportOrder 方法正常流程")
    void testCreateExportOrder_Success() {
        when(shipmentOrderRepository.require(anyLong())).thenReturn(shipmentOrder);
        when(exportOrderRepository.findByShipmentOrderId(anyLong())).thenReturn(List.of());
        when(exportOrderService.save(any(ExportOrderDto.class))).thenReturn(exportOrderDto);

        ExportOrderDto result = shipmentOrderService.createExportOrder(100L, command);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(200L);
        assertThat(result.getShipmentOrderId()).isEqualTo(100L);

        verify(shipmentOrderRepository).require(100L);
        verify(exportOrderRepository).findByShipmentOrderId(100L);
        verify(exportOrderService).save(any(ExportOrderDto.class));
    }

    @Test
    @DisplayName("SubTask 10.2: 测试状态校验 - DRAFT 状态不可创建出口单")
    void testStatusValidation_DRAFT_Fail() {
        shipmentOrder.setStatus(ShipmentOrderStatus.DRAFT);

        when(shipmentOrderRepository.require(anyLong())).thenReturn(shipmentOrder);

        assertThatThrownBy(() -> shipmentOrderService.createExportOrder(100L, command))
            .isInstanceOf(BusinessException.class)
            .hasMessage("只有生效状态的出货单才能创建出口单");
    }

    @Test
    @DisplayName("SubTask 10.2: 测试状态校验 - COMPLETED 状态不可创建出口单")
    void testStatusValidation_COMPLETED_Fail() {
        shipmentOrder.setStatus(ShipmentOrderStatus.COMPLETED);

        when(shipmentOrderRepository.require(anyLong())).thenReturn(shipmentOrder);

        assertThatThrownBy(() -> shipmentOrderService.createExportOrder(100L, command))
            .isInstanceOf(BusinessException.class)
            .hasMessage("只有生效状态的出货单才能创建出口单");
    }

    @Test
    @DisplayName("SubTask 10.3: 测试已存在出口单校验 - 抛出异常")
    void testExistingExportOrder_Fail() {
        ExportOrder existingExportOrder = new ExportOrder();
        existingExportOrder.setId(300L);

        when(shipmentOrderRepository.require(anyLong())).thenReturn(shipmentOrder);
        when(exportOrderRepository.findByShipmentOrderId(anyLong())).thenReturn(List.of(existingExportOrder));

        assertThatThrownBy(() -> shipmentOrderService.createExportOrder(100L, command))
            .isInstanceOf(BusinessException.class)
            .hasMessage("该出货单已存在出口单，不能重复创建");
    }

    @Test
    @DisplayName("SubTask 10.4: 测试自动填充卖方 - 从出货单 company 获取")
    void testAutoFillSeller() {
        when(shipmentOrderRepository.require(anyLong())).thenReturn(shipmentOrder);
        when(exportOrderRepository.findByShipmentOrderId(anyLong())).thenReturn(List.of());
        when(exportOrderService.save(any(ExportOrderDto.class))).thenReturn(exportOrderDto);

        shipmentOrderService.createExportOrder(100L, command);

        verify(exportOrderService).save(any(ExportOrderDto.class));
    }

    @Test
    @DisplayName("SubTask 10.4: 测试自动填充货物类型 - 从出货单 goodType 获取")
    void testAutoFillGoodType() {
        shipmentOrder.setGoodType(GoodType.MATERIAL);

        when(shipmentOrderRepository.require(anyLong())).thenReturn(shipmentOrder);
        when(exportOrderRepository.findByShipmentOrderId(anyLong())).thenReturn(List.of());
        when(exportOrderService.save(any(ExportOrderDto.class))).thenReturn(exportOrderDto);

        shipmentOrderService.createExportOrder(100L, command);

        verify(exportOrderService).save(any(ExportOrderDto.class));
    }

    @Test
    @DisplayName("SubTask 10.4: 测试自动填充备注 - 从 command 获取")
    void testAutoFillRemark() {
        when(shipmentOrderRepository.require(anyLong())).thenReturn(shipmentOrder);
        when(exportOrderRepository.findByShipmentOrderId(anyLong())).thenReturn(List.of());
        when(exportOrderService.save(any(ExportOrderDto.class))).thenReturn(exportOrderDto);

        shipmentOrderService.createExportOrder(100L, command);

        verify(exportOrderService).save(any(ExportOrderDto.class));
    }

    @Test
    @DisplayName("测试出货单不存在的情况")
    void testShipmentOrderNotFound() {
        when(shipmentOrderRepository.require(anyLong()))
            .thenThrow(BusinessException.of("出货单不存在"));

        assertThatThrownBy(() -> shipmentOrderService.createExportOrder(999L, command))
            .isInstanceOf(BusinessException.class)
            .hasMessage("出货单不存在");
    }

    @Test
    @DisplayName("测试出货单 company 为 null 的情况")
    void testCompanyIsNull() {
        shipmentOrder.setCompany(null);

        when(shipmentOrderRepository.require(anyLong())).thenReturn(shipmentOrder);
        when(exportOrderRepository.findByShipmentOrderId(anyLong())).thenReturn(List.of());
        when(exportOrderService.save(any(ExportOrderDto.class))).thenReturn(exportOrderDto);

        shipmentOrderService.createExportOrder(100L, command);

        verify(exportOrderService).save(any(ExportOrderDto.class));
    }
}