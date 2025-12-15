package com.motiveschina.erp.domain.shared.mrp;

import java.math.BigDecimal;

public interface MrpTracking {

    BigDecimal getDemandQty();

    BigDecimal getAcquiredQty();

    boolean isPendingAny();

    boolean isPendingAll();

    boolean hasAcquiredAll();

    boolean hasAcquiredAny();

}
