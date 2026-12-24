package com.moyu.blog.service;

import com.moyu.blog.domain.Role;
import com.moyu.blog.domain.User;
import com.moyu.blog.dto.AuthDtos.AuthResponse;
import com.moyu.blog.dto.AuthDtos.LoginRequest;
import com.moyu.blog.dto.AuthDtos.ProfileRequest;
import com.moyu.blog.dto.AuthDtos.RegisterRequest;
import com.moyu.blog.dto.AuthDtos.UserDto;
import com.moyu.blog.exception.ApiException;
import com.moyu.blog.repository.UserRepository;
import com.moyu.blog.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String username = request.username().trim();
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new ApiException(HttpStatus.CONFLICT, "该用户名已被使用");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "该邮箱已被注册");
        }
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        String displayName = request.displayName() == null ? "" : request.displayName().trim();
        user.setDisplayName(displayName.isBlank() ? username : displayName);
        user.setRole(Role.USER);
        user.setEnabled(true);
        userRepository.save(user);
        return new AuthResponse(jwtService.generateToken(user), toDto(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String login = request.login().trim();
        User user = userRepository.findByUsernameIgnoreCaseOrEmailIgnoreCase(login, login.toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "用户名/邮箱或密码错误"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "用户名/邮箱或密码错误");
        }
        if (!user.isEnabled()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "账号已被停用，请联系管理员");
        }
        return new AuthResponse(jwtService.generateToken(user), toDto(user));
    }

    @Transactional
    public UserDto updateProfile(User user, ProfileRequest request) {
        User managed = userRepository.findById(user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "用户不存在"));
        managed.setDisplayName(request.displayName().trim());
        managed.setBio(request.bio() == null ? null : request.bio().trim());
        return toDto(managed);
    }

    public static UserDto toDto(User user) {
        return new UserDto(user.getId(), user.getUsername(), user.getEmail(), user.getDisplayName(),
                user.getBio(), user.getRole(), user.getCreatedAt());
    }
}
