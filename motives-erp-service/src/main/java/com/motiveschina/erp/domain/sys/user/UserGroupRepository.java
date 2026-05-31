package com.motiveschina.erp.domain.sys.user;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserGroupRepository extends DomainRepository<UserGroup, Long> {

    List<UserGroup> findByUserId(Long userId);

    List<UserGroup> findByGroupId(Long groupId);

    void deleteByUserId(Long userId);

    void deleteByGroupId(Long groupId);

    void deleteByGroupIdAndUserId(Long groupId, Long userId);

    boolean existsByGroupIdAndUserId(Long groupId, Long userId);

    /**
     * 查询用户关联的所有组
     */
    @Query("SELECT g FROM Group g JOIN UserGroup ug ON g.id = ug.groupId WHERE ug.userId = :userId AND g.active = true")
    List<Group> findGroupsByUserId(@Param("userId") Long userId);

    /**
     * 查询组下所有用户ID
     */
    @Query("SELECT ug.userId FROM UserGroup ug WHERE ug.groupId = :groupId")
    List<Long> findUserIdsByGroupId(@Param("groupId") Long groupId);

}
