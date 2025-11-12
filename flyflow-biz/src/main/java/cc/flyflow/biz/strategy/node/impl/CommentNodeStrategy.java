package cc.flyflow.biz.strategy.node.impl;

import cc.flyflow.biz.constants.ProcessInstanceNodeRecordStatusEnum;
import cc.flyflow.biz.strategy.node.NodeStrategy;
import cc.flyflow.biz.vo.ProcessFormatNodeApproveDescVo;
import cc.flyflow.biz.vo.node.NodeFormatUserCombineVo;
import cc.flyflow.biz.vo.node.NodeFormatUserVo;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.outer.api.constants.IBaseEnum;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cc.flyflow.outer.api.constants.OperTypeEnum;
import cc.flyflow.outer.api.dto.SimpleApproveDescDto;
import cc.flyflow.inner.api.dto.node.CommentNode;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.outer.api.utils.DateUtil;
import cn.hutool.core.convert.Convert;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class CommentNodeStrategy implements NodeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(NodeTypeEnum.COMMENT.getValue());
    }

    @Override
    public void handleNodeShow(Map<String, Object> paramMap, String mainNodeId,
                               String processInstanceId, Node node, NodeShowVo nodeVo, List<String> selectUserNodeIdList, String flowId, String tenantId, String processTenantId, String currentTaskId, String currentMainNodeIdOfTask, String currentNodeUniqueIdOfTask, String currentNodeIdOfTask, String currentMainNodeUniqueIdOfTask) {

        //评论节点

        nodeVo.setStatus(ProcessInstanceNodeRecordStatusEnum.YJS.getValue());
        buildCommentDesc(node, nodeVo);
    }

    private void buildCommentDesc(Node node, NodeShowVo nodeVo) {

        CommentNode commentNode = (CommentNode) node;

        //处理用户评论


        List<ProcessFormatNodeApproveDescVo> descList = new ArrayList<>();


        Object value = commentNode.getValue();
        SimpleApproveDescDto simpleApproveDescDto = Convert.convert(SimpleApproveDescDto.class, value);

        NodeFormatUserVo nodeFormatUserVo = buildUser(simpleApproveDescDto.getUserId(), null);
        ProcessFormatNodeApproveDescVo descVo = ProcessFormatNodeApproveDescVo.builder()
                .user(nodeFormatUserVo)
                .desc(simpleApproveDescDto.getMessage())
                .descType(simpleApproveDescDto.getType())
                .sys(simpleApproveDescDto.getSys())
                .descTypeStr(IBaseEnum.getLabelByValue(simpleApproveDescDto.getType(), OperTypeEnum.class))
                .showTimeStr(DateUtil.dateShow(simpleApproveDescDto.getDate()))
                .date(simpleApproveDescDto.getDate())
                .approveImageList(simpleApproveDescDto.getApproveImageList())
                .approveFileList(simpleApproveDescDto.getApproveFileList())
                .build();

        descList.add(descVo);

        NodeFormatUserCombineVo nodeFormatUserCombineVo = nodeVo.getNodeFormatUserCombineVo();
        if (nodeFormatUserCombineVo == null) {
            nodeFormatUserCombineVo=new NodeFormatUserCombineVo(new ArrayList<>(),new ArrayList<>());
        }
        nodeFormatUserCombineVo.setApproveDescList(descList);
        nodeVo.setNodeFormatUserCombineVo(nodeFormatUserCombineVo);


    }

}
