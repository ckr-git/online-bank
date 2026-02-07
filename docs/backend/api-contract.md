# API 接口契约文档

## 1. 接口规范

### 1.1 基础信息
- 风格：RESTful
- 版本：URL 路径版本 /api/v1
- 格式：JSON

### 1.2 响应格式
```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

### 1.3 错误码
| 码 | 说明 |
|------|------|
| 200 | 成功 |
| 400 | 参数错误 |
| 401 | 未登录 |
| 403 | 无权限 |
| 500 | 服务器错误 |

---

## 2. 认证接口

### 2.1 登录
```
POST /api/v1/auth/login
```

**请求参数**
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| phone | string | 是 | 手机号 |
| password | string | 是 | 密码 |
| smsCode | string | 是 | 验证码 |

**响应**
```json
{
  "code": 200,
  "data": {
    "token": "xxx",
    "expireIn": 1800
  }
}
```

---

## 3. 账户接口

### 3.1 账户列表
```
GET /api/v1/account/list
```

**响应**
| 字段 | 类型 | 说明 |
|------|------|------|
| accountNo | string | 账号 |
| balance | number | 余额 |
| type | int | 类型 |

---

## 4. 转账接口

### 4.1 发起转账
```
POST /api/v1/transfer
```

**请求参数**
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| fromAccount | string | 是 | 付款账号 |
| toAccount | string | 是 | 收款账号 |
| amount | number | 是 | 金额 |
