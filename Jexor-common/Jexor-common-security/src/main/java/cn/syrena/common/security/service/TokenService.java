package cn.syrena.common.security.service;

import cn.hutool.core.lang.UUID;
import cn.syrena.common.core.constants.CacheConstants;
import cn.syrena.common.core.constants.JwtConstants;
import cn.syrena.common.redis.service.RedisService;
import cn.syrena.common.core.domain.LoginUser;
import cn.syrena.common.core.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

// 操作用户登录的方法
@Service
@Slf4j
public class TokenService {

    @Autowired
    private RedisService redisService;

    public String createToken(Long userId, String secret, Integer identity, String nickName) {
        // jwt生成token
        Map<String, Object> claims = new HashMap<>();
        String userKey = UUID.fastUUID().toString();
        claims.put(JwtConstants.LOGIN_USER_ID, userId);
        claims.put(JwtConstants.LOGIN_USER_KEY, userKey);
        String token = JwtUtils.createToken(claims, secret);
        // 第三方机制中存储敏感信息 redis（表明用户身份字段 identity：1-普通用户、2-管理员用户）

        // 存储的哪些信息、怎样的数据结构、过期时间多长
        String tokenKey = getTokenKey(userKey);
        LoginUser loginUser = new LoginUser();
        loginUser.setIdentity(identity);
        loginUser.setNickName(nickName);
        redisService.setCacheObject(tokenKey, loginUser, CacheConstants.EXP, TimeUnit.MINUTES);

        return token;
    }

    // 该方法在认证之后，在请求到达controller之前，在拦截器调用
    // 延长token有效时间，即延长redis中敏感信息的有效时间
    public void extendToken(String token, String secret) {
        String userKey = getUserKey(token, secret);
        if (userKey == null) {
            return;
        }
        String tokenKey = getTokenKey(userKey);

        //
        Long expire = redisService.getExpire(tokenKey, TimeUnit.MINUTES);
        if (expire != null && expire < CacheConstants.REFRESH_TIME) {
            redisService.expire(tokenKey, CacheConstants.EXP, TimeUnit.MINUTES);
        }
    }

    private String getUserKey(String token, String secret) {
        // 提前声明对象
        Claims claims;
        try {
            // 获取令牌中信息，解析 payload 中的信息
            claims = JwtUtils.parseToken(token, secret);

            if (claims == null) {
                log.error("解析token:{}, 出现异常", token);
                return null;
            }
        } catch (Exception e) {
            log.error("解析token:{}, 出现异常", token, e);
            return null;
        }

        return JwtUtils.getUserKey(claims);
    }

    public LoginUser getLoginUser(String token, String secret) {
        String userKey = getUserKey(token, secret);
        if (userKey == null) {
            return null;
        }
        return redisService.getCacheObject(getTokenKey(userKey), LoginUser.class);
    }

    public boolean deleteLoginUser(String token, String secret) {
        String userKey = getUserKey(token, secret);
        if (userKey == null) {
            return false;
        }
        return redisService.deleteObject(getTokenKey(userKey));
    }

    private String getTokenKey(String userKey) {
        return CacheConstants.LOGIN_TOKEN_KEY + userKey;
    }
}
