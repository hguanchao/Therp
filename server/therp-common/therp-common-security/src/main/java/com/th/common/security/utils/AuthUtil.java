package com.th.common.security.utils;

import com.th.common.cache.utils.RedisUtil;
import com.th.common.core.constant.IntConst;
import com.th.common.core.constant.SysConst;
import com.th.common.core.exception.AuthException;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.CollUtil;
import com.th.common.core.utils.CryptoUtil;
import com.th.common.core.utils.JsonUtil;
import com.th.common.core.utils.NumUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.security.config.props.SecurityProperties;
import com.th.common.security.enums.AuthModeEnum;
import com.th.common.security.model.AuthPerm;
import com.th.common.security.model.AuthInfo;
import com.th.common.security.model.AuthUser;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.util.Assert;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.concurrent.TimeUnit;
import tools.jackson.core.type.TypeReference;

/**
 * 认证工具类
 *
 * <p>公开方法统一排在类前部，按「会话 → 登录失败限制 → 当前用户」排列；
 * 内部实现统一放在类尾部，阅读时先看入口、再查细节。
 *
 * <p>令牌本体是字符串，走 {@link RedisUtil}；会话索引需要 Set 结构，直接使用模板。
 */
@Slf4j
public class AuthUtil {
    private static SecurityProperties properties;
    private static RedisTemplate<String, Object> redisTemplate;

    private static final String LOGIN_FAIL_CACHE_KEY = SysConst.AUTH_CACHE_PREFIX + "login:fail:";
    private static final String LOGIN_TOKEN_CACHE_KEY = SysConst.AUTH_CACHE_PREFIX + "login:token:";
    private static final String LOGIN_SESSION_CACHE_KEY = SysConst.AUTH_CACHE_PREFIX + "login:session:";
    private static final String LOGIN_REFRESH_CACHE_KEY = SysConst.AUTH_CACHE_PREFIX + "login:refresh:";
    private static final String LOGIN_REFRESH_SESSION_CACHE_KEY = SysConst.AUTH_CACHE_PREFIX + "login:refresh:session:";
    private static final String LOGIN_REFRESH_SID_CACHE_KEY = SysConst.AUTH_CACHE_PREFIX + "login:refresh:sid:";
    private static final String JWT_REVOKED_CACHE_KEY = SysConst.AUTH_CACHE_PREFIX + "jwt:revoked:";
    private static final String JWT_USER_REVOKED_CACHE_KEY = SysConst.AUTH_CACHE_PREFIX + "jwt:user:revoked:";
    /**
     * 请求级会话缓存：鉴权过滤器解析一次，切面与业务层在同一次请求内复用
     */
    private static final String AUTH_USER_ATTRIBUTE = AuthUtil.class.getName() + ".AUTH_USER";

    /**
     * 构造器注入安全配置与模板，仅在首次赋值，避免多容器场景相互覆盖
     *
     * @param properties    安全配置
     * @param redisTemplate RedisTemplate，仅供会话索引使用
     */
    public AuthUtil(SecurityProperties properties, RedisTemplate<String, Object> redisTemplate) {
        if (AuthUtil.properties == null) {
            AuthUtil.properties = properties;
        }
        if (AuthUtil.redisTemplate == null) {
            AuthUtil.redisTemplate = redisTemplate;
        }
    }

    // ==================== 会话 ====================

    /**
     * 签发会话
     *
     * @param authUser 已通过凭据校验的用户
     * @return 认证信息，含访问令牌
     */
    public static AuthInfo login(AuthUser authUser) {
        return properties.getMode().isJwt() ? loginJwt(authUser) : loginUuid(authUser);
    }

    private static AuthInfo loginUuid(AuthUser authUser) {
        AuthInfo authInfo = BeanUtil.copy(authUser, AuthInfo.class);
        authInfo.setUserId(authUser.getId());
        authUser.setPassword(null);
        authInfo.setPermissions(authUser.getPermissions());
        authInfo.setDataDeptIds(authUser.getDataDeptIds());
        // 密码只在登录校验时使用，不随会话写入缓存，避免哈希在缓存中长期留存
        authInfo.setTokenHeader(properties.getTokenHeader());
        authInfo.setTokenPrefix(properties.getTokenPrefix());
        authInfo.setTokenType(AuthModeEnum.UUID.name());
        String token = authUser.getAccount() + ":" + UUID.randomUUID();
        authInfo.setAccessToken(CryptoUtil.aesEncrypt(token, properties.getSecretKey()));
        String key = LOGIN_TOKEN_CACHE_KEY + token;
        boolean isSuccess = RedisUtil.set(key, authUser, properties.getTokenTimeout());
        if (!isSuccess) {
            throw new AuthException("登录失败");
        }
        bindSession(authUser.getId(), token);
        return authInfo;
    }

    private static AuthInfo loginJwt(AuthUser authUser) {
        authUser.setPassword(null);
        AuthInfo authInfo = BeanUtil.copy(authUser, AuthInfo.class);
        authInfo.setUserId(authUser.getId());
        authInfo.setPermissions(authUser.getPermissions());
        authInfo.setDataDeptIds(authUser.getDataDeptIds());
        authInfo.setTokenHeader(properties.getTokenHeader());
        authInfo.setTokenPrefix(properties.getTokenPrefix());
        authInfo.setTokenType(AuthModeEnum.JWT.name());

        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put("userId", authUser.getId());
        claims.put("tenantId", authUser.getTenantId());
        claims.put("account", authUser.getAccount());
        claims.put("isSuper", authUser.getIsSuper());
        claims.put("roleId", authUser.getRoleId());
        claims.put("status", authUser.getStatus());
        claims.put("permissions", JsonUtil.convert(authUser.getPermissions(),
                new TypeReference<List<Map<String, Object>>>() {
                }));
        claims.put("dataAll", authUser.getDataAll());
        claims.put("dataSelf", authUser.getDataSelf());
        claims.put("dataDeptIds", authUser.getDataDeptIds());
        claims.put("contextDeptIds", authUser.getContextDeptIds());
        String sid = UUID.randomUUID().toString();
        claims.put("sid", sid);
        authInfo.setAccessToken(JwtUtil.issue(claims, properties.getTokenTimeout(), properties.getSecretKey()));

        String refreshToken = sid + ":" + authUser.getId();
        authInfo.setRefreshToken(CryptoUtil.aesEncrypt(refreshToken, properties.getSecretKey()));
        RedisUtil.set(LOGIN_REFRESH_CACHE_KEY + refreshToken, authUser, properties.getRefreshTimeout());
        RedisUtil.set(LOGIN_REFRESH_SID_CACHE_KEY + sid, refreshToken, properties.getRefreshTimeout());
        bindRefreshSession(authUser.getId(), refreshToken);
        return authInfo;
    }

    /**
     * 刷新 JWT 会话。
     *
     * <p>消费旧刷新令牌并签发新的访问/刷新令牌；仅 JWT 模式支持。
     *
     * @param refreshToken 刷新令牌密文
     * @return 新的认证信息
     */
    public static AuthInfo refresh(String refreshToken) {
        if (!properties.getMode().isJwt()) {
            throw new AuthException("当前认证模式不支持刷新令牌");
        }
        String token;
        try {
            token = CryptoUtil.aesDecrypt(refreshToken, properties.getSecretKey());
        } catch (Exception e) {
            throw new AuthException("刷新令牌无效，请重新登录");
        }
        AuthUser authUser = RedisUtil.get(LOGIN_REFRESH_CACHE_KEY + token);
        if (authUser == null || IntConst.ZERO.equals(authUser.getStatus())
                || isUserRevoked(authUser.getId())) {
            throw new AuthException("刷新令牌已失效，请重新登录");
        }
        RedisUtil.del(LOGIN_REFRESH_CACHE_KEY + token);
        String sid = sidOf(token);
        if (StrUtil.isNotBlank(sid)) {
            RedisUtil.del(LOGIN_REFRESH_SID_CACHE_KEY + sid);
        }
        unbindRefreshSession(authUser.getId(), token);
        return loginJwt(authUser);
    }

    /**
     * 校验当前请求是否已登录
     *
     * @return 是否已登录
     */
    public static boolean isLogin() {
        return isLogin(getRequest());
    }

    /**
     * 校验请求是否已登录，开启自动续签时顺带延长有效期
     *
     * @param request 请求体
     * @return 是否已登录
     */
    public static boolean isLogin(HttpServletRequest request) {
        String token = parseToken(request);
        if (StrUtil.isBlank(token)) {
            return false;
        }
        if (properties.getMode().isJwt()) {
            try {
                Map<String, Object> claims = JwtUtil.verify(token, properties.getSecretKey());
                String jti = JwtUtil.jti(claims);
                if (StrUtil.isNotBlank(jti) && RedisUtil.get(JWT_REVOKED_CACHE_KEY + jti) != null) {
                    return false;
                }
                if (isUserRevoked(claims)) {
                    return false;
                }
                AuthUser authUser = getUserFromClaims(claims);
                request.setAttribute(AUTH_USER_ATTRIBUTE, authUser);
                return !IntConst.ZERO.equals(authUser.getStatus());
            } catch (AuthException e) {
                return false;
            }
        }
        // 会话里存的是登录时的状态快照，禁用由 revokeAll 主动清理，这里的判断只作兜底
        AuthUser authUser = RedisUtil.get(LOGIN_TOKEN_CACHE_KEY + token);
        if (authUser == null || IntConst.ZERO.equals(authUser.getStatus())) {
            return false;
        }
        request.setAttribute(AUTH_USER_ATTRIBUTE, authUser);
        if (!properties.isAutoRenew()) {
            return true;
        }
        return renewToken(token, authUser);
    }

    /**
     * 登出：删除当前令牌并解除索引绑定
     *
     * @param request 请求体
     * @return 是否完成登出，令牌本就不存在时视为成功
     */
    public static boolean logout(HttpServletRequest request) {
        String token = parseToken(request);
        if (StrUtil.isBlank(token)) {
            return true;
        }
        if (properties.getMode().isJwt()) {
            Map<String, Object> claims = JwtUtil.verify(token, properties.getSecretKey());
            revokeJwtAccess(claims);
            String sid = StrUtil.toStr(claims.get("sid"));
            Long userId = NumUtil.toLong(claims.get("userId"));
            if (StrUtil.isNotBlank(sid)) {
                String refreshToken = RedisUtil.get(LOGIN_REFRESH_SID_CACHE_KEY + sid);
                if (StrUtil.isNotBlank(refreshToken)) {
                    RedisUtil.del(LOGIN_REFRESH_CACHE_KEY + refreshToken);
                    RedisUtil.del(LOGIN_REFRESH_SID_CACHE_KEY + sid);
                    unbindRefreshSession(userId, refreshToken);
                }
            } else if (userId != null) {
                revokeAll(userId);
            }
            return true;
        }
        String key = LOGIN_TOKEN_CACHE_KEY + token;
        // 先取用户再删：删除之后就无法再从令牌反查归属了
        AuthUser authUser = RedisUtil.get(key);
        boolean isDeleted = RedisUtil.del(key);
        if (isDeleted && authUser != null) {
            unbindSession(authUser.getId(), token);
        }
        return isDeleted;
    }

    /**
     * 撤销指定用户已签发的全部会话
     *
     * <p>改密、重置密码、禁用、删除用户之后旧令牌必须立即失效，不能等它自然过期。
     * 令牌无法按用户反查，因此依赖登录时维护的索引。
     *
     * @param userId 用户id
     */
    public static void revokeAll(Long userId) {
        if (userId == null) {
            return;
        }
        RedisUtil.set(JWT_USER_REVOKED_CACHE_KEY + userId,
                System.currentTimeMillis() / 1000,
                Math.max(properties.getTokenTimeout(), 1L));
        Set<Object> sessions = redisTemplate.opsForSet().members(LOGIN_SESSION_CACHE_KEY + userId);
        if (CollUtil.isNotEmpty(sessions)) {
            String[] keys = sessions.stream()
                    .map(item -> LOGIN_TOKEN_CACHE_KEY + StrUtil.toStr(item)).toArray(String[]::new);
            // 删除失败时保留索引：令牌还在，索引没了就再也无法定位并撤销
            if (RedisUtil.del(keys)) {
                redisTemplate.delete(LOGIN_SESSION_CACHE_KEY + userId);
            }
        }
        Set<Object> refreshSessions = redisTemplate.opsForSet()
                .members(LOGIN_REFRESH_SESSION_CACHE_KEY + userId);
        if (CollUtil.isNotEmpty(refreshSessions)) {
            for (Object item : refreshSessions) {
                String refreshToken = StrUtil.toStr(item);
                RedisUtil.del(LOGIN_REFRESH_CACHE_KEY + refreshToken);
                String sid = sidOf(refreshToken);
                if (StrUtil.isNotBlank(sid)) {
                    RedisUtil.del(LOGIN_REFRESH_SID_CACHE_KEY + sid);
                }
            }
            redisTemplate.delete(LOGIN_REFRESH_SESSION_CACHE_KEY + userId);
        }
    }

    // ==================== 登录失败限制 ====================

    /**
     * 检查账号是否已被锁定
     *
     * @param tenantId 租户id
     * @param account  账号
     * @throws AuthException 已达连续失败上限时抛出
     */
    public static void checkLoginLock(String tenantId, String account) {
        // 计数由 INCR 写入、读回时可能是整型或字符串，统一按文本转数值，避免反序列化类型不一致
        Object value = RedisUtil.get(loginFailKey(tenantId, account));
        long count = value == null ? 0L : Long.parseLong(StrUtil.toStr(value));
        if (count >= properties.getMaxFailCount()) {
            throw new AuthException("登录失败次数过多，请 " + (properties.getLockDuration() / 60) + " 分钟后再试");
        }
    }

    /**
     * 记录一次登录失败
     *
     * @param tenantId 租户id
     * @param account  账号
     */
    public static void loginLock(String tenantId, String account) {
        String key = loginFailKey(tenantId, account);
        Long count = RedisUtil.incr(key, 1);
        if (count == null) {
            return;
        }
        // 首次失败开始计时；命中阈值时再重置一次，让锁定从触发时刻算起。
        // 阈值之后不再延长，避免攻击者持续尝试就把账号永久锁死。
        long maxFailCount = properties.getMaxFailCount();
        if (count == 1L || count == maxFailCount) {
            RedisUtil.expire(key, properties.getLockDuration());
        }
    }

    /**
     * 登录成功后清除失败计数
     *
     * @param tenantId 租户id
     * @param account  账号
     */
    public static void loginUnlock(String tenantId, String account) {
        RedisUtil.del(loginFailKey(tenantId, account));
    }

    // ==================== 当前用户 ====================

    /**
     * 获取当前登录用户
     *
     * @return 登录用户，未登录时返回 null
     */
    public static AuthUser getUser() {
        // 定时任务、异步线程没有 RequestAttributes，此时返回 null，
        // 避免 getRequest() 抛错打断任务（调用方普遍已做 null 判断）
        if (RequestContextHolder.getRequestAttributes() == null) {
            return null;
        }
        return getUser(getRequest());
    }

    /**
     * 获取登录用户
     *
     * @param request 请求体
     * @return 登录用户，未登录时返回 null
     */
    public static AuthUser getUser(HttpServletRequest request) {
        Object cached = request.getAttribute(AUTH_USER_ATTRIBUTE);
        if (cached instanceof AuthUser authUser) {
            return authUser;
        }
        String token = parseToken(request);
        if (StrUtil.isBlank(token)) {
            return null;
        }
        if (properties.getMode().isJwt()) {
            Map<String, Object> claims = JwtUtil.verify(token, properties.getSecretKey());
            String jti = JwtUtil.jti(claims);
            if (StrUtil.isNotBlank(jti) && RedisUtil.get(JWT_REVOKED_CACHE_KEY + jti) != null) {
                return null;
            }
            if (isUserRevoked(claims)) {
                return null;
            }
            AuthUser authUser = getUserFromClaims(claims);
            request.setAttribute(AUTH_USER_ATTRIBUTE, authUser);
            return authUser;
        }
        return RedisUtil.get(LOGIN_TOKEN_CACHE_KEY + token);
    }

    /**
     * 获取用户id
     *
     * @return 用户id，未登录时返回 null
     */
    public static Long getUserId() {
        AuthUser authUser = getUser();
        return authUser == null ? null : authUser.getId();
    }

    /**
     * 获取租户id
     *
     * @return 租户id，未登录时返回 null
     */
    public static String getTenantId() {
        AuthUser authUser = getUser();
        return authUser == null ? null : authUser.getTenantId();
    }

    /**
     * 获取用户账号
     *
     * @return 用户账号，未登录时返回 null
     */
    public static String getAccount() {
        AuthUser authUser = getUser();
        return authUser == null ? null : authUser.getAccount();
    }

    /**
     * 判断当前用户是否为超级管理员
     *
     * @return 是否超级管理员
     */
    public static boolean isSuper() {
        AuthUser authUser = getUser();
        return authUser != null && ObjUtil.equals(IntConst.ONE, authUser.getIsSuper());
    }

    /**
     * 获取当前请求
     *
     * @return HttpServletRequest
     */
    public static HttpServletRequest getRequest() {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        Assert.notNull(requestAttributes, "The RequestAttributes is null");
        return ((ServletRequestAttributes) requestAttributes).getRequest();
    }

    // ==================== 内部实现 ====================

    /**
     * 续签令牌，同时延长会话索引，避免长期在线的会话先丢索引、之后无法撤销
     *
     * @param token 令牌
     * @return 是否续签成功
     */
    private static boolean renewToken(String token, AuthUser authUser) {
        String key = LOGIN_TOKEN_CACHE_KEY + token;
        Long expiration = RedisUtil.getExpire(key);
        // 读取失败时返回 null，按未登录处理，避免拆箱空指针
        if (expiration == null || expiration <= 0) {
            return false;
        }
        if (expiration >= properties.getRenewThreshold()) {
            return true;
        }
        boolean isRenewed = RedisUtil.expire(key, properties.getRefreshTimeout());
        if (isRenewed && authUser != null) {
            bindSession(authUser.getId(), token);
        }
        return isRenewed;
    }

    /**
     * 解析令牌，去掉前缀并解密
     *
     * @param token 令牌字符串
     * @return 解密后的令牌，入参为空时返回 null
     */
    private static String parseToken(String token) {
        if (StrUtil.isBlank(token)) {
            return null;
        }
        String tokenPrefix = properties.getTokenPrefix();
        if (StrUtil.startWithIgnoreCase(token, tokenPrefix)) {
            token = token.substring(tokenPrefix.length());
        }
        if (properties.getMode().isJwt()) {
            return token.trim();
        }
        return CryptoUtil.aesDecrypt(token.trim(), properties.getSecretKey());
    }

    /**
     * 解析令牌
     *
     * @param request 请求体
     * @return 解密后的令牌
     */
    private static String parseToken(HttpServletRequest request) {
        return parseToken(request.getHeader(properties.getTokenHeader()));
    }

    private static AuthUser getUserFromClaims(Map<String, Object> claims) {
        AuthUser authUser = new AuthUser();
        authUser.setId(NumUtil.toLong(claims.get("userId")));
        authUser.setTenantId(StrUtil.toStr(claims.get("tenantId")));
        authUser.setAccount(StrUtil.toStr(claims.get("account")));
        authUser.setNickname(StrUtil.toStr(claims.get("nickname")));
        authUser.setAvatar(StrUtil.toStr(claims.get("avatar")));
        authUser.setStatus(NumUtil.toInt(claims.get("status")));
        authUser.setIsSuper(NumUtil.toInt(claims.get("isSuper")));
        authUser.setRoleId(StrUtil.toStr(claims.get("roleId")));
        Object permissions = claims.get("permissions");
        if (permissions instanceof List<?> list) {
            List<AuthPerm> parsed = list.stream()
                    .map(item -> JsonUtil.convert(item, AuthPerm.class))
                    .toList();
            authUser.setPermissions(parsed);
        }
        authUser.setDataAll(Boolean.TRUE.equals(claims.get("dataAll")));
        authUser.setDataSelf(Boolean.TRUE.equals(claims.get("dataSelf")));
        Object deptIds = claims.get("dataDeptIds");
        if (deptIds instanceof List<?> list) {
            authUser.setDataDeptIds(list.stream().map(NumUtil::toLong).collect(Collectors.toSet()));
        }
        Object contextDeptIds = claims.get("contextDeptIds");
        if (contextDeptIds instanceof List<?> list) {
            authUser.setContextDeptIds(list.stream().map(NumUtil::toLong).collect(Collectors.toSet()));
        }
        return authUser;
    }

    private static void revokeJwtAccess(Map<String, Object> claims) {
        String jti = JwtUtil.jti(claims);
        if (StrUtil.isNotBlank(jti)) {
            long ttl = Math.max(JwtUtil.expiresInSeconds(claims), 1);
            RedisUtil.set(JWT_REVOKED_CACHE_KEY + jti, "1", ttl);
        }
    }

    private static boolean isUserRevoked(Long userId) {
        return userId != null && RedisUtil.get(JWT_USER_REVOKED_CACHE_KEY + userId) != null;
    }

    private static boolean isUserRevoked(Map<String, Object> claims) {
        Long userId = NumUtil.toLong(claims.get("userId"));
        Object iat = claims.get("iat");
        if (userId == null || !(iat instanceof Number issueAt)) {
            return false;
        }
        Long revokedAt = NumUtil.toLong(RedisUtil.get(JWT_USER_REVOKED_CACHE_KEY + userId));
        return revokedAt != null && issueAt.longValue() <= revokedAt;
    }

    private static String sidOf(String refreshToken) {
        if (StrUtil.isBlank(refreshToken)) {
            return null;
        }
        int index = refreshToken.indexOf(':');
        return index > 0 ? refreshToken.substring(0, index) : null;
    }

    private static void bindRefreshSession(Long userId, String refreshToken) {
        if (userId == null || refreshToken == null) {
            return;
        }
        try {
            String key = LOGIN_REFRESH_SESSION_CACHE_KEY + userId;
            redisTemplate.opsForSet().add(key, refreshToken);
            redisTemplate.expire(key, properties.getRefreshTimeout(), TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("Failed to bind refresh session index, userId={}", userId, e);
        }
    }

    private static void unbindRefreshSession(Long userId, String refreshToken) {
        if (userId == null || refreshToken == null) {
            return;
        }
        try {
            redisTemplate.opsForSet().remove(LOGIN_REFRESH_SESSION_CACHE_KEY + userId, refreshToken);
        } catch (Exception e) {
            log.error("Failed to unbind refresh session index, userId={}", userId, e);
        }
    }

    /**
     * 记录用户与令牌的绑定
     *
     * <p>写失败只记日志：索引缺失会削弱撤销能力，但不应该让登录本身失败。
     * 索引有效期跟随续签上限，避免令牌早已过期、索引却长期残留。
     *
     * @param userId 用户id
     * @param token  令牌
     */
    private static void bindSession(Long userId, String token) {
        if (userId == null || token == null) {
            return;
        }
        try {
            String key = LOGIN_SESSION_CACHE_KEY + userId;
            redisTemplate.opsForSet().add(key, token);
            redisTemplate.expire(key, properties.getRefreshTimeout(), TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("Failed to bind session index, userId={}", userId, e);
        }
    }

    /**
     * 解除单个令牌的绑定
     *
     * @param userId 用户id
     * @param token  令牌
     */
    private static void unbindSession(Long userId, String token) {
        if (userId == null || token == null) {
            return;
        }
        try {
            redisTemplate.opsForSet().remove(LOGIN_SESSION_CACHE_KEY + userId, token);
        } catch (Exception e) {
            log.error("Failed to unbind session index, userId={}", userId, e);
        }
    }

    /**
     * 登录失败计数键
     *
     * <p>账号列大小写不敏感，若后续出现绕过锁定的情况，在此处对账号做归一化。
     *
     * @param tenantId 租户id
     * @param account  账号
     * @return 计数键
     */
    private static String loginFailKey(String tenantId, String account) {
        return LOGIN_FAIL_CACHE_KEY + StrUtil.toStr(tenantId) + ":" + StrUtil.toStr(account);
    }
}
