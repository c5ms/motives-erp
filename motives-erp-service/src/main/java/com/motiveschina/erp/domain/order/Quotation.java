package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Entity
@Table(name = "quotation")
@Getter
@Setter
public class Quotation extends AbstractDomainRoot {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "无效的状态");

    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;// 编号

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
    @OneToMany(mappedBy = "quotation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<QuotationItem> items = new ArrayList<>();

    @Column(name = "quotation_round")
    private Integer quotationRound;// 报价轮数

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private QuotationStatus status = QuotationStatus.DRAFT; // 报价单状态


    public void enable() {
        AssertionUtils.must(this.status == QuotationStatus.DISABLED, INVALID_STATUS);
        this.status = QuotationStatus.EFFECTIVE;
    }

    public void disable() {
        AssertionUtils.must(this.status == QuotationStatus.EFFECTIVE, INVALID_STATUS);
        this.status = QuotationStatus.DISABLED;
    }

    public void submit() {
        AssertionUtils.must(this.status == QuotationStatus.DRAFT, INVALID_STATUS);
        this.status = QuotationStatus.EFFECTIVE;
    }

    public Optional<QuotationItem> findItem(Long quotationItemId) {
        return this.items.stream()
            .filter(item -> Objects.equals(item.getId(), quotationItemId))
            .findFirst();
    }

    public QuotationItem createNewItem() {
        var item = new QuotationItem();
        item.setQuotation(this);
        this.items.add(item);
        return item;
    }

    @PreUpdate
    @PrePersist
    public void tidy() {
        if (CollectionUtils.isEmpty(this.items)){
            return;
        }

        // 核心：用AtomicInteger保证自增原子性
        AtomicInteger atomicNo = new AtomicInteger(0);
        for (QuotationItem item : this.items) {
            // getAndIncrement() 是原子操作，替代++no
            int currentNo = atomicNo.getAndIncrement() + 1;
            item.setNo(this.no.withSub(currentNo));
        }
    }
}
