package com.aispringmanager.user;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @PreAuthorize("@permissionAuthorization.has(authentication, 'users:view')")
    public List<UserResponse> findAll() {
        return userService.findAll();
    }

    @GetMapping("/assignable-roles")
    @PreAuthorize("@permissionAuthorization.has(authentication, 'users:assign-roles')")
    public List<UserRoleOptionResponse> findAssignableRoles() {
        return userService.findEnabledRoleOptions();
    }

    // @Valid 会检查请求 DTO 上的注解；创建成功时用 HTTP 201 表示新资源已生成。
    @PostMapping
    @PreAuthorize("@permissionAuthorization.has(authentication, 'users:create') && @permissionAuthorization.has(authentication, 'users:assign-roles')")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody UserCreateRequest request) {
        return userService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@permissionAuthorization.has(authentication, 'users:update')")
    public UserResponse update(@PathVariable long id, @Valid @RequestBody UserRequest request,
            Authentication authentication) {
        return userService.update(id, request, authentication);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("@permissionAuthorization.has(authentication, 'users:status')")
    public UserResponse updateStatus(@PathVariable long id, @Valid @RequestBody UserStatusRequest request) {
        return userService.updateStatus(id, request.enabled());
    }

    // 需要独立的删除权限，避免拥有用户查看权限的账号直接删除用户。
    @DeleteMapping("/{id}")
    @PreAuthorize("@permissionAuthorization.has(authentication, 'users:delete')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        userService.delete(id);
    }
}
