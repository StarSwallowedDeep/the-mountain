package com.themountain.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;
import java.util.Locale;

@Configuration
public class WebConfig {

    @Value("${upload.dir:/uploads}")
    private String uploadDir;

    private final ReferenceDeleteGuardInterceptor referenceDeleteGuard;
    private final ListQueryInterceptor listQueryInterceptor;
    private final AdminRoleInterceptor adminRoleInterceptor;

    public WebConfig(ReferenceDeleteGuardInterceptor referenceDeleteGuard, ListQueryInterceptor listQueryInterceptor, AdminRoleInterceptor adminRoleInterceptor) {
        this.referenceDeleteGuard = referenceDeleteGuard;
        this.listQueryInterceptor = listQueryInterceptor;
        this.adminRoleInterceptor = adminRoleInterceptor;
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(org.springframework.web.servlet.config.annotation.InterceptorRegistry registry) {
                registry.addInterceptor(referenceDeleteGuard).addPathPatterns("/api/**");
                registry.addInterceptor(listQueryInterceptor).addPathPatterns("/api/**");
                registry.addInterceptor(adminRoleInterceptor).addPathPatterns("/api/**");
            }

            @Override
            public void addResourceHandlers(org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry registry) {
                String location = "file:" + uploadDir + (uploadDir.endsWith("/") ? "" : "/");
                registry.addResourceHandler("/uploads/**")
                        .addResourceLocations(location)
                        .resourceChain(true)
                        .addResolver(new PathResourceResolver() {
                            @Override
                            protected Resource getResource(String resourcePath, Resource resourceLocation) throws IOException {
                                // 결재 첨부(/uploads/approvals/)는 정적 서빙하지 않고 다운로드 API 로만 내려준다.
                                String clean = StringUtils.cleanPath(resourcePath).replaceFirst("^/+", "").toLowerCase(Locale.ROOT);
                                if (clean.equals("approvals") || clean.startsWith("approvals/")) return null;
                                return super.getResource(resourcePath, resourceLocation);
                            }
                        });
            }

            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOrigins("http://localhost:5173", "http://localhost:5174")
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*");
            }
        };
    }
}
