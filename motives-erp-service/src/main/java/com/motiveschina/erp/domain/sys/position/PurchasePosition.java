package com.motiveschina.erp.domain.sys.user.position;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

/**
 * 采购岗位实体。
 * 定义采购业务中的岗位角色，用于业务职责分配和数据权限过滤。
 * <p>
 * 核心概念：
 * - 采购岗位是业务职责概念，非功能权限概念
 * - 与Role区分：PurchasePosition管理业务职责，Role管理功能权限
 * - 岗位可分配给用户，用于物料采购等业务场景的数据权限控制
 */
@Getter
@Setter
@Entity
@Table(name = "sys_purchase_position")
@FieldNameConstants
public class PurchasePosition extends AbstractDomainRoot {

    /**
     * 岗位名称，如"面料采购员"、"辅料采购员"
     */
    @Column(name = "name", length = 100, nullable = false)
    private String name;

    /**
     * 岗位描述，说明岗位职责范围
     */
    @Column(name = "description", length = 500)
    private String description;

    /**
     * 岗位状态：DRAFT（草稿）、ENABLED（启用）、DISABLED（禁用）
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private PurchasePositionStatus status = PurchasePositionStatus.DRAFT;

    /**
     * 启用岗位，状态变为ENABLED
     */
    public void enable() {
        this.status = PurchasePositionStatus.ENABLED;
    }

    /**
     * 禁用岗位，状态变为DISABLED
     */
    public void disable() {
        this.status = PurchasePositionStatus.DISABLED;
    }
}
