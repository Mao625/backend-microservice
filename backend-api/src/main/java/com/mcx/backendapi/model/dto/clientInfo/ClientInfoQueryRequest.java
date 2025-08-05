package com.mcx.backendapi.model.dto.clientInfo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.mcx.backendapi.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 查询请求
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ClientInfoQueryRequest extends PageRequest implements Serializable {

    /**
     *
     */
    private Long id;

    /**
     * 接入方名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 状态（0-禁用，1-启用）
     */
    @TableField(value = "status")
    private Integer status;

    /**
     *
     */
    @TableField(value = "create_time")
    private Date createTime;

    /**
     *
     */
    @TableField(value = "update_time")
    private Date updateTime;


    private static final long serialVersionUID = 6421926391886302939L;
}
