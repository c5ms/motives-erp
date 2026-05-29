package com.motiveschina.erp.application.infra;

import lombok.experimental.UtilityClass;

@UtilityClass
public class UserPermissionChecker {

    public static boolean shouldFilterByPurchasePosition(CurrentUser user) {
        return !user.isAdmin() && !user.isAnonymous();
    }

    public static boolean canViewAllPurchaseData(CurrentUser user) {
        return user.isAdmin() || user.isAnonymous();
    }
}
