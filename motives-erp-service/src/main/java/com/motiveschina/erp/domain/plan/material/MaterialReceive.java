package com.motiveschina.erp.domain.plan.material;

import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "material_receive")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class MaterialReceive extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id", nullable = false)
    private MaterialSchedule schedule;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id", nullable = false)
    private Factory factory;

    @Column(name = "receive_date", nullable = false)
    private LocalDate receiveDate;

    @Column(name = "receive_quantity", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal receiveQuantity = BigDecimal.ZERO;

    @Column(name = "receive_no", length = 100)
    private String receiveNo;

    @Column(name = "receiver", length = 100)
    private String receiver;

    @Column(name = "remark", length = 500)
    private String remark;

    public static MaterialReceive create(MaterialSchedule schedule, Factory factory, LocalDate receiveDate, BigDecimal receiveQuantity) {
        var receive = new MaterialReceive();
        receive.schedule = schedule;
        receive.factory = factory;
        receive.receiveDate = receiveDate;
        receive.receiveQuantity = receiveQuantity != null ? receiveQuantity : BigDecimal.ZERO;
        return receive;
    }

    public MaterialReceive setReceiveNo(String receiveNo) {
        this.receiveNo = receiveNo;
        return this;
    }

    public MaterialReceive setReceiver(String receiver) {
        this.receiver = receiver;
        return this;
    }

    public MaterialReceive setRemark(String remark) {
        this.remark = remark;
        return this;
    }

    public MaterialReceive setReceiveQuantity(BigDecimal receiveQuantity) {
        this.receiveQuantity = receiveQuantity != null ? receiveQuantity : BigDecimal.ZERO;
        return this;
    }

}
