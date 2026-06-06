package com.motiveschina.erp.domain.sys.user;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

/**
 * 用户采购职责实体。
 * 表示用户在某个部门承担的采购岗位职责，用于业务数据权限控制。
 * <p>
 * 核心概念：
 * - 用户在不同部门可能有不同采购岗位
 * - 通过 user_id + dept_id + position_id 唯一确定一条授权
 */
@Getter
@Setter
@Entity
@Table(name = "sys_purchase_responsibility", uniqueConstraints = {
    @UniqueConstraint(name = "uk_user_dept_position", columnNames = {"user_id", "dept_id", "position_id"})
})
@FieldNameConstants
public class PurchaseResponsibility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 部门ID，关联Dept.id
     */
    @Column(name = "dept_id", nullable = false)
    private Long deptId;

    /**
     * 岗位ID，关联PurchasePosition.id
     */
    @Column(name = "position_id", nullable = false)
    private Long positionId;
}
