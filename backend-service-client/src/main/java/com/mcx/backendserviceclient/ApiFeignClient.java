package com.mcx.backendserviceclient;

import org.springframework.beans.BeanUtils;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletRequest;
import java.util.Collection;
import java.util.List;


/**
 * 用户服务
 */
@FeignClient(name = "backend-api", path = "/api/api/inner")
public interface ApiFeignClient {
    @GetMapping("/getKey")
    String getAppKeyById(@RequestParam("appId") String appId);

}
