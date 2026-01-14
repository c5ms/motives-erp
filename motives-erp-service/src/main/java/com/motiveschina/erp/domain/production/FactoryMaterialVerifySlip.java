package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDateTime;
import java.util.List;

/**
 *
 * 工厂核验物料单
 */
@Entity
@Table(name = "factory_material_verify_slip")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class FactoryMaterialVerifySlip extends AbstractDomainRoot {
    /**
     * 工厂
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id", nullable = false)
    private Factory factory;

    /**
     * 核料日期
     */
    @Column(name = "verify_date", nullable = false)
    private LocalDateTime verifyDate;

    /**
     * 核料单条目
     */
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "factoryMaterialVerifySlip")
    private List<FactoryMaterialVerifySlipItem> items;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private FactoryMaterialVerifySlipStatus status = FactoryMaterialVerifySlipStatus.DRAFT;
}
