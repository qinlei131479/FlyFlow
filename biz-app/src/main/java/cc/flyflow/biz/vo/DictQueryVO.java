package cc.flyflow.biz.vo;

import cc.flyflow.common.dto.PageDto;
import lombok.Data;

@Data
public class DictQueryVO extends PageDto {


    private String keywords;
    private String typeCode;



}
