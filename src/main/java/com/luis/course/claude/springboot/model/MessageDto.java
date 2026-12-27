package com.luis.course.claude.springboot.model;

import java.time.LocalDateTime;

public record MessageDto(String message, UserDto user, LocalDateTime timestamp) {
}
