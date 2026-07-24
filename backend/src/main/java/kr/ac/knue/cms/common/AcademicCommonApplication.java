package kr.ac.knue.cms.common;

import kr.ac.knue.cms.common.auth.RoleAccessInterceptor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
public class AcademicCommonApplication {
    public static void main(String[] args) {
        SpringApplication.run(AcademicCommonApplication.class, args);
    }

    @Bean
    WebMvcConfigurer webMvcConfigurer(RoleAccessInterceptor roleAccessInterceptor) {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(InterceptorRegistry registry) {
                registry.addInterceptor(roleAccessInterceptor).addPathPatterns("/api/**");
            }
        };
    }
}
