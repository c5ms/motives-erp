package com.motiveschina.erp.domain.customs.export;

import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.company.Company;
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
import java.util.stream.Stream;

// 出口报关申请
@Entity
@Table(name = "cus_exp_request")
@Getter
@Setter
@FieldNameConstants
public class CusExpRequest extends AbstractDomainRoot {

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

    // 报关单（草稿）ID
    @Column(name = "cus_exp_dec_id")
    private Long cusExpDecId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private CusExpRequestStatus status = CusExpRequestStatus.DRAFT;

    @OneToMany(mappedBy = "cusExpRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CusExpRequestGood> goods = new ArrayList<>();

    /**
     * 根据走货计划汇总更新发票号（走货计划来自关联的 CusExpRequestGood.bulkShipmentId）
     */
    public void updateInvoiceNosFromBulks(Stream<BulkShipment> bulkShipments) {
        if (bulkShipments == null) {
            this.invoiceNos = new ArrayList<>();
            return;
        }
        List<String> list = bulkShipments
            .map(BulkShipment::getInvoiceNo)
            .filter(java.util.Objects::nonNull)
            .filter(s -> !s.isBlank())
            .distinct()
            .sorted()
            .toList();
        this.invoiceNos = new ArrayList<>(list);
    }

    public boolean canDelete() {
        return this.status == CusExpRequestStatus.DRAFT;
    }

    /**
     * 提交：草稿 -> 生效
     */
    public void submit() {
        AssertionUtils.must(this.status == CusExpRequestStatus.DRAFT, "仅草稿可提交");
        AssertionUtils.must(!this.goods.isEmpty() && !this.invoiceNos.isEmpty(), "走货计划和货物明细不能为空，无法提交");
        this.status = CusExpRequestStatus.EFFECTIVE;
    }

    /**
     * 撤销：生效 -> 草稿
     */
    public void revoke() {
        AssertionUtils.must(this.status == CusExpRequestStatus.EFFECTIVE, "仅生效可撤销");
        AssertionUtils.must(this.cusExpDecId == null, "已关联报关受理，不可撤销");
        this.status = CusExpRequestStatus.DRAFT;
    }
}
