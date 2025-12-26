package cn.zbq.gateway.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("cn.zbq.gateway.mapper")
public class MybatisPlusConfig {

}
