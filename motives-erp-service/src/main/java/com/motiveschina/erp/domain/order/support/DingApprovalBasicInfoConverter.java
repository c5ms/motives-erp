package com.motiveschina.erp.domain.order.support;

import com.motiveschina.erp.domain.approval.DingApprovalBasicInfo;
import com.motiveschina.erp.framework.core.jpa.AbstractObjectConverter;
import jakarta.persistence.Converter;

@Converter
public class DingApprovalBasicInfoConverter extends AbstractObjectConverter<DingApprovalBasicInfo> {
}
