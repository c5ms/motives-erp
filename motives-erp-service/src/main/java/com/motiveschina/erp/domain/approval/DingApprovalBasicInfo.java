package com.motiveschina.erp.domain.approval;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.motiveschina.erp.domain.core.no.OrderNo;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;

@Getter
@Setter
@FieldNameConstants
public class DingApprovalBasicInfo implements Serializable {

    /**
     * 单号
     */
    private OrderNo no;

    /**
     * 业务ID
     */
    private Long id;

}
