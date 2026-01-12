package com.motiveschina.erp.domain.plan.bulk.support;

import com.motiveschina.erp.domain.plan.bulk.BulkMaterialSkuConfig;
import com.motiveschina.erp.framework.core.jpa.AbstractObjectListConverter;
import jakarta.persistence.Converter;

@Converter
public class BulkMaterialSkuConfigListConverter extends AbstractObjectListConverter<BulkMaterialSkuConfig> {
}
