package com.onlinebank.common.constant;

public class AuthConstant {
    public static final String TOKEN_HEADER = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";
    public static final int TOKEN_EXPIRE_MINUTES = 30;
    public static final int REFRESH_TOKEN_EXPIRE_DAYS = 7;
    public static final int SMS_CODE_EXPIRE_MINUTES = 5;
    public static final int MAX_LOGIN_FAIL_COUNT = 5;
    public static final int LOCK_MINUTES = 30;
}
