package cc.flyflow.common.dto.flow;

import lombok.Data;

import java.io.Serializable;

@Data
public class Refuse  implements Serializable {
    private static final long serialVersionUID = 1L;

    private String handler;
    private String nodeId;
    /**
     * true表示从驳回节点直接跳转回当前节点 否则依次处理
     */
    private Boolean jumpBack;


}
