package com.motiveschina.erp.domain.sys.user;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDate;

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

    /**
     * 有效起始日期
     * @deprecated 此字段已废弃，将在未来版本中删除
     */
    @Deprecated
    @Column(name = "valid_from", nullable = false)
    private LocalDate validFrom;

    /**
     * 有效结束日期（长期授权为空）
     * @deprecated 此字段已废弃，将在未来版本中删除
     */
    @Deprecated
    @Column(name = "valid_to")
    private LocalDate validTo;
}
