package org.example.ljh.ciyuan.config;

import com.baomidou.mybatisplus.autoconfigure.ConfigurationCustomizer;
import com.github.pagehelper.PageInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class MybatisPlusConfig {

    @Bean
    public ConfigurationCustomizer pageHelperCustomizer() {
        PageInterceptor interceptor = new PageInterceptor();
        return configuration -> configuration.addInterceptor(interceptor);
    }
}
