package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.actions.MaterialExportOrderAction;
import com.motiveschina.erp.application.model.dto.MaterialExportOrderDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.ExportOrderVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ShipmentBookingVo;
import com.motiveschina.erp.domain.shipment.brokerage.ExportOrderRepository;
import com.motiveschina.erp.domain.shipment.material.MaterialExportOrder;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MaterialExportOrderConverter {

    private final ActionManager actionManager;
    private final ExportOrderRepository exportOrderRepository;

    public MaterialExportOrderDto toDto(MaterialExportOrder entity) {
        if (entity == null) return null;
        var dto = new MaterialExportOrderDto();
        fillBase(entity, dto);
        var exportOrders = exportOrderRepository.findByMaterialExportOrderId(entity.getId());
        dto.setExportOrderVo(exportOrders.isEmpty() ? null
            : BeanUtil.copyProperties(exportOrders.get(0), ExportOrderVo.class));
        dto.setAction(actionManager.getPermission(entity, MaterialExportOrderAction.class));
        return dto;
    }

    private void fillBase(MaterialExportOrder entity, MaterialExportOrderDto dto) {
        dto.setId(entity.getId());
        dto.setVersion(entity.getVersion());
        dto.setCreateAt(entity.getCreateAt());
        dto.setUpdateAt(entity.getUpdateAt());
        dto.setNo(entity.getNo());
        dto.setInvoiceNo(entity.getInvoiceNo());
        dto.setLoadingNo(entity.getLoadingNo());
        dto.setBusinessMode(entity.getBiz().toBusinessMode());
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
        dto.setBuyerType(entity.getBuyerType());
        dto.setBuyerCustomerId(Optional.ofNullable(entity.getBuyerCustomer()).map(DomainRoot::getId).orElse(null));
        dto.setBuyerCustomerVo(Optional.ofNullable(entity.getBuyerCustomer()).map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
        dto.setFinalCustomerId(Optional.ofNullable(entity.getFinalCustomer()).map(DomainRoot::getId).orElse(null));
        dto.setFinalCustomerVo(Optional.ofNullable(entity.getFinalCustomer()).map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
        dto.setBuyerCompanyId(Optional.ofNullable(entity.getBuyerCompany()).map(DomainRoot::getId).orElse(null));
        dto.setBuyerCompanyVo(Optional.ofNullable(entity.getBuyerCompany()).map(c -> BeanUtil.copyProperties(c, CompanyVo.class)).orElse(null));
        dto.setBuyerFactoryId(Optional.ofNullable(entity.getBuyerFactory()).map(DomainRoot::getId).orElse(null));
        dto.setBuyerFactoryVo(Optional.ofNullable(entity.getBuyerFactory()).map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));
        dto.setConsigneeType(entity.getConsigneeType());
        dto.setConsigneeCustomerId(Optional.ofNullable(entity.getConsigneeCustomer()).map(DomainRoot::getId).orElse(null));
        dto.setConsigneeCustomerVo(Optional.ofNullable(entity.getConsigneeCustomer()).map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
        dto.setConsigneeFactoryId(Optional.ofNullable(entity.getConsigneeFactory()).map(DomainRoot::getId).orElse(null));
        dto.setConsigneeFactoryVo(Optional.ofNullable(entity.getConsigneeFactory()).map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));
        dto.setBookingId(Optional.ofNullable(entity.getBooking()).map(DomainRoot::getId).orElse(null));
        dto.setBookingVo(Optional.ofNullable(entity.getBooking()).map(b -> BeanUtil.copyProperties(b, ShipmentBookingVo.class)).orElse(null));
    }
}
