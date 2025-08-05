package com.mcx.backendapi.service.impl;

import cn.hutool.core.util.ObjUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mcx.backendapi.mapper.ClientInfoMapper;
import com.mcx.backendapi.model.entity.ClientInfo;
import com.mcx.backendapi.service.ClientInfoService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author MCX
 * @description 针对表【client_info(接入方信息表)】的数据库操作Service实现
 * @createDate 2025-08-02 12:18:30
 */
@Service
public class ClientInfoServiceImpl extends ServiceImpl<ClientInfoMapper, ClientInfo>
        implements ClientInfoService {

    @Resource
    private ClientInfoMapper clientInfoMapper;

    @Override
    public String getAppKeyById(String appId) {
        QueryWrapper<ClientInfo> wrapper = new QueryWrapper<>();
        wrapper.eq("app_id", appId);
        ClientInfo clientInfo = clientInfoMapper.selectOne(wrapper);
        if (ObjUtil.isEmpty(clientInfo) || ObjUtil.isEmpty(clientInfo.getAppKey())) {
            throw new RuntimeException("接入发信息不存在或 appKey 为空");
        }
        return clientInfo.getAppKey();
    }

    @Override
    public ClientInfo getByAppId(String appId) {
        QueryWrapper<ClientInfo> wrapper = new QueryWrapper<>();
        wrapper.eq("app_id", appId);
        ClientInfo clientInfo = clientInfoMapper.selectOne(wrapper);
        if (ObjUtil.isEmpty(clientInfo) || ObjUtil.isEmpty(clientInfo.getAppKey())) {
            throw new RuntimeException("接入发信息不存在或 appKey 为空");
        }
        return clientInfo;
    }
}




