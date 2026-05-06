package com.motiveschina.erp.application.model.dto;

import lombok.Data;

@Data
public class SampleOrderItemDto {
    private Long id;
    private String color;
    private String size;
    private Integer quantity;
    private String description;
}
