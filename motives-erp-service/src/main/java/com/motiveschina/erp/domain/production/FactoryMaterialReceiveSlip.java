package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.common.partner.FactoryContact;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 工厂收料单
 */
@Entity
@Table(name = "factory_material_receive_slip")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class FactoryMaterialReceiveSlip extends AbstractDomainRoot {

    /**
     * 采购合同Id
     */
    @Column(name = "purchase_contract_id")
    private Long purchaseContractId;

    /**
     * 工厂
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id", nullable = false)
    private Factory factory;

    /**
     * 工厂收料人
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id", nullable = false)
    private FactoryContact receiver;

    /**
     * 收料日期
     */
    @Column(name = "receive_date")
    private LocalDateTime receiveDate;

    /**
     * 收料单条目
     */
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "factoryMaterialReceiveSlip")
    private List<FactoryMaterialReceiveSlipItem> items;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private FactoryMaterialReceiveSlipStatus status = FactoryMaterialReceiveSlipStatus.PENDING;
}
