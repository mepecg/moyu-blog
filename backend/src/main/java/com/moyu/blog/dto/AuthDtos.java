package com.moyu.blog.dto;

import com.moyu.blog.domain.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank(message = "用户名不能为空")
            @Size(min = 3, max = 20, message = "用户名长度需为 3-20 个字符")
            @Pattern(regexp = "^[A-Za-z0-9_]+$", message = "用户名只能包含字母、数字和下划线")
            String username,
            @NotBlank(message = "邮箱不能为空")
            @Email(message = "邮箱格式不正确")
            @Size(max = 120, message = "邮箱过长")
            String email,
            @NotBlank(message = "密码不能为空")
            @Size(min = 8, max = 72, message = "密码长度需为 8-72 个字符")
            String password,
            @Size(max = 50, message = "昵称最多 50 个字符")
            String displayName
    ) {
    }

    public record LoginRequest(
            @NotBlank(message = "用户名或邮箱不能为空") String login,
            @NotBlank(message = "密码不能为空") String password
    ) {
    }

    public record ProfileRequest(
            @NotBlank(message = "昵称不能为空") @Size(max = 50, message = "昵称最多 50 个字符") String displayName,
            @Size(max = 300, message = "个人简介最多 300 个字符") String bio
    ) {
    }

    public record UserDto(Long id, String username, String email, String displayName, String bio,
                          Role role, Instant createdAt) {
    }

    public record AuthResponse(String token, UserDto user) {
    }
}
