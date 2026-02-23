package com.motiveschina.erp.domain.material.manage;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MaterialRegisterOrderRepository extends DomainRepository<MaterialRegisterOrder, Long> {

    @Query("SELECT o FROM MaterialRegisterOrder o WHERE o.id = :id")
    Optional<MaterialRegisterOrder> findByIdWithItems(@Param("id") Long id);
}
