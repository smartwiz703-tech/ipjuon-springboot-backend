package com.apthome.controller;

import com.apthome.entity.Notice;
import com.apthome.exception.CustomException;
import com.apthome.mapper.NoticeMapper;
import com.apthome.service.NoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notices")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeMapper noticeMapper;
    private final NoticeService noticeService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getNotices(
            @RequestParam String siteId,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(noticeMapper.selectPublished(siteId, type, page * size, size)
                .stream().map(this::toMap).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getNotice(@PathVariable String id) {
        Notice notice = noticeMapper.selectById(id)
                .orElseThrow(() -> CustomException.notFound("공지사항을 찾을 수 없습니다."));
        return ResponseEntity.ok(toMap(notice));
    }

    @PostMapping("/{id}/read")
    public ResponseEntity<Map<String, String>> markRead(
            @PathVariable String id,
            @AuthenticationPrincipal String residentId) {
        noticeService.markRead(id, residentId);
        return ResponseEntity.ok(Map.of("message", "읽음 처리 완료"));
    }

    private Map<String, Object> toMap(Notice n) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", n.getId()); m.put("title", n.getTitle());
        m.put("content", n.getContent()); m.put("type", n.getType());
        m.put("isPinned", n.isPinned()); m.put("imageUrl", n.getImageUrl());
        m.put("publishedAt", n.getPublishedAt()); m.put("createdAt", n.getCreatedAt());
        return m;
    }
}
