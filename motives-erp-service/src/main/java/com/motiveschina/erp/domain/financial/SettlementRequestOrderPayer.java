package com.motiveschina.erp.domain.financial;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Embeddable
@EqualsAndHashCode
public class SettlementRequestOrderPayer {

    /**
     * 付款名称
     */
    @Column(name = "payer_name", length = 50)
    private String payerName;

    /**
     * 付款账户
     */
    @Column(name = "payer_account", length = 50)
    private String payerAccount;

    /**
     * swiftCode
     */
    @Column(name = "payer_swift_code", length = 50)
    private String payerSwiftCode;

    /**
     * 付款银行地址
     */
    @Column(name = "payer_bank_address", length = 50)
    private String payerBankAddress;
}
