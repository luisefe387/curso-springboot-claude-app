package com.luis.course.claude.springboot.model;

import tools.jackson.databind.json.JsonMapper;

public record ProductResponseDto(String message, ProductDto product) {

    @Override
    public String toString() {
        return JsonMapper.shared().writeValueAsString(this);
    }
}
