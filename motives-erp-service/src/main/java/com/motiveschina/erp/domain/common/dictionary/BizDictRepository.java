package com.motiveschina.erp.domain.common.dictionary;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BizDictRepository extends DomainRepository<BizDict, Long> {

    List<BizDict> findByDictionary(String dictionary);

    @Query("SELECT b FROM BizDict b WHERE b.dictionary = :dictionary AND b.code = :code AND (:id IS NULL OR b.id != :id)")
    Optional<BizDict> findByIdNotEqualAndDictionaryAndCode(@Param("id") Long id, @Param("dictionary") String dictionary, @Param("code") String code);

    @Query("SELECT b FROM BizDict b WHERE b.dictionary = :dictionary AND b.code = :code")
    Optional<BizDict> findByDictionaryAndCode(@Param("dictionary") String dictionary, @Param("code") String code);

}

