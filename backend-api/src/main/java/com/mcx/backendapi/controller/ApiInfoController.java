package com.mcx.backendapi.controller;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.asymmetric.KeyType;
import cn.hutool.crypto.asymmetric.RSA;
import cn.hutool.crypto.digest.DigestAlgorithm;
import cn.hutool.crypto.digest.Digester;
import cn.hutool.crypto.symmetric.AES;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.gson.Gson;
import com.mcx.backendapi.annotation.ApiLogRecord;
import com.mcx.backendapi.annotation.AuthCheck;
import com.mcx.backendapi.common.BaseResponse;
import com.mcx.backendapi.common.DeleteRequest;
import com.mcx.backendapi.common.ErrorCode;
import com.mcx.backendapi.common.ResultUtils;
import com.mcx.backendapi.constant.UserConstant;
import com.mcx.backendapi.exception.BusinessException;
import com.mcx.backendapi.exception.ThrowUtils;
import com.mcx.backendapi.model.dto.interfaceinfo.*;
import com.mcx.backendapi.model.entity.ApiInfo;
import com.mcx.backendapi.model.entity.ApiLog;
import com.mcx.backendapi.model.entity.ClientInfo;
import com.mcx.backendapi.model.entity.User;
import com.mcx.backendapi.model.enums.ApiInfoStatusEnum;
import com.mcx.backendapi.model.vo.ApiInfoVO;
import com.mcx.backendapi.service.ApiInfoService;
import com.mcx.backendapi.service.ApiLogService;
import com.mcx.backendapi.service.ClientInfoService;
import com.mcx.backendapi.service.UserService;
import com.mcx.backendapi.utils.ApiLogContextHolder;
import com.mcx.backendserviceclient.ApiFeignClient;
import io.swagger.annotations.Api;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Objects;

/**
 * 帖子接口
 */
@RestController
@RequestMapping("/interfaceInfo")
@Slf4j
public class ApiInfoController {

    @Resource
    private ApiInfoService apiInfoService;

    @Resource
    private UserService userService;

    @Resource
    private ClientInfoService clientInfoService;

    @Resource
    private ApiLogService apiLogService;

    @Resource
    private ApiFeignClient apiFeignClient;

    @Value("${api.privateKey}")
    private String privateKey;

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
    public BaseResponse<Long> addApiInfo(@RequestBody ApiInfoAddRequest interfaceInfoAddRequest, HttpServletRequest request) {
        if (interfaceInfoAddRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        ApiInfo interfaceInfo = new ApiInfo();
        BeanUtils.copyProperties(interfaceInfoAddRequest, interfaceInfo);
        //校验
        apiInfoService.validInterfaceInfo(interfaceInfo, true);
        User loginUser = userService.getLoginUser(request);
        interfaceInfo.setUserId(loginUser.getId());

        boolean result = apiInfoService.save(interfaceInfo);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        long newInterfaceInfoId = interfaceInfo.getId();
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
    public BaseResponse<Boolean> deleteApiInfo(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User user = userService.getLoginUser(request);
        long id = deleteRequest.getId();
        // 判断是否存在
        ApiInfo oldInterfaceInfo = apiInfoService.getById(id);
        ThrowUtils.throwIf(oldInterfaceInfo == null, ErrorCode.NOT_FOUND_ERROR);
        // 仅本人或管理员可删除
        if (!oldInterfaceInfo.getUserId().equals(user.getId()) && !userService.isAdmin(request)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        boolean b = apiInfoService.removeById(id);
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
    public BaseResponse<Boolean> updateApiInfo(@RequestBody ApiInfoUpdateRequest interfaceInfoUpdateRequest, HttpServletRequest request) {
        if (interfaceInfoUpdateRequest == null || interfaceInfoUpdateRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        //判断是否为管理员
        boolean admin = userService.isAdmin(request);
        ThrowUtils.throwIf(!admin, ErrorCode.NO_AUTH_ERROR);

        ApiInfo interfaceInfo = new ApiInfo();
        BeanUtils.copyProperties(interfaceInfoUpdateRequest, interfaceInfo);

        // 参数校验
        apiInfoService.validInterfaceInfo(interfaceInfo, false);
        long id = interfaceInfoUpdateRequest.getId();
        // 判断是否存在
        ApiInfo oldInterfaceInfo = apiInfoService.getById(id);
        ThrowUtils.throwIf(oldInterfaceInfo == null, ErrorCode.NOT_FOUND_ERROR);
        boolean result = apiInfoService.updateById(interfaceInfo);
        return ResultUtils.success(result);
    }

    /**
     * 用户调用接口
     *
     * @return
     */
    @ApiLogRecord
    @PostMapping("/invoke")
    public BaseResponse<String> invokeInterface(@RequestParam("param") String param, HttpServletRequest request, HttpServletResponse response) {

        String resultData = null;
        String statusCode = "200";
        String errorMessage = "";
        String encryptedResult = "";
        //解密后的参数
        String decryptedParam = "";
        String appId = "";
        ClientInfo clientInfo = null;

        try {
            // 3. 鉴权（校验 appId 是否存在）
            appId = request.getHeader("appId");
            String timestamp = request.getHeader("timestamp");
            String nonStr = request.getHeader("nonStr");
            String sign = request.getHeader("sign");
            String appKeyById = apiFeignClient.getAppKeyById(appId);
            if (ObjectUtil.isEmpty(appKeyById)) {
                throw new RuntimeException("非法的 appId");
            }

            String contentToSign = appId + timestamp + nonStr;

            // 4. 验签（SHA256）
            Digester md5 = new Digester(DigestAlgorithm.SHA256);
            String content = contentToSign + "." + appKeyById;
            String newSign = md5.digestHex(content);
            if (!ObjectUtil.equals(sign, newSign)) {
                throw new RuntimeException("验签失败");
            }


            // 1. 读取 appId
             appId = request.getHeader("appId");
            if (ObjectUtil.isEmpty(appId)) {
                throw new RuntimeException("缺少 appId");
            }

            // 2. 根据 appId 获取客户端信息（包括客户端 RSA 公钥）
            clientInfo = clientInfoService.getByAppId(appId);
            if (clientInfo == null || ObjectUtil.isEmpty(clientInfo.getPublicKey())) {
                throw new RuntimeException("无效的 appId");
            }

            String[] split = clientInfo.getAllowedUrls().split(",");
            if (ObjectUtil.isEmpty(split)) {
                throw new RuntimeException("没有可以调用的API");
            }

            // 3. 获取加密的 AES 密钥
            String encryptedKeyBase64 = request.getHeader("Encrypted-Key");
            if (ObjectUtil.isEmpty(encryptedKeyBase64)) {
                throw new RuntimeException("缺少加密密钥");
            }

            // 4. 服务端私钥
            String serverPrivateKey = privateKey;
            RSA rsaServer = new RSA(serverPrivateKey, null);

            // 5. 解密 AES 密钥
            byte[] aesKeyBytes = rsaServer.decrypt(Base64.decode(encryptedKeyBase64), KeyType.PrivateKey);
            String aesKey = new String(aesKeyBytes, StandardCharsets.UTF_8);

            // 6. 使用 AES 解密请求参数
            AES aes = SecureUtil.aes(aesKey.getBytes(StandardCharsets.UTF_8));
            System.out.println("解密前的数据："+param);
            decryptedParam = aes.decryptStr(param);
            System.out.println("解密后的："+decryptedParam);

            // === 业务处理 ===
            LocalDateTime dateTime = LocalDateTime.now();
            String StrDate = String.valueOf(dateTime);
            resultData = decryptedParam + " " +StrDate;  // 示例逻辑

            // === 响应加密 ===

            // 1. 随机生成 AES 密钥
            String responseAesKey = IdUtil.fastSimpleUUID().substring(0, 16); // 16位
            AES responseAes = SecureUtil.aes(responseAesKey.getBytes(StandardCharsets.UTF_8));

            // 2. 加密响应数据
            encryptedResult = responseAes.encryptHex(resultData);
//            encryptedResult = responseAes.encryptBase64(resultData);

            // 3. 用客户端 RSA 公钥加密 AES 密钥
            RSA rsaClient = new RSA(null, clientInfo.getPublicKey());
            String encryptedResponseAesKey = Base64.encode(rsaClient.encrypt(responseAesKey.getBytes(StandardCharsets.UTF_8), KeyType.PublicKey));

            // 4. 放入响应头
            response.setHeader("Encrypted-Key", encryptedResponseAesKey);

            // 5. 保存日志
            ApiLogContextHolder.setDecryptedParam(decryptedParam);
        } catch (BusinessException e) {
            statusCode = "400"; // 参数校验失败等业务异常
            errorMessage = e.getMessage();
            resultData = errorMessage;
            throw new RuntimeException(e);
        }  catch (Exception e) {
            statusCode = "500"; // 系统异常
            errorMessage = "Internal Server Error";
            resultData = errorMessage;
            throw new RuntimeException(e);
        }
//        ApiLog apiLog = new ApiLog();
//        apiLog.setAppId(appId);
//        if (clientInfo != null) {
//            apiLog.setAppKey(clientInfo.getAppKey());
//        }
//        apiLog.setUrl(request.getRequestURI());
//        apiLog.setRequestParams(decryptedParam);
//        apiLog.setResponseParams(resultData);
//        apiLog.setStatusCode(Integer.valueOf(statusCode));
//        apiLog.setTimestamp(LocalDateTime.now());
//
//        apiLogService.save(apiLog);

        // 6. 返回加密数据
        if ("200".equals(statusCode)) {
            return ResultUtils.success(encryptedResult);
        } else {
            return ResultUtils.error(Integer.parseInt(statusCode), resultData);
        }
    }





    /**
     * @param id
     * @param request
     * @return
     */
    @GetMapping("/get/vo")
    public BaseResponse<ApiInfoVO> getApiInfoVOById(long id, HttpServletRequest request) {
        if (id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        ApiInfo interfaceInfo = apiInfoService.getById(id);
        if (interfaceInfo == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        ApiInfoVO interfaceInfoVO = new ApiInfoVO();
        BeanUtils.copyProperties(interfaceInfo, interfaceInfoVO);
        return ResultUtils.success(interfaceInfoVO);
    }


    /**
     * 分页获取列表（仅管理员）
     *
     * @param interfaceInfoQueryRequest
     * @return
     */
    @PostMapping("/list/page")
//    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<ApiInfo>> listApiInfoByPage(@RequestBody ApiInfoQueryRequest interfaceInfoQueryRequest) {
        long current = interfaceInfoQueryRequest.getCurrent();
        long size = interfaceInfoQueryRequest.getPageSize();
        QueryWrapper<ApiInfo> interfaceInfoQueryWrapper = new QueryWrapper<>();
        Page<ApiInfo> objectPage = new Page<>(current, size);
        Page<ApiInfo> page = apiInfoService.page(objectPage, interfaceInfoQueryWrapper);
//        Page<ApiInfo> interfaceInfoPage = apiInfoService.page(new Page<>(current, size),
//                apiInfoService(interfaceInfoQueryRequest));
        return ResultUtils.success(page);
    }


//    /**
//     * 发布接口（仅管理员）
//     *
//     * @param idRequest
//     * @return
//     */
//    @PostMapping("/online")
//    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
//    public BaseResponse<Boolean> onlineApi(@RequestBody IdRequest idRequest, HttpServletRequest request) {
//
//        if (idRequest == null || idRequest.getId() <= 0) {
//            throw new BusinessException(ErrorCode.PARAMS_ERROR);
//        }
//        long id = idRequest.getId();
//        //查询接口是否存在
//        ApiInfo interfaceInfo = apiInfoService.getById(id);
//        if(interfaceInfo == null){
//            ThrowUtils.throwIf(true,ErrorCode.NOT_FOUND_ERROR);
//        }
//
//        //测试接口的可用性
//        com.mcx.mcxapiclientsdk.model.User user = new com.mcx.mcxapiclientsdk.model.User();
//        user.setUsername("testName");
//        String userNameJson = userApiClient.getPostUserNameJson(user);
//        if(StringUtils.isBlank(userNameJson)){
//            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
//        }
//
//
//        ApiInfo interfaceInfoToSave = new ApiInfo();
//        interfaceInfoToSave.setId(id);
//        interfaceInfoToSave.setStatus(ApiInfoStatusEnum.ONLINE.getValue());
//
//        // 判断是否存在
//        boolean result = apiInfoService.updateById(interfaceInfoToSave);
//        return ResultUtils.success(result);
//    }

    /**
     * 下线接口（仅管理员）
     *
     * @param idRequest
     * @return
     */
    @PostMapping("/offline")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> offlineInterface(@RequestBody IdRequest idRequest, HttpServletRequest request) {

        if (idRequest == null || idRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        long id = idRequest.getId();
        //查询接口是否存在
        ApiInfo interfaceInfo = apiInfoService.getById(id);
        if (interfaceInfo == null) {
            ThrowUtils.throwIf(true, ErrorCode.NOT_FOUND_ERROR);
        }


        ApiInfo interfaceInfoToSave = new ApiInfo();
        interfaceInfoToSave.setId(id);
        interfaceInfoToSave.setStatus(ApiInfoStatusEnum.OFFLINE.getValue());

        // 判断是否存在
        boolean result = apiInfoService.updateById(interfaceInfoToSave);
        return ResultUtils.success(result);
    }

//    /**
//     * 用户调用接口
//     *
//     * @param invokeRequest
//     * @return
//     */
//    @PostMapping("/invoke")
//    public BaseResponse<Object> invokeApi(@RequestBody ApiInfoInvokeRequest invokeRequest, HttpServletRequest request) {
//
//        if (invokeRequest == null || invokeRequest.getId() <= 0) {
//            throw new BusinessException(ErrorCode.PARAMS_ERROR);
//        }
//        long id = invokeRequest.getId();
//        //查询接口是否存在
//        ApiInfo interfaceInfo = apiInfoService.getById(id);
//        if(interfaceInfo == null){
//            ThrowUtils.throwIf(true,ErrorCode.NOT_FOUND_ERROR);
//        }
//
//        //判断接口是否开启
//        if(!Objects.equals(interfaceInfo.getStatus(), ApiInfoStatusEnum.ONLINE.getValue())){
//            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR,"接口已关闭");
//        }
//
//        User loginUser = userService.getLoginUser(request);
//        String accessKey = loginUser.getAccessKey();
//        String secretKey = loginUser.getSecretKey();
//
//        String requestParams = invokeRequest.getRequestParams();
//        // 调用接口
//        UserApiClient apiClient = new UserApiClient(accessKey, secretKey);
//        Gson gson = new Gson();
////        com.mcx.mcxapiclientsdk.model.User user1 = new com.mcx.mcxapiclientsdk.model.User();
////        user1.setUsername(requestParams);
////        com.mcx.mcxapiclientsdk.model.User user = gson.fromJson(requestParams, com.mcx.mcxapiclientsdk.model.User.class);
////        String postUserNameJson = apiClient.getPostUserNameJson(user1);
////        Phone phone = new Phone();
////        phone.setNumber(requestParams);
////        String postUserNameJson = apiClient.getPhonePosition(phone);
//
//        ApiRequest interfaceRequest = new ApiRequest();
//        interfaceRequest.setId(interfaceInfo.getId());
//        interfaceRequest.setRequestParams(invokeRequest.getRequestParams());
//        interfaceRequest.setUrl(interfaceInfo.getUrl());
//        interfaceRequest.setMethod(interfaceInfo.getMethod());
//
//
//        String requestResult = apiClient.request(interfaceRequest);
//
//        // 判断是否存在
//        return ResultUtils.success(requestResult);
//    }

//    /**
//     * 分页获取列表（封装类）
//     * @param interfaceInfoQueryRequest
//     * @param request
//     * @return
//     */
//
//    @PostMapping("/list/page/vo")
//    public BaseResponse<Page<InterfaceInfoVO>> listInterfaceInfoVOByPage(@RequestBody InterfaceInfoQueryRequest interfaceInfoQueryRequest,
//            HttpServletRequest request) {
//        long current = interfaceInfoQueryRequest.getCurrent();
//        long size = interfaceInfoQueryRequest.getPageSize();
//        // 限制爬虫
//        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
//        Page<ApiInfo> interfaceInfoPage = apiInfoService.page(new Page<>(current, size),
//                apiInfoService.getQueryWrapper(interfaceInfoQueryRequest));
//        return ResultUtils.success(apiInfoService.getInterfaceInfoVOPage(interfaceInfoPage, request));
//    }
//
//
//
//    /**
//     * 分页获取当前用户创建的资源列表
//     * @param interfaceInfoQueryRequest
//     * @param request
//     * @return
//     */
//
//    @PostMapping("/my/list/page/vo")
//    public BaseResponse<Page<InterfaceInfoVO>> listMyInterfaceInfoVOByPage(@RequestBody InterfaceInfoQueryRequest interfaceInfoQueryRequest,
//            HttpServletRequest request) {
//        if (interfaceInfoQueryRequest == null) {
//            throw new BusinessException(ErrorCode.PARAMS_ERROR);
//        }
//        User loginUser = userService.getLoginUser(request);
//        interfaceInfoQueryRequest.setUserId(loginUser.getId());
//        long current = interfaceInfoQueryRequest.getCurrent();
//        long size = interfaceInfoQueryRequest.getPageSize();
//        // 限制爬虫
//        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
//        Page<ApiInfo> interfaceInfoPage = apiInfoService.page(new Page<>(current, size),
//                apiInfoService.getQueryWrapper(interfaceInfoQueryRequest));
//        return ResultUtils.success(apiInfoService.getInterfaceInfoVOPage(interfaceInfoPage, request));
//    }
//
//    // endregion
//
//
//    /**
//     * 分页搜索（从 ES 查询，封装类）
//     * @param interfaceInfoQueryRequest
//     * @param request
//     * @return
//     */
//    @PostMapping("/search/page/vo")
//    public BaseResponse<Page<InterfaceInfoVO>> searchInterfaceInfoVOByPage(@RequestBody InterfaceInfoQueryRequest interfaceInfoQueryRequest,
//            HttpServletRequest request) {
//        long size = interfaceInfoQueryRequest.getPageSize();
//        // 限制爬虫
//        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
//        Page<ApiInfo> interfaceInfoPage = apiInfoService.searchFromEs(interfaceInfoQueryRequest);
//        return ResultUtils.success(apiInfoService.getInterfaceInfoVOPage(interfaceInfoPage, request));
//    }
//
//
//    /**
//     *  编辑（用户）
//     * @param interfaceInfoEditRequest
//     * @param request
//     * @return
//     */
//    @PostMapping("/edit")
//    public BaseResponse<Boolean> editInterfaceInfo(@RequestBody InterfaceInfoEditRequest interfaceInfoEditRequest, HttpServletRequest request) {
//        if (interfaceInfoEditRequest == null || interfaceInfoEditRequest.getId() <= 0) {
//            throw new BusinessException(ErrorCode.PARAMS_ERROR);
//        }
//        ApiInfo interfaceInfo = new ApiInfo();
//        BeanUtils.copyProperties(interfaceInfoEditRequest, interfaceInfo);
//        List<String> tags = interfaceInfoEditRequest.getTags();
//        if (tags != null) {
//            interfaceInfo.setTags(JSONUtil.toJsonStr(tags));
//        }
//        // 参数校验
//        apiInfoService.validInterfaceInfo(interfaceInfo, false);
//        User loginUser = userService.getLoginUser(request);
//        long id = interfaceInfoEditRequest.getId();
//        // 判断是否存在
//        ApiInfo oldInterfaceInfo = apiInfoService.getById(id);
//        ThrowUtils.throwIf(oldInterfaceInfo == null, ErrorCode.NOT_FOUND_ERROR);
//        // 仅本人或管理员可编辑
//        if (!oldInterfaceInfo.getUserId().equals(loginUser.getId()) && !userService.isAdmin(loginUser)) {
//            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
//        }
//        boolean result = apiInfoService.updateById(interfaceInfo);
//        return ResultUtils.success(result);
//    }

}
