package cc.flyflow.inner.api.entity.typehandler;

import cn.hutool.core.convert.Convert;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.TypeHandler;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/11/9 10:28
 */
public class BoolFieldTypeHandler implements TypeHandler<Boolean> {
    private static Boolean getABoolean(Integer result) {
        return result == null ? null : (Convert.toInt(result) == 1);
    }

    @Override
    public void setParameter(PreparedStatement ps, int i, Boolean parameter, JdbcType jdbcType) throws SQLException {
        if (parameter != null) {
            ps.setInt(i, Convert.toBool(parameter).booleanValue() ? 1 : 0);
        } else {
            ps.setNull(i, jdbcType.TYPE_CODE);

        }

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
    public Boolean getResult(ResultSet rs, String columnName) throws SQLException {
        Integer result = rs.getInt(columnName);
        return getABoolean(result);
    }

    @Override
    public Boolean getResult(ResultSet rs, int columnIndex) throws SQLException {
        final Integer result = rs.getInt(columnIndex);
        return getABoolean(result);
    }

    @Override
    public Boolean getResult(CallableStatement cs, int columnIndex) throws SQLException {
        final Integer result = cs.getInt(columnIndex);
        return getABoolean(result);
    }
}
