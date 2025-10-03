package cc.flyflow.inner.api.dto.node.config;

import lombok.Data;

@Data
public class Refuse {

    private String handler;
    private String nodeId;
    /**
     * true表示从驳回节点直接跳转回当前节点 否则依次处理
     */
    private Boolean jumpBack;


}
