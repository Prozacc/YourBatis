package org.apache.ibatis.mapping;

import java.util.LinkedHashMap;
import java.util.Map;

public class ResultMap {

    private String resultMapId;

    private String resultMapType;

    private Map<String, String> propertyColumnMap = new LinkedHashMap<>();

    public void setResultMapId(String resultMapId) {
        this.resultMapId = resultMapId;
    }

    public void setResultMapType(String resultMapType) {
        this.resultMapType = resultMapType;
    }

    public void setPropertyColumnMap(Map<String, String> propertyColumnMap) {
        this.propertyColumnMap = propertyColumnMap;
    }

    public String getResultMapId() {
        return resultMapId;
    }

    public String getResultMapType() {
        return resultMapType;
    }

    public Map<String, String> getPropertyColumnMap() {
        return propertyColumnMap;
    }
}
