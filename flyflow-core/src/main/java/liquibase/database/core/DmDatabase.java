package liquibase.database.core;

//import liquibase.database.DatabaseConnection;
//import liquibase.exception.DatabaseException;
//import liquibase.statement.SqlStatement;
//import liquibase.statement.core.RawCallStatement;

public class DmDatabase
//        extends OracleDatabase
{

//    public static final String PRODUCT_NAME = "DM DBMS";
//
//    public String getShortName() {
//        return "dm";
//    }
//
//    protected String getDefaultDatabaseProductName() {
//        return PRODUCT_NAME;
//    }
//
//    public Integer getDefaultPort() {
//        return 5236;
//    }
//
//    public String getDefaultDriver(String url) {
//        return url.startsWith("jdbc:dm") ? "dm.jdbc.driver.DmDriver" : null;
//    }
//
//    public boolean isCorrectDatabaseImplementation(DatabaseConnection var1) throws DatabaseException {
//        return PRODUCT_NAME.equalsIgnoreCase(var1.getDatabaseProductName());
//    }
//
//    public boolean supportsSchemas() {
//        return false;
//    }
//
//    protected SqlStatement getConnectionSchemaNameCallStatement() {
//        return new RawCallStatement("select SYS_CONTEXT('USERENV','CURRENT_SCHEMA') as schema_name from dual");
//    }

}
