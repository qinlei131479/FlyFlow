package cc.flyflow.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 消息类型枚举
 */
@Getter
@AllArgsConstructor
public enum MessageTypeEnum implements IBaseEnum<String>{

    TODO_TASK("TodoTask","待办任务"),
    COPY_TASK("CopyTask","抄送"),
    URGE_TASK("UrgeTask","催办任务"),
    EXPIRED_TASK("ExpiredTask","超时提醒任务"),
    PROCESS_END_ALERT_STARTER("ProcessEndAlertStarter","流程结束提醒发起人"),
    ;





    private String value;

    private String label;


}
