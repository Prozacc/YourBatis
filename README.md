# 第一步：解析XML
Node 是接口，整棵 DOM 树的通用节点接口，`Document`和`Element`都继承它，`NodeList`和`NamedNodeMap`是两种节点的集合
- Document 是整个文档的根节点，文档入口
- Element 标签元素(<configuration>、<environments>)
- Attr 属性（name = "id"），也是Node
- Text 标签之间的文本
- Comment 注释