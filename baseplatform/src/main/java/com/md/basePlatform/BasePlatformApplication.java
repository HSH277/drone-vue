package com.md.basePlatform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot 入口：启动 Web、Shiro、MyBatis 等自动配置。
 * {@link MapperScan} 扫描 MyBatis Mapper 接口所在包。
 */
@SpringBootApplication
@MapperScan("com.md.basePlatform.mapper")
public class BasePlatformApplication {

	public static void main(String[] args) {
		SpringApplication.run(BasePlatformApplication.class, args);
	}

}
