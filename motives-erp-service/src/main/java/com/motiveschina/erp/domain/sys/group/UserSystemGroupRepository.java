package com.motiveschina.erp.domain.sys.group;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserSystemGroupRepository extends DomainRepository<UserSystemGroup, Long> {

    List<UserSystemGroup> findByUserId(Long userId);

    void deleteByUserId(Long userId);

    void deleteBySystemGroupId(Long systemGroupId);

}
