package cc.flyflow.outer.api.dto;

import cc.flyflow.outer.api.dto.form.UploadValue;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class SimpleApproveDescDto {

    private Date date;

    private String message;
//    private String msgId;
    private String userId;
    private String tenantId;
    private String type;
    private Boolean sys;


    private List<UploadValue> approveFileList;
    //签字图片
    private List<String> signUrlList;
    //签署的合同url
    private List<String> contractUrlList;
    private List<UploadValue> approveImageList;

}
