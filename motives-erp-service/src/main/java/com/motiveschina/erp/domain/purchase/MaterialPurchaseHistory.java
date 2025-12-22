package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.SupplierMaterial;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "material_purchase_history")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseHistory extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_material_id", nullable = false)
    private SupplierMaterial supplierMaterial;

    @Column(name = "quantity", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity;

    @Column(name = "unit_price", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice;

    @Column(name = "currency", nullable = false, length = 50)
    private String currency;

    @Convert(converter = NoJpaConverter.class)
    @Column(name = "contract_no", length = 50)
    private No contractNo;

    @Column(name = "custom_contract_no", length = 50)
    private String customContractNo;

    @Column(name = "purchase_date", nullable = false)
    private LocalDate purchaseDate;

}
