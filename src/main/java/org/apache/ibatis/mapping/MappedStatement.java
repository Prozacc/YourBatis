package org.apache.ibatis.mapping;

import java.util.List;

public class MappedStatement {

    private String sqlId;

    private SqlCommandType sqlCommandType;

    private String sql;

    private String parameterType;

    private List<String> parameterNames;

    private String resultType;

    private String resultMapId;

    public enum SqlCommandType{
        SELECT,
        INSERT,
        UPDATE,
        DELETE
    }

    public List<String> getParameterNames() {
        return parameterNames;
    }

    public void setParameterNames(List<String> parameterNames) {
        this.parameterNames = parameterNames;
    }

    public String getSql() {
        return sql;
    }

    public String getParameterType() {
        return parameterType;
    }

    public String getResultMapId() {
        return resultMapId;
    }

    public String getResultType() {
        return resultType;
    }

    public String getSqlId() {
        return sqlId;
    }

    public SqlCommandType getSqlCommandTyp() {
        return sqlCommandType;
    }

    public void setResultMapId(String resultMapId) {
        this.resultMapId = resultMapId;
    }

    public void setParameterType(String parameterType) {
        this.parameterType = parameterType;
    }

    public void setSql(String sql) {
        this.sql = sql;
    }

    public void setResultType(String resultType) {
        this.resultType = resultType;
    }

    public void setSqlCommandType(SqlCommandType sqlCommandType) {
        this.sqlCommandType = sqlCommandType;
    }

    public void setSqlId(String sqlId) {
        this.sqlId = sqlId;
    }

    @Override
    public String toString() {
        return "MappedStatement{" +
                "sqlId='" + sqlId + '\'' +
                ", sqlCommandType=" + sqlCommandType +
                ", sql='" + sql + '\'' +
                ", parameterType='" + parameterType + '\'' +
                ", resultType='" + resultType + '\'' +
                ", resultMapId='" + resultMapId + '\'' +
                '}';
    }
}
