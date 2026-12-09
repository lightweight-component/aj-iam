package com.ajaxjs.iam.client.filter;

import lombok.Data;

@Data
public class TokenValidDetail {
    private boolean isValid;

    private boolean isExpired;

    private long expiredTime;
}