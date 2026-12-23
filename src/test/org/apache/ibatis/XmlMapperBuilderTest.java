package org.apache.ibatis;

import org.junit.Test;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.util.concurrent.locks.Condition;

public class XmlMapperBuilderTest {

    @Test
    public void xmlMapperTest() throws ParserConfigurationException, IOException, SAXException {
        Configuration configuration = new Configuration();
        XMLMapperBuilder builder = new XMLMapperBuilder(configuration);
        builder.xmlParse();
    }
}
