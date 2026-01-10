package com.motiveschina.erp.application.service.handler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.List;


@Slf4j
@Component
@RequiredArgsConstructor
public class ApprovalHandlerDispatcher {

    private final List<ApprovalHandler> handlers;

    public ApprovalHandler dispatcher(String approvalName) {
       return handlers.stream()
            .filter(handler -> handler.support(approvalName))
            .findFirst()
            .orElse(null);
    }
}

