package com.portal.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 待办事项实体
 */
@Data
@TableName("portal_todo")
public class Todo {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 标题 */
    private String title;

    /** 来源系统 */
    private String source;

    /** 来源业务ID */
    private String bizId;

    /** 发起人 */
    private String applicant;

    /** 处理人ID */
    private Long handlerId;

    /** 截止时间 */
    private LocalDateTime deadline;

    /** 状态：pending-待处理 done-已处理 cancelled-已取消 */
    private String status;

    /** 优先级：1-普通 2-紧急 3-特急 */
    private Integer priority;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
