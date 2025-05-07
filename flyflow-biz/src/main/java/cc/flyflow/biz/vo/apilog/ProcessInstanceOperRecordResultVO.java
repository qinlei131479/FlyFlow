package cc.flyflow.biz.vo.apilog;


import cc.flyflow.biz.entity.ProcessInstanceOperRecord;
import lombok.Data;

@Data
public class ProcessInstanceOperRecordResultVO extends ProcessInstanceOperRecord {
    /**
     * 用户姓名
     */
    private String userName;
    /**
     * 用户头像
     */
    private String userAvatarUrl;

    private String operTypeLabel;

}
