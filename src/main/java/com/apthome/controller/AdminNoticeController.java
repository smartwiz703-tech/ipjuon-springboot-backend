package com.apthome.controller;

import com.apthome.entity.Notice;
import com.apthome.exception.CustomException;
import com.apthome.mapper.NoticeMapper;
import com.apthome.service.NoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/notices")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','SITE_MANAGER','DEVELOPER','CS_CENTER')")
@RequiredArgsConstructor
public class AdminNoticeController {

    private final NoticeMapper noticeMapper;
    private final NoticeService noticeService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getNotices(
            @RequestParam String siteId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(noticeMapper.selectAllBySiteId(siteId, page * size, size)
                .stream().map(this::toMap).collect(Collectors.toList()));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createNotice(
            @AuthenticationPrincipal String userId,
            @RequestBody Map<String, Object> req) {
        Notice notice = noticeService.create(
                (String) req.get("siteId"), userId,
                (String) req.get("title"), (String) req.get("content"),
                (String) req.get("type"),
                Boolean.TRUE.equals(req.get("isPinned")),
                Boolean.TRUE.equals(req.get("isPublished")),
                (String) req.get("imageUrl"));
        return ResponseEntity.ok(toMap(notice));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateNotice(
            @PathVariable String id, @RequestBody Map<String, Object> req) {
        Notice notice = noticeMapper.selectById(id)
                .orElseThrow(() -> CustomException.notFound("공지사항을 찾을 수 없습니다."));
        if (req.containsKey("title"))       notice.setTitle((String) req.get("title"));
        if (req.containsKey("content"))     notice.setContent((String) req.get("content"));
        if (req.containsKey("type"))        notice.setType((String) req.get("type"));
        if (req.containsKey("isPinned"))    notice.setPinned(Boolean.TRUE.equals(req.get("isPinned")));
        if (req.containsKey("isPublished")) notice.setPublished(Boolean.TRUE.equals(req.get("isPublished")));
        if (req.containsKey("imageUrl"))    notice.setImageUrl((String) req.get("imageUrl"));
        noticeMapper.update(notice);
        return ResponseEntity.ok(toMap(notice));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SITE_MANAGER')")
    public ResponseEntity<Map<String, String>> deleteNotice(@PathVariable String id) {
        noticeMapper.selectById(id).orElseThrow(() -> CustomException.notFound("공지사항을 찾을 수 없습니다."));
        noticeMapper.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "삭제되었습니다."));
    }

    private Map<String, Object> toMap(Notice n) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", n.getId()); m.put("title", n.getTitle());
        m.put("type", n.getType()); m.put("isPinned", n.isPinned());
        m.put("isPublished", n.isPublished()); m.put("imageUrl", n.getImageUrl());
        m.put("publishedAt", n.getPublishedAt()); m.put("createdAt", n.getCreatedAt());
        return m;
    }
}
