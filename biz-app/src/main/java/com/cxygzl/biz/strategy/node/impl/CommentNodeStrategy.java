package com.cxygzl.biz.strategy.node.impl;

import cn.hutool.core.convert.Convert;
import com.cxygzl.biz.constants.ProcessInstanceNodeRecordStatusEnum;
import com.cxygzl.biz.strategy.node.NodeStrategy;
import com.cxygzl.biz.vo.ProcessFormatNodeApproveDescVo;
import com.cxygzl.biz.vo.node.NodeFormatUserVo;
import com.cxygzl.biz.vo.node.NodeShowVo;
import com.cxygzl.common.constants.ApproveDescTypeEnum;
import com.cxygzl.common.constants.NodeTypeEnum;
import com.cxygzl.common.dto.SimpleApproveDescDto;
import com.cxygzl.common.dto.flow.Node;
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
    public void handleNodeShow(Map<String, Object> paramMap, String nodeId, List<NodeFormatUserVo> nodeFormatUserVoList,
                               String processInstanceId, Node node, NodeShowVo nodeVo, List<String> selectUserNodeIdList) {

        //评论节点

        nodeVo.setStatus(ProcessInstanceNodeRecordStatusEnum.YJS.getCode());
        buildCommentDesc(node, nodeVo);
    }

    private   void buildCommentDesc(Node node, NodeShowVo nodeVo) {


        //处理用户评论
        {


            List<ProcessFormatNodeApproveDescVo> descList = new ArrayList();

            {

                Object value = node.getValue();
                SimpleApproveDescDto simpleApproveDescDto = Convert.convert(SimpleApproveDescDto.class, value);

                NodeFormatUserVo nodeFormatUserVo = buildUser(simpleApproveDescDto.getUserId());
                ProcessFormatNodeApproveDescVo descVo = ProcessFormatNodeApproveDescVo.builder()
                        .user(nodeFormatUserVo)
                        .desc(simpleApproveDescDto.getMessage())
                        .descType(simpleApproveDescDto.getType())
                        .sys(simpleApproveDescDto.getSys())
                        .descTypeStr(ApproveDescTypeEnum.get(simpleApproveDescDto.getType()).getName())
                        .showTimeStr(com.cxygzl.common.utils.DateUtil.dateShow(simpleApproveDescDto.getDate()))
                        .date(simpleApproveDescDto.getDate())
                        .approveImageList(simpleApproveDescDto.getApproveImageList())
                        .approveFileList(simpleApproveDescDto.getApproveFileList())
                        .build();

                descList.add(descVo);


            }


            nodeVo.setApproveDescList(descList);

        }


    }

}
