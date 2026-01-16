package com.motiveschina.erp.domain.common.material;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "com_material_price")
@Getter
@Setter
@FieldNameConstants
public class MaterialPrice extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @Column(name = "price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialPriceStatus status = MaterialPriceStatus.DRAFT;

    @Column(name = "enabled_date")
    private LocalDate enabledDate;

    @Column(name = "register_date")
    private LocalDate registerDate;

    public void submit() {
        this.status = MaterialPriceStatus.ENABLED;
        this.enabledDate = LocalDate.now();
    }

    public void disable() {
        this.status = MaterialPriceStatus.DISABLED;
    }
}

