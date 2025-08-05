package com.mcx.backendapi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mcx.backendapi.model.entity.ClientInfo;

/**
 * @author MCX
 * @description 针对表【client_info(接入方信息表)】的数据库操作Service
 * @createDate 2025-08-02 12:18:30
 */
public interface ClientInfoService extends IService<ClientInfo> {

    String getAppKeyById(String appId);

    ClientInfo getByAppId(String appId);
}
