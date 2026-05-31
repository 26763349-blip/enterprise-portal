package com.portal.service;

import com.portal.entity.Todo;
import java.util.Map;

public interface TodoService {
    Map<String, Object> list(Long handlerId, String source, String status, Integer page, Integer size);
    Todo getById(Long id);
    boolean handle(Long id, String action, Long handlerId);
    Map<String, Object> statistics(Long handlerId);
}
