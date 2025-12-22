package com.motiveschina.erp.domain.common.material;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplierMaterialPrice {

    private String currency;

    private BigDecimal unitPrice;

    private LocalDate date;

}
