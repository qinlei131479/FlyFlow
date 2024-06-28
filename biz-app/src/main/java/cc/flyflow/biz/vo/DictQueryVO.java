package cc.flyflow.biz.vo;

import cc.flyflow.common.dto.PageQueryDto;
import lombok.Data;

@Data
public class DictQueryVO extends PageQueryDto {


    private String keywords;
    private String typeCode;



}
