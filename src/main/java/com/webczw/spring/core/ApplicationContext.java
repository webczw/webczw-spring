package com.webczw.spring.core;

public interface ApplicationContext {
    /**
     * 根据beanName获取bean
     * @param beanName bean名称
     * @return 返回对应的bean实例
     */
    Object getBean(String beanName);

    /**
     * 根据bean类型获取bean
     * @param requiredType bean类型
     * @return 获取对应的bean实例
     */
    <T> T getBean(Class<T> requiredType);
}
