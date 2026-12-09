package com.ajaxjs.iam.common.model;

import lombok.Data;

@Data
public class SimpleUser {
    private Long id;

    private String name;

    private Integer tenantId;
}
