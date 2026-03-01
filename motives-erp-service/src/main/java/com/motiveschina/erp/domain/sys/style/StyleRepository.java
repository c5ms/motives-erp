package com.motiveschina.erp.domain.sys.style;

import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StyleRepository extends DomainRepository<Style, Long> {

    @EntityGraph(attributePaths = {Style.Fields.customer})
    @NonNull
    Page<Style> findAll(@NonNull Specification<Style> spec, @NonNull Pageable pageable);

    Optional<Style> findByCustomerIdAndStyleNoAndStyleSeasonAndStyleYear(Long customerId, String styleNo, String styleSeason, Integer styleYear);

}
