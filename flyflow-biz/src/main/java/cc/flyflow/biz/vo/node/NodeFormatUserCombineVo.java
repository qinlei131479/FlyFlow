package cc.flyflow.biz.vo.node;

import cc.flyflow.biz.vo.ProcessFormatNodeApproveDescVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户聚合对象
 * @className: NodeFormUserCombi
 * @author: xiaoge
 * @date: 2025/11/9 21:47
 * @Version: 1.0
 * @description:
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class NodeFormatUserCombineVo {
    public NodeFormatUserCombineVo(List<NodeFormatUserVo> multiUserVoList, List<ProcessFormatNodeApproveDescVo> approveDescList) {
        this.multiUserVoList = multiUserVoList;
        this.approveDescList = approveDescList;
    }

    /**
     * 多级用户列表 现在只有一个 就是分组审批
     */
    private List<NodeFormatUserVo> multiUserVoList=new ArrayList<>();
    /**
     * 评论列表
     */

    @Schema(description = "评论列表")
    private List<ProcessFormatNodeApproveDescVo> approveDescList=new ArrayList<>();

    /**
     * 人员异常记录
     */
    private List<NodeShowVo.AssignUserExceptionRecord> assignUserExceptionRecordList=new ArrayList<>();

    /**
     * 审批节点 审批方式 会签或签扥等
     */
    private Integer approveMultipleMode;
    /**
     * 审批节点 审批方式显示
     */
    private String approveMultipleModeShow;
    /**
     * 审批结果
     */
    private Integer approveResult;
    private String approveResultShow;
    /**
     * 任务过期时间
     */
    private String taskDueDate;
    /**
     * 会签审批通过比例
     */
    private BigDecimal approveMultipleModeCompleteRate;


}
