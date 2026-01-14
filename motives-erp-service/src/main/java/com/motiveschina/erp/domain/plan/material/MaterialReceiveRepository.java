package com.motiveschina.erp.domain.plan.material;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface MaterialReceiveRepository extends JpaRepository<MaterialReceive, Long>, JpaSpecificationExecutor<MaterialReceive> {

}
