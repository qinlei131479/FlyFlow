package cc.flyflow.biz.config;

import cc.flyflow.outer.api.dto.FlowSettingDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.TypeHandler;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/11/9 10:28
 */
public class ProcessSettingFieldTypeHandler implements TypeHandler<FlowSettingDto> {
    @Override
    public void setParameter(PreparedStatement ps, int i, FlowSettingDto parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, JsonUtil.toJSONString(parameter));
    }

    /**
     * Gets the result.
     *
     * @param rs         the rs
     * @param columnName Column name, when configuration <code>useColumnLabel</code> is <code>false</code>
     * @return the result
     * @throws SQLException the SQL exception
     */
    @Override
    public FlowSettingDto getResult(ResultSet rs, String columnName) throws SQLException {
        String result = rs.getString(columnName);
        return JsonUtil.parseObject(result, FlowSettingDto.class);
    }

    @Override
    public FlowSettingDto getResult(ResultSet rs, int columnIndex) throws SQLException {
        final String result = rs.getString(columnIndex);
        return JsonUtil.parseObject(result, FlowSettingDto.class);

    }

    @Override
    public FlowSettingDto getResult(CallableStatement cs, int columnIndex) throws SQLException {
        final String result = cs.getString(columnIndex);
        return JsonUtil.parseObject(result, FlowSettingDto.class);

    }
}
