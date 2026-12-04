package com.fruitvendor.dto;

// Sent after login/register. Notice: there is NO password field here.
public record AuthResponse(String token, String name, String email) {}
