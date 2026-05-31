package com.portal.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 新闻/通知实体
 */
@Data
@TableName("portal_notice")
public class Notice {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 标题 */
    private String title;

    /** 内容 */
    private String content;

    /** 类型：announcement-公告 news-新闻 system-系统消息 */
    private String type;

    /** 发布人ID */
    private Long authorId;

    /** 是否置顶 */
    private Boolean top;

    /** 状态：draft-草稿 published-已发布 */
    private String status;

    /** 目标范围：all-全员 dept-指定部门 */
    private String scope;

    /** 目标部门ID（逗号分隔，scope=dept 时有效） */
    private String scopeDeptIds;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
