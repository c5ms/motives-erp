package com.motiveschina.erp.domain.material.manage;

import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import com.motiveschina.erp.domain.sys.material.MaterialNature;
import com.motiveschina.erp.domain.sys.material.MaterialSource;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Entity
@Table(name = "material_register_order")
@Getter
@Setter
@FieldNameConstants
@NamedEntityGraph(name = MaterialRegisterOrder.GRAPH_WITH_ITEMS, attributeNodes = @NamedAttributeNode("items"))
public class MaterialRegisterOrder extends AbstractDomainRoot {

    public static final String GRAPH_WITH_ITEMS = "MaterialRegisterOrder.withItems";

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialRegisterOrderStatus status = MaterialRegisterOrderStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 20)
    private MaterialCategory category;

    @Column(name = "type", length = 500)
    private String type;

    @Column(name = "path", length = 500)
    private String path;

    @Enumerated(EnumType.STRING)
    @Column(name = "nature", length = 20)
    private MaterialNature nature;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "supplier_article", length = 100)
    private String supplierArticle;

    @Column(name = "customer_article", length = 100)
    private String customerArticle;

    @Enumerated(EnumType.STRING)
    @Column(name = "source", length = 20)
    private MaterialSource source;

    @Column(name = "purchase_unit", length = 50)
    private String purchaseUnit;

    @Column(name = "purchase_currency", length = 20)
    private String purchaseCurrency;

    @Column(name = "base_unit", length = 50)
    private String baseUnit;

    @Column(name = "invoice_name", length = 200)
    private String invoiceName;

    @Column(name = "technique", length = 200)
    private String technique;

    // 纱织
    @Column(name = "construction", length = 100)
    private String construction;

    // 密度
    @Column(name = "density", length = 100)
    private String density;

    // 克重
    @Column(name = "weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal weight;

    // 成分
    @Column(name = "composition", length = 100)
    private String composition;

    @Column(name = "composition_en", length = 200)
    private String compositionEn;

    @Column(name = "invoice_name_en", length = 300)
    private String invoiceNameEn;

    @Column(name = "conversion_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal conversionRate = BigDecimal.ONE;

    @Column(name = "minimum_order_quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal minimumOrderQuantity;

    @Column(name = "production_cycle_days")
    private Integer productionCycleDays;

    @Column(name = "remark")
    private String remark;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialRegisterOrderItem> items = new ArrayList<>();

    public MaterialRegisterOrderItem createItem() {
        var item = new MaterialRegisterOrderItem();
        item.setOrder(this);
        this.items.add(item);
        return item;
    }

    public Optional<MaterialRegisterOrderItem> findItem(Long itemId) {
        if (itemId == null) {
            return Optional.empty();
        }
        return items.stream()
            .filter(item -> Objects.equals(item.getId(), itemId))
            .findFirst();
    }

    public boolean canDelete() {
        return status == MaterialRegisterOrderStatus.DRAFT;
    }

    /**
     * 所有表体均生效（规格、颜色、单价均填写）时，订单才视为生效
     */
    public boolean isEffective() {
        if (items == null || items.isEmpty()) {
            return false;
        }
        return items.stream().allMatch(MaterialRegisterOrderItem::isEffective);
    }

    public void submit() {
        this.status = MaterialRegisterOrderStatus.EFFECTIVE;
    }

}
