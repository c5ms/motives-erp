package com.motiveschina.erp.domain.sys.group;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserSystemGroupRepository extends DomainRepository<UserSystemGroup, Long> {

    List<UserSystemGroup> findByUserId(Long userId);

    void deleteByUserId(Long userId);

    void deleteBySystemGroupId(Long systemGroupId);

    /**
     * 查询用户关联的所有系统组织架构
     */
    @Query("SELECT sg FROM SystemGroup sg JOIN UserSystemGroup ug ON sg.id = ug.systemGroupId WHERE ug.userId = :userId AND sg.active = true")
    List<SystemGroup> findSystemGroupsByUserId(@Param("userId") Long userId);

}
