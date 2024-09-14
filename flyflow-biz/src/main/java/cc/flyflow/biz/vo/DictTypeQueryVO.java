package cc.flyflow.biz.vo;

import cc.flyflow.common.dto.PageQueryDto;
import lombok.Data;

@Data
public class DictTypeQueryVO extends PageQueryDto {


    private String keywords;


    private String dataType;

}
