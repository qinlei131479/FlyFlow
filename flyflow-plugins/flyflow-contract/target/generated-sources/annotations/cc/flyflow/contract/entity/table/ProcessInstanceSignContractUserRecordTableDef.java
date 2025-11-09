package cc.flyflow.contract.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class ProcessInstanceSignContractUserRecordTableDef extends TableDef {

    /**
     * 用户签署合同记录

 @author Vincent
 @since 2023-07-06
     */
    public static final ProcessInstanceSignContractUserRecordTableDef PROCESS_INSTANCE_SIGN_CONTRACT_USER_RECORD = new ProcessInstanceSignContractUserRecordTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    /**
     * 签署配置
     */
    public final QueryColumn CONFIG = new QueryColumn(this, "config_col");

    /**
     * 流程id
     */
    public final QueryColumn FLOW_ID = new QueryColumn(this, "flow_id_col");

    /**
     * 节点id
     */
    public final QueryColumn NODE_ID = new QueryColumn(this, "node_id_col");

    /**
     * 任务id
     */
    public final QueryColumn TASK_ID = new QueryColumn(this, "task_id_col");

    /**
     * 用户id
     */
    public final QueryColumn USER_ID = new QueryColumn(this, "user_id_col");

    public final QueryColumn DEL_FLAG = new QueryColumn(this, "del_flag");

    /**
     * 签署之后的文件url
     */
    public final QueryColumn SIGN_URL = new QueryColumn(this, "sign_url_col");

    /**
     * 签章类型
     */
    public final QueryColumn SEAL_TYPE = new QueryColumn(this, "seal_type_col");

    public final QueryColumn TENANT_ID = new QueryColumn(this, "tenant_id");

    public final QueryColumn CREATE_TIME = new QueryColumn(this, "create_time");

    /**
     * 签署结果  1未签署2已签署3拒签4签署中
     */
    public final QueryColumn SIGN_RESULT = new QueryColumn(this, "sign_result_col");

    public final QueryColumn UPDATE_TIME = new QueryColumn(this, "update_time");

    /**
     * 节点唯一id
     */
    public final QueryColumn NODE_UNIQUE_ID = new QueryColumn(this, "node_unique_id_col");

    /**
     * 流程实例id
     */
    public final QueryColumn PROCESS_INSTANCE_ID = new QueryColumn(this, "process_instance_id_col");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, CONFIG, FLOW_ID, NODE_ID, TASK_ID, USER_ID, SIGN_URL, SEAL_TYPE, TENANT_ID, CREATE_TIME, SIGN_RESULT, UPDATE_TIME, NODE_UNIQUE_ID, PROCESS_INSTANCE_ID};

    public ProcessInstanceSignContractUserRecordTableDef() {
        super("", "process_instance_sign_contract_user_record");
    }

    private ProcessInstanceSignContractUserRecordTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public ProcessInstanceSignContractUserRecordTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new ProcessInstanceSignContractUserRecordTableDef("", "process_instance_sign_contract_user_record", alias));
    }

}
