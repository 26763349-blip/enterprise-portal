package com.portal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.portal.entity.Notice;
import com.portal.entity.NoticeRead;
import com.portal.mapper.NoticeMapper;
import com.portal.mapper.NoticeReadMapper;
import com.portal.service.NoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NoticeServiceImpl implements NoticeService {

    private final NoticeMapper noticeMapper;
    private final NoticeReadMapper noticeReadMapper;

    @Override
    public Map<String, Object> list(String type, Integer page, Integer size) {
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notice::getStatus, "published");
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Notice::getType, type);
        }
        wrapper.orderByDesc(Notice::getTop)
               .orderByDesc(Notice::getCreateTime);

        Page<Notice> pageResult = noticeMapper.selectPage(new Page<>(page, size), wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("list", pageResult.getRecords());
        data.put("total", pageResult.getTotal());
        data.put("page", pageResult.getCurrent());
        data.put("size", pageResult.getSize());
        return data;
    }

    @Override
    public Map<String, Object> getById(Long id, Long userId) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) return null;

        // 检查是否已读
        long readCount = noticeReadMapper.selectCount(
            new LambdaQueryWrapper<NoticeRead>()
                .eq(NoticeRead::getNoticeId, id)
                .eq(NoticeRead::getUserId, userId)
        );
        boolean isRead = readCount > 0;

        Map<String, Object> data = new HashMap<>();
        data.put("id", notice.getId());
        data.put("title", notice.getTitle());
        data.put("content", notice.getContent());
        data.put("type", notice.getType());
        data.put("top", notice.getTop());
        data.put("scope", notice.getScope());
        data.put("createTime", notice.getCreateTime());
        data.put("isRead", isRead);
        return data;
    }

    @Override
    public boolean markRead(Long noticeId, Long userId) {
        try {
            NoticeRead read = new NoticeRead();
            read.setNoticeId(noticeId);
            read.setUserId(userId);
            read.setReadTime(LocalDateTime.now());
            noticeReadMapper.insert(read);
            return true;
        } catch (Exception e) {
            return false; // 已读记录已存在（唯一约束）
        }
    }

    @Override
    public Map<String, Object> statistics(Long userId) {
        long total = noticeMapper.selectCount(
            new LambdaQueryWrapper<Notice>().eq(Notice::getStatus, "published")
        );
        long readCount = noticeReadMapper.selectCount(
            new LambdaQueryWrapper<NoticeRead>().eq(NoticeRead::getUserId, userId)
        );
        long unread = total - readCount;

        Map<String, Object> stats = new HashMap<>();
        stats.put("total", total);
        stats.put("read", readCount);
        stats.put("unread", Math.max(unread, 0));
        return stats;
    }
}
