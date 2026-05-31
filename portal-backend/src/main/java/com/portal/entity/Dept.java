package com.portal.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 部门/组织实体
 */
@Data
@TableName("sys_dept")
public class Dept {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 上级部门ID */
    private Long parentId;

    /** 部门名称 */
    private String name;

    /** 负责人 */
    private String leader;

    /** 排序 */
    private Integer sort;

    /** 状态 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
