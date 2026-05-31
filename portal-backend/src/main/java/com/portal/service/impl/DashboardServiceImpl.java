package com.portal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.portal.entity.Todo;
import com.portal.entity.Notice;
import com.portal.mapper.TodoMapper;
import com.portal.mapper.NoticeMapper;
import com.portal.service.DashboardService;
import com.portal.service.NoticeService;
import com.portal.service.TodoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final TodoMapper todoMapper;
    private final NoticeMapper noticeMapper;
    private final TodoService todoService;
    private final NoticeService noticeService;

    @Override
    public Map<String, Object> getDashboard(Long userId) {
        // 待办统计
        Map<String, Object> todoStats = todoService.statistics(userId);

        // 通知统计
        Map<String, Object> noticeStats = noticeService.statistics(userId);

        // 最新5条待办
        LambdaQueryWrapper<Todo> todoWrapper = new LambdaQueryWrapper<>();
        todoWrapper.eq(Todo::getHandlerId, userId)
                   .eq(Todo::getStatus, "pending")
                   .orderByDesc(Todo::getPriority)
                   .orderByDesc(Todo::getCreateTime)
                   .last("LIMIT 5");
        var recentTodos = todoMapper.selectList(todoWrapper);

        // 最新5条公告
        LambdaQueryWrapper<Notice> noticeWrapper = new LambdaQueryWrapper<>();
        noticeWrapper.eq(Notice::getStatus, "published")
                     .orderByDesc(Notice::getTop)
                     .orderByDesc(Notice::getCreateTime)
                     .last("LIMIT 5");
        var recentNotices = noticeMapper.selectList(noticeWrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("todoStats", todoStats);
        data.put("noticeStats", noticeStats);
        data.put("recentTodos", recentTodos);
        data.put("recentNotices", recentNotices);
        return data;
    }
}
