package cc.flyflow.contract.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class ProcessInstanceSignContractNodeFileRecordTableDef extends TableDef {

    /**
     * 签署合同节点下的文件记录

 @author Vincent
 @since 2023-07-06
     */
    public static final ProcessInstanceSignContractNodeFileRecordTableDef PROCESS_INSTANCE_SIGN_CONTRACT_NODE_FILE_RECORD = new ProcessInstanceSignContractNodeFileRecordTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    /**
     * 流程id
     */
    public final QueryColumn FLOW_ID = new QueryColumn(this, "flow_id_col");

    /**
     * 节点id
     */
    public final QueryColumn NODE_ID = new QueryColumn(this, "node_id_col");

    public final QueryColumn DEL_FLAG = new QueryColumn(this, "del_flag");

    /**
     * 签署的文件url
     */
    public final QueryColumn FILE_URL = new QueryColumn(this, "file_url_col");

    /**
     * 文件名称
     */
    public final QueryColumn FILE_NAME = new QueryColumn(this, "file_name_col");

    public final QueryColumn TENANT_ID = new QueryColumn(this, "tenant_id");

    public final QueryColumn CREATE_TIME = new QueryColumn(this, "create_time");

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
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, FLOW_ID, NODE_ID, FILE_URL, FILE_NAME, TENANT_ID, CREATE_TIME, UPDATE_TIME, NODE_UNIQUE_ID, PROCESS_INSTANCE_ID};

    public ProcessInstanceSignContractNodeFileRecordTableDef() {
        super("", "process_instance_sign_contract_node_file_record");
    }

    private ProcessInstanceSignContractNodeFileRecordTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public ProcessInstanceSignContractNodeFileRecordTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new ProcessInstanceSignContractNodeFileRecordTableDef("", "process_instance_sign_contract_node_file_record", alias));
    }

}
