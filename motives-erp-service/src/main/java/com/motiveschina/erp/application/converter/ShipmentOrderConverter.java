package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.ShipmentOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialPackingDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.ExportOrderVo;
import com.motiveschina.erp.application.model.vo.ShipmentBookingVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrder;
import com.motiveschina.erp.domain.shipment.logistics.MaterialPacking;
import com.motiveschina.erp.domain.shipment.exp.ExportOrderRepository;
import com.motiveschina.erp.application.actions.ShipmentOrderAction;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ShipmentOrderConverter {

    private final ActionManager actionManager;
    private final ExportOrderRepository exportOrderRepository;

    public ShipmentOrderDto toQueryResult(ShipmentOrder entity) {
        if (entity == null) return null;
        var dto = fillBase(entity, new ShipmentOrderDto());
        dto.setAction(actionManager.getPermission(entity, ShipmentOrderAction.class));
        return dto;
    }

    public ShipmentOrderDto toDto(ShipmentOrder order) {
        if (order == null) return null;
        var dto = fillBase(order, new ShipmentOrderDto());
        var exportOrders = exportOrderRepository.findByShipmentOrderId(order.getId());
        dto.setExportOrderVo(exportOrders.isEmpty() ? null
            : BeanUtil.copyProperties(exportOrders.get(0), ExportOrderVo.class));
        dto.setAction(actionManager.getPermission(order, ShipmentOrderAction.class));
        return dto;
    }

    private ShipmentOrderDto fillBase(ShipmentOrder entity, ShipmentOrderDto dto) {
        dto.setId(entity.getId());
        dto.setVersion(entity.getVersion());
        dto.setCreateAt(entity.getCreateAt());
        dto.setUpdateAt(entity.getUpdateAt());
        dto.setNo(entity.getNo());
        dto.setInvoiceNo(entity.getInvoiceNo());
        dto.setLoadingNo(entity.getLoadingNo());
        dto.setBusinessMode(entity.deriveBiz().toBusinessMode());
        dto.setPaymentMethod(entity.getPaymentMethod());
        dto.setIncoterms(entity.getIncoterms());
        dto.setTransportType(entity.getTransportType());
        dto.setShipmentDate(entity.getShipmentDate());
        dto.setRemark(entity.getRemark());
        dto.setStatus(entity.getStatus());
        dto.setBookingProgress(entity.getBookingProgress());
        dto.setExportProgress(entity.getExportProgress());

        dto.setCompanyId(Optional.ofNullable(entity.getCompany()).map(DomainRoot::getId).orElse(null));
        dto.setCompanyVo(Optional.ofNullable(entity.getCompany()).map(c -> BeanUtil.copyProperties(c, CompanyVo.class)).orElse(null));

        dto.setOverseasBuyerCompanyId(Optional.ofNullable(entity.getOverseasBuyerCompany()).map(DomainRoot::getId).orElse(null));
        dto.setOverseasBuyerCompanyVo(Optional.ofNullable(entity.getOverseasBuyerCompany()).map(c -> BeanUtil.copyProperties(c, CompanyVo.class)).orElse(null));

        dto.setCustomerId(Optional.ofNullable(entity.getCustomer()).map(DomainRoot::getId).orElse(null));
        dto.setCustomerVo(Optional.ofNullable(entity.getCustomer()).map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));

        dto.setBookingId(Optional.ofNullable(entity.getBooking()).map(DomainRoot::getId).orElse(null));
        dto.setBookingVo(Optional.ofNullable(entity.getBooking()).map(b -> BeanUtil.copyProperties(b, ShipmentBookingVo.class)).orElse(null));

        return dto;
    }

    public MaterialPackingDto toPackingDto(MaterialPacking good) {
        if (good == null) return null;
        var dto = new MaterialPackingDto();
        dto.setId(good.getId());
        dto.setVersion(good.getVersion());
        dto.setShipmentOrderId(good.getShipmentOrder() != null ? good.getShipmentOrder().getId() : null);
        dto.setShipmentOrderNo(good.getShipmentOrder() != null && good.getShipmentOrder().getNo() != null
            ? good.getShipmentOrder().getNo().toString() : null);
        dto.setShipmentBookingId(good.getShipmentBookingId());
        dto.setPackingUnit(good.getPackingUnit());
        dto.setEstimatedQty(good.getEstimatedQty());
        dto.setEstimatedWeight(good.getEstimatedWeight());
        dto.setEstimatedVolume(good.getEstimatedVolume());
        dto.setActualQty(good.getActualQty());
        dto.setActualWeight(good.getActualWeight());
        dto.setActualVolume(good.getActualVolume());
        dto.setIsStocked(good.getIsStocked());
        dto.setResponsiblePerson(good.getResponsiblePerson());
        dto.setSupplierId(good.getSupplierId());
        dto.setSupplierVo(Optional.ofNullable(good.getSupplier()).map(s -> BeanUtil.copyProperties(s, SupplierVo.class)).orElse(null));
        dto.setEstimatedArrivalDate(good.getEstimatedArrivalDate());
        dto.setIsWarehouseFeeOnSite(good.getIsWarehouseFeeOnSite());
        dto.setLatestDeliveryDate(good.getLatestDeliveryDate());
        dto.setWarehouseNo(good.getWarehouseNo());
        return dto;
    }
}
