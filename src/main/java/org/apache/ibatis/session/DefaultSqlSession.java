package org.apache.ibatis.session;

import org.apache.ibatis.Configuration;
import org.apache.ibatis.mapping.MappedStatement;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class DefaultSqlSession {

    private final Configuration configuration;

    private Connection connection;

    private Connection getConnection() throws SQLException {
        if (connection == null) {
            connection = configuration.getEnvironment().getDataSource().getConnection();
            connection.setAutoCommit(false);
        }
        return connection;
    }
    public DefaultSqlSession(Configuration configuration) {
        this.configuration = configuration;
    }

    public <T> T selectOne(String statementId, Object param) throws ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException, SQLException, InterruptedException {
        MappedStatement mappedStatement = configuration.getMappedStatementMap().get(statementId);
        List<Object> list = new SimpleExecutor(configuration).query(getConnection(), mappedStatement, param);
        if (list == null || list.isEmpty()) return null;
        if (list.size() > 1) {
            throw new RuntimeException("selectOne 期望 1 条结果，实际 " + list.size() + "条");
        }
        return (T) list.get(0);
    }

    public <T> int update(String statementId, Object param) throws InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        MappedStatement mappedStatement = configuration.getMappedStatementMap().get(statementId);
        String sql = mappedStatement.getSql().trim();
        List<String> names = mappedStatement.getParameterNames();
        try (PreparedStatement ps = getConnection().prepareStatement(sql)
        ){
            for (int i = 0; i < names.size(); i++) {
                ps.setObject(i + 1, getValue(param, names.get(i)));
            }
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
    }

    public Object getValue(Object param, String name) throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        if (param == null) return null;

        if (param instanceof Map<?, ?> map) {
            return map.get(name);
        }

        if (param instanceof Integer || param instanceof String) {
            return param;
        }

        try {
            Field field = param.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(param);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            String getter = "get" + Character.toUpperCase(name.charAt(0)) + name.substring(1);
            return param.getClass().getMethod(getter).invoke(param);
        }

    }

    public void commit() throws SQLException {
        if (connection != null) {
            connection.commit();
        }
    }

    public void rollback() throws SQLException {
        if (connection != null) {
            connection.rollback();
        }
    }

    public void close() throws SQLException {
        if (connection != null) {
            connection.close();
        }
        connection = null;
    }
}
