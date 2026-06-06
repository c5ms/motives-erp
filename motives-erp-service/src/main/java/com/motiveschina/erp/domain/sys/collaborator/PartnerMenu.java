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
 * 合作方-菜单授权实体。
 * 表示合作方（工厂/供应商）被授权访问的菜单，用于菜单级别的权限控制。
 * 通过 partnerId + partnerType 确定唯一合作方。
 */
@Entity
@Table(name = "sys_partner_menu", uniqueConstraints = {
    @UniqueConstraint(name = "uk_partner_menu", columnNames = {"partner_id", "partner_type", "menu_id"})
})
@Getter
@Setter
@FieldNameConstants
public class PartnerMenu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "partner_id", nullable = false)
    private Long partnerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "partner_type", length = 20, nullable = false)
    private PartnerType partnerType;

    @Column(name = "menu_id", nullable = false)
    private Long menuId;
}
