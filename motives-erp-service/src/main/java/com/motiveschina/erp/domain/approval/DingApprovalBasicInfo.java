package com.motiveschina.erp.domain.approval;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Getter
@Setter
@FieldNameConstants
public class DingApprovalBasicInfo {

    /**
     * 合同号
     */
    private String contractNo;

    /**
     * 业务类型
     */
    private String name;

}
