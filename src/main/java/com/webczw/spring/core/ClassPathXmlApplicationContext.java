package com.webczw.spring.core;

import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.Node;
import org.dom4j.io.SAXReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClassPathXmlApplicationContext implements ApplicationContext {
    private static final Logger logger = LoggerFactory.getLogger(ClassPathXmlApplicationContext.class);
    // 存储Bean的Map集合
    Map<String, Object> beanMap = new HashMap<>();

    /**
     * 解析xml文件，创建所有Bean实例，并将Bean实例存放到Map集合中
     *
     * @param configLocation spring配置文件的路径。注意：使用ClassPathXmlApplicationContext，配置文件应当放到类路径下。
     */
    public ClassPathXmlApplicationContext(String configLocation) {
        try {
            /**
             * 1. 解析xml文件
             */
            // 这是dom4j解析xml文件的核心对象
            SAXReader reader = new SAXReader();
            // 获取一个输入流，指向配置文件
            InputStream inputStream = ClassLoader.getSystemClassLoader().getResourceAsStream(configLocation);
            // 读取文件
            Document document = reader.read(inputStream);
            /**
             * 2. 获取所有bean标签
             */
            // 获取所有的bean标签，使用两个反斜杠//来获取某标签
            List<Node> nodes = document.selectNodes("//bean");
            /**
             * 3. 遍历bean标签，曝光Bean
             */
            nodes.forEach(node -> {
                try {
                    // 向下转型：为了使用Element接口里更丰富的方法
                    Element element = (Element) node;
                    // 获取id、class属性
                    String id = element.attributeValue("id");
                    String className = element.attributeValue("class");
                    logger.info("beanName={}", id);
                    logger.info("beanClassName={}", className);
                    // 通过反射机制创建对象，将其放入到beanMap集合中，提前曝光。
                    Class<?> clazz = Class.forName(className);
                    // 获取无参构造方法
                    Constructor<?> declaredCon = clazz.getDeclaredConstructor();
                    // 调用无参构造方法实例化Bean
                    Object bean = declaredCon.newInstance();
                    // 将Bean曝光，加入到beanMap集合中
                    beanMap.put(id, bean);
                    // 记录日志
                    logger.info("beanMap: {}", beanMap.toString());
                } catch (Exception e) {
                    logger.error("创建Bean实例失败！", e);
                }
            });
            /**
             * 4. 再次遍历bean标签，给属性赋值
             */
            nodes.forEach(node -> {
                try {
                    // 向下转型：为了使用Element接口里更丰富的方法
                    Element element = (Element) node;
                    // 获取id、class属性
                    String id = element.attributeValue("id");
                    String className = element.attributeValue("class");
                    logger.info("beanName={}", id);
                    logger.info("beanClassName={}", className);
                    // 通过反射机制创建对象，将其放入到beanMap集合中，提前曝光。
                    Class<?> clazz = Class.forName(className);
                    // 获取该bean标签下所有的属性property标签
                    List<Element> propertys = element.elements("property");
                    // 遍历所有的属性标签
                    propertys.forEach(property -> {
                        try {
                            // 获取属性名
                            String propertyName = property.attributeValue("name");
                            // 获取属性类型
                            Field field = clazz.getDeclaredField(propertyName);
                            logger.info("属性名：{}", propertyName);
                            // 获取set方法名  set+属性名第一个字母大写+属性名其余字母小写
                            String setMethodName = "set" + propertyName.toUpperCase().charAt(0) + propertyName.substring(1);
                            // 获取set方法
                            Method setMethod = clazz.getDeclaredMethod(setMethodName, field.getType());
                            // 获取具体的值（简单类型value 和 非简单类型ref）
                            String value = property.attributeValue("value");
                            Object actualValue = null;
                            String ref = property.attributeValue("ref");

                            /**
                             * 说明这个值是简单类型
                             */
                            if (value != null) {
                                // 调用set方法(set方法没有返回值)
                                // 我们myspring框架声明一下：我们只支持这些类型为简单类型
                                // byte short int long float double boolean char
                                // Byte Short Integer Long Float Double Boolean Character
                                // String
                                // 获取属性类型名
                                String propertyTypeSimpleName = field.getType().getSimpleName();
                                switch (propertyTypeSimpleName) {
                                    case "byte":
                                        actualValue = Byte.parseByte(value);
                                        break;
                                    case "short":
                                        actualValue = Short.parseShort(value);
                                        break;
                                    case "int":
                                        actualValue = Integer.parseInt(value);
                                        break;
                                    case "long":
                                        actualValue = Long.parseLong(value);
                                        break;
                                    case "float":
                                        actualValue = Float.parseFloat(value);
                                        break;
                                    case "double":
                                        actualValue = Double.parseDouble(value);
                                        break;
                                    case "boolean":
                                        actualValue = Boolean.parseBoolean(value);
                                        break;
                                    case "char":
                                        actualValue = value.charAt(0);
                                        break;
                                    case "Byte":
                                        actualValue = Byte.valueOf(value);
                                        break;
                                    case "Short":
                                        actualValue = Short.valueOf(value);
                                        break;
                                    case "Integer":
                                        actualValue = Integer.valueOf(value);
                                        break;
                                    case "Long":
                                        actualValue = Long.valueOf(value);
                                        break;
                                    case "Float":
                                        actualValue = Float.valueOf(value);
                                        break;
                                    case "Double":
                                        actualValue = Double.valueOf(value);
                                        break;
                                    case "Boolean":
                                        actualValue = Boolean.valueOf(value);
                                        break;
                                    case "Character":
                                        actualValue = Character.valueOf(value.charAt(0));
                                        break;
                                    case "String":
                                        actualValue = value;
                                }

                                setMethod.invoke(beanMap.get(id), actualValue);
                            }
                            /**
                             * 说明这个值是非简单类型
                             */
                            if (ref != null) {
                                // 调用set方法(set方法没有返回值)
                                setMethod.invoke(beanMap.get(id), beanMap.get(ref));
                            }
                        } catch (Exception e) {
                            logger.error("调用set方法失败！", e);
                        }
                    });
                } catch (Exception e) {
                    logger.error("创建Bean实例失败！", e);
                }
            });
        } catch (Exception e) {
            logger.error("创建Bean实例失败！", e);
        }
    }

    @Override
    public Object getBean(String beanName) {
        return this.beanMap.get(beanName);
    }

    @Override
    public <T> T getBean(Class<T> requiredType) {
        for (Map.Entry<String, Object> entry : this.beanMap.entrySet()) {
            Object bean = entry.getValue();
            if (requiredType.isInstance(bean)) {
                logger.info("根据类型获取Bean实例成功！beanName={}", entry.getKey());
                return (T) bean;
            }
        }
        logger.warn("bean类型不匹配！");
        return null;
    }
}
