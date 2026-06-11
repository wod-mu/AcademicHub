package com.gnust.academicbacked.config;


import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.druid.support.http.StatViewServlet;
import com.alibaba.druid.support.http.WebStatFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class DruidConfig {
    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    @Value("${spring.datasource.url}")
    private String url;

    @Value("${spring.datasource.driver-class-name}")
    private String driverClassName;

    @Bean
    @ConfigurationProperties("spring.datasource")
    public DataSource druid() {
        return new DruidDataSource();
    }

    //配置Druid的监控
    //1、配置一个管理后台的Servlet

    @Bean
    public ServletRegistrationBean druidServlet() {
        ServletRegistrationBean servlet = new ServletRegistrationBean(new StatViewServlet(), "/druid/*");
        // IP白名单
        servlet.addInitParameter("allow", "127.0.0.1");
        servlet.addInitParameter("allow", "");
        // IP黑名单 (共同存在时，deny优先于allow)
        //servlet.addInitParameter("deny","192.168.1.100");
        //控制台管理用户
        servlet.addInitParameter("loginUsername", username);
        servlet.addInitParameter("loginPassword", password);
        //是否能够重置数据
        servlet.addInitParameter("resetEnable", "false");
        return servlet;
    }

    //2、配置一个druid的filter
    @Bean
    public FilterRegistrationBean filterRegistrationBean() {
        FilterRegistrationBean filter = new FilterRegistrationBean();
        filter.setFilter(new WebStatFilter());
        filter.addUrlPatterns("/*");
        filter.addInitParameter("exclusions", "*.js,*.css,/druid/*,/jdbc/*");
        return filter;
    }


}
