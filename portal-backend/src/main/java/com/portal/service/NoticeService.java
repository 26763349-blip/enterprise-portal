package com.portal.service;

import java.util.Map;

public interface NoticeService {
    Map<String, Object> list(String type, Integer page, Integer size);
    Map<String, Object> getById(Long id, Long userId);
    boolean markRead(Long noticeId, Long userId);
    Map<String, Object> statistics(Long userId);
}
