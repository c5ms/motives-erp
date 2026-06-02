package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.ShipmentOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialPackingDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ExportOrderVo;
import com.motiveschina.erp.application.model.vo.ShipmentBookingVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrder;
import com.motiveschina.erp.domain.shipment.logistics.MaterialPacking;
import com.motiveschina.erp.domain.shipment.exp.ExportOrderRepository;
import com.motiveschina.erp.domain.sys.company.Company;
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
        var dto = new ShipmentOrderDto();
        dto.setId(entity.getId());
        dto.setVersion(entity.getVersion());
        dto.setCreateAt(entity.getCreateAt());
        dto.setUpdateAt(entity.getUpdateAt());
        dto.setNo(entity.getNo());
        dto.setInvoiceNo(entity.getInvoiceNo());
        dto.setLoadingNo(entity.getLoadingNo());
        dto.setGoodType(entity.getGoodType());
        dto.setBusinessMode(entity.getBusinessMode());
        dto.setPaymentMethod(entity.getPaymentMethod());
        dto.setIncoterms(entity.getIncoterms());
        dto.setTransportType(entity.getTransportType());
        dto.setShipmentDate(entity.getShipmentDate());
        dto.setRemark(entity.getRemark());
        dto.setStatus(entity.getStatus());
        dto.setBookingProgress(entity.getBookingProgress());
        dto.setExportProgress(entity.getExportProgress());

        dto.setCompanyId(Optional.ofNullable(entity.getCompany())
            .map(DomainRoot::getId).orElse(null));
        dto.setCompanyVo(Optional.ofNullable(entity.getCompany())
            .map(c -> BeanUtil.copyProperties(c, CompanyVo.class)).orElse(null));

        dto.setBuyerType(entity.getBuyerType());

        dto.setBuyerCustomerId(Optional.ofNullable(entity.getBuyerCustomer())
            .map(DomainRoot::getId).orElse(null));
        dto.setBuyerCustomerVo(Optional.ofNullable(entity.getBuyerCustomer())
            .map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));

        dto.setFinalCustomerId(Optional.ofNullable(entity.getFinalCustomer())
            .map(DomainRoot::getId).orElse(null));
        dto.setFinalCustomerVo(Optional.ofNullable(entity.getFinalCustomer())
            .map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));

        dto.setBuyerCompanyId(Optional.ofNullable(entity.getBuyerCompany())
            .map(DomainRoot::getId).orElse(null));
        dto.setBuyerCompanyVo(Optional.ofNullable(entity.getBuyerCompany())
            .map(c -> BeanUtil.copyProperties(c, CompanyVo.class)).orElse(null));

        dto.setBuyerFactoryId(Optional.ofNullable(entity.getBuyerFactory())
            .map(DomainRoot::getId).orElse(null));
        dto.setBuyerFactoryVo(Optional.ofNullable(entity.getBuyerFactory())
            .map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));

        dto.setConsigneeType(entity.getConsigneeType());

        dto.setConsigneeCustomerId(Optional.ofNullable(entity.getConsigneeCustomer())
            .map(DomainRoot::getId).orElse(null));
        dto.setConsigneeCustomerVo(Optional.ofNullable(entity.getConsigneeCustomer())
            .map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));

        dto.setConsigneeFactoryId(Optional.ofNullable(entity.getConsigneeFactory())
            .map(DomainRoot::getId).orElse(null));
        dto.setConsigneeFactoryVo(Optional.ofNullable(entity.getConsigneeFactory())
            .map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));

        dto.setBookingId(Optional.ofNullable(entity.getBooking())
            .map(DomainRoot::getId).orElse(null));
        dto.setBookingVo(Optional.ofNullable(entity.getBooking())
            .map(b -> BeanUtil.copyProperties(b, ShipmentBookingVo.class)).orElse(null));

        var exportOrders = exportOrderRepository.findByShipmentOrderId(entity.getId());
        dto.setExportOrderVo(exportOrders.isEmpty() ? null 
            : BeanUtil.copyProperties(exportOrders.get(0), ExportOrderVo.class));

        dto.setAction(actionManager.getPermission(entity, ShipmentOrderAction.class));

        return dto;
    }

    public ShipmentOrderDto toDto(ShipmentOrder order) {
        if (order == null) return null;
        var dto = new ShipmentOrderDto();
        dto.setId(order.getId());
        dto.setVersion(order.getVersion());
        dto.setCreateAt(order.getCreateAt());
        dto.setUpdateAt(order.getUpdateAt());
        dto.setNo(order.getNo());
        dto.setInvoiceNo(order.getInvoiceNo());
        dto.setLoadingNo(order.getLoadingNo());
        dto.setGoodType(order.getGoodType());
        dto.setBusinessMode(order.getBusinessMode());
        dto.setPaymentMethod(order.getPaymentMethod());
        dto.setIncoterms(order.getIncoterms());
        dto.setTransportType(order.getTransportType());
        dto.setShipmentDate(order.getShipmentDate());
        dto.setRemark(order.getRemark());
        dto.setStatus(order.getStatus());
        dto.setBookingProgress(order.getBookingProgress());
        dto.setExportProgress(order.getExportProgress());

        dto.setCompanyId(Optional.ofNullable(order.getCompany())
            .map(DomainRoot::getId).orElse(null));
        dto.setCompanyVo(Optional.ofNullable(order.getCompany())
            .map(c -> BeanUtil.copyProperties(c, CompanyVo.class)).orElse(null));

        dto.setBuyerType(order.getBuyerType());

        dto.setBuyerCustomerId(Optional.ofNullable(order.getBuyerCustomer())
            .map(DomainRoot::getId).orElse(null));
        dto.setBuyerCustomerVo(Optional.ofNullable(order.getBuyerCustomer())
            .map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));

        dto.setFinalCustomerId(Optional.ofNullable(order.getFinalCustomer())
            .map(DomainRoot::getId).orElse(null));
        dto.setFinalCustomerVo(Optional.ofNullable(order.getFinalCustomer())
            .map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));

        dto.setBuyerCompanyId(Optional.ofNullable(order.getBuyerCompany())
            .map(DomainRoot::getId).orElse(null));
        dto.setBuyerCompanyVo(Optional.ofNullable(order.getBuyerCompany())
            .map(c -> BeanUtil.copyProperties(c, CompanyVo.class)).orElse(null));

        dto.setBuyerFactoryId(Optional.ofNullable(order.getBuyerFactory())
            .map(DomainRoot::getId).orElse(null));
        dto.setBuyerFactoryVo(Optional.ofNullable(order.getBuyerFactory())
            .map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));

        dto.setConsigneeType(order.getConsigneeType());

        dto.setConsigneeCustomerId(Optional.ofNullable(order.getConsigneeCustomer())
            .map(DomainRoot::getId).orElse(null));
        dto.setConsigneeCustomerVo(Optional.ofNullable(order.getConsigneeCustomer())
            .map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));

        dto.setConsigneeFactoryId(Optional.ofNullable(order.getConsigneeFactory())
            .map(DomainRoot::getId).orElse(null));
        dto.setConsigneeFactoryVo(Optional.ofNullable(order.getConsigneeFactory())
            .map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));

        dto.setBookingId(Optional.ofNullable(order.getBooking())
            .map(DomainRoot::getId).orElse(null));
        dto.setBookingVo(Optional.ofNullable(order.getBooking())
            .map(b -> BeanUtil.copyProperties(b, ShipmentBookingVo.class)).orElse(null));

        var exportOrders = exportOrderRepository.findByShipmentOrderId(order.getId());
        dto.setExportOrderVo(exportOrders.isEmpty() ? null 
            : BeanUtil.copyProperties(exportOrders.get(0), ExportOrderVo.class));

        dto.setAction(actionManager.getPermission(order, ShipmentOrderAction.class));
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
        dto.setGoodType(good.getGoodType());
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
        dto.setSupplierVo(Optional.ofNullable(good.getSupplier())
            .map(s -> BeanUtil.copyProperties(s, SupplierVo.class)).orElse(null));
        dto.setEstimatedArrivalDate(good.getEstimatedArrivalDate());
        dto.setIsWarehouseFeeOnSite(good.getIsWarehouseFeeOnSite());
        dto.setLatestDeliveryDate(good.getLatestDeliveryDate());
        dto.setWarehouseNo(good.getWarehouseNo());
        return dto;
    }

}
