package com.onlinebank.auth.dto;

import lombok.Data;

import java.util.List;

@Data
public class AdminLoginResponse {
    private String token;
    private Long expireIn;
    private String username;
    private String realName;
    private List<String> roles;
    private List<String> permissions;
}
