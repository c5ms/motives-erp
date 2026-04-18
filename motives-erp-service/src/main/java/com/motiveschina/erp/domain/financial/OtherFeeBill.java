package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.PayeeType;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.Forwarder;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.partner.ThirdCompany;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

/**
 * 其他费用单据
 * 
 * 用于登记主线业务以外的各类费用，如杂项费用、额外支出等。
 * 支持多种收款方类型：供应商、加工厂、客户、货代、第三方公司。
 * 
 * 状态流转：DRAFT（草稿）→ SUBMITTED（已提交）
 */
@Entity
@Table(name = "bill_fee")
@Getter
@Setter
@FieldNameConstants
public class OtherFeeBill extends AbstractDomainRoot {

    /**
     * 单据编号（系统自动生成）
     */
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    /**
     * 单据日期
     */
    @Column(name = "bill_date", length = 32)
    private String billDate;


    /**
     * 费用类型
     */
    @Column(name = "fee_type", length = 32)
    private String feeType;


    /**
     * 费用金额
     */
    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount = BigDecimal.ZERO;

    /**
     * 币种
     */
    @Column(name = "currency", length = 20)
    private String currency;


    /**
     * 大货单号
     */
    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    /**
     * 用户ID
     */
    @Column(name = "user_id")
    private Long userId;

    /**
     * 用户部门
     */
    @Column(name = "dept_id")
    private Long deptId;

    /**
     * 付款方类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "payer_type", length = 32)
    private OtherFeeBillPayerType payerType;


    /**
     * 付款方公司
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payer_company_id")
    private Company payerCompany;


    /**
     * 收款方类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "payee_type", length = 32)
    private PayeeType payeeType;

    /**
     * 供应商
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    /**
     * 加工厂
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    /**
     * 客户
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    /**
     * 货代
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forwarder_id")
    private Forwarder forwarder;

    /**
     * 第三方公司
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "third_party_company_id")
    private ThirdCompany thirdPartyCompany;


    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private OtherFeeBillStatus status = OtherFeeBillStatus.DRAFT;

}
