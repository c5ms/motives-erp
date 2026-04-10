package com.motiveschina.erp.domain.material.testing;

import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MaterialTestRequestRepository extends DomainRepository<MaterialTestRequest, Long> {

    Optional<MaterialTestRequest> findByNo(OrderNo no);

    @EntityGraph(attributePaths = {
        MaterialTestRequest.Fields.testOrg,
        MaterialTestRequest.Fields.bulkOrder,
        MaterialTestRequest.Fields.material,
        MaterialTestRequest.Fields.customer
    })
    @NonNull
    Page<MaterialTestRequest> findAll(@Nullable Specification<MaterialTestRequest> spec, @NonNull Pageable pageable);

    @EntityGraph(attributePaths = {
        MaterialTestRequest.Fields.testOrg,
        MaterialTestRequest.Fields.bulkOrder,
        MaterialTestRequest.Fields.material,
        MaterialTestRequest.Fields.customer
    })
    @NonNull
    Optional<MaterialTestRequest> findById(@NonNull Long id);
}