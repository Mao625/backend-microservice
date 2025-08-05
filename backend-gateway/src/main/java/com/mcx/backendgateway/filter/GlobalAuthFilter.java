package com.mcx.backendgateway.filter;

import cn.hutool.core.util.ObjectUtil;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;

@Component
public class GlobalAuthFilter implements GlobalFilter, Ordered {
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    private AntPathMatcher antPathMatcher = new AntPathMatcher();

    // 白名单路径
    private static final List<String> WHITELIST = Arrays.asList(
            "/api/api/interfaceInfo/invoke"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();

        String path = request.getURI().getPath();
        System.out.println("请求路径:"+path);
        // 判断路径中是否包含 inner，只允许内部调用
        if (antPathMatcher.match("/**/inner/**", path)) {
            response.setStatusCode(HttpStatus.FORBIDDEN);
            response.getHeaders().add("Content-Type", "text/plain; charset=UTF-8"); // 设置响应头
            DataBufferFactory dataBufferFactory = response.bufferFactory();
            DataBuffer dataBuffer = dataBufferFactory.wrap("无权限".getBytes(StandardCharsets.UTF_8));
            return response.writeWith(Mono.just(dataBuffer));
        }

        if (antPathMatcher.match("/**/api/interfaceInfo/invoke/**", path)) {
            // 1. 提取请求头
            String appId = request.getHeaders().getFirst("appId");
            String timestamp = request.getHeaders().getFirst("timestamp");
            String nonStr = request.getHeaders().getFirst("nonStr");
            String sign = request.getHeaders().getFirst("sign");

            if (ObjectUtil.hasEmpty(appId, timestamp, nonStr, sign)) {
                return writeResponse(response, HttpStatus.BAD_REQUEST, "缺少请求签名参数");
            }

            // 2. 防重放攻击（Redis 存储唯一请求ID）
            String requestId = appId + ":" + timestamp + ":" + nonStr;
            Boolean exists = stringRedisTemplate.hasKey(requestId);
            if (Boolean.TRUE.equals(exists)) {
                return writeResponse(response, HttpStatus.BAD_REQUEST, "请求重复，请稍后再试");
            }
            // 设置 Redis 60秒过期
            stringRedisTemplate.opsForValue().set(requestId, "1", Duration.ofSeconds(60));

        }

        // todo 统一权限校验，通过 JWT 获取登录用户信息
        return chain.filter(exchange);
    }

    private Mono<Void> writeResponse(ServerHttpResponse response, HttpStatus status, String msg) {
        response.setStatusCode(status);
        response.getHeaders().add("Content-Type", "text/plain; charset=UTF-8"); // 设置响应头
        DataBufferFactory bufferFactory = response.bufferFactory();
        DataBuffer buffer = bufferFactory.wrap(msg.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    /**
     * 优先级提到最高
     *
     * @return
     */
    @Override
    public int getOrder() {
        return 0;
    }
}
