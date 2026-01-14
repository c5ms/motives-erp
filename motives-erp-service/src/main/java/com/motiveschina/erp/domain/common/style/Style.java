package com.motiveschina.erp.domain.common.style;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Getter
@Setter
@Entity
@Table(name = "com_style", uniqueConstraints = {
    @UniqueConstraint(name = "uk_style_customer_style_no", columnNames = {"customer_id", "style_no"})
})
@FieldNameConstants
public class Style extends AbstractDomainRoot {

    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "状态无效");
    public static final ErrorCode DUPLICATED_STYLE = SimpleErrorCode.of("DUPLICATED_STYLE", "该客户下款号已存在");

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "style_no", nullable = false, length = 50)
    private String styleNo;

    @Column(name = "style_name", length = 200)
    private String styleName;

    @Column(name = "style_description", length = 500)
    private String styleDescription;

    @Column(name = "remark", length = 500)
    private String remark;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private StyleStatus status = StyleStatus.ENABLED;

    public void enable() {
        AssertionUtils.must(this.status == StyleStatus.DISABLED, INVALID_STATUS);
        this.status = StyleStatus.ENABLED;
    }

    public void disable() {
        AssertionUtils.must(this.status == StyleStatus.ENABLED, INVALID_STATUS);
        this.status = StyleStatus.DISABLED;
    }

}
