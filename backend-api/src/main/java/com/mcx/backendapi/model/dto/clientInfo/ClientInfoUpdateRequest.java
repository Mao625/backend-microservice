package com.mcx.backendapi.model.dto.clientInfo;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;

/**
 * 更新请求
 */
@Data
public class ClientInfoUpdateRequest implements Serializable {

    /**
     *
     */
    private Long id;

    /**
     * 接入方名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 状态（0-禁用，1-启用）
     */
    @TableField(value = "status")
    private Integer status;

    /**
     * 接入方RSA公钥
     */
    @TableField(value = "public_key")
    private String publicKey;

    /**
     * 允许访问的URL，逗号分隔或JSON数组
     */
    @TableField(value = "allowed_urls")
    private String allowedUrls;


    private static final long serialVersionUID = 1L;
}
