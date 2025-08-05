package com.mcx.backendapi.model.enums;

/**
 * 用户角色枚举
 */
public enum ApiInfoStatusEnum {

    ONLINE("发布", 1),
    OFFLINE("下线", 0);

    private final String text;

    private final Integer value;

    ApiInfoStatusEnum(String text, Integer value) {
        this.text = text;
        this.value = value;
    }


    public Integer getValue() {
        return value;
    }

    public String getText() {
        return text;
    }
}
