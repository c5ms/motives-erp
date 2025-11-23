package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "客户联系人")
public class SupplierContactDto {

    @Schema(description = "联系人ID")
    private Long id;

    @Size(max = 100, message = "联系人姓名长度不能超过100个字符")
    @Schema(description = "联系人姓名")
    private String contactName;

    @Size(max = 50, message = "联系人电话长度不能超过50个字符")
    @Schema(description = "联系人电话")
    private String contactPhone;

    @Size(max = 50, message = "联系人传真长度不能超过50个字符")
    @Schema(description = "联系人传真")
    private String contactFax;

    @Size(max = 100, message = "联系人邮箱长度不能超过100个字符")
    @Schema(description = "联系人邮箱")
    private String contactEmail;

    @Size(max = 100, message = "备注长度不能超过100个字符")
    @Schema(description = "备注")
    private String contactRemark;
}


