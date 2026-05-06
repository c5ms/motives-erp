package com.motiveschina.erp.application.model.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class SampleOrderChargeDto {
    private Long id;
    private String feeType;
    private BigDecimal amount;
    private String remark;
}
