package com.motiveschina.erp.domain.shared.spi;

import java.math.BigDecimal;

public interface MaterialPlanTracking {

    BigDecimal getDemandQty();

    BigDecimal getAcquiredQty();

    boolean isPendingAny();

    boolean isPendingAll();

    boolean hasAcquiredAll();

    boolean hasAcquiredAny();

}
