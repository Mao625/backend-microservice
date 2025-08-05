package com.mcx.backendapi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mcx.backendapi.model.entity.ApiInfo;

/**
 * @author MCX
 * @description 针对表【api_info(接口信息)】的数据库操作Service
 * @createDate 2025-08-02 12:16:07
 */
public interface ApiInfoService extends IService<ApiInfo> {

    /**
     * 校验
     *
     * @param apiInfo
     * @param add
     */
    void validInterfaceInfo(ApiInfo apiInfo, boolean add);
}
