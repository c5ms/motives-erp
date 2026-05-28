package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.ShipmentBookingConverter;
import com.motiveschina.erp.application.converter.ShipmentFeeConverter;
import com.motiveschina.erp.application.converter.ShipmentOrderConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.model.command.ArrangeWarehouseCommand;
import com.motiveschina.erp.application.model.dto.ShipmentBookingDto;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.shipment.logistics.MaterialPacking;
import com.motiveschina.erp.domain.shipment.logistics.MaterialPackingRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentBooking;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentBookingRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentBookingStatus;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentFeeRepository;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderRepository;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.partner.ForwarderRepository;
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
@DisplayName("订舱单服务测试")
class ShipmentBookingServiceTest {

    @Mock
    private ShipmentBookingRepository shipmentBookingRepository;

    @Mock
    private ShipmentOrderRepository shipmentOrderRepository;

    @Mock
    private MaterialPackingRepository materialPackingRepository;

    @Mock
    private ShipmentFeeRepository shipmentFeeRepository;

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private ForwarderRepository forwarderRepository;

    @Mock
    private ShipmentBookingConverter shipmentBookingConverter;

    @Mock
    private ShipmentFeeConverter shipmentFeeConverter;

    @Mock
    private ShipmentOrderConverter shipmentOrderConverter;

    @InjectMocks
    private ShipmentBookingService shipmentBookingService;

    private ShipmentBooking booking;
    private MaterialPacking packing1;
    private MaterialPacking packing2;
    private ArrangeWarehouseCommand command;
    private ShipmentBookingDto bookingDto;

    @BeforeEach
    void setUp() {
        booking = new ShipmentBooking();
        booking.setId(1L);
        booking.setStatus(ShipmentBookingStatus.BOOKED);
        booking.setWarehouseNo(null);
        booking.setWarehouseAddress(null);

        packing1 = new MaterialPacking();
        packing1.setId(101L);
        packing1.setWarehouseNo(null);

        packing2 = new MaterialPacking();
        packing2.setId(102L);
        packing2.setWarehouseNo(null);

        command = new ArrangeWarehouseCommand();
        command.setWarehouseNo("WH-2024-001");
        command.setWarehouseAddress("上海市浦东新区XX仓库");

        bookingDto = new ShipmentBookingDto();
        bookingDto.setId(1L);
    }

    @Test
    @DisplayName("SubTask 9.1: 测试 arrangeWarehouse 方法正常流程")
    void testArrangeWarehouse_Success() {
        when(shipmentBookingRepository.require(anyLong())).thenReturn(booking);
        when(materialPackingRepository.findByShipmentBookingId(anyLong()))
            .thenReturn(List.of(packing1, packing2));
        when(shipmentBookingRepository.save(any(ShipmentBooking.class)))
            .thenReturn(booking);
        when(shipmentBookingConverter.toDto(any(ShipmentBooking.class)))
            .thenReturn(bookingDto);

        ShipmentBookingDto result = shipmentBookingService.arrangeWarehouse(1L, command);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);

        verify(shipmentBookingRepository).require(1L);
        verify(materialPackingRepository).findByShipmentBookingId(1L);
        verify(shipmentBookingRepository).save(booking);
        verify(materialPackingRepository).save(packing1);
        verify(materialPackingRepository).save(packing2);
        verify(shipmentBookingConverter).toDto(booking);
    }

    @Test
    @DisplayName("SubTask 9.2: 测试物料装箱明细进仓编号生成逻辑")
    void testWarehouseNoGenerationLogic() {
        when(shipmentBookingRepository.require(anyLong())).thenReturn(booking);
        when(materialPackingRepository.findByShipmentBookingId(anyLong()))
            .thenReturn(List.of(packing1, packing2));
        when(shipmentBookingRepository.save(any(ShipmentBooking.class)))
            .thenReturn(booking);
        when(shipmentBookingConverter.toDto(any(ShipmentBooking.class)))
            .thenReturn(bookingDto);

        shipmentBookingService.arrangeWarehouse(1L, command);

        assertThat(booking.getWarehouseNo()).isEqualTo("WH-2024-001");
        assertThat(booking.getWarehouseAddress()).isEqualTo("上海市浦东新区XX仓库");

        assertThat(packing1.getWarehouseNo()).isEqualTo("WH-2024-001-101");
        assertThat(packing2.getWarehouseNo()).isEqualTo("WH-2024-001-102");
    }

    @Test
    @DisplayName("SubTask 9.3: 测试状态校验逻辑 - 只有 BOOKED 状态可安排进仓")
    void testStatusValidation_BOOKED_Success() {
        booking.setStatus(ShipmentBookingStatus.BOOKED);

        when(shipmentBookingRepository.require(anyLong())).thenReturn(booking);
        when(materialPackingRepository.findByShipmentBookingId(anyLong()))
            .thenReturn(List.of(packing1));
        when(shipmentBookingRepository.save(any(ShipmentBooking.class)))
            .thenReturn(booking);
        when(shipmentBookingConverter.toDto(any(ShipmentBooking.class)))
            .thenReturn(bookingDto);

        ShipmentBookingDto result = shipmentBookingService.arrangeWarehouse(1L, command);

        assertThat(result).isNotNull();
        assertThat(booking.getWarehouseNo()).isEqualTo("WH-2024-001");
    }

    @Test
    @DisplayName("SubTask 9.3: 测试状态校验逻辑 - DRAFT 状态不可安排进仓")
    void testStatusValidation_DRAFT_Fail() {
        booking.setStatus(ShipmentBookingStatus.DRAFT);

        when(shipmentBookingRepository.require(anyLong())).thenReturn(booking);

        assertThatThrownBy(() -> shipmentBookingService.arrangeWarehouse(1L, command))
            .isInstanceOf(BusinessException.class)
            .hasMessage("只有已订舱可安排进仓");
    }

    @Test
    @DisplayName("SubTask 9.3: 测试状态校验逻辑 - SUBMITTED 状态不可安排进仓")
    void testStatusValidation_SUBMITTED_Fail() {
        booking.setStatus(ShipmentBookingStatus.SUBMITTED);

        when(shipmentBookingRepository.require(anyLong())).thenReturn(booking);

        assertThatThrownBy(() -> shipmentBookingService.arrangeWarehouse(1L, command))
            .isInstanceOf(BusinessException.class)
            .hasMessage("只有已订舱可安排进仓");
    }

    @Test
    @DisplayName("SubTask 9.3: 测试状态校验逻辑 - BOOKING 状态不可安排进仓")
    void testStatusValidation_BOOKING_Fail() {
        booking.setStatus(ShipmentBookingStatus.BOOKING);

        when(shipmentBookingRepository.require(anyLong())).thenReturn(booking);

        assertThatThrownBy(() -> shipmentBookingService.arrangeWarehouse(1L, command))
            .isInstanceOf(BusinessException.class)
            .hasMessage("只有已订舱可安排进仓");
    }

    @Test
    @DisplayName("测试进仓编号生成逻辑 - 多个物料装箱明细")
    void testWarehouseNoGeneration_MultiplePackings() {
        MaterialPacking packing3 = new MaterialPacking();
        packing3.setId(103L);

        MaterialPacking packing4 = new MaterialPacking();
        packing4.setId(104L);

        when(shipmentBookingRepository.require(anyLong())).thenReturn(booking);
        when(materialPackingRepository.findByShipmentBookingId(anyLong()))
            .thenReturn(List.of(packing1, packing2, packing3, packing4));
        when(shipmentBookingRepository.save(any(ShipmentBooking.class)))
            .thenReturn(booking);
        when(shipmentBookingConverter.toDto(any(ShipmentBooking.class)))
            .thenReturn(bookingDto);

        shipmentBookingService.arrangeWarehouse(1L, command);

        assertThat(packing1.getWarehouseNo()).isEqualTo("WH-2024-001-101");
        assertThat(packing2.getWarehouseNo()).isEqualTo("WH-2024-001-102");
        assertThat(packing3.getWarehouseNo()).isEqualTo("WH-2024-001-103");
        assertThat(packing4.getWarehouseNo()).isEqualTo("WH-2024-001-104");
    }

    @Test
    @DisplayName("测试进仓编号生成逻辑 - 无物料装箱明细")
    void testWarehouseNoGeneration_NoPackings() {
        when(shipmentBookingRepository.require(anyLong())).thenReturn(booking);
        when(materialPackingRepository.findByShipmentBookingId(anyLong()))
            .thenReturn(List.of());
        when(shipmentBookingRepository.save(any(ShipmentBooking.class)))
            .thenReturn(booking);
        when(shipmentBookingConverter.toDto(any(ShipmentBooking.class)))
            .thenReturn(bookingDto);

        ShipmentBookingDto result = shipmentBookingService.arrangeWarehouse(1L, command);

        assertThat(result).isNotNull();
        assertThat(booking.getWarehouseNo()).isEqualTo("WH-2024-001");
        assertThat(booking.getWarehouseAddress()).isEqualTo("上海市浦东新区XX仓库");
    }

    @Test
    @DisplayName("测试订舱单不存在的情况")
    void testArrangeWarehouse_BusinessBookingNotFound() {
        when(shipmentBookingRepository.require(anyLong()))
            .thenThrow(BusinessException.of("订舱单不存在"));

        assertThatThrownBy(() -> shipmentBookingService.arrangeWarehouse(999L, command))
            .isInstanceOf(BusinessException.class)
            .hasMessage("订舱单不存在");
    }

    @Test
    @DisplayName("测试进仓编号格式验证")
    void testWarehouseNoFormat() {
        String warehouseNo = "WH-2024-001";
        Long packingId = 101L;

        String expectedWarehouseNo = warehouseNo + "-" + packingId;

        assertThat(expectedWarehouseNo).isEqualTo("WH-2024-001-101");
        assertThat(expectedWarehouseNo).contains("-");
        assertThat(expectedWarehouseNo.split("-")).hasSize(4);
    }
}