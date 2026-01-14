package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.query.StyleQuery;
import com.motiveschina.erp.domain.common.style.Style;
import com.motiveschina.erp.domain.common.style.StyleFilter;
import com.motiveschina.erp.domain.common.style.StyleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StyleService {

    private final StyleRepository styleRepository;

    @Transactional(rollbackFor = Exception.class)
    public Style enable(Long id) {
        var style = styleRepository.require(id);
        style.enable();
        styleRepository.save(style);
        return style;
    }

    @Transactional(rollbackFor = Exception.class)
    public Style disable(Long id) {
        var style = styleRepository.require(id);
        style.disable();
        styleRepository.save(style);
        return style;
    }

    @Transactional(readOnly = true)
    public Page<Style> query(StyleQuery query, Pageable pageable) {
        var filter = StyleFilter.builder()
            .customerId(query.getCustomerId())
            .styleNo(query.getStyleNo())
            .styleName(query.getStyleName())
            .status(query.getStatus())
            .build();
        return styleRepository.query(filter, pageable);
    }

}
