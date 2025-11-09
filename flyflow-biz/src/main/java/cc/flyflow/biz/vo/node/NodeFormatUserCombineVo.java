package cc.flyflow.biz.vo.node;

import cc.flyflow.biz.vo.ProcessFormatNodeApproveDescVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户聚合对象
 * @className: NodeFormUserCombi
 * @author: zhj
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

}
