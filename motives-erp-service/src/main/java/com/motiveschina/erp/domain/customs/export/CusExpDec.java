package com.motiveschina.erp.domain.customs.export;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.file.SysFile;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Table(name = "cus_exp_dec")
@Entity
@Getter
@Setter
@FieldNameConstants
public class CusExpDec extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    // 相关发票
    @Type(JsonType.class)
    @Column(name = "invoice_nos", columnDefinition = "JSON")
    private List<String> invoiceNos = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @Column(name = "currency", length = 20)
    private String currency;

    @Column(name = "exchange_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal exchangeRate;

    //todo 预算费用的总计
    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    @Column(name = "remark", length = 1000)
    private String remark;

    @Column(name = "total_quantity")
    private Integer totalQuantity;

    @Column(name = "total_gross_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalGrossWeight;

    @Column(name = "total_net_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalNetWeight;

    @Column(name = "total_boxes")
    private Integer totalBoxes;

    @Column(name = "total_value", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalValue;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "packing_list_file_id")
    private SysFile packingListFile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_file_id")
    private SysFile invoiceFile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_file_id")
    private SysFile contractFile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customs_form_file_id")
    private SysFile customsFormFile;

    @OneToMany(mappedBy = "cusExpDec", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CusExpDecFee> fees = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private CusExpDecStatus status = CusExpDecStatus.DRAFT;

    public boolean canDelete() {
        return this.status == CusExpDecStatus.DRAFT;
    }

    public void submit() {
        AssertionUtils.must(this.status == CusExpDecStatus.DRAFT, "仅草稿可提交");
        AssertionUtils.must(!this.invoiceNos.isEmpty(), "报关委托数据不能为空，无法提交");
        this.status = CusExpDecStatus.EFFECTIVE;
    }

    public void revoke() {
        AssertionUtils.must(this.status == CusExpDecStatus.EFFECTIVE, "仅生效可撤销");
        this.status = CusExpDecStatus.DRAFT;
    }
}
