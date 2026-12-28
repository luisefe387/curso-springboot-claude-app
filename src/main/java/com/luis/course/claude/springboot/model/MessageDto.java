package com.luis.course.claude.springboot.model;

import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;

public record MessageDto(String message, UserDto user, LocalDateTime timestamp) {

    @Override
    public String toString() {
        return JsonMapper.shared().writeValueAsString(this);
    }
}
