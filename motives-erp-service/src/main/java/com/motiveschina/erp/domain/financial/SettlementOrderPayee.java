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
public class SettlementOrderPayee {

    /**
     * 收款名称
     */
    @Column(name = "payer_name", length = 50)
    private String payeeName;

    /**
     * 收款账户
     */
    @Column(name = "payer_account", length = 50)
    private String payeeAccount;

    /**
     * swiftCode
     */
    @Column(name = "swift_code", length = 50)
    private String swiftCode;


    /**
     * 收款银行地址
     */
    @Column(name = "payer_bank_address", length = 50)
    private String payeeBankAddress;

}
