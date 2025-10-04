package cc.flyflow.inner.api.dto.node.parent;

import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.flow.HttpSetting;
import cc.flyflow.inner.api.dto.node.FromOtherNodeScope;
import cc.flyflow.inner.api.dto.node.config.PeopleRelationConfig;
import cc.flyflow.outer.api.dto.form.NodeUser;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @date 2024/4/3 16:56
 */
@EqualsAndHashCode(callSuper = true)
@Schema(description = ": TODO")
@Data
public class SuperUserNode extends SuperUserRootNode {
    /**
     * 人员来源
     */
    private String peopleFrom;

    /**
     * 远程加载人员配置
     */
    private HttpSetting remoteAssigneConfig;
    /**
     * 业务管理设置
     */
    private PeopleRelationConfig peopleRelationConfig;
    /**
     * 其他节点指定的人员选择范围
     */
    private FromOtherNodeScope fromOtherNodeScope;
    /**
     * 部门主管级别
     */

    @Schema(description = "部门主管级别")
    private Integer deptLeaderLevel;

    /**
     * 表单id
     */

    @Schema(description = "表单id")
    private String formUserId;
    /**
     * 表单名称
     */

    @Schema(description = "表单名称")
    private String formUserName;
    /**
     * 节点用户列表
     */

    @Schema(description = "节点用户列表")
    private List<NodeUser> nodeUserList;

    /**
     * 角色列表
     */

    @Schema(description = "角色列表")
    private List<NodeUser> roleList;
    /**
     * 岗位列表
     */
    private List<NodeUser> postList;
    /**
     * 部门组件时  指定人员是主管还是部门下的员工
     * {@link FlyFlowConstant.AssignedTypeFormDeptUserTypeClass}
     */

    @Schema(description = "部门组件时  指定人员是主管还是部门下的员工 {@link ProcessInstanceConstant.AssignedTypeFormDeptUserTypeClass}")
    private String deptUserType;
    /**
     * 是否包含子级部门
     */

    @Schema(description = "是否包含子级部门")
    private Boolean containChildrenDept;


    /**
     * 是否是多选
     */

    @Schema(description = "是否是多选")
    private Boolean multiple;
    /**
     * 人员指定类型
     */

    @Schema(description = "人员指定类型")
    private Integer assignedType;
    /**
     * 查询升序用在了 发起人的部门和发起人的连续多级部门
     */
    private Boolean querySortAsc = true;

    /**
     * 标签id集合
     */
    private List<List<String>> labelIdList;

    /**
     * 其他租户id
     */
    private String targetTenantId;
    /**
     * 其他租户名称
     */
    private String targetTenantName;

}
