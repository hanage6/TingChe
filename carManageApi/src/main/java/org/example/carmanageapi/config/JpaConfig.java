package org.example.carmanageapi.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * JPA 审计配置
 */
@Configuration
@EnableJpaAuditing
public class JpaConfig {
    // JPA 审计配置，自动记录创建时间和更新时间
}
