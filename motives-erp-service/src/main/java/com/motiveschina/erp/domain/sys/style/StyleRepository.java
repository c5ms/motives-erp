package com.motiveschina.erp.domain.sys.style;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StyleRepository extends DomainRepository<Style, Long> {

    @EntityGraph(attributePaths = {Style.Fields.customer, Style.Fields.styleImageFile})
    @NonNull
    Page<Style> findAll(@NonNull Specification<Style> spec, @NonNull Pageable pageable);

    @EntityGraph(attributePaths = {Style.Fields.customer, Style.Fields.styleImageFile})
    @Query("SELECT s FROM Style s WHERE s.id = :id")
    Optional<Style> findByIdWithStyleImageFile(@Param("id") Long id);

    Optional<Style> findByCustomerIdAndBulkStyleNoAndStyleSeasonAndStyleYear(Long customerId, String bulkStyleNo, String styleSeason, Integer styleYear);

}
