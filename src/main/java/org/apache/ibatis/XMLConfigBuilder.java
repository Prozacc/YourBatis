package org.apache.ibatis;

import org.apache.ibatis.mapping.Environment;
import org.w3c.dom.*;
import org.xml.sax.SAXException;

import javax.sql.DataSource;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.InputStream;
import java.security.cert.PolicyNode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class XMLConfigBuilder {

    public final Configuration configuration;
    public InputStream in;

    public XMLConfigBuilder(Configuration configuration) {
        this.configuration = configuration;
    }

    public void xmlParse() throws ParserConfigurationException, IOException, SAXException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        InputStream in = XMLConfigBuilder.class.getClassLoader()
                .getResourceAsStream("org/apache/ibatis/config.xml");

        Environment environ = new Environment();
        Document doc = builder.parse(in);
        Element root = doc.getDocumentElement();
        Element environments = (Element) root.getElementsByTagName("environments").item(0);
        String defaultEnvironment = environments.getAttribute("default");
//        System.out.println(defaultEnvironment);

        Element env = null;
        NodeList environment = environments.getElementsByTagName("environment");
        for (int i = 0; i < environment.getLength(); i++) {
            Element item = (Element) environment.item(i);
            if (item.getAttribute("id").equals(defaultEnvironment)) {
                env = item;
                break;
            }
        }

        Element dataSource = (Element) env.getElementsByTagName("dataSource").item(0);
        String type = dataSource.getAttribute("type");

        NodeList properties = env.getElementsByTagName("property");
        Map<String, String> results = new HashMap<>();
        for (int i = 0; i < properties.getLength(); i++) {
            Element property = (Element) properties.item(i);
            results.put(property.getAttribute("name"), property.getAttribute("value"));
        }
        environ.setType(type);
        environ.setId(defaultEnvironment);
        if ("UNPOOLED".equals(type)) {
            UnpooledDataSource ds = new UnpooledDataSource();
            environ.setDataSource(ds);
            ds.setProperties(results.get("driver"), results.get("url"), results.get("username"), results.get("password"));
        } else {
            PooledDataSource ds = new PooledDataSource();
            environ.setDataSource(ds);
            ds.setProperties(results.get("driver"), results.get("url"), results.get("username"), results.get("password"));
        }
        configuration.setEnvironment(environ);
//        System.out.println(configuration.toString());
    }
}