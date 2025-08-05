package com.mcx.backendapi.model.dto.interfaceinfo;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户调用接口请求
 */
@Data
public class ApiInfoInvokeRequest implements Serializable {

    /**
     * 主键
     */
    private Long id;

    /**
     * 请求参数
     */
    private String requestParams;


    private static final long serialVersionUID = 1L;
}
