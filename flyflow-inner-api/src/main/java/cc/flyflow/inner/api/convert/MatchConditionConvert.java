package cc.flyflow.inner.api.convert;

import cc.flyflow.inner.api.dto.node.EmptyNode;
import cc.flyflow.outer.api.dto.flow.MatchCondition;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/10/15 9:11
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MatchConditionConvert {



    MatchCondition toFromEmptyNode(EmptyNode emptyNode);


}
