package com.mcx.backendapi.controller.inner;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mcx.backendapi.annotation.AuthCheck;
import com.mcx.backendapi.common.BaseResponse;
import com.mcx.backendapi.common.DeleteRequest;
import com.mcx.backendapi.common.ErrorCode;
import com.mcx.backendapi.common.ResultUtils;
import com.mcx.backendapi.constant.UserConstant;
import com.mcx.backendapi.exception.BusinessException;
import com.mcx.backendapi.exception.ThrowUtils;
import com.mcx.backendapi.model.dto.clientInfo.ClientInfoAddRequest;
import com.mcx.backendapi.model.dto.clientInfo.ClientInfoQueryRequest;
import com.mcx.backendapi.model.dto.clientInfo.ClientInfoUpdateRequest;
import com.mcx.backendapi.model.entity.ClientInfo;
import com.mcx.backendapi.model.entity.User;
import com.mcx.backendapi.model.vo.ClientInfoVO;
import com.mcx.backendapi.service.ClientInfoService;
import com.mcx.backendapi.service.UserService;
import com.mcx.backendapi.utils.ApiUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 客户端接入接口
 */
@RestController
@RequestMapping("/inner")
@Slf4j
public class ClientInfoInnerController {


    @Resource
    private ClientInfoService clientInfoService;

    @Resource
    private UserService userService;

    @GetMapping("/getKey")
    public String getAppKeyById(@RequestParam("appId") String appId) {
        return clientInfoService.getAppKeyById(appId);
    }

}
