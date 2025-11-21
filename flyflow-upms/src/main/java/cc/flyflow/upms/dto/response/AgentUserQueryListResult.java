package cc.flyflow.upms.dto.response;

import cc.flyflow.outer.api.dto.form.NodeUser;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 代理用户查询列表返回值
 *
 * @className: AgentUserQueryListParam
 * @author: xiaoge
 * @date: 2025/7/18 20:27
 * @Version: 1.0
 * @description:
 */
@Data
public class AgentUserQueryListResult {
    /**
     * 状态
     */
    private Integer status;
    /**
     * 被代理人id
     */
    private String userId;
    /**
     * 被代理人姓名
     */
    private String userName;
    /**
     * 代理用户id
     */
    private String targetUserId;
    /**
     * 代理用户姓名
     */
    private String targetUserName;
    /**
     * 代理开始时间
     */
    private Date startDate;
    /**
     * 代理结束时间
     */
    private Date endDate;
    /**
     * 唯一id
     */
    private String id;

    /**
     * 被代理人完整参数
     */
    private List<NodeUser> userContent;


    /**
     * 代理人完整参数
     */
    private List<NodeUser> targetUserContent;

    /**
     * 代理时间
     */
    private List<String> dateRange;

}
