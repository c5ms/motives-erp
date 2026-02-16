package com.motiveschina.erp.domain.material.receive;

import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.collections4.CollectionUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "material_purchase_return")
@Getter
@Setter
@FieldNameConstants
@NamedEntityGraph(name = "MaterialPurchaseReturn.withItems", attributeNodes = @NamedAttributeNode("items"))
public class MaterialPurchaseReturn extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_category", length = 20)
    private MaterialCategory materialCategory;

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @Column(name = "return_date")
    private LocalDate returnDate;

    @Column(name = "reason", length = 500, nullable = false)
    private String reason;

    @Column(name = "remark", length = 500)
    private String remark;

    @Column(name = "receipt_id")
    private Long receiptId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialPurchaseReturnStatus status = MaterialPurchaseReturnStatus.DRAFT;

    @OneToMany(mappedBy = "materialPurchaseReturn", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseReturnItem> items = new ArrayList<>();

    public static MaterialPurchaseReturn create(LocalDate returnDate, String reason) {
        var ret = new MaterialPurchaseReturn();
        ret.returnDate = returnDate;
        ret.reason = reason;
        return ret;
    }

    public void submit() {
        AssertionUtils.must(this.status == MaterialPurchaseReturnStatus.DRAFT || this.status == MaterialPurchaseReturnStatus.CANCELED, "退料单状态无效");
        AssertionUtils.must(isCompleted(), "退料单信息不完整");
        this.status = MaterialPurchaseReturnStatus.EFFECTIVE;
    }

    public boolean isCompleted() {
        return this.returnDate != null && this.reason != null && !this.reason.isBlank()
            && this.supplier != null && this.materialCategory != null
            && this.items != null && !this.items.isEmpty();
    }

    public void revoke() {
        AssertionUtils.must(this.status == MaterialPurchaseReturnStatus.EFFECTIVE, "退料单状态无效");
        this.status = MaterialPurchaseReturnStatus.CANCELED;
    }

    public boolean canDelete() {
        return this.status == MaterialPurchaseReturnStatus.DRAFT || this.status == MaterialPurchaseReturnStatus.CANCELED;
    }

    public void addItem(MaterialPurchaseReturnItem item) {
        AssertionUtils.must(this.status == MaterialPurchaseReturnStatus.DRAFT || this.status == MaterialPurchaseReturnStatus.CANCELED, "退料单状态无效");
        item.setMaterialPurchaseReturn(this);
        this.items.add(item);
    }

    public void removeItem(Long itemId) {
        AssertionUtils.must(this.status == MaterialPurchaseReturnStatus.DRAFT || this.status == MaterialPurchaseReturnStatus.CANCELED, "退料单状态无效");
        this.items.stream()
            .filter(i -> Objects.equals(i.getId(), itemId))
            .findFirst()
            .ifPresent(this.items::remove);
    }

    public boolean isEmpty() {
        return CollectionUtils.isEmpty(this.items);
    }
}
