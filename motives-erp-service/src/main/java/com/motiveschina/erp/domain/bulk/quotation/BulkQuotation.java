package com.motiveschina.erp.domain.bulk.quotation;

import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Entity
@Table(name = "bulk_quotation")
@Getter
@Setter
@FieldNameConstants
public class BulkQuotation extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;// 编号

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;// 客户

    @Column(name = "season", length = 50)
    private String season;// 季节

    @Column(name = "style_no", length = 50)
    private String styleNo;// 款号

    @Column(name = "product_name", length = 100)
    private String productName;// 品名

    @Column(name = "attachment", length = 500)
    private String attachment;// 附件

    @Column(name = "remark", length = 500)
    private String remark;// 备注

    // 关联实体
    @OrderBy("id")
    @OneToMany(mappedBy = "bulkQuotation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BulkQuotationItem> items = new ArrayList<>();

    @Column(name = "quotation_round")
    private Integer quotationRound;// 报价轮数

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private BulkQuotationStatus status = BulkQuotationStatus.DRAFT; // 报价单状态

    public void submit() {
        AssertionUtils.must(this.status == BulkQuotationStatus.DRAFT, "报价单状态无效");
        this.status = BulkQuotationStatus.EFFECTIVE;
    }

    public Optional<BulkQuotationItem> findItem(Long quotationItemId) {
        return this.items.stream()
            .filter(item -> Objects.equals(item.getId(), quotationItemId))
            .findFirst();
    }

    public BulkQuotationItem createNewItem() {
        var item = new BulkQuotationItem();
        item.setBulkQuotation(this);
        this.items.add(item);
        return item;
    }

    public void removeItems(List<Long> itemIds) {
        AssertionUtils.must(this.getStatus() == BulkQuotationStatus.DRAFT, "报价单状态无效");
        this.items.removeIf(item -> itemIds.contains(item.getId()));
    }

    @PreUpdate
    @PrePersist
    public void tidy() {
        int no = 0;
        for (BulkQuotationItem item : this.items) {
            item.setNo(this.no.withSub(++no));
        }
    }
}
