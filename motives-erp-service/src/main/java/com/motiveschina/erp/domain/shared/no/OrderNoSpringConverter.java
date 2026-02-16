package com.motiveschina.erp.domain.shared.no;


import org.springframework.core.convert.converter.Converter;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

@Component
public class OrderNoSpringConverter implements Converter<String, OrderNo> {

    @Override
    public OrderNo convert(@NonNull String source) {
        return OrderNo.parse(source);
    }
}
