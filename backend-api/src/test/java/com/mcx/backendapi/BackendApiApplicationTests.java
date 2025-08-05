package com.mcx.backendapi;

import com.mcx.backendapi.utils.ApiUtils;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

//@SpringBootTest
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BackendApiApplicationTests {

    @Test
    void contextLoads() {
        Map<String, String> map = ApiUtils.RSAKeyGen();

        System.out.println("PublicKey:" + map.get("PublicKey"));
        System.out.println("PrivateKey:" + map.get("PrivateKey"));
    }

}
