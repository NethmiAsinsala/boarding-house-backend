package com.bhms.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "bhms.bootstrap-owner")
public record BootstrapOwnerProperties(
        boolean enabled,
        String username,
        String password,
        String fullName
) {
}
