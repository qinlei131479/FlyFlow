package cc.flyflow.biz.vo;

import lombok.Data;

import java.util.List;

@Data
public class CutImgVO {

    private Integer width;
    private Integer height;

    private List<String> pathList;

}
