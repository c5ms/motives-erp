package com.motiveschina.erp.domain.common.material;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialPriceRepository extends DomainRepository<MaterialPrice, Long> {

    /**
     * 根据code查找相同组合的价格（排除指定ID的价格）
     * 用于在提交时禁用相同组合的其他价格
     */
    @Query("SELECT p FROM MaterialPrice p WHERE p.code = :code AND p.id != :excludeId")
    List<MaterialPrice> findByCodeAndIdNot(@Param("code") String code, @Param("excludeId") Long excludeId);
}

