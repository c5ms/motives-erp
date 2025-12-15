package com.motiveschina.erp.domain.common.style;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StyleRepository extends DomainRepository<Style, Long> {

    Optional<Style> findByCustomerAndStyleNo(Customer customer, String styleNo);

    Optional<Style> findByCustomerIdAndStyleNo(Long customerId, String styleNo);
}
