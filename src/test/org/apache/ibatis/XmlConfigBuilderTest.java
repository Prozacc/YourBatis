package org.apache.ibatis;

import org.apache.ibatis.session.DefaultSqlSession;
import org.junit.Test;
import org.w3c.dom.*;
import org.xml.sax.SAXException;

import javax.sql.DataSource;
import javax.xml.crypto.Data;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;

public class XmlConfigBuilderTest {

    @Test
    public void xmlTest() throws ParserConfigurationException, IOException, SAXException, SQLException {
        Configuration configuration = new Configuration();

        XMLConfigBuilder configBuilder = new XMLConfigBuilder(configuration);
        configBuilder.xmlParse();

        XMLMapperBuilder mapperBuilder = new XMLMapperBuilder(configuration);
        mapperBuilder.xmlParse();

        DataSource ds = configBuilder.configuration.getEnvironment().getDataSource();
        try (Connection connection = ds.getConnection();) {
            System.out.println(connection.getMetaData().getDatabaseProductName());
        }
//        ds.getConnection("root", "root");
    }

    @Test
    public void regexTest() {
        Configuration configuration = new Configuration();
        XMLMapperBuilder mapperBuilder = new XMLMapperBuilder(configuration);

    }

    @Test
    public void selectTest() throws ParserConfigurationException, IOException, SAXException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        Configuration configuration = new Configuration();

        new XMLConfigBuilder(configuration).xmlParse();
        new XMLMapperBuilder(configuration).xmlParse();

        DefaultSqlSession session = new DefaultSqlSession(configuration);
        User us1 = new User("1", "里斯", 23);
        session.update("user.updateAge", us1);
//        User user = session.selectOne("user.selectById", 3);
//        System.out.println(user.toString());
    }
}
