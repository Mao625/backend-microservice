package com.mcx.backendapi.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mcx.backendapi.mapper.ApiLogMapper;
import com.mcx.backendapi.model.entity.ApiLog;
import com.mcx.backendapi.service.ApiLogService;
import org.springframework.stereotype.Service;

/**
 * @author MCX
 * @description 针对表【api_log(API调用日志)】的数据库操作Service实现
 * @createDate 2025-08-02 12:17:58
 */
@Service
public class ApiLogServiceImpl extends ServiceImpl<ApiLogMapper, ApiLog>
        implements ApiLogService {

}




