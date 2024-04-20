/*
 * Copyright (c) 2021.
 */

package com.nms.nailssystem.configuration.jwt.auth;

public class AuthenticationResponse {

    private final String username;
    private final String username111 = "asdfasdfd";
    private final String token;

    public AuthenticationResponse(String userName, String token) {
        this.username = userName;
        this.token = token;
    }

    public String getToken() {
        return token;
    }

    public String getUsername() {
        return username;
    }
}
