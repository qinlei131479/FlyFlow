package cc.flyflow.biz.vo;

import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.outer.api.dto.node.SelectUserNodeConfigDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Schema
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NodeFormatResultVo {
    /**
     * 节点集合
     */

    @Schema(description = "节点集合")
    private List<NodeShowVo> processNodeShowDtoList;
    /**
     * 是否禁止选择用户
     */

    @Schema(description = "是否禁止选择用户")
    private Boolean disableSelectUser;
    /**
     * 要选择用户的节点集合
     */

    @Schema(description = "要选择用户的节点集合")
    private List<String> selectUserNodeIdList;
    /**
     * 选择用户的节点配置
     */
    private List<SelectUserNodeConfigDto> selectUserNodeConfigList;
    /**
     * 当前匹配的分支的所有节点id
     */
    private  List<String> currentMatchBranchNodeIdList;

}
