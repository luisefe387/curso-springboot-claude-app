package com.luis.course.claude.springboot.model;

import tools.jackson.databind.json.JsonMapper;

public record HeadersDto(String username, String authorization) {

    @Override
    public String toString() {
        return JsonMapper.shared().writeValueAsString(this);
    }
}
