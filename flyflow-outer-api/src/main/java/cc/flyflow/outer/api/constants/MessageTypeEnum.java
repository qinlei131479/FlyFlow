package cc.flyflow.outer.api.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 消息类型枚举
 */
@Getter
@AllArgsConstructor
public enum MessageTypeEnum implements IBaseEnum<String> {

    TODO_TASK("TodoTask", "待办"),
    COPY_TASK("CopyTask", "抄送"),
    URGE_TASK("UrgeTask", "催办"),
    EXPIRED_TASK("ExpiredTask", "超时提醒"),
    PROCESS_END_ALERT_STARTER("ProcessEndAlertStarter", "流程结束"),
    PROCESS_COMMENT("ProcessComment", "流程评论"),
    ;


    private String value;

    private String label;


}
