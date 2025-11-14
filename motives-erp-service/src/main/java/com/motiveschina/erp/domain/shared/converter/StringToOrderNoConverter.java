package com.motiveschina.erp.domain.shared.converter;


import com.motiveschina.erp.domain.shared.values.OrderNo;
import org.springframework.core.convert.converter.Converter;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

@Component
public class StringToOrderNoConverter implements Converter<String, OrderNo> {

    @Override
    public OrderNo convert(@NonNull String source) {
        return OrderNo.parse(source);
    }
}
