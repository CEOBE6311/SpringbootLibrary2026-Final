package com.library.service;

import com.library.common.BusinessException;
import com.library.common.SessionUser;
import com.library.dto.LoginRequest;
import com.library.dto.RegisterRequest;
import com.library.dto.UserDto;
import com.library.entity.User;
import com.library.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Set;

@Service
public class AuthService {

    private static final Set<String> ROLES = Set.of("管理员", "操作员", "学生", "教师");

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User login(LoginRequest request) {
        User user = userRepository.findByNameAndPassword(request.name().trim(), request.password())
                .orElseThrow(() -> new BusinessException(401, 2001, "用户名或密码错误"));
        user.setLoginTime(LocalDateTime.now().withNano(0));
        return userRepository.save(user);
    }

    public SessionUser toSession(User user) {
        return new SessionUser(user.getId(), user.getName(), user.getRole());
    }

    @Transactional
    public UserDto register(RegisterRequest request) {
        String name = required(request.name(), "姓名", 2, 20);
        String password = required(request.password(), "密码", 6, 32);
        String phone = phone(request.phone());
        String major = required(request.major(), "专业", 1, 50);
        String role = request.role() == null ? "" : request.role().trim();
        if (!ROLES.contains(role)) {
            throw new BusinessException("请选择正确的角色");
        }
        if (userRepository.existsByName(name)) {
            throw new BusinessException(409, 3002, "该用户名已被注册");
        }
        if (userRepository.existsByPhone(phone)) {
            throw new BusinessException(409, 3002, "该手机号已被注册");
        }

        User user = new User();
        user.setName(name);
        user.setPassword(password);
        user.setPhone(phone);
        user.setMajor(major);
        user.setRole(role);
        switch (role) {
            case "管理员" -> {
                if (request.permissionLevel() == null || request.permissionLevel() < 1 || request.permissionLevel() > 3) {
                    throw new BusinessException("权限等级为 1–3");
                }
                user.setPermissionLevel(request.permissionLevel());
                user.setEntryTime(parseDate(request.entryTime(), "入职时间"));
            }
            case "操作员" -> {
                user.setArea(required(request.area(), "负责区域", 1, 50));
                user.setDuty(required(request.duty(), "职务", 1, 50));
            }
            case "学生" -> {
                user.setGrade(required(request.grade(), "年级", 1, 20));
                user.setCollege(required(request.college(), "所属学院", 1, 50));
            }
            case "教师" -> {
                user.setCollege(required(request.college(), "所属学院", 1, 50));
                user.setTitle(required(request.title(), "职称", 1, 20));
            }
            default -> {
            }
        }
        return UserDto.from(userRepository.save(user));
    }

    public UserDto me(SessionUser sessionUser) {
        return UserDto.from(userRepository.findById(sessionUser.id())
                .orElseThrow(() -> new BusinessException(401, 2001, "用户不存在，请重新登录")));
    }

    private static String required(String value, String field, int min, int max) {
        String v = value == null ? "" : value.trim();
        if (v.length() < min) {
            throw new BusinessException(field + "不能为空");
        }
        if (v.length() > max) {
            throw new BusinessException(field + "不能超过 " + max + " 个字符");
        }
        return v;
    }

    private static String phone(String value) {
        String v = value == null ? "" : value.trim();
        if (!v.matches("^1[3-9]\\d{9}$")) {
            throw new BusinessException("手机号格式不正确");
        }
        return v;
    }

    private static LocalDate parseDate(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(field + "不能为空");
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            throw new BusinessException(field + "格式应为 yyyy-MM-dd");
        }
    }
}
