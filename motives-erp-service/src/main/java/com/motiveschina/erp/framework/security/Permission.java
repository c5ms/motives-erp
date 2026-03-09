package com.motiveschina.erp.framework.security;

import lombok.Data;

@Data
public class Permission {

    private String group;
    private String code;
    private String label;

    public static Permission of(String group, String code, String label) {
        Permission permission = new Permission();
        permission.setGroup(group);
        permission.setCode(code);
        permission.setLabel(label);
        return permission;
    }

}


