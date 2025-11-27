package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "quotation")
@Getter
@Setter
public class Quotation extends AbstractDomainRoot {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "无效的状态");

    @Column(name = "no", nullable = false, length = 50)
    private String no;// 编号

    @Column(name = "department_id", nullable = false, length = 50)
    private Long departmentId;// 部门id

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_code")
    private Customer customer;// 客户

    @Column(name = "season", length = 50)
    private String season;// 季节

    @Column(name = "style_number", length = 50)
    private String styleNumber;// 款号

    @Column(name = "product_name", length = 100)
    private String productName;// 品名

    @Column(name = "attachment", length = 500)
    private String attachment;// 附件

    @Column(name = "other_instructions", length = 500)
    private String otherInstructions;// 其他说明

    // 关联实体
    @OneToMany(mappedBy = "quotation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<QuotationItem> items = new ArrayList<>();

    @Column(name = "quotation_round")
    private Integer quotationRound;// 报价轮数

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private QuotationStatus status = QuotationStatus.DRAFT; // 供应商状态


    public void enable() {
        AssertionUtils.must(this.status == QuotationStatus.DISABLED, INVALID_STATUS);
        this.status = QuotationStatus.ENABLED;
    }

    public void disable() {
        AssertionUtils.must(this.status == QuotationStatus.ENABLED, INVALID_STATUS);
        this.status = QuotationStatus.DISABLED;
    }

    public void submit() {
        AssertionUtils.must(this.status == QuotationStatus.DRAFT, INVALID_STATUS);
        this.status = QuotationStatus.ENABLED;
    }
}
