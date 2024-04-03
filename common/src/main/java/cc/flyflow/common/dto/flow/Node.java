package cc.flyflow.common.dto.flow;

import cc.flyflow.common.constants.NodeTypeEnum;
import cc.flyflow.common.constants.ProcessInstanceConstant;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 节点对象
 */
@ApiModel(description = "节点对象")
@Data
public class Node implements Cloneable, Serializable {
    /**
     * 节点唯一id
     */
    @ApiModelProperty("节点唯一id")
    private String id;
    /**
     * 审批节点--审批人是来自其他审批节点指定 此处存储的就是可以指定的其他审批节点id
     */
    @ApiModelProperty("审批节点--审批人是来自其他审批节点指定 此处存储的就是可以指定的其他审批节点id")
    private List<Node> fromOtherNodeList;
    /**
     * 是否可以重新标记 设置executionId
     */
    @ApiModelProperty("是否可以重新标记 设置executionId")
    private Boolean reMark = true;
    /**
     * 执行id
     */
    @ApiModelProperty("执行id")
    private String executionId;

    /**
     * 临时id
     */
    @ApiModelProperty("临时id")
    private String tempId;
    /**
     * 上级id
     */
    @ApiModelProperty("上级id")
    private String parentId;
    /**
     * 头部id 用户处理创建流程时用
     */
    @ApiModelProperty("头部id 用户处理创建流程时用")
    private String headId;
    /**
     * 尾部id 用户处理创建流程时用
     */
    @ApiModelProperty("尾部id 用户处理创建流程时用")
    private String tailId;
    /**
     * 提示内容
     */
    @ApiModelProperty("提示内容")
    private String placeHolder;

    /**
     * 节点类型 {@link NodeTypeEnum}
     */
    @ApiModelProperty("节点类型 {@link NodeTypeEnum}")
    private Integer type;

    /**
     * 节点名称
     */
    @ApiModelProperty("节点名称")
    private String nodeName;
    /**
     * 是否错误
     */
    @ApiModelProperty("是否错误")
    private Boolean error;

    /**
     * 子节点
     */
    @ApiModelProperty("子节点")
    private Node childNode;
    /**
     * 人员指定类型
     */
    @ApiModelProperty("人员指定类型")
    private Integer assignedType;
    /**
     * 是否是多选
     */
    @ApiModelProperty("是否是多选")
    private Boolean multiple;
    /**
     * 多人审批方式
     */
    @ApiModelProperty("多人审批方式")
    private Integer multipleMode;
    /**
     * 是否串行
     */
    @ApiModelProperty("是否串行")
    private Boolean sequential;
    /**
     * 多实例类型值--子流程中使用
     */
    @ApiModelProperty("多实例类型值--子流程中使用")
    private Object multipleModeValue;

    /**
     * 多实例表单下传递子流程的表单
     */
    @ApiModelProperty("多实例表单下传递子流程的表单")
    private String multipleSubFormId;
    /**
     * 会签完成比例
     */
    @ApiModelProperty("会签完成比例")
    private BigDecimal completeRate;
    /**
     * 部门主管级别
     */
    @ApiModelProperty("部门主管级别")
    private Integer deptLeaderLevel;
    /**
     * 是否需要签名
     */
    @ApiModelProperty("是否需要签名")
    private Boolean needSignature;
    /**
     * 表单id
     */
    @ApiModelProperty("表单id")
    private String formUserId;
    /**
     * 表单名称
     */
    @ApiModelProperty("表单名称")
    private String formUserName;
    /**
     * 节点用户列表
     */
    @ApiModelProperty("节点用户列表")
    private List<NodeUser> nodeUserList;
    /**
     * 角色列表
     */
    @ApiModelProperty("角色列表")
    private List<NodeUser> roleList;
    /**
     * 同时签署所有合同的用户--暂时没做
     */
    @ApiModelProperty("同时签署所有合同的用户--暂时没做")
    private List<NodeUser> signAllUser;
    /**
     * 条件
     */
    @ApiModelProperty("条件")
    private List<Node> conditionNodes;
    /**
     * 路由节点中用到了--分支跳转
     */
    @ApiModelProperty("路由节点中用到了--分支跳转")
    private List<Node> list;
    /**
     * 路由节点中用到了 指跳转到的节点id
     */
    @ApiModelProperty("路由节点中用到了 指跳转到的节点id")
    private String nodeId;
    /**
     * 部门组件时  指定人员是主管还是部门下的员工
     * {@link ProcessInstanceConstant.AssignedTypeFormDeptUserTypeClass}
     */
    @ApiModelProperty("部门组件时  指定人员是主管还是部门下的员工 {@link ProcessInstanceConstant.AssignedTypeFormDeptUserTypeClass}")
    private String deptUserType;

    /**
     * 是否包含子级部门
     */
    @ApiModelProperty("是否包含子级部门")
    private Boolean containChildrenDept;
    /**
     * 表单权限
     */
    @ApiModelProperty("表单权限")
    private Map<String, String> formPerms;
    /**
     * 没有人时处理方式
     */
    @ApiModelProperty("没有人时处理方式")
    private Nobody nobody;
    /**
     * 和发起人一致时
     */
    @ApiModelProperty("和发起人一致时")
    private SameAsStarter sameAsStarter;
    /**
     * 审批拒绝时
     */
    @ApiModelProperty("审批拒绝时")
    private Refuse refuse;
    /**
     * false:或|| true： 且&&
     */
    @ApiModelProperty("false:或|| true： 且&&")
    private Boolean mode;
    /**
     * 条件组之间的关系
     */
    @ApiModelProperty("条件组之间的关系")
    private Boolean groupRelationMode;
    /**
     * 优先级
     */
    @ApiModelProperty("优先级")
    private Integer priorityLevel;
    /**
     * 条件列表
     */
    @ApiModelProperty("条件列表")
    private List<GroupCondition> conditionList;
    /**
     * 触发器或者异步触发器 http配置
     */
    @ApiModelProperty("触发器或者异步触发器 http配置")
    private HttpSetting httpSetting;
    /**
     * 动态表单配置
     */
    @ApiModelProperty("动态表单配置")
    private HttpSetting dynamicFormConfig;
    /**
     * 通知http设置
     */
    @ApiModelProperty("通知http设置")
    private HttpSetting notifySetting;
    /**
     * 文件来源http配置
     */
    @ApiModelProperty("文件来源http配置")
    private HttpSetting fileFromRemoteSetting;
    /**
     * 过期设置
     */
    @ApiModelProperty("过期设置")
    private ExpireSetting expireSetting;
    /**
     * 合同印章来源配置
     */
    @ApiModelProperty("合同印章来源配置")
    private HttpSetting signatureFromRemoteSetting;
    /**
     * 是否是否来自上传
     */
    @ApiModelProperty("是否是否来自上传")
    private Boolean fileFromUpload;

    @ApiModelProperty(hidden = true)
    private Object value;
    /**
     * 延迟单位
     */
    @ApiModelProperty("延迟单位")
    private String delayUnit;
    @ApiModelProperty(hidden = true)
    private Object groupRelation;
    /**
     * 子流程id
     */
    @ApiModelProperty("子流程id")
    private String subFlowId;
    @ApiModelProperty(hidden = true)
    private List<String> subFlowIdArray;
    /**
     * 子流程名称
     */
    @ApiModelProperty("子流程名称")
    private String subFlowName;
    /**
     * 子流程中发起人来源{@link ProcessInstanceConstant.SubProcessStarterMode}
     */
    @ApiModelProperty("子流程中发起人来源{@link ProcessInstanceConstant.SubProcessStarterMode}")
    private Integer starterMode;
    /**
     * 子流程发起人值
     */
    @ApiModelProperty("子流程发起人值")
    private String starterValue;
    /**
     * 父子流程传递映射
     */
    @ApiModelProperty("父子流程传递映射")
    private List<HttpSettingData> pcFormList;
    /**
     * 子父流程传递映射
     */
    @ApiModelProperty("子父流程传递映射")
    private List<HttpSettingData> cpFormList;
    /**
     * 操作列表
     */
    @ApiModelProperty("操作列表")
    private List operList;


    /**
     * 签署类型
     */
    @ApiModelProperty("签署类型")
    private Integer signType;


    /**
     * 是否可以拒签---签署合同
     */
    @ApiModelProperty("是否可以拒签---签署合同")
    private Boolean refuseAble;


    /**
     * 文件列表
     */
    @ApiModelProperty("文件列表")
    private List<UploadValue> fileList;
    /**
     * 骑缝章暂时未用
     */
    @ApiModelProperty("骑缝章暂时未用")
    private List<UploadValue> pagingSeal;

    /**
     * 监听器
     */
    @ApiModelProperty("监听器")
    private Listener listener;

    /**
     * 在渲染流程节点显示是，如果是true表示被标记了 不能再次被标记，即使没有执行id
     */
    private boolean remarkedAtNodeShow = false;

}
