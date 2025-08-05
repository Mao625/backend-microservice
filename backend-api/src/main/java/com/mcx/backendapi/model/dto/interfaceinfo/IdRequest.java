package com.mcx.backendapi.model.dto.interfaceinfo;

import lombok.Data;

import java.io.Serializable;

@Data
public class IdRequest implements Serializable {
    private Long id;
    private static final long serialVersionUID = -6703236579983894913L;
}
