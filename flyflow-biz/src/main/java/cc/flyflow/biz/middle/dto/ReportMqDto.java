package cc.flyflow.biz.middle.dto;

import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import lombok.Data;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Data
public class ReportMqDto {
    //创建表
    public static final int CREATE = 1;
    //修改表
    public static final int UPDATE = 2;
    //保存数据
    public static final int SAVE_DATA = 3;
    //修改数据
    public static final int EDIT_DATA = 4;


    private List<FormItemVO> formItemVOList;

    private String name;

    private String uniqueId;

    private Integer operType;

    private ProcessInstanceRecord processInstanceRecord;

    private Map<String, Object> paramMap;

    private String flowId;
    private String processInstanceId;
    private Integer status;
    private Integer result;
    private Date finishTime;
    private String userId;


}
