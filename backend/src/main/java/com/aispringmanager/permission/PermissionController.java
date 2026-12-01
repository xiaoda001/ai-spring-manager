package com.aispringmanager.permission;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/permissions")
public class PermissionController {

    private final PermissionService permissionService;

    public PermissionController(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    @GetMapping
    @PreAuthorize("@permissionAuthorization.has(authentication, 'permissions:view')")
    public List<PermissionResponse> findAll() { return permissionService.findAll(); }

    @PostMapping
    @PreAuthorize("@permissionAuthorization.has(authentication, 'permissions:create')")
    @ResponseStatus(HttpStatus.CREATED)
    public PermissionResponse create(@Valid @RequestBody PermissionRequest request) {
        return permissionService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@permissionAuthorization.has(authentication, 'permissions:update')")
    public PermissionResponse update(@PathVariable long id, @Valid @RequestBody PermissionRequest request) {
        return permissionService.update(id, request);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("@permissionAuthorization.has(authentication, 'permissions:status')")
    public PermissionResponse toggleStatus(@PathVariable long id) {
        return permissionService.toggleStatus(id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@permissionAuthorization.has(authentication, 'permissions:delete')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) { permissionService.delete(id); }
}
