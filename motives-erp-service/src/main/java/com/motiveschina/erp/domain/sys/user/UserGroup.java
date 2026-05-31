package com.motiveschina.erp.domain.sys.user;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

/**
 * 用户组关联实体。
 * 用于关联用户和组，控制用户可访问的组数据范围。
 */
@Entity
@Table(name = "sys_user_group")
@Getter
@Setter
@FieldNameConstants
public class UserGroup extends AbstractDomainRoot {

    /**
     * 用户ID（DingUser.id）
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 组ID
     */
    @Column(name = "group_id", nullable = false)
    private Long groupId;
}
