package org.apache.ibatis;

import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.ResultMap;

import java.util.HashMap;
import java.util.Map;

/**
 * 容器：持有数据源和两个map
 */
public class Configuration {

    private Environment Environment;

    private Map<String, MappedStatement> mappedStatementMap = new HashMap<>();

    private Map<String, ResultMap> resultMap = new HashMap<>();

    public void setEnvironment(Environment environment) {
        Environment = environment;
    }

    public Environment getEnvironment() {
        return Environment;
    }

    public void setMappedStatementMap(Map<String, MappedStatement> mappedStatementMap) {
        this.mappedStatementMap = mappedStatementMap;
    }

    public Map<String, MappedStatement> getMappedStatementMap() {
        return mappedStatementMap;
    }

    public void setResultMap(Map<String, ResultMap> resultMap) {
        this.resultMap = resultMap;
    }

    public Map<String, ResultMap> getResultMap() {
        return resultMap;
    }

    @Override
    public String toString() {
        return "Configuration{" +
                "Environment='" + Environment + '\'' +
                ", mappedStatementMap=" + mappedStatementMap +
                ", resultMap=" + resultMap +
                '}';
    }
}
