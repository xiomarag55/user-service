package org.userService.dto;

public record UserRegisterRequest(String email, String password,  String role) {
}
