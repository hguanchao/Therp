package com.th.common.core.utils;

import com.th.common.core.exception.UtilException;
import lombok.extern.slf4j.Slf4j;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import java.io.IOException;
import java.util.Map;

/**
 * OkHttp 常用请求封装
 *
 * <p>客户端由构造器注入容器内的 {@link OkHttpClient}，静态方法的用法与 {@link JsonUtil} 一致：
 * 容器启动后即可直接调用，不需要在每个调用方重复注入客户端。
 *
 * <p>方法默认返回响应体字符串；非 2xx 响应和网络异常统一抛 {@link UtilException}。
 * 请求头、查询参数和表单参数为空时按无参数处理。
 */
@Slf4j
public final class HttpUtil {

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private static OkHttpClient client;

    /**
     * 构造器注入客户端，仅在首次赋值，避免多容器场景相互覆盖
     *
     * @param client OkHttp 客户端
     */
    public HttpUtil(OkHttpClient client) {
        if (HttpUtil.client == null) {
            HttpUtil.client = client;
        }
    }

    /**
     * 发送 GET 请求
     *
     * @param url 请求地址
     * @return 响应体
     */
    public static String get(String url) {
        return execute(new Request.Builder().url(url).get().build());
    }

    /**
     * 发送带查询参数的 GET 请求
     *
     * @param url    请求地址
     * @param params 查询参数
     * @return 响应体
     */
    public static String get(String url, Map<String, String> params) {
        return get(url, params, null);
    }

    /**
     * 发送带查询参数和请求头的 GET 请求
     *
     * @param url     请求地址
     * @param params  查询参数
     * @param headers 请求头
     * @return 响应体
     */
    public static String get(String url, Map<String, String> params, Map<String, String> headers) {
        Request.Builder builder = new Request.Builder().url(buildUrl(url, params)).get();
        addHeaders(builder, headers);
        return execute(builder.build());
    }

    /**
     * 发送 JSON POST 请求
     *
     * @param url  请求地址
     * @param body 请求体，按 JSON 序列化
     * @return 响应体
     */
    public static String post(String url, Object body) {
        return post(url, body, null);
    }

    /**
     * 发送带请求头的 JSON POST 请求
     *
     * @param url     请求地址
     * @param body    请求体，按 JSON 序列化
     * @param headers 请求头
     * @return 响应体
     */
    public static String post(String url, Object body, Map<String, String> headers) {
        Request.Builder builder = new Request.Builder().url(url).post(jsonBody(body));
        addHeaders(builder, headers);
        return execute(builder.build());
    }

    /**
     * 执行自定义请求
     *
     * <p>需要非 JSON 请求体、文件上传或特殊方法时直接构造 {@link Request} 后调用。
     *
     * @param request 请求对象
     * @return 响应体
     */
    public static String execute(Request request) {
        if (client == null) {
            throw new UtilException("OkHttpClient 未初始化");
        }
        try (Response response = client.newCall(request).execute()) {
            String body = response.body() == null ? "" : response.body().string();
            if (!response.isSuccessful()) {
                log.warn("HTTP request failed, method={}, status={}", request.method(), response.code());
                throw new UtilException("HTTP 请求失败，状态码：{}", response.code());
            }
            return body;
        } catch (IOException e) {
            log.error("HTTP request failed, method={}", request.method(), e);
            throw new UtilException(e);
        }
    }

    private static HttpUrl buildUrl(String url, Map<String, String> params) {
        HttpUrl httpUrl = HttpUrl.parse(url);
        if (httpUrl == null) {
            throw new UtilException("非法的 URL：{}", url);
        }
        if (params == null || params.isEmpty()) {
            return httpUrl;
        }
        HttpUrl.Builder builder = httpUrl.newBuilder();
        params.forEach(builder::addQueryParameter);
        return builder.build();
    }

    private static RequestBody jsonBody(Object body) {
        String json = body == null ? "" : JsonUtil.toJson(body);
        return RequestBody.create(json, JSON);
    }

    private static void addHeaders(Request.Builder builder, Map<String, String> headers) {
        if (headers == null) {
            return;
        }
        headers.forEach(builder::header);
    }
}
