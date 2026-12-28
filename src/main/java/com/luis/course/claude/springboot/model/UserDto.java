package com.luis.course.claude.springboot.model;

import tools.jackson.databind.json.JsonMapper;

public record UserDto(String name, String lastname, String email) {

    @Override
    public String toString() {
        return JsonMapper.shared().writeValueAsString(this);
    }
}
