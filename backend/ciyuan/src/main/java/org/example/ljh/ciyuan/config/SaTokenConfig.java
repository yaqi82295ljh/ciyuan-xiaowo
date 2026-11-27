package org.example.ljh.ciyuan.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaHttpMethod;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor(handle -> {


                    SaRouter.match("/img/**")
                            .notMatch(SaHttpMethod.GET)
                            .check(r -> StpUtil.checkLogin());

                    SaRouter.match("/**")
                            .notMatch(SaHttpMethod.OPTIONS)
                            .notMatch("/img/**")
                            .notMatch("/login", "/register", "/tag", "/health")
                            .check(r -> StpUtil.checkLogin());

                }))
                .addPathPatterns("/**")
                .excludePathPatterns(

                        "/login",
                        "/register",
                        "/tag",
                        "/health",
                        "/uploads/**",
                        "/error"
                );
    }
}
