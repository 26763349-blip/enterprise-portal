package com.portal.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 权限/菜单实体
 */
@Data
@TableName("sys_permission")
public class Permission {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 父权限ID */
    private Long parentId;

    /** 权限标识（如 user:create） */
    private String code;

    /** 菜单/权限名称 */
    private String name;

    /** 类型：menu-菜单 button-按钮 api-接口 */
    private String type;

    /** 路由路径 */
    private String path;

    /** 图标 */
    private String icon;

    /** 排序 */
    private Integer sort;

    /** 状态 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
