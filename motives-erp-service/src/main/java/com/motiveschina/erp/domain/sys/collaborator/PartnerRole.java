package com.motiveschina.erp.domain.sys.collaborator;

import com.motiveschina.erp.domain.core.model.PartnerType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

/**
 * 合作方-角色授权实体。
 * 表示合作方（工厂/供应商）被授予的功能角色，通过角色间接获得菜单和权限。
 * 一个合作方可授予多个角色。
 */
@Entity
@Table(name = "sys_partner_role", uniqueConstraints = {
    @UniqueConstraint(name = "uk_partner_role", columnNames = {"partner_id", "partner_type", "role_id"})
})
@Getter
@Setter
@FieldNameConstants
public class PartnerRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "partner_id", nullable = false)
    private Long partnerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "partner_type", length = 20, nullable = false)
    private PartnerType partnerType;

    @Column(name = "role_id", nullable = false)
    private Long roleId;
}
