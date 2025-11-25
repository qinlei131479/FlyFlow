package cc.flyflow.plugins.mq.dto;

import cc.flyflow.inner.api.dto.mq.SendDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @className: MqSendDto
 * @author: xiaoge
 * @date: 2025/11/21 21:09
 * @Version: 1.0
 * @description:
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class MqSendDto<T> extends SendDto<T> {

    private String messageId;
}
