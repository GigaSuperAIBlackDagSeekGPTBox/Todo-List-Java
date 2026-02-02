package com.dagai.todo_app;

public record AuthRequestDto(
    String username,
    String email,
    String password
) {}