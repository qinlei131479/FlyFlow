package cc.flyflow.plugins.flowable.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: xiaoge
 * @description
 * @date 2023-09-01 11:24
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskCommentDto {

    /**
     * 内容字段，用于存储内容信息
     */
    private String content;

    /**
     * 标题字段，用于存储标题信息
     */
    private String title;

    /**
     * 用户ID字段，用于存储用户标识
     */
    private String userId;

    /**
     * 系统标识字段，用于标识是否为系统数据
     */
    private Boolean sys;


}
