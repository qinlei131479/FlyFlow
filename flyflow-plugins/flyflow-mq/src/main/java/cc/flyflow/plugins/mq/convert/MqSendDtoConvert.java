package cc.flyflow.plugins.mq.convert;

import cc.flyflow.inner.api.dto.mq.SendDto;
import cc.flyflow.plugins.mq.dto.MqSendDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/10/15 9:11
 */
@Mapper
public interface MqSendDtoConvert {

    MqSendDtoConvert IINSTANCE = Mappers.getMapper(MqSendDtoConvert.class);

    MqSendDto sendDtoToMqSendDto(SendDto user);

}
