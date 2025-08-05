package com.mcx.backendapi.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mcx.backendapi.common.ErrorCode;
import com.mcx.backendapi.exception.BusinessException;
import com.mcx.backendapi.exception.ThrowUtils;
import com.mcx.backendapi.mapper.ApiInfoMapper;
import com.mcx.backendapi.model.entity.ApiInfo;
import com.mcx.backendapi.service.ApiInfoService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * @author MCX
 * @description 针对表【api_info(接口信息)】的数据库操作Service实现
 * @createDate 2025-08-02 12:16:07
 */
@Service
public class ApiInfoServiceImpl extends ServiceImpl<ApiInfoMapper, ApiInfo>
        implements ApiInfoService {

    @Override
    public void validInterfaceInfo(ApiInfo interfaceInfo, boolean add) {
        if (interfaceInfo == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }

        String name = interfaceInfo.getName();
        // 创建时，参数不能为空
        if (add) {
            ThrowUtils.throwIf(StringUtils.isAnyBlank(name), ErrorCode.PARAMS_ERROR);
        }
        // 有参数则校验
        if (StringUtils.isNotBlank(name) && name.length() > 50) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "名称过长");
        }
    }

}




