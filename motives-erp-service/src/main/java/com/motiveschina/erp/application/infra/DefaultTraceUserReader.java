package com.motiveschina.erp.application.infra;

import com.motiveschina.erp.framework.core.TraceUser;
import com.motiveschina.erp.framework.core.TraceUserReader;
import org.springframework.stereotype.Component;

@Component
public class DefaultTraceUserReader implements TraceUserReader {
    @Override
    public TraceUser getTraceUser() {
        return ServiceUtils.getCurrentUser();
    }
}
