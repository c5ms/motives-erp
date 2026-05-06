package com.motiveschina.erp.application.model.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class BulkOrderItemDto {
    private Long id;
    private String color;
    private String size;
    private Boolean isSample;
    private Integer originalQuantity;
    private Integer additionalQuantity;
    private BigDecimal additionalRate;
    private Integer totalQuantity;
    private Integer scheduledQty;
    private Integer unscheduledQty;
    private String remark;
    private String sampleType;
    private LocalDate deliveryDate;
    private Boolean isCharge;
}
