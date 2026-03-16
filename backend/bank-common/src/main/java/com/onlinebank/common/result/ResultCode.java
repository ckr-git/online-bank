package com.onlinebank.common.result;

import lombok.Getter;

@Getter
public enum ResultCode {
    SUCCESS(200, "成功"),
    BAD_REQUEST(400, "参数错误"),
    UNAUTHORIZED(401, "未登录"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),
    SERVER_ERROR(500, "服务器错误"),

    // 认证相关 1xxx
    USER_NOT_FOUND(1001, "用户不存在"),
    PASSWORD_ERROR(1002, "密码错误"),
    ACCOUNT_LOCKED(1003, "账户已锁定"),
    SMS_CODE_ERROR(1004, "验证码错误"),
    SMS_CODE_EXPIRED(1005, "验证码已过期"),
    PHONE_REGISTERED(1006, "手机号已注册"),
    ID_CARD_REGISTERED(1007, "身份证已注册"),
    TOKEN_EXPIRED(1008, "Token已过期"),
    TOKEN_INVALID(1009, "Token无效"),
    ADMIN_NOT_FOUND(1010, "管理员不存在"),
    ADMIN_ACCOUNT_LOCKED(1011, "管理员账户已锁定"),

    // 账户相关 2xxx
    ACCOUNT_NOT_FOUND(2001, "账户不存在"),
    ACCOUNT_FROZEN(2002, "账户已冻结"),
    BALANCE_NOT_ENOUGH(2003, "余额不足"),

    // 转账相关 3xxx
    TRANSFER_LIMIT_EXCEEDED(3001, "超出转账限额"),
    PAYEE_NOT_FOUND(3002, "收款人不存在"),

    // 存款相关 4xxx
    DATA_NOT_FOUND(4001, "数据不存在"),
    PARAM_ERROR(4002, "参数错误"),
    DEPOSIT_ALREADY_WITHDRAWN(4003, "存款已支取"),

    // 贷款相关 5xxx
    LOAN_STATUS_ERROR(5001, "贷款状态不正确"),
    PLAN_ALREADY_PAID(5002, "该期已还款"),

    // 理财相关 6xxx
    PRODUCT_NOT_AVAILABLE(6001, "产品不可购买"),
    AMOUNT_BELOW_MINIMUM(6002, "金额低于起购金额"),
    HOLDING_ALREADY_REDEEMED(6003, "持仓已赎回"),

    // 信用卡相关 7xxx
    BILL_STATUS_ERROR(7001, "账单状态不正确"),

    // 流程引擎相关 8xxx
    WORKFLOW_NOT_FOUND(8001, "流程定义不存在"),
    WORKFLOW_INSTANCE_NOT_FOUND(8002, "流程实例不存在"),
    WORKFLOW_TASK_NOT_FOUND(8003, "流程任务不存在"),
    WORKFLOW_TASK_ALREADY_PROCESSED(8004, "任务已处理"),
    WORKFLOW_INVALID_TRANSITION(8005, "无效的状态转换"),
    WORKFLOW_INSTANCE_COMPLETED(8006, "流程已结束"),

    // 风控相关 9xxx
    RISK_RULE_NOT_FOUND(9001, "风控规则不存在"),
    RISK_EVALUATION_FAILED(9002, "风控评估失败"),
    RISK_BLOCKED(9003, "交易被风控拦截"),
    RISK_MANUAL_REVIEW(9004, "交易需人工审核"),
    RISK_BLACKLISTED(9005, "账户已被列入黑名单"),
    RISK_RULE_CODE_EXISTS(9006, "规则编码已存在"),

    // 转账风控 3xxx
    TRANSFER_RISK_REJECTED(3003, "转账被风控拒绝"),
    LOAN_RISK_REJECTED(3004, "贷款申请被风控拒绝"),

    // 记账相关 10xxx
    LEDGER_ACCOUNT_NOT_FOUND(10001, "会计科目不存在"),
    LEDGER_IMBALANCED(10002, "借贷不平衡"),
    LEDGER_JOURNAL_NOT_FOUND(10003, "会计凭证不存在"),
    LEDGER_ALREADY_REVERSED(10004, "凭证已冲销"),
    LEDGER_BALANCE_CONFLICT(10005, "余额更新冲突，请重试"),
    LEDGER_POLICY_NOT_FOUND(10006, "记账策略不存在"),
    LEDGER_POLICY_EXISTS(10007, "记账策略已存在");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
