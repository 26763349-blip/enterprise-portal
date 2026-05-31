package com.portal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.portal.entity.Dept;
import com.portal.mapper.DeptMapper;
import com.portal.mapper.UserMapper;
import com.portal.service.DeptService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeptServiceImpl implements DeptService {

    private final DeptMapper deptMapper;
    private final UserMapper userMapper;

    @Override
    public List<Dept> getDeptTree() {
        return deptMapper.selectList(
            new LambdaQueryWrapper<Dept>().orderByAsc(Dept::getSort, Dept::getId)
        );
    }

    @Override
    public Dept getById(Long id) {
        return deptMapper.selectById(id);
    }

    @Override
    public void add(Dept dept) {
        if (dept.getParentId() == null) dept.setParentId(0L);
        if (dept.getStatus() == null) dept.setStatus(1);
        if (dept.getSort() == null) dept.setSort(0);
        deptMapper.insert(dept);
    }

    @Override
    public void update(Dept dept) {
        deptMapper.updateById(dept);
    }

    @Override
    public void delete(Long id) {
        // 检查是否有子部门
        Long childCount = deptMapper.selectCount(
            new LambdaQueryWrapper<Dept>().eq(Dept::getParentId, id)
        );
        if (childCount != null && childCount > 0) {
            throw new RuntimeException("该部门下有子部门，无法删除");
        }
        // 检查是否有用户
        Long userCount = userMapper.selectCount(
            new LambdaQueryWrapper<com.portal.entity.User>().eq(com.portal.entity.User::getDeptId, id)
        );
        if (userCount != null && userCount > 0) {
            throw new RuntimeException("该部门下有用户，无法删除");
        }
        deptMapper.deleteById(id);
    }
}
