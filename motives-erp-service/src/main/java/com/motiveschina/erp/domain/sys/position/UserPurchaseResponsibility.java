package com.motiveschina.erp.domain.sys.user.position;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

/**
 * 用户采购职责实体。
 * 表示用户承担的采购岗位职责，用于业务数据权限控制。
 * <p>
 * 核心概念：
 * - 用户通过此关联获得PurchasePosition定义的业务职责
 * - 用于物料采购等业务场景的数据过滤（如按岗位分配物料）
 * - 一个用户可以承担多个采购岗位职责
 */
@Getter
@Setter
@Entity
@Table(name = "sys_user_purchase_responsibility")
@FieldNameConstants
public class UserPurchaseResponsibility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * 用户ID，关联DingUser.id
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 岗位ID，关联PurchasePosition.id
     */
    @Column(name = "position_id", nullable = false)
    private Long positionId;
}
