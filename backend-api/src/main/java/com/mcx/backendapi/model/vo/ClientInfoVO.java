package com.mcx.backendapi.model.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class ClientInfoVO implements Serializable {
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

    /**
     *
     */
    @TableField(value = "create_time")
    private Date createTime;

    /**
     *
     */
    @TableField(value = "update_time")
    private Date updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
