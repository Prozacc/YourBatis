package org.apache.ibatis.session;

import org.apache.ibatis.Configuration;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.ResultMap;

import javax.sql.DataSource;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static java.lang.Thread.sleep;

public class SimpleExecutor {

    private Configuration configuration;

    public SimpleExecutor(Configuration configuration) {
        this.configuration = configuration;
    }

    public List<Object> query(Connection conn, MappedStatement mappedStatement, Object param) throws ClassNotFoundException, NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException, InterruptedException {
        String resultMapId = mappedStatement.getResultMapId();
        ResultMap resultMap = configuration.getResultMap().get(resultMapId);

        String type = null;
        String resultType = mappedStatement.getResultType();
        if (resultMap != null) {
            String resultMapType = resultMap.getResultMapType();
            type = resultMapType;
        } else {
            type = resultType;
        }
        String sql = mappedStatement.getSql().trim();
//        String parseSql = parseSql(sql, param);
        Class<?> aClass = Class.forName(type);
        Field[] fields = aClass.getDeclaredFields();

        List<Object> list = new ArrayList<>();
        DataSource dataSource = configuration.getEnvironment().getDataSource();
        // sql 中的参数 按顺序写入的
        List<String> names = mappedStatement.getParameterNames();
        try (PreparedStatement ps = conn.prepareStatement(sql)){
            for (int i = 0; i < names.size(); i++) {
                String name = names.get(i);
                Object value = getValue(param, name);
                ps.setObject(i + 1, value);
            }
            try (ResultSet resultSet = ps.executeQuery()) {
                while (resultSet.next()) {
                    // new 一个新对象
                    Object o = aClass.getDeclaredConstructor().newInstance();

                    for (Field field : fields) {
                        field.setAccessible(true);
                        String fieldName = field.getName();
                        if (resultMapId != null) {
                            String mapped = resultMap.getPropertyColumnMap().get(fieldName);
                            if (mapped != null) {
                                fieldName = mapped;
                            }
                        }
                        Object value = resultSet.getObject(fieldName);
                        field.set(o, value);
                    }
                    list.add(o);
                    sleep(2000);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
//        System.out.println(list);
        return list;
    }

    public String parseSql(String sql, List<String> param) {
        String regex = "\\?";
        Pattern compile = Pattern.compile(regex);
        Matcher matcher = compile.matcher(sql);
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (matcher.find() && i < param.size()) {
            matcher.appendReplacement(sb, Matcher.quoteReplacement(param.get(i)));
            i ++;
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    public Object getValue(Object param, String name) throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        if (param == null) return null;

        if (param instanceof Map<?,?> map) {
            return map.get(name);
        }

        if (param instanceof Integer || param instanceof Long || param instanceof String) {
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
}
