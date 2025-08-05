package com.mcx.backendapi.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * API调用日志
 *
 * @TableName api_log
 */
@TableName(value = "api_log")
@Data
public class ApiLog implements Serializable {
    /**
     *
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 调用方appId
     */
    @TableField(value = "app_id")
    private String appId;

    /**
     * 接入方密钥
     */
    @TableField(value = "app_key")
    private String appKey;

    /**
     * 调用的接口地址
     */
    @TableField(value = "url")
    private String url;

    /**
     * 请求参数
     */
    @TableField(value = "request_params")
    private String requestParams;

    /**
     * 响应参数
     */
    @TableField(value = "response_params")
    private String responseParams;

    /**
     * 响应状态码
     */
    @TableField(value = "status_code")
    private Integer statusCode;

    /**
     * 调用时间
     */
    @TableField(value = "timestamp")
    private LocalDateTime timestamp;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}