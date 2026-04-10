package com.motiveschina.erp.domain.material.testing;

import cn.hutool.core.util.StrUtil;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.FeeBearer;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.ThirdCompany;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "material_test_request")
@Getter
@Setter
@FieldNameConstants
public class MaterialTestRequest extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @Enumerated(EnumType.STRING)
    @Column(name = "test_type", length = 20)
    private MaterialTestType testType;

    @Enumerated(EnumType.STRING)
    @Column(name = "test_category", length = 20)
    private MaterialTestCategory testCategory;

    @Enumerated(EnumType.STRING)
    @Column(name = "test_nature", length = 20)
    private MaterialTestNature testNature;

    @Column(name = "test_item", length = 200)
    private String testItem;

    @Column(name = "is_urgent", columnDefinition = "boolean default false")
    private Boolean isUrgent = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "fee_bearer", length = 20)
    private FeeBearer feeBearer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_org_id")
    private ThirdCompany testOrg;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "report_no", length = 100)
    private String reportNo;

    @Column(name = "report_date")
    private LocalDate reportDate;

    @Column(name = "settlement_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal settlementAmount;

    @Column(name = "is_settled", columnDefinition = "boolean default false")
    private Boolean isSettled = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialTestRequestStatus status = MaterialTestRequestStatus.DRAFT;

    @Column(name = "remark", length = 500)
    private String remark;

    public void submit() {
        AssertionUtils.must(this.status == MaterialTestRequestStatus.DRAFT, "只有草稿状态可提交");
        this.status = MaterialTestRequestStatus.EFFECTIVE;
    }

    public void start() {
        AssertionUtils.must(this.status == MaterialTestRequestStatus.EFFECTIVE, "只有已生效状态可开始测试");
        this.status = MaterialTestRequestStatus.ONGOING;
    }

    public void complete(String reportNo, LocalDate reportDate) {
        AssertionUtils.must(this.status == MaterialTestRequestStatus.ONGOING, "只有执行中状态可完成");
        AssertionUtils.must(StrUtil.isNotBlank(reportNo), "报告号不能为空");
        AssertionUtils.must(reportDate != null, "报告日期不能为空");
        this.reportNo = reportNo;
        this.reportDate = reportDate;
        this.status = MaterialTestRequestStatus.COMPLETED;
    }

    public void settle(BigDecimal settlementAmount) {
        AssertionUtils.must(this.status == MaterialTestRequestStatus.COMPLETED, "只有已完成状态可结算");
        AssertionUtils.must(!this.isSettled, "已结算，不可重复结算");
        AssertionUtils.must(settlementAmount != null, "结算金额不能为空");
        this.settlementAmount = settlementAmount;
        this.isSettled = true;
    }

    public void revoke() {
        AssertionUtils.must(this.status == MaterialTestRequestStatus.DRAFT
            || this.status == MaterialTestRequestStatus.EFFECTIVE
            || this.status == MaterialTestRequestStatus.ONGOING, "当前状态不可撤销");
        this.status = MaterialTestRequestStatus.REVOKED;
    }
}