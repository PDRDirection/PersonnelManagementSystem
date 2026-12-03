package com.example.pms.controller;

import com.example.pms.common.Result;
import com.example.pms.dto.AnnouncementDto;
import com.example.pms.entity.Announcement;
import com.example.pms.entity.SysUser;
import com.example.pms.service.AnnouncementService;
import com.example.pms.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    private final AnnouncementService announcementService;
    private final UserService userService;

    public AnnouncementController(AnnouncementService announcementService, UserService userService) {
        this.announcementService = announcementService;
        this.userService = userService;
    }

    @GetMapping
    public Result<?> page(@RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size) {
        return Result.ok(announcementService.page(page, size));
    }

    @PostMapping
    public Result<?> create(HttpServletRequest request, @Valid @RequestBody AnnouncementDto req) {
        Result<?> forbid = checkSuperAdmin(request);
        if (forbid != null) return forbid;
        Long userId = (Long) request.getAttribute("userId");
        SysUser current = userService.getById(userId);
        Announcement announcement = new Announcement();
        announcement.setTitle(req.getTitle());
        announcement.setContent(req.getContent());
        announcement.setPublisherId(userId);
        announcement.setPublisherName(current.getRealName() != null ? current.getRealName() : current.getUsername());
        return Result.ok(announcementService.create(announcement));
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(HttpServletRequest request, @PathVariable Long id) {
        Result<?> forbid = checkSuperAdmin(request);
        if (forbid != null) return forbid;
        announcementService.delete(id);
        return Result.ok(null);
    }

    private Result<?> checkSuperAdmin(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        SysUser current = userService.getById(userId);
        if (current == null || !"SUPER_ADMIN".equals(current.getRole())) {
            return new Result<>(403, "仅超级管理员可执行此操作", null);
        }
        return null;
    }
}
