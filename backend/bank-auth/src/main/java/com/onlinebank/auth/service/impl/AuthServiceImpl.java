package com.onlinebank.auth.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.crypto.SecureUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlinebank.auth.dto.LoginRequest;
import com.onlinebank.auth.dto.LoginResponse;
import com.onlinebank.auth.dto.RegisterRequest;
import com.onlinebank.auth.entity.User;
import com.onlinebank.auth.entity.UserInfo;
import com.onlinebank.auth.mapper.UserInfoMapper;
import com.onlinebank.auth.mapper.UserMapper;
import com.onlinebank.auth.service.AuthService;
import com.onlinebank.auth.util.JwtUtil;
import com.onlinebank.common.constant.AuthConstant;
import com.onlinebank.common.exception.BizException;
import com.onlinebank.common.result.ResultCode;
import com.onlinebank.common.util.AesUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final UserInfoMapper userInfoMapper;
    private final StringRedisTemplate redisTemplate;
    private final JwtUtil jwtUtil;
    private final AesUtil aesUtil;

    private static final String SMS_CODE_KEY = "sms:code:";
    private static final String SMS_FAIL_KEY = "sms:fail:";
    private static final int SMS_MAX_FAIL_COUNT = 5;

    public AuthServiceImpl(UserMapper userMapper, UserInfoMapper userInfoMapper,
                           StringRedisTemplate redisTemplate, JwtUtil jwtUtil,
                           @Value("${pii.aes-key}") String aesKey) {
        this.userMapper = userMapper;
        this.userInfoMapper = userInfoMapper;
        this.redisTemplate = redisTemplate;
        this.jwtUtil = jwtUtil;
        this.aesUtil = new AesUtil(aesKey);
    }

    @Override
    @Transactional
    public Long register(RegisterRequest request) {
        // 验证短信验证码
        verifySmsCode(request.getPhone(), request.getSmsCode());

        // 检查手机号是否已注册
        if (userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, request.getPhone())) > 0) {
            throw new BizException(ResultCode.PHONE_REGISTERED);
        }

        // 检查身份证是否已注册
        String idCardHash = SecureUtil.sha256(request.getIdCard());
        if (userInfoMapper.selectCount(new LambdaQueryWrapper<UserInfo>()
                .eq(UserInfo::getIdCardHash, idCardHash)) > 0) {
            throw new BizException(ResultCode.ID_CARD_REGISTERED);
        }

        // 创建用户
        User user = new User();
        user.setId(IdUtil.getSnowflakeNextId());
        user.setPhone(request.getPhone());
        user.setSalt(RandomUtil.randomString(32));
        user.setPassword(hashPassword(request.getPassword(), user.getSalt()));
        user.setStatus(1);
        user.setLoginFailCount(0);
        user.setDeleted(0);
        userMapper.insert(user);

        // 创建用户详情
        UserInfo userInfo = new UserInfo();
        userInfo.setId(IdUtil.getSnowflakeNextId());
        userInfo.setUserId(user.getId());
        userInfo.setRealName(aesUtil.encrypt(request.getRealName()));
        userInfo.setIdCard(aesUtil.encrypt(request.getIdCard()));
        userInfo.setIdCardHash(idCardHash);
        userInfoMapper.insert(userInfo);

        return user.getId();
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        // 验证短信验证码
        verifySmsCode(request.getPhone(), request.getSmsCode());

        // 查询用户
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, request.getPhone()));
        if (user == null) {
            throw new BizException(ResultCode.USER_NOT_FOUND);
        }

        // 检查账户锁定
        if (user.getLockTime() != null && user.getLockTime().isAfter(LocalDateTime.now())) {
            throw new BizException(ResultCode.ACCOUNT_LOCKED);
        }

        // 验证密码
        if (!hashPassword(request.getPassword(), user.getSalt()).equals(user.getPassword())) {
            handleLoginFail(user);
            throw new BizException(ResultCode.PASSWORD_ERROR);
        }

        // 重置登录失败次数
        user.setLoginFailCount(0);
        user.setLockTime(null);
        userMapper.updateById(user);

        // 生成 Token
        return buildLoginResponse(user.getId());
    }

    @Override
    public void sendSmsCode(String phone) {
        String code = RandomUtil.randomNumbers(6);
        redisTemplate.opsForValue().set(
                SMS_CODE_KEY + phone,
                code,
                AuthConstant.SMS_CODE_EXPIRE_MINUTES,
                TimeUnit.MINUTES
        );
        log.info("发送验证码: {} -> ****", phone);
        // TODO: 对接短信服务
    }

    @Override
    public LoginResponse refreshToken(String token) {
        if (!jwtUtil.validateToken(token)) {
            throw new BizException(ResultCode.TOKEN_INVALID);
        }
        Long userId = jwtUtil.getUserId(token);
        return buildLoginResponse(userId);
    }

    private void verifySmsCode(String phone, String code) {
        // 检查失败次数是否超限
        String failCountStr = redisTemplate.opsForValue().get(SMS_FAIL_KEY + phone);
        int failCount = failCountStr == null ? 0 : Integer.parseInt(failCountStr);
        if (failCount >= SMS_MAX_FAIL_COUNT) {
            throw new BizException(ResultCode.SMS_CODE_ERROR);
        }

        String cachedCode = redisTemplate.opsForValue().get(SMS_CODE_KEY + phone);
        if (cachedCode == null) {
            throw new BizException(ResultCode.SMS_CODE_EXPIRED);
        }
        if (!java.security.MessageDigest.isEqual(cachedCode.getBytes(), code.getBytes())) {
            // 失败计数 +1，5 分钟过期
            redisTemplate.opsForValue().increment(SMS_FAIL_KEY + phone);
            redisTemplate.expire(SMS_FAIL_KEY + phone, 5, TimeUnit.MINUTES);
            throw new BizException(ResultCode.SMS_CODE_ERROR);
        }
        // 验证成功，清除计数器和验证码
        redisTemplate.delete(SMS_FAIL_KEY + phone);
        redisTemplate.delete(SMS_CODE_KEY + phone);
    }

    private String hashPassword(String password, String salt) {
        return SecureUtil.sha256(password + salt);
    }

    private void handleLoginFail(User user) {
        user.setLoginFailCount(user.getLoginFailCount() + 1);
        if (user.getLoginFailCount() >= AuthConstant.MAX_LOGIN_FAIL_COUNT) {
            user.setLockTime(LocalDateTime.now().plusMinutes(AuthConstant.LOCK_MINUTES));
        }
        userMapper.updateById(user);
    }

    private LoginResponse buildLoginResponse(Long userId) {
        LoginResponse response = new LoginResponse();
        response.setToken(jwtUtil.generateToken(userId));
        response.setExpireIn((long) AuthConstant.TOKEN_EXPIRE_MINUTES * 60);
        return response;
    }
}
