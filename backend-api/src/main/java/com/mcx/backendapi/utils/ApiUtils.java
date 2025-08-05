package com.mcx.backendapi.utils;

import cn.hutool.core.lang.UUID;
import cn.hutool.crypto.asymmetric.RSA;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

public class ApiUtils {
    public static String generateAppId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    public static String generateAppKey() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public static Map<String, String> RSAKeyGen() {
        // 创建 RSA 对象，生成新的密钥对
        RSA rsa = new RSA();

        // 获取公钥（Base64 编码）
        String publicKey = rsa.getPublicKeyBase64();
        // 获取私钥（Base64 编码）
        String privateKey = rsa.getPrivateKeyBase64();

        System.out.println("Public Key:\n" + publicKey);
        System.out.println("Private Key:\n" + privateKey);
        HashMap<String, String> map = new HashMap<>();
        map.put("PublicKey", publicKey);
        map.put("PrivateKey", privateKey);

        return map;
    }

}
