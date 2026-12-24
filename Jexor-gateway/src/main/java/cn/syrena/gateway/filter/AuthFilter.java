package cn.syrena.gateway.filter;

import cn.hutool.core.util.StrUtil;
import cn.syrena.gateway.properties.IgnoreWhiteProperties;
import com.alibaba.fastjson2.JSON;
import cn.syrena.common.core.utils.JwtUtils;
import cn.syrena.common.core.constants.CacheConstants;
import cn.syrena.common.core.constants.HttpConstants;
import cn.syrena.common.core.domain.LoginUser;
import cn.syrena.common.core.domain.R;
import cn.syrena.common.core.enums.ResultCode;
import cn.syrena.common.core.enums.UserIdentity;
import cn.syrena.common.redis.service.RedisService;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.CollectionUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 网关鉴权
 */
@Slf4j
@Component
public class AuthFilter implements GlobalFilter, Ordered {

    // 排除过滤的 URI 白名单地址，在 Nacos 自行添加
    @Autowired
    private IgnoreWhiteProperties ignoreWhite;

    @Value("${jwt.secret}")
    private String secret;

    @Autowired
    private RedisService redisService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange,
                             GatewayFilterChain chain) {

        ServerHttpRequest request = exchange.getRequest();

        // 获取请求的接口地址，接口白名单中的所有接口均不需要进行身份验证
        String url = request.getURI().getPath();

        // 判断如果当前的接口是否在白名单
        if (matches(url, ignoreWhite.getWhites())) {
            return chain.filter(exchange);
        }

        // 以下是处理接口不在白名单中：
        // 从 HTTP 请求头中获取 token
        String token = getToken(request);

        if (StrUtil.isEmpty(token)) {
            return unauthorizedResponse(exchange, "令牌不能为空");
        }

        // 提前声明变量
        Claims claims;

        try {
            // 获取令牌中信息，解析 payload 中的信息
            claims = JwtUtils.parseToken(token, secret);

            if (claims == null) {
                return unauthorizedResponse(exchange, "令牌已过期或验证不正确！");
            }
        } catch (Exception e) {
            return unauthorizedResponse(exchange, "令牌已过期或验证不正确！");
        }

        // 获取 JWT 中的 key
        String userKey = JwtUtils.getUserKey(claims);
        boolean isLogin = redisService.hasKey(getTokenKey(userKey));
        if (!isLogin) {
            return unauthorizedResponse(exchange, "登录状态已过期");
        }

        // 判断 JWT 中的信息是否完整
        String userId = JwtUtils.getUserId(claims);
        if (StrUtil.isEmpty(userId)) {
            return unauthorizedResponse(exchange, "令牌验证失败");
        }

        // JWT的token正确无过期
        // 判断redis存储关于用户身份认证的信息是否正确
        LoginUser user = redisService.getCacheObject(
                getTokenKey(userKey), LoginUser.class);
        // 判断当前请求是C端还是B端用户，以下是通过url地址以及identity判断
        if (url.contains(HttpConstants.SYSTEM_URL_PREFIX) &&
                !UserIdentity.ADMIN.getValue().equals(user.getIdentity())) {
            return unauthorizedResponse(exchange, "令牌验证失败");
        }
        if (url.contains(HttpConstants.FRIEND_URL_PREFIX) &&
                !UserIdentity.ORDINARY.getValue().equals(user.getIdentity())) {
            return unauthorizedResponse(exchange, "令牌验证失败");
        }

        return chain.filter(exchange);
    }

    /**
     * 查找指定 URL 是否匹配指定匹配规则列表中的任意一个字符串
     *
     * @param url 指定 URL
     * @param patternList 需要检查的匹配规则列表
     * @return 是否匹配
     */
    private boolean matches(String url, List<String> patternList) {

        if (StrUtil.isEmpty(url) ||
                CollectionUtils.isEmpty(patternList)) {
            return false;
        }

        // 接口地址如果和白名单其中一个匹配上就返回true
        for (String pattern : patternList) {
            if (isMatch(pattern, url)) {
                return true;
            }
        }

        return false;
    }

    /**
     * 判断 URL 是否与规则匹配
     * 匹配规则中：
     * pattern 中可以写一些特殊字符
     * ? 表示单个字符；
     * * 表示一层路径内的任意字符，不可跨层级；
     * ** 表示任意层路径；
     *
     * @param pattern 匹配规则
     * @param url 需要匹配的 URL
     * @return 是否匹配
     */
    private boolean isMatch(String pattern, String url) {
        AntPathMatcher matcher = new AntPathMatcher();
        return matcher.match(pattern, url);
    }

    /**
     * 获取缓存 key
     */
    private String getTokenKey(String token) {
        return CacheConstants.LOGIN_TOKEN_KEY + token;
    }

    /**
     * 从请求头中获取请求 token
     */
    private String getToken(ServerHttpRequest request) {

        String token = request.getHeaders()
                .getFirst(HttpConstants.AUTHENTICATION);

        // 如果前端设置了令牌前缀，则裁剪掉前缀
        if (StrUtil.isNotEmpty(token) &&
                token.startsWith(HttpConstants.PREFIX)) {

            token = token.replaceFirst(
                    HttpConstants.PREFIX, StrUtil.EMPTY);
        }

        return token;
    }

    private Mono<Void> unauthorizedResponse(
            ServerWebExchange exchange, String msg) {

        log.error("[鉴权异常处理]请求路径:{}",
                exchange.getRequest().getPath());

        return webFluxResponseWriter(
                exchange.getResponse(),
                msg,
                ResultCode.FAILED_UNAUTHORIZED.getCode());
    }

    // 拼装 WebFlux 模型响应
    private Mono<Void> webFluxResponseWriter(
            ServerHttpResponse response, String msg, int code) {

        response.setStatusCode(HttpStatus.OK);

        response.getHeaders().add(
                HttpHeaders.CONTENT_TYPE,
                MediaType.APPLICATION_JSON_VALUE);

        R<?> result = R.fail(code, msg);

        DataBuffer dataBuffer = response.bufferFactory()
                .wrap(JSON.toJSONString(result).getBytes());

        return response.writeWith(Mono.just(dataBuffer));
    }

    @Override
    public int getOrder() {
        return -200;
    }
}
