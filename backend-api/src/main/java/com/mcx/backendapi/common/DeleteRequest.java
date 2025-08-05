package com.mcx.backendapi.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 删除请求
 *
 * @author 观止study
 * @from https://blog.csdn.net/m0_66570338/article/details/132145086
 */
@Data
public class DeleteRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    private static final long serialVersionUID = 1L;
}