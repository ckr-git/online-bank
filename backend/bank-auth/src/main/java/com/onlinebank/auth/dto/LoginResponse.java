package com.onlinebank.auth.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private String token;
    private Long expireIn;
}
