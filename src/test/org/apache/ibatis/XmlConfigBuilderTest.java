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
import java.util.List;
import java.util.concurrent.CountDownLatch;

import static java.time.LocalTime.now;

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
//            System.out.println(connection.getMetaData().getDatabaseProductName());
            connection.commit();
        }
//        ds.getConnection("root", "root");
    }

    @Test
    public void regexTest() {
        Configuration configuration = new Configuration();
        XMLMapperBuilder mapperBuilder = new XMLMapperBuilder(configuration);

    }

    @Test
    public void selectTest() throws ParserConfigurationException, IOException, SAXException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException, ClassNotFoundException, SQLException {
        Configuration configuration = new Configuration();

        new XMLConfigBuilder(configuration).xmlParse();
        new XMLMapperBuilder(configuration).xmlParse();

        DefaultSqlSession session = new DefaultSqlSession(configuration);
        User us1 = new User("4", "里斯", 23);
        User us2 = new User("5", "王武", 24);
        try {
            session.update("user.insert", us1);
            session.update("user.insert", us2);
            session.commit();
        } catch (SQLException e) {
            session.rollback();
        } finally {
            session.close();
        }
//        session.update("user.updateAge", us1);
//        session.selectOne("user.selectById", 1);
    }

    @Test
    public void pooledTest() throws Exception {
        Configuration configuration = new Configuration();
        new XMLConfigBuilder(configuration).xmlParse();
        new XMLMapperBuilder(configuration).xmlParse();

        int n = 10;                       // 改成 6 会触发“连接池已满”
        CountDownLatch start = new CountDownLatch(1);
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            final int id = i;
            Thread t = new Thread(() -> {
                try {
                    start.await();
                    System.out.println(now() + " [" + Thread.currentThread().getName() + "] 准备执行查询");
                    DefaultSqlSession session = new DefaultSqlSession(configuration);
                    User u = session.selectOne("user.selectById", 1);
                    System.out.println(now() + " [" + Thread.currentThread().getName() + "] 查询完成，开始占用连接模拟 SQL 耗时");
                    Thread.sleep(10000);
                    session.commit();
                    session.close();     // 连接回 idle
                    System.out.println(now() + " [" + Thread.currentThread().getName() + "] 已归还连接");
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }, "T" + i);
            threads.add(t);
            t.start();
        }
        start.countDown();
        for (Thread t : threads) {
            t.join();
        }
    }

// queryConnectionId: c.createStatement().executeQuery("select connection_id()")

}
