package org.apache.ibatis;

import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.ResultMap;
import org.w3c.dom.*;
import org.xml.sax.SAXException;

import javax.lang.model.type.ArrayType;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 读取解析 mapper.xml，返回Map<String, ResultMap> 和 Map<String, Statement>
 */
public class XMLMapperBuilder {

    public final Configuration configuration;

    public XMLMapperBuilder(Configuration configuration) {
        this.configuration = configuration;
    }

    public void xmlParse() throws ParserConfigurationException, IOException, SAXException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        InputStream in = XMLConfigBuilder.class.getClassLoader().getResourceAsStream("org/apache/ibatis/mapper.xml");
        Document parse = builder.parse(in);
        NodeList mapper = parse.getElementsByTagName("mapper");
        Element root = parse.getDocumentElement();
        String namespace = root.getAttribute("namespace");

        for (int i = 0; i < mapper.getLength(); i++) {
            Element element = (Element) mapper.item(i);

            walk(element, namespace);
        }
    }

    public void walk(Node node, String namespace) {
        if (node.getNodeType() == Node.ELEMENT_NODE) {
            Element element = (Element) node;
            Map<String, String> attrs = attrs(element);
            if ("insert".equals(element.getTagName()) || "select".equals(element.getTagName()) ||
                "delete".equals(element.getTagName()) || "update".equals(element.getTagName())) {
                List<String> paramNames = new ArrayList<>();
                MappedStatement mappedStatement = new MappedStatement();
                mappedStatement.setSql(parseSql(element.getTextContent(), paramNames));

                mappedStatement.setParameterNames(paramNames);
                mappedStatement.setSqlId(attrs.get("id"));
                String tag = element.getTagName();
                MappedStatement.SqlCommandType commandType = switch (tag) {
                    case "select" -> MappedStatement.SqlCommandType.SELECT;
                    case "insert" -> MappedStatement.SqlCommandType.INSERT;
                    case "update" -> MappedStatement.SqlCommandType.UPDATE;
                    case "delete" -> MappedStatement.SqlCommandType.DELETE;
                    default -> throw new IllegalArgumentException("未知语句标签：" + tag);
                };
                mappedStatement.setSqlCommandType(commandType);
                mappedStatement.setParameterType(attrs.get("parameterType"));
                mappedStatement.setResultType(attrs.get("resultType"));

                String fullId = namespace + "." + attrs.get("id");
                String resultMap = attrs.get("resultMap");
                if (resultMap != null) {
                    mappedStatement.setResultMapId(fullId + "." + resultMap);
                }
                configuration.getMappedStatementMap().put(fullId, mappedStatement);
            }

            if ("resultMap".equals(element.getTagName())) {
                ResultMap resultMap = new ResultMap();
                resultMap.setResultMapType(attrs.get("type"));
                String fullId = namespace + "." + attrs.get("id");
                resultMap.setResultMapId(fullId);
                NodeList childNodes = element.getChildNodes();
                for (int i = 0; i < childNodes.getLength(); i++) {
                    Node item = childNodes.item(i);
                    if (item.getNodeType() != Node.ELEMENT_NODE) {
                        continue;
                    }
                    Element child = (Element) item;
                    String tagName = child.getTagName();
                    if ("id".equals(tagName) || "result".equals(tagName)) {
                        resultMap.getPropertyColumnMap().put(child.getAttribute("property"), child.getAttribute("column"));
                    }
                }
                configuration.getResultMap().put(fullId, resultMap);
            }
        }
//        System.out.println(configuration.toString());
        NodeList children = node.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            walk(children.item(i), namespace);
        }
    }

    public Map<String, String> attrs(Element element) {
        NamedNodeMap namedNodeMap = element.getAttributes();
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < namedNodeMap.getLength(); i++) {
            Node item = namedNodeMap.item(i);
//            System.out.println("item:" + item);
            map.put(item.getNodeName(), item.getNodeValue());
        }
        return map;
    }

    public String parseSql(String sql, List<String> paramNames) {
        Pattern pattern = Pattern.compile("#\\{(\\w+)\\}");
        Matcher matcher = pattern.matcher(sql);
        StringBuilder sb = new StringBuilder();

        while (matcher.find()) {
            paramNames.add(matcher.group(1));
            matcher.appendReplacement(sb, "?");
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

}
