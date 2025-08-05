package com.mcx.backendapi.model.dto.clientInfo;

import lombok.Data;

import java.io.Serializable;

/**
 * 创建请求
 */
@Data
public class ClientInfoAddRequest implements Serializable {

    /**
     * 接入方名称
     */
    private String name;

    /**
     * 状态（0-禁用，1-启用）
     */
    private Integer status;

    /**
     * 接入方RSA公钥
     */
    private String publicKey;

    /**
     * 允许访问的URL，逗号分隔或JSON数组
     */
    private String allowedUrls;


    private static final long serialVersionUID = 1L;
}
