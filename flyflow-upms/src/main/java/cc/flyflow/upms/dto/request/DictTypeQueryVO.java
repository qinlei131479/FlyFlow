package cc.flyflow.upms.dto.request;

import cc.flyflow.outer.api.dto.PageQueryDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author huiju
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DictTypeQueryVO extends PageQueryDto {


    private String keywords;


    private String dataType;

}
