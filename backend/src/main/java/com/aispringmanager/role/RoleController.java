package com.aispringmanager.role;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/roles")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @GetMapping
    @PreAuthorize("@permissionAuthorization.has(authentication, 'roles:view')")
    public List<RoleResponse> findAll() { return roleService.findAll(); }

    @GetMapping("/assignable-permissions")
    @PreAuthorize("@permissionAuthorization.has(authentication, 'roles:assign-permissions')")
    public List<RolePermissionOptionResponse> findAssignablePermissions() {
        return roleService.findPermissionOptions();
    }

    @PostMapping
    @PreAuthorize("@permissionAuthorization.has(authentication, 'roles:create')")
    @ResponseStatus(HttpStatus.CREATED)
    public RoleResponse create(@Valid @RequestBody RoleRequest request, Authentication authentication) {
        return roleService.create(request, authentication);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@permissionAuthorization.has(authentication, 'roles:update')")
    public RoleResponse update(@PathVariable long id, @Valid @RequestBody RoleRequest request,
            Authentication authentication) {
        return roleService.update(id, request, authentication);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("@permissionAuthorization.has(authentication, 'roles:status')")
    public RoleResponse toggleStatus(@PathVariable long id) {
        return roleService.toggleStatus(id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@permissionAuthorization.has(authentication, 'roles:delete')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        roleService.delete(id);
    }
}
