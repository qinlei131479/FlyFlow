package cc.flyflow.outer.api.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
public class FlyFlowConstant {

    /**
     * 跨租户的执行人id和租户id的分隔符
     */
    public static final String CROSS_ASSIGNEE_SPLIT_SYMBOL = "<:>";

    /**
     * 分页最大查询数量
     */
    public static final int PAGE_MAX_COUNT = 50;

    /**
     * 会签
     */
    public static final int MULTIPLE_MODE_ALL_SAME = 1;
    /**
     * 或签
     */
    public static final int MULTIPLE_MODE_ONE = 2;
    /**
     * 顺签
     */
    public static final int MULTIPLE_MODE_ALL_SORT = 3;
    /**
     * 并签
     */
    public static final int MULTIPLE_MODE_PART_SAME = 4;
    /**
     * 聚合网关标识
     */
    public static final String MERGE_GATEWAY_FLAG = "_merge_gateway";
    /**
     * 打印模板 表单类型的前缀
     */
    public static final String PREFIX_OF_PRINT_TEMPLATE_FORM = "form";
    /**
     * 打印模板 审批节点意见类型的前缀
     */
    public static final String PREFIX_OF_PRINT_TEMPLATE_APPROVE_DESC = "approveDesc";
    /**
     * 签署合同 个人签章字段key
     */
    public static final String SIGN_CONTRACT_PERSONAL_SEAL_KEY = "personalSeal";
    /**
     * 字典类型：印章类型
     */
    public static final String DICT_TYPE_SEAL_TYPE_KEY = "SealType";

    /**
     * 选择人员的时候  设置选择范围
     */
    @NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
    public static class SelectOrgScopeTypeClass {
        /**
         * 不限制
         */
        public static final int ALL = 1;
        /**
         * 限制到具体的人员
         */
        public static final int USER = 2;
        /**
         * 限制到具体的部门
         */
        public static final int DEPT = 3;
    }

    /**
     * 用户任务没有执行人的策略
     */
    @NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
    public static class UserTaskNobodyStrategyClass {
        /**
         * 用户任务没有执行人的情况下如何处理
         * 自动通过
         */
        public static final String USER_TASK_NOBODY_HANDLER_TO_PASS = "TO_PASS";
        /**
         * 转交给管理员
         */
        public static final String USER_TASK_NOBODY_HANDLER_TO_ADMIN = "TO_ADMIN";
        /**
         * 指定人员
         */
        public static final String USER_TASK_NOBODY_HANDLER_TO_USER = "TO_USER";
        /**
         * 自动拒绝
         */
        public static final String USER_TASK_NOBODY_HANDLER_TO_REFUSE = "TO_REFUSE";
        /**
         * 抛出异常提醒
         */
        public static final String USER_TASK_NOBODY_HANDLER_THROW_EXCEPTION = "THROW_EXCEPTION";
    }

    /**
     * app 平台
     */
    @NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
    public static class AppPlatformClass {
        //本地应用
        public static final String LOCAL = "local";
        //        企微
        public static final String QW = "qw";
        //        钉钉
        public static final String DD = "dd";
        //        飞书
        public static final String FS = "fs";
        //        钉钉sass
        public static final String DD_SASS = "ddsass";
        //普通http请求
        public static final String HTTP = "http";
        //对接ui框架smart admin
        public static final String SMART_ADMIN = "SmartAdmin";
        //若依对接
        public static final String RUO_YI = "RuoYi";
        public static final String JEE_SITE = "JeeSite";
    }

    /**
     * redis key
     */
    @NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
    public static class RedisKeyClass {
        //节点的执行id 临时存储key
        public static final String NODE_EXECUTION_TEMP_ID_KEY = "FLYFLOW:node_execution_TEMP_id_temp:{}";

        //流程变量更新key
        public static final String FLOW_VARIABLE_EVENT_KEY = "FLYFLOW:flow_variable:{}";
        //定时任务刷新签章证书 此key防止分布式环境 重复生成
        public static final String REFRESH_CERT_BY_TASK_KEY = "FLYFLOW:refreshCertUniqueKey";
        //流程中的主节点缓存
        public static final String FLOW_MAIN_NODE_ID_CACHE = "FLYFLOW:Cache:MainNodeId:{}:{}";
        //流程定义id缓存
        public static final String FLOW_ID_CACHE = "FLYFLOW:Cache:FlowId:{}:{}";

        /**
         * 系统版本号 redis key
         */
        public static final String VERSION_REDIS_KEY = "FLYFLOW:version_key";
        /**
         * 动态表单修改了表单的权限
         */
        public static final String DYNAMIC_CHANGE_PERM_KEY = "FLYFLOW:dynamic_change_perm_key_{}";
        /**
         * 发起流程限制key
         */
        public static final String START_PROCESS_LIMIT_KEY = "FLYFLOW:START:LIMIT:{}";


        //流程编码
        public static final String BIZ_CODE = "FLYFLOW:PROCESS:BIZ_CODE:{}:{}";
        //默认流程编码
        public static final String DEFAULT_BIZ_CODE = "FLYFLOW:PROCESS:DEFAULT_FLOW_CODE:{}";

        /**
         * 验证码缓存前缀
         */
        public static final String VERIFY_CODE_CACHE_PREFIX = "FLYFLOW:AUTH:VERIFY_CODE:";

    }

    /**
     * 流程设置 去重的value
     */
    @NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
    public static class ProcessSettingDistinctValueClass {
        //只要有一次审批通过 就去重
        public static final int ALL = 1;
        //仅在连续出现时，自动去重
        public static final int CONTINUED = 2;
    }


    /**
     * 审批节点  指派人是业务关联  人员来源类型
     */
    @NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
    public static class AssignedUserPeopleRelationUserFromTypeClass {
        //发起人
        public static final String ROOT_USER = "rootUser";
        //人员表单
        public static final String USER_FORM = "userForm";

    }


    /**
     * 审批人员类型
     */
    @NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
    public static class AssignedTypeClass {
        //指定用户
        public static final int USER = 1;
        //发起人自己
        public static final int SELF = 5;
        //系统自动拒绝
        public static final int SYSTEM_REFUSE = 11;
        //系统自动通过
        public static final int SYSTEM_PASS = 12;
        //直属领导
        public static final int PARENT_LEADER = 13;
        //连续直属领导
        public static final int PARENT_MULTI_LEVEL_LEADER = 22;
        /**
         * 指定标签
         */
        public static final int FIX_LABEL = 23;
        //表单人员
        public static final int FORM_USER = 8;
        //表单部门
        public static final int FORM_DEPT = 9;
        //指定部门
        public static final int FIXED_DEPT = 15;
        //指定连续上级部门
        public static final int FIXED_MULTI_PARENT_DEPT = 21;


        //其他节点选择
        public static final int OTHER_NODE_SELECT = 14;
        //角色
        public static final int ROLE = 3;
        //岗位
        public static final int POST = 16;
        //发起人部门信息
        public static final int STARTER_DEPT_FIX_LEVEL_DEPT = 17;
        //发起人连续多层级部门信息
        public static final int STARTER_DEPT_MULTI_LEVEL_DEPT = 18;
        //根部门层级信息
        public static final int ROOT_DEPT_FIX_LEVEL_DEPT = 19;
        //根部门连续多层级部门信息
        public static final int ROOT_DEPT_MULTI_LEVEL_DEPT = 20;
        //远程加载
        public static final int REMOTE_LOAD = 24;
        //外部 租户
        public static final int EXTERNAL_TENANT = 27;
        //关联业务--根据人查询经办人
        public static final int PEOPLE_RELATION_BIZ_QUERY_HANDLE_USER = 25;
        //关联业务--根据人查询参与人
        public static final int PEOPLE_RELATION_BIZ_QUERY_JOIN_USER = 26;
    }

    /**
     * 审批人是表单部门时  用户类型
     */
    @NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
    public static class AssignedTypeFormDeptUserTypeClass {
        /**
         * 部门人员
         */
        public static final String ALL_USER = "allUser";
        /**
         * 主管
         */
        public static final String LEADER = "leader";
        /**
         * 角色
         */
        public static final String ROLE = "role";
        /**
         * 部门下的岗位
         */
        public static final String POST = "post";
        /**
         * 标签
         */
        public static final String LABEL = "label";
    }

    /**
     * y用户认证方式
     */
    @NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
    public static class UserAuthType {
        public static final String WEB = "web";
        public static final String CUSTOM = "custom";
        public static final String BOTH = "both";
        //healder的userid
        public static final String HEADER_USER_ID_KEY = "AuthUserId";
    }

    /**
     * 组织架构
     */
    @NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
    public static class Organization {

        public static final String ROOT_ROLE = "ROOT";
        //默认租户id
        public static final String DEFAULT_TENANT_ID = "-1";
        //菜单根据节点id
        public static final String MENU_ROOT_ID = "0";
        //字典的树形跟节点id
        public static final String DICT_TREE_ROOT_ID = "0";

    }

    /**
     * 子流程中 发起人为空的处理类型
     */
    @NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
    public static class SubProcessStarterEmptyMode {

        //同主流程发起人
        public static final int SAME_AS_MAIN_STARTER = 1;
        //子流程管理员
        public static final int SAME_AS_SUB_ADMIN = 2;
        //主流程管理员
        public static final int SAME_AS_MAIN_ADMIN = 3;

    }

    /**
     * 选人的类型
     */
    @NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
    public static class SelectOrgType {

        //人员和部门
        public static final String ORG = "org";
        //人员
        public static final String USER = "user";
        //部门
        public static final String DEPT = "dept";
        //角色
        public static final String ROLE = "role";
        //岗位
        public static final String POST = "post";

    }

    /**
     * flowable的变量
     */
    @NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
    public static class FlowableVariable {
        public static final String LOOP_COUNTER = "loopCounter";
        public static final String NR_OF_INSTANCES = "nrOfInstances";
        public static final String NR_OF_COMPLETED_INSTANCES = "nrOfCompletedInstances";
    }


    /**
     * 变量key
     */
    @NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
    public static class VariableKey {

        //人员执行列表
        public static final String ASSIGNEE_LIST = "ASSIGNEE_LIST";

        //流程实例关联的最新的表单
        public static final String PROCESSINSTANCE_FORM = "PROCESS_INSTANCE_FORM";

        //是否是异步子流程
        public static final String IS_ASYNC_SUB_PROCESS = "isAsyncSubProcess_FlyFlow";
        //上级流程实例id
        public static final String PARENT_PROCESS_INSTANCE_ID = "parentProcessInstanceId_FlyFlow";
        //上级流程实例唯一节点id
        public static final String PARENT_PROCESS_INSTANCE_NODE_UNIQUE_ID = "parentProcessInstanceNodeUniqueId_FlyFlow";

        //审批人由其他节点指定
        public static final String OTHER_NODE_SELECT_KEY = "{}_assignee_select";

        //是否是节点开始
        public static final String IS_NODE_START_KEY = "isNodeStart";
        //分组审批用户顺序
        public static final String GROUP_APPROVAL_USER_INDEX = "groupApprovalUserIndex";
        //分组审批子节点id
        public static final String GROUP_APPROVAL_CHILD_NODE_ID = "groupApprovalChildNodeId";
        //是否是节点结束
        public static final String IS_NODE_END_KEY = "isNodeEnd";
        //跨租户id
        public static final String CROSS_TENANT_ID = "crossTenantId";
        //流程所属租户id
        public static final String PROCESS_TENANT_ID = "processTenantId";
        //任务租户id
        public static final String TASK_TENANT_ID = "FlyFlowTaskInnerTenantId";
        //任务所属流程租户id
        public static final String TASK_PROCESS_TENANT_ID = "FlyFlowTaskProcessTenantId";
        //流程实例数据标题
        public static final String PROCESS_INSTANCE_DATA_TITLE = "FlyFlowProcessInstanceDataTitle";


        //http租户id的key
        public static final String HTTP_HEADER_TENANT_ID_KEY = "Flyflow-Tenant-Id";

        //发起人主部门id的key
        public static final String START_USER_MAIN_DEPTID_KEY = "startUserMainDeptId";
        //系统编码
        public static final String SYS_CODE = "flyflow";
        //发起人
        public static final String STARTER_USER = "rootUser";
        //发起人id
        public static final String STARTER_USER_ID = "rootUserId";
        //发起人节点
        public static final String START_NODE = "root";
        public static final String START_NODE_USER_TASK = "root_user_task";
        //流程编号
        public static final String PROCESS_INSTANCE_CODE = "processInstanceCode";
        //结束
        public static final String END_NODE_ID = "end";
        //是否撤回
        public static final String CANCEL = "cancel";
        //流程定义的唯一id
        public static final String PROCESS_DEFINE_UNIQUE_ID = "processDefineUniqueId";
        //流程定义的组id
        public static final String PROCESS_DEFINE_GROUP_ID = "processDefineGroupId";
        //流程发起时间
        public static final String START_PROCESS_TIME = "FlyFlowStartProcessTime";
        //是否是被驳回到发起人节点
        public static final String REJECT_TO_STARTER_NODE = "rootReject";
        //是否子流程发起人处理发起人数据
        public static final String SUB_PROCESS_STARTER_NODE = "subProcessStartHandle";
        //子流程是否配置了跳过发起人节点
        public static final String SUB_PROCESS_AUTO_SKIP_ROOT_NODE = "subProcessAutoSkipRootNode";
        //子流程父级节点id
        public static final String SUB_PROCESS_PARENT_NODE_ID = "FlyFLow_SubProcessParentNodeId";

        // 支持自动跳过
        public static final String ENABLE_SKIP_EXPRESSION = "_ACTIVITI_SKIP_EXPRESSION_ENABLED";


        //审批结果 boolean
        public static final String APPROVE_RESULT = "approveResult";
        //投票结果
        public static final String VOTE_RESULT = "voteResult";

        //签署合同结果 boolean
        public static final String SIGN_CONTRACT_RESULT = "signContractResult";
        //任务类型
        public static final String TASK_TYPE = "taskType";
        //任务变量
        public static final String TASK_VARIABLES = "taskVariables";
        //投票任务变量
        public static final String VOTE_TASK_VARIABLES = "voteTaskVariables";

        public static final String APPROVE_NODE_RESULT = "approveNodeResult";

        //节点类型
        public static final String NODE_TYPE = "nodeType";
        //节点唯一id
        public static final String NODE_UNIQUE_ID = "FlyFLow_Unique_Node_Id";
        //flyflow的节点唯一id
        public static final String MAIN_NODE_UNIQUE_ID = "FlyFLow_Main_Unique_Node_Id";

        //签署合同 任务下的印章类型
        public static final String SIGN_CONTRACT_TASK_SEAL_TYPE = "FlyFlowSignContractSealType";

        //节点跳转的key
        public static final String NODE_JUMP_KEY = "{}_parent_id";
        //审批驳回跳转的key
        public static final String APPROVE_REJECT_KEY = "{}_approve_reject_parent_id";
        //本地变量 从上级跳转的节点id
        public static final String NODE_JUMP_KEY_LOCAL = "local_jump_parent_id";
        //驳回之后 审批通过 自动跳回的节点
        public static final String REJECT_PASS_AUTO_BACK_KEY = "{}_auto_jump_back";

        //委派的状态
        public static final String PENDING = "PENDING";
        //自动完成任务
        public static final String AUTO_COMPLETE_TASK = "autoCompleteTask";
        //抄送人id集合
        public static final String COPY_USER_ID_LIST = "copyUserIdList";

    }


    /**
     * 用户任务---处理人和发起人一致
     */
    @NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
    public static class UserTaskSameAsStarterHandler {
        //通过
        public static final String TO_PASS = "TO_PASS";
        //继续处理
        public static final String TO_CONTINUE = "TO_CONTINUE";
        //部门负责人
        public static final String TO_DEPT_LEADER = "TO_DEPT_LEADER";
        //流程管理员
        public static final String TO_ADMIN = "TO_ADMIN";
        //发起人直属领导
        public static final String TO_PARENT = "TO_PARENT";
    }

    /**
     * 用户任务---用户拒绝
     */
    @NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
    public static class UserTaskRefuseHandler {
        //结束
        public static final String TO_END = "TO_END";
        //驳回节点
        public static final String TO_NODE = "TO_NODE";

    }

    /**
     * 表单权限
     */
    @NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
    public static class FormPermClass {
        //隐藏
        public static final String HIDE = "H";
        //只读
        public static final String READ = "R";
        //编辑
        public static final String EDIT = "E";
        //必填
        public static final String REQUIRED = "M";
        //，默认权限
        public static final String DEFAULT = "D";
    }

    /**
     * 子流程发起人模式
     */
    @NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
    public static class SubProcessStarterMode {
        //同主流程发起人
        public static final int MAIN = 1;
        //表单内人员
        public static final int FORM = 2;
        //多实例表单单项
        public static final int MULTIPLE_FORM_SINGLE = 3;
    }

    /**
     * 触发器节点 异常模式处理规则
     */
    @NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
    public static class TriggerNodeExceptionRule {
        //抛出异常
        public static final int THORW_EXCEPTION = 1;
        //忽略
        public static final int IGNORE = 2;
        //结束
        public static final int END = 3;
        /**
         * 跳转节点
         */
        public static final int JUMP_NODE = 4;
    }

    /**
     * 子流程多实例类型
     */
    @NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
    public static class SubProcessMultipleMode {
        //固定数量
        public static final int FIX = 1;
        //数字表单
        public static final int FORM_NUMBER = 2;
        //多表单
        public static final int FORM_MULTIPLE = 3;
        //角色
        public static final int ROLE = 4;
    }

    /**
     * 条件符号
     */
    @NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
    public static class ConditionSymbol {
        //相等
        public static final String EQUAL = "==";
        //不等
        public static final String NOT_EQUAL = "!=";

        //包含
        public static final String CONTAIN = "contain";

        //不包含
        public static final String NOT_CONTAIN = "notcontain";

        //存在于
        public static final String IN = "in";
        //不存在于
        public static final String NOT_IN = "notin";

        //属于同级及子级
        public static final String IN_CHILD = "in_child";
        //不属于同级及子级
        public static final String NOT_IN_CHILD = "notin_child";
        //重合
        public static final String INTERSECTION = "intersection";
        //范围
        public static final String RANGE = "range";
        //范围
        public static final String RANGE_USER = "rangeUser";
        //范围
        public static final String RANGE_DEPT = "rangeDept";
        //角色
        public static final String ROLE = "role";
        //岗位
        public static final String POST = "post";
        //是否是部门主管
        public static final String IS_DEPT_LEADER = "deptLeader";
        //不为空
        public static final String NOT_EMPTY = "notempty";
        //空
        public static final String EMPTY = "empty";

    }

    /**
     * htt请求业务状态
     */

    @NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
    public static class HttpRequestBizStatus {
        //初始化
        public static final String INIT = "init";
        //回滚
        public static final String ROLL_BACK = "rollBack";
        //已提交
        public static final String COMMITED = "commited";
    }

    /**
     *  延时节点  如果是固定时间点 则需要选择类型
     */
    @NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
    public static class DelayNodeFixTimeFlag {
        //输入值
        public static final int INPUT = 1;
        //来自表单
        public static final int FORM = 2;
    }
    /**
     *  是否是主业务节点的开始结束节点
     */
    @NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
    public static class ProcessMainNodeStartEndType {
        //开始
        public static final int START = 1;
        //结束
        public static final int END = 2;
    }
}
