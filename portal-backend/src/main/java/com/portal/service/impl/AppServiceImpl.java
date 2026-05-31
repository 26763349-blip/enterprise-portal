package com.portal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.portal.entity.App;
import com.portal.mapper.AppMapper;
import com.portal.service.AppService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppServiceImpl implements AppService {

    private final AppMapper appMapper;

    @Override
    public List<App> list(String category) {
        LambdaQueryWrapper<App> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(App::getStatus, 1);
        if (category != null && !category.isEmpty()) {
            wrapper.eq(App::getCategory, category);
        }
        wrapper.orderByAsc(App::getSort);
        return appMapper.selectList(wrapper);
    }

    @Override
    public List<String> listCategories() {
        LambdaQueryWrapper<App> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(App::getStatus, 1).select(App::getCategory).groupBy(App::getCategory);
        return appMapper.selectList(wrapper).stream()
                .map(App::getCategory)
                .distinct()
                .collect(Collectors.toList());
    }
}
