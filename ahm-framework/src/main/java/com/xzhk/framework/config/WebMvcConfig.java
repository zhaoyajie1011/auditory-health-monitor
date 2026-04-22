package com.xzhk.framework.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;

/**
 * Spring MVC 静态资源配置
 * 前后端一体部署：Vue 打包产物放在 classpath:/static/
 * 所有未匹配到后端接口的 GET 请求均 fallback 到 index.html，
 * 由 Vue Router 接管路由（history 模式 SPA 支持）。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private static final String STATIC_LOCATION = "classpath:/static/";
    private static final String INDEX_HTML = "/static/index.html";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations(STATIC_LOCATION)
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String resourcePath, Resource location) throws IOException {
                        Resource resource = location.createRelative(resourcePath);
                        // 文件存在则直接返回（JS/CSS/图片等静态资源）
                        if (resource.exists() && resource.isReadable()) {
                            return resource;
                        }
                        // 文件不存在则 fallback 到 index.html，交由 Vue Router 处理
                        ClassPathResource indexHtml = new ClassPathResource(INDEX_HTML);
                        return indexHtml.exists() ? indexHtml : null;
                    }
                });
    }
}

