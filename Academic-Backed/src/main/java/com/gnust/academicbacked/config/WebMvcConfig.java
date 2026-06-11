package com.gnust.academicbacked.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;

@Slf4j
@Configuration
public class WebMvcConfig {

    @Bean
    public Docket createRestApi() {
        log.info("查看接口文档: http://localhost:8080/doc.html");
        return new Docket(DocumentationType.OAS_30)
                .apiInfo(apiInfo())
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.gnust.academicbacked.controller"))
                .paths(PathSelectors.any())
                .build();
    }

    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("学霸到家-微信小程序")
                .description("后台接口文档")
                .contact(new Contact("kirami", "https://github.com/wod-mu", "<YOUR_EMAIL@qq.com>"))
                .version("1.0")
                .build();
    }
}