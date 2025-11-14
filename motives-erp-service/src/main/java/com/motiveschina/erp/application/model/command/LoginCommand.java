package com.motiveschina.erp.application.model.command;

import lombok.Data;

@Data
public class LoginCommand {
    private String username;
    private String password;
}
