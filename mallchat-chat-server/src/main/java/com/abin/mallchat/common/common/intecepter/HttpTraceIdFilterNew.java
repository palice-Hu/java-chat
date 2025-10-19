
package com.abin.mallchat.common.common.intecepter;

import cn.hutool.core.util.StrUtil;
import com.abin.mallchat.common.common.constant.MDCKey;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Description: 设置链路追踪的值，初期单体项目先简单用
 * Author: <a href="https://github.com/zongzibinbin">abin</a>
 * Date: 2023-04-05
 */
@Slf4j
@WebFilter(urlPatterns = "/*")
public class HttpTraceIdFilterNew implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        String tid = UUID.randomUUID().toString();
        MDC.put(MDCKey.TID, tid);

        // 包装请求以便多次读取请求体
        RepeatableReadHttpServletRequest wrappedRequest = null;
        HttpServletRequest httpRequest = (HttpServletRequest) request;

        // 对于POST请求且Content-Type为application/json的情况，包装请求以便多次读取
        if ("POST".equalsIgnoreCase(httpRequest.getMethod()) &&
            (httpRequest.getContentType() != null &&
             httpRequest.getContentType().contains("application/json"))) {
            try {
                wrappedRequest = new RepeatableReadHttpServletRequest(httpRequest);
                httpRequest = wrappedRequest;
            } catch (Exception e) {
                log.warn("包装请求失败", e);
                // 包装失败，使用原始请求继续处理
            }
        }

        // 记录请求详细信息
        Map<String, Object> requestInfo = new HashMap<>();
        requestInfo.put("method", httpRequest.getMethod());
        requestInfo.put("requestURI", httpRequest.getRequestURI());
        requestInfo.put("queryString", httpRequest.getQueryString());
        requestInfo.put("contentType", httpRequest.getContentType());
        requestInfo.put("remoteAddr", httpRequest.getRemoteAddr());
        requestInfo.put("headers", getHeaders(httpRequest));

        // 读取请求体（如果适用）
        if ("POST".equalsIgnoreCase(httpRequest.getMethod()) &&
            (httpRequest.getContentType() != null &&
             httpRequest.getContentType().contains("application/json"))) {
            try {
                String requestBody = httpRequest.getReader().lines().reduce("", (line, accumulator) -> accumulator + line);
                if (StrUtil.isNotBlank(requestBody)) {
                    requestInfo.put("body", requestBody);
                }
            } catch (Exception e) {
                log.warn("读取请求体失败", e);
            }
        }

        log.info("请求详情: {}", requestInfo);

        // 执行过滤器链，使用包装后的请求（如果有）
        chain.doFilter(wrappedRequest != null ? wrappedRequest : request, response);

        // 记录响应详细信息
        if (response instanceof HttpServletResponse) {
            HttpServletResponse httpResponse = (HttpServletResponse) response;
            Map<String, Object> responseInfo = new HashMap<>();
            responseInfo.put("status", httpResponse.getStatus());
            responseInfo.put("headers", getResponseHeaders(httpResponse));

            log.info("响应详情: {}", responseInfo);
        }

        MDC.remove(MDCKey.TID);
    }

    /**
     * 获取请求头信息
     */
    private Map<String, String> getHeaders(HttpServletRequest request) {
        Map<String, String> headers = new HashMap<>();
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            headers.put(headerName, request.getHeader(headerName));
        }
        return headers;
    }

    /**
     * 获取响应头信息
     */
    private Map<String, String> getResponseHeaders(HttpServletResponse response) {
        Map<String, String> headers = new HashMap<>();
        response.getHeaderNames().forEach(headerName -> {
            headers.put(headerName, response.getHeader(headerName));
        });
        return headers;
    }
}
