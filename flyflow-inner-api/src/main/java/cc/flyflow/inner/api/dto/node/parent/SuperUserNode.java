package cc.flyflow.inner.api.dto.node.parent;

import cc.flyflow.inner.api.dto.node.FromOtherNodeScope;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.config.Nobody;
import cc.flyflow.inner.api.dto.node.config.PeopleRelationConfig;
import cc.flyflow.inner.api.dto.node.config.SameAsStarter;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.flow.HttpSetting;
import cc.flyflow.outer.api.dto.form.NodeUser;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/4/3 16:56
 */
@EqualsAndHashCode(callSuper = true)
@Schema(description = ": TODO")
@Data
@JsonTypeName("-100")
public class SuperUserNode extends SuperUserRootNode {
    /**
     * 审批节点--审批人是来自其他审批节点指定 此处存储的就是可以指定的其他审批节点id
     */

    @Schema(description = "审批节点--审批人是来自其他审批节点指定 此处存储的就是可以指定的其他审批节点id")
    private List<Node> fromOtherNodeList;
    /**
     * 没有人时处理方式
     */

    @Schema(description = "没有人时处理方式")
    private Nobody nobody;
    /**
     * 会签完成比例
     */

    @Schema(description = "会签完成比例")
    private BigDecimal completeRate;
    /**
     * 完成数量
     */
    private Integer completeNum = 100;
    /**
     * 完成类型 true表示比例 false表示数量
     */
    private Boolean completeType = true;
    /**
     * 多人审批方式
     */

    @Schema(description = "多人审批方式")
    private Integer multipleMode;
    /**
     * 和发起人一致时
     */

    @Schema(description = "和发起人一致时")
    private SameAsStarter sameAsStarter;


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
    private PeopleRelationConfig peopleRelation;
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
