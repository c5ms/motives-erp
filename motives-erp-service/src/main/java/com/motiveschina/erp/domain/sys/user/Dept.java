package com.motiveschina.erp.domain.sys.group;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

/**
 * 部门实体。
 * 与钉钉部门一对一关系，用于扩展用户的数据操作权限范围。
 * 用户可授权多个部门，在右上角切换当前身份。
 */
@Entity
@Table(name = "sys_group")
@Getter
@Setter
@FieldNameConstants
public class Dept extends AbstractDomainRoot {

    /**
     * 部门编号
     */
    @Column(name = "code", length = 50, nullable = false, unique = true)
    private String code;

    /**
     * 部门名称
     */
    @Column(name = "name", length = 100, nullable = false)
    private String name;

    /**
     * 对应的钉钉部门ID（一对一关系）
     */
    @Column(name = "dept_id", nullable = false)
    private Long deptId;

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
}