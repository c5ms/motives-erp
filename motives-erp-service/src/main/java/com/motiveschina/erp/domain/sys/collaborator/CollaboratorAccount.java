package com.motiveschina.erp.domain.sys.collaborator;

import com.motiveschina.erp.domain.core.model.PartnerType;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Getter
@Setter
@Entity
@Table(name = "sys_collaborator_account", uniqueConstraints = {
    @UniqueConstraint(name = "uk_partner", columnNames = {"partner_id", "partner_type"}),
    @UniqueConstraint(name = "uk_username", columnNames = {"username"})
})
@FieldNameConstants
public class CollaboratorAccount extends AbstractDomainRoot {

    @Column(name = "partner_id", nullable = false)
    private Long partnerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "partner_type", length = 20, nullable = false)
    private PartnerType partnerType;

    @Column(name = "username", length = 100, nullable = false, unique = true)
    private String username;

    @Column(name = "password", length = 200, nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private CollaboratorAccountStatus status = CollaboratorAccountStatus.ENABLED;

    public void enable() {
        this.status = CollaboratorAccountStatus.ENABLED;
    }

    public void disable() {
        this.status = CollaboratorAccountStatus.DISABLED;
    }
}
