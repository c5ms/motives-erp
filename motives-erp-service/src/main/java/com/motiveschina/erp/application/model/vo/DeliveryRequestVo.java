package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "出运委托简要信息")
public class DeliveryRequestVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "委托编号")
    private String no;
}
