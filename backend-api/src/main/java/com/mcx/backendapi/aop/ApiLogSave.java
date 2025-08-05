package com.mcx.backendapi.aop;


import com.mcx.backendapi.model.entity.ApiLog;
import com.mcx.backendapi.service.ApiLogService;
import com.mcx.backendapi.utils.ApiLogContextHolder;
import com.mcx.backendserviceclient.ApiFeignClient;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

@Aspect
@Component
public class ApiLogSave {

    @Resource
    private ApiLogService apiLogService;

    @Resource
    private ApiFeignClient apiFeignClient;

    @Pointcut("@annotation(com.mcx.backendapi.annotation.ApiLogRecord)")
    public void apiLogPointCut() {}

    @AfterReturning(pointcut = "apiLogPointCut()", returning = "result")
    public void logSuccess(JoinPoint joinPoint, Object result) {
        saveLog(joinPoint, result, null);
    }

    @AfterThrowing(pointcut = "apiLogPointCut()", throwing = "ex")
    public void logError(JoinPoint joinPoint, Throwable ex) {
        saveLog(joinPoint, null, ex);
    }

    private void saveLog(JoinPoint joinPoint, Object result, Throwable ex) {
        try {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();

            ApiLog apiLog = new ApiLog();

            // 提取请求头
            String appId = request.getHeader("appId");
            apiLog.setAppId(appId);
            String appKeyById = apiFeignClient.getAppKeyById(appId);
            apiLog.setAppKey(appKeyById);
            apiLog.setUrl(request.getRequestURI());
            apiLog.setRequestParams(ApiLogContextHolder.getDecryptedParam());

            // 提取解密后的参数（如果你希望记录解密参数，需要提前放入 ThreadLocal）
//            apiLog.setRequestParams(ApiLogContextHolder.getDecryptedParam());  // 自定义 ThreadLocal 工具类

            // 响应内容
            String responseStr = (result != null) ? result.toString() : ex.getMessage();
            apiLog.setResponseParams(responseStr);

            apiLog.setStatusCode(ex == null ? 200 : 500);
            apiLog.setTimestamp(LocalDateTime.now());

            apiLogService.save(apiLog);
        } catch (Exception e) {
            e.printStackTrace();
        }finally {
            ApiLogContextHolder.clear();
        }
    }

}
