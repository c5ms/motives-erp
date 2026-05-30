package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.sys.collaborator.CollaboratorAccountStatus;
import com.motiveschina.erp.domain.sys.collaborator.PartnerType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "协同账号查询条件")
public class CollaboratorAccountQuery {

    @Schema(description = "合作方ID")
    private Long partnerId;

    @Schema(description = "合作方类型")
    private PartnerType partnerType;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "状态")
    private CollaboratorAccountStatus status;
}