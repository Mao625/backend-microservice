package com.mcx.backendapi.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 接入方信息表
 *
 * @TableName client_info
 */
@TableName(value = "client_info")
@Data
public class ClientInfo implements Serializable {
    /**
     *
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 接入方ID
     */
    @TableField(value = "app_id")
    private String appId;

    /**
     * 接入方密钥
     */
    @TableField(value = "app_key")
    private String appKey;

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