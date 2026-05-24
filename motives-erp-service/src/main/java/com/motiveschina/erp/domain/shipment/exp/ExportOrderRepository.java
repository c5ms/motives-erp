package com.motiveschina.erp.domain.shipment.exp;

import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.model.CustomsType;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExportOrderRepository extends DomainRepository<ExportOrder, Long> {

    List<ExportOrder> findByCustomsAcceptanceId(Long customsAcceptanceId);

    List<ExportOrder> findByShipmentOrderId(Long shipmentOrderId);

    List<ExportOrder> findByCustomerIdAndStatusAndGoodType(Long customerId, ExportOrderStatus status, GoodType goodType);
}
