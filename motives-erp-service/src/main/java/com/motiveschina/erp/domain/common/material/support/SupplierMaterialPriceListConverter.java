package com.motiveschina.erp.domain.common.material.support;

import cn.hutool.json.JSONUtil;
import com.motiveschina.erp.domain.common.material.SupplierMaterialPrice;
import com.motiveschina.erp.framework.core.jpa.AbstractObjectListConverter;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.ArrayList;
import java.util.List;

@Converter
public class SupplierMaterialPriceListConverter extends AbstractObjectListConverter<SupplierMaterialPrice> {

}
