package com.motiveschina.erp.domain.sys.user;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Getter
@Setter
@Entity
@Table(name = "sys_purchase_role")
@FieldNameConstants
public class PurchaseRole extends AbstractDomainRoot {

    @Column(name = "code", unique = true, length = 50, nullable = false)
    private String code;

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private PurchaseRoleStatus status = PurchaseRoleStatus.DRAFT;

    public void enable() {
        this.status = PurchaseRoleStatus.ENABLED;
    }

    public void disable() {
        this.status = PurchaseRoleStatus.DISABLED;
    }
}
