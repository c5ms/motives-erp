package com.motiveschina.erp.domain.sys.user;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

/**
 * 用户组。
 */
@Entity
@Table(name = "sys_group")
@Getter
@Setter
@FieldNameConstants
public class Group extends AbstractDomainRoot {

    /**
     * 部门编号
     */
    @Column(name = "dept_code", length = 50, nullable = false, unique = true)
    private String deptCode;

    /**
     * 组名称
     */
    @Column(name = "name", length = 100, nullable = false)
    private String name;

    /**
     * 对应的钉钉部门ID（一对一关系）
     */
    @Column(name = "ding_dept_id", nullable = false)
    private Long dingDeptId;

    /**
     * 创建人ID
     */
    @Column(name = "created_by")
    private Long createdBy;

    /**
     * 是否启用
     */
    @Column(name = "active")
    private Boolean active = true;

    /**
     * 组类型
     */
    @Column(name = "type", length = 20)
    @Enumerated(EnumType.STRING)
    private GroupType type;
}
