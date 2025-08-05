package com.mcx.backendapi.controller;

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
@RequestMapping("/client")
@Slf4j
public class ClientInfoController {

    @Resource
    private ClientInfoService clientInfoService;

    @Resource
    private UserService userService;

//    @Resource
//    private UserApiClient userApiClient;

    // region 增删改查

    /**
     * 创建
     *
     * @param interfaceInfoAddRequest
     * @param request
     * @return
     */
    @PostMapping("/add")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Long> addClientInfo(@RequestBody ClientInfoAddRequest interfaceInfoAddRequest, HttpServletRequest request) {
        if (interfaceInfoAddRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        ClientInfo clientInfo = new ClientInfo();
        BeanUtils.copyProperties(interfaceInfoAddRequest, clientInfo);

        clientInfo.setAppId(ApiUtils.generateAppId());
        clientInfo.setAppKey(ApiUtils.generateAppKey());

        boolean result = clientInfoService.save(clientInfo);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        long newInterfaceInfoId = clientInfo.getId();
        return ResultUtils.success(newInterfaceInfoId);
    }

    /**
     * 删除
     *
     * @param deleteRequest
     * @param request
     * @return
     */
    @PostMapping("/delete")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> deleteClientInfo(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User user = userService.getLoginUser(request);
        long id = deleteRequest.getId();
        // 判断是否存在
        ClientInfo oldInterfaceInfo = clientInfoService.getById(id);
        ThrowUtils.throwIf(oldInterfaceInfo == null, ErrorCode.NOT_FOUND_ERROR);
        // 仅管理员可删除
        if (!userService.isAdmin(request)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        boolean b = clientInfoService.removeById(id);
        return ResultUtils.success(b);
    }

    /**
     * 更新（仅管理员）
     *
     * @param interfaceInfoUpdateRequest
     * @return
     */
    @PostMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updateClientInfo(@RequestBody ClientInfoUpdateRequest interfaceInfoUpdateRequest, HttpServletRequest request) {
        if (interfaceInfoUpdateRequest == null || interfaceInfoUpdateRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        //判断是否为管理员
        boolean admin = userService.isAdmin(request);
        ThrowUtils.throwIf(!admin, ErrorCode.NO_AUTH_ERROR);

        long id = interfaceInfoUpdateRequest.getId();
        // 判断是否存在
        ClientInfo oldInterfaceInfo = clientInfoService.getById(id);
        ThrowUtils.throwIf(oldInterfaceInfo == null, ErrorCode.NOT_FOUND_ERROR);
        ClientInfo clientById = clientInfoService.getById(id);
        BeanUtils.copyProperties(interfaceInfoUpdateRequest, clientById);

        boolean result = clientInfoService.updateById(clientById);
        return ResultUtils.success(result);
    }


    /**
     * @param id
     * @param request
     * @return
     */
    @GetMapping("/get/vo")
    public BaseResponse<ClientInfoVO> getClientInfoVOById(long id, HttpServletRequest request) {
        if (id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        ClientInfo clientInfo = clientInfoService.getById(id);
        if (clientInfo == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        ClientInfoVO interfaceInfoVO = new ClientInfoVO();
        BeanUtils.copyProperties(clientInfo, interfaceInfoVO);
        return ResultUtils.success(interfaceInfoVO);
    }


    /**
     * 分页获取列表（仅管理员）
     *
     * @param interfaceInfoQueryRequest
     * @return
     */
    @PostMapping("/list/page")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<ClientInfo>> listClientInfoByPage(@RequestBody ClientInfoQueryRequest interfaceInfoQueryRequest) {
        long current = interfaceInfoQueryRequest.getCurrent();
        long size = interfaceInfoQueryRequest.getPageSize();
        QueryWrapper<ClientInfo> interfaceInfoQueryWrapper = new QueryWrapper<>();
        Page<ClientInfo> objectPage = new Page<>(current, size);
        Page<ClientInfo> page = clientInfoService.page(objectPage, interfaceInfoQueryWrapper);
//        Page<ClientInfo> interfaceInfoPage = clientInfoService.page(new Page<>(current, size),
//                clientInfoService(interfaceInfoQueryRequest));
        return ResultUtils.success(page);
    }

}
