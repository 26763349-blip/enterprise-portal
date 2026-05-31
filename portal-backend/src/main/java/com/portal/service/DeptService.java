package com.portal.service;

import com.portal.entity.Dept;
import java.util.List;

public interface DeptService {
    /** 获取所有部门（树形） */
    List<Dept> getDeptTree();
    /** 根据ID获取部门 */
    Dept getById(Long id);
    /** 新增部门 */
    void add(Dept dept);
    /** 修改部门 */
    void update(Dept dept);
    /** 删除部门 */
    void delete(Long id);
}
