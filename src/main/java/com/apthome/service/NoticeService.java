package com.apthome.service;

import com.apthome.entity.Notice;
import com.apthome.exception.CustomException;
import com.apthome.mapper.NoticeMapper;
import com.apthome.mapper.NoticeReadMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NoticeService {

    private final NoticeMapper noticeMapper;
    private final NoticeReadMapper noticeReadMapper;

    public Notice create(String siteId, String authorId, String title, String content,
                         String type, boolean isPinned, boolean isPublished, String imageUrl) {
        Notice notice = Notice.builder()
                .id(UUID.randomUUID().toString())
                .siteId(siteId)
                .authorId(authorId)
                .title(title)
                .content(content)
                .type(type)
                .isPinned(isPinned)
                .isPublished(isPublished)
                .imageUrl(imageUrl)
                .publishedAt(isPublished ? LocalDateTime.now() : null)
                .build();
        noticeMapper.insert(notice);
        return notice;
    }

    @Transactional
    public void markRead(String noticeId, String residentId) {
        noticeMapper.selectById(noticeId)
                .orElseThrow(() -> CustomException.notFound("공지사항을 찾을 수 없습니다."));
        noticeReadMapper.insertRead(noticeId, residentId);
    }
}
