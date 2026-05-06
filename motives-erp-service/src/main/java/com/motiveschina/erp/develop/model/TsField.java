package com.motiveschina.erp.develop.model;

import lombok.Data;

@Data
public class TsField {
    private String name;
    private String tsType;
    private boolean optional;
    private String description;

    public TsField(String name, String tsType, boolean optional, String description) {
        this.name = name;
        this.tsType = tsType;
        this.optional = optional;
        this.description = description;
    }

    public String toTypeScript() {
        String optionalMark = optional ? "?" : "";
        // String comment = description != null && !description.isEmpty() 
        //     ? "  /** " + description + " */\n" 
        //     : "";
        String comment = "";
        return comment + "  " + name + optionalMark + ": " + tsType + ";";
    }
}
