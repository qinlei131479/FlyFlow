package cc.flyflow.core.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.flowable.engine.history.HistoricProcessInstance;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/5/19 19:40
 */
@Mapper
public interface CustomMapper {

    @Select({"SELECT\n" +
            "\tRES.*,\n" +
            "\tDEF.KEY_ AS PROC_DEF_KEY_,\n" +
            "\tDEF.NAME_ AS PROC_DEF_NAME_,\n" +
            "\tDEF.VERSION_ AS PROC_DEF_VERSION_,\n" +
            "\tDEF.DEPLOYMENT_ID_ AS DEPLOYMENT_ID_ \n" +
            "FROM\n" +
            "\tACT_HI_PROCINST RES\n" +
            "\tLEFT OUTER JOIN ACT_RE_PROCDEF DEF ON RES.PROC_DEF_ID_ = DEF.ID_ \n" +
            "WHERE\n" +
            "\tRES.DELETE_REASON_ IS NULL \n" +
            "\tAND (\n" +
            "\tEXISTS ( SELECT LINK.USER_ID_ FROM ACT_HI_IDENTITYLINK LINK WHERE USER_ID_ = 1 AND LINK.PROC_INST_ID_ = RES.ID_ )) \n" +
            "\tAND RES.TENANT_ID_ = 1\n" +
            "  and RES.START_USER_ID_ != 1"})
    List<HistoricProcessInstance> queryList();

}
