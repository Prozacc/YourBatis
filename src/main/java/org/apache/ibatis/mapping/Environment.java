package org.apache.ibatis.mapping;

import javax.sql.DataSource;

public class Environment {

    private DataSource dataSource;

    private String id;

    private String type;

    public void setDataSource(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public DataSource getDataSource() {
        return dataSource;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setType(String type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return "Environment{" +
                "dataSource=" + dataSource +
                ", id='" + id + '\'' +
                ", type='" + type + '\'' +
                '}';
    }
}
