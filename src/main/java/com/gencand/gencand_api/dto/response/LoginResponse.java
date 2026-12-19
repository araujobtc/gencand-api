package com.gencand.gencand_api.dto.response;

public record LoginResponse(String accessToken, String tokenType, long expiresIn, String nome) {}
