package com.library.service;

import com.library.common.BusinessException;
import com.library.common.PageResult;
import com.library.dto.UserDto;
import com.library.entity.User;
import com.library.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public PageResult<UserDto> page(String keyword, String role, String major, int page, int size) {
        int safePage = Math.max(1, page);
        int safeSize = Math.min(100, Math.max(1, size));
        Specification<User> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (keyword != null && !keyword.isBlank()) {
                String like = "%" + keyword.trim() + "%";
                predicates.add(cb.or(
                        cb.like(root.get("name"), like),
                        cb.like(root.get("phone"), like),
                        cb.like(root.get("major"), like)
                ));
            }
            if (role != null && !role.isBlank()) {
                predicates.add(cb.equal(root.get("role"), role.trim()));
            }
            if (major != null && !major.isBlank()) {
                predicates.add(cb.like(root.get("major"), "%" + major.trim() + "%"));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<User> result = userRepository.findAll(spec,
                PageRequest.of(safePage - 1, safeSize, Sort.by(Sort.Direction.DESC, "createTime")));
        return PageResult.of(result, UserDto::from);
    }

    public UserDto detail(String id) {
        return UserDto.from(userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, 3001, "用户不存在")));
    }
}
