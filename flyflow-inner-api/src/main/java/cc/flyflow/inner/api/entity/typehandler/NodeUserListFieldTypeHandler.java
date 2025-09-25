package cc.flyflow.inner.api.entity.typehandler;

import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.utils.JsonUtil;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.TypeHandler;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/11/9 10:28
 */
public class NodeUserListFieldTypeHandler implements TypeHandler<List<NodeUser>> {
    @Override
    public void setParameter(PreparedStatement ps, int i, List<NodeUser> parameter, JdbcType jdbcType) throws SQLException {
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
    public List<NodeUser> getResult(ResultSet rs, String columnName) throws SQLException {
        String result = rs.getString(columnName);
        return JsonUtil.parseArray(result, NodeUser.class);
    }

    @Override
    public List<NodeUser> getResult(ResultSet rs, int columnIndex) throws SQLException {
        final String result = rs.getString(columnIndex);

        return JsonUtil.parseArray(result, NodeUser.class);
    }

    @Override
    public List<NodeUser> getResult(CallableStatement cs, int columnIndex) throws SQLException {
        final String result = cs.getString(columnIndex);

        return JsonUtil.parseArray(result, NodeUser.class);
    }
}
