package com.motiveschina.erp.domain.shipment.commission;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 运输费用仓储
 * 定位：数据访问层
 */
@Repository
public interface TransportFeeRepository extends DomainRepository<TransportFee, Long> {

    List<TransportFee> findByTransportOrderId(Long transportOrderId);

    List<TransportFee> findByTransportOrderIdIn(List<Long> transportOrderIds);

    void deleteByTransportOrderId(Long transportOrderId);
}
