package com.motiveschina.erp.domain.sys.user;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

/**
 * 用户部门关联实体。
 * 用于关联用户和部门，控制用户可访问的部门数据范围。
 */
@Entity
@Table(name = "sys_user_dept")
@Getter
@Setter
@FieldNameConstants
public class UserDept extends AbstractDomainRoot {

    /**
     * 用户ID（DingUser.id）
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 部门ID
     */
    @Column(name = "dept_id", nullable = false)
    private Long deptId;
}
