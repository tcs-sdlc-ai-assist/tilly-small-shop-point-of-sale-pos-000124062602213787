package com.tillypos.config;

import org.springframework.context.annotation.Configuration;

/**
 * Additional application-level configuration beans.
 *
 * JSON naming convention: DTOs use camelCase Java record fields.
 * Snake-case JSON output (e.g. total_sales_minor) can be achieved by adding
 * {@code spring.jackson.property-naming-strategy: SNAKE_CASE} in application.yml
 * or annotating individual DTOs with
 * {@code @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)}.
 *
 * Currently no additional beans are required beyond those provided by
 * {@link SecurityConfig}.
 */
@Configuration
public class AppConfig {
}
