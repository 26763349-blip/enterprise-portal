package com.portal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.portal.entity.Todo;
import com.portal.mapper.TodoMapper;
import com.portal.service.TodoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TodoServiceImpl implements TodoService {

    private final TodoMapper todoMapper;

    @Override
    public Map<String, Object> list(Long handlerId, String source, String status, Integer page, Integer size) {
        LambdaQueryWrapper<Todo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Todo::getHandlerId, handlerId);
        if (source != null && !source.isEmpty()) {
            wrapper.eq(Todo::getSource, source);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Todo::getStatus, status);
        }
        wrapper.orderByDesc(Todo::getPriority)
               .orderByDesc(Todo::getCreateTime);

        Page<Todo> pageResult = todoMapper.selectPage(new Page<>(page, size), wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("list", pageResult.getRecords());
        data.put("total", pageResult.getTotal());
        data.put("page", pageResult.getCurrent());
        data.put("size", pageResult.getSize());
        return data;
    }

    @Override
    public Todo getById(Long id) {
        return todoMapper.selectById(id);
    }

    @Override
    public boolean handle(Long id, String action, Long handlerId) {
        Todo todo = todoMapper.selectById(id);
        if (todo == null || !todo.getHandlerId().equals(handlerId)) {
            return false;
        }
        todo.setStatus(action); // "done" or "cancelled"
        todoMapper.updateById(todo);
        return true;
    }

    @Override
    public Map<String, Object> statistics(Long handlerId) {
        long pending = todoMapper.selectCount(
            new LambdaQueryWrapper<Todo>().eq(Todo::getHandlerId, handlerId).eq(Todo::getStatus, "pending")
        );
        long done = todoMapper.selectCount(
            new LambdaQueryWrapper<Todo>().eq(Todo::getHandlerId, handlerId).eq(Todo::getStatus, "done")
        );
        long cancelled = todoMapper.selectCount(
            new LambdaQueryWrapper<Todo>().eq(Todo::getHandlerId, handlerId).eq(Todo::getStatus, "cancelled")
        );

        Map<String, Object> stats = new HashMap<>();
        stats.put("pending", pending);
        stats.put("done", done);
        stats.put("cancelled", cancelled);
        stats.put("total", pending + done + cancelled);
        return stats;
    }
}
