package com.motiveschina.erp.domain.sys.user;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserDeptRepository extends DomainRepository<UserDept, Long> {

    List<UserDept> findByUserId(Long userId);

    void deleteByUserId(Long userId);

    void deleteByDeptId(Long deptId);

    /**
     * 查询用户关联的所有部门
     */
    @Query("SELECT d FROM Dept d JOIN UserDept ud ON d.id = ud.deptId WHERE ud.userId = :userId AND d.active = true")
    List<Dept> findDeptsByUserId(@Param("userId") Long userId);

}
