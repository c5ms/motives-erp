package com.motiveschina.erp.domain.shared.no;


import org.springframework.core.convert.converter.Converter;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

@Component
public class NoSpringConverter implements Converter<String, No> {

    @Override
    public No convert(@NonNull String source) {
        return No.parse(source);
    }
}
