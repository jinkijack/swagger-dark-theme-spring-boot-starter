package dev.tiagocarvalho.swaggertheme;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;

/**
 * Permits the theme static resources ({@code /swagger-ui-theme/**}) in the
 * consumer's security chain, preventing Spring Security from blocking the CSS/JS.
 *
 * <p>Legacy build for Spring Boot 2.x. {@link WebSecurityCustomizer} only exists
 * from Spring Security 5.4+ (Spring Boot 2.4+), so this only activates on those
 * versions. On Spring Boot 2.2/2.3 (Security 5.2/5.3) it stays inactive and the
 * consumer must permit {@code /swagger-ui-theme/**} in its own security config.
 */
@Configuration
@ConditionalOnClass(WebSecurityCustomizer.class)
public class SwaggerThemeSecurityConfiguration {

    @Bean
    public WebSecurityCustomizer swaggerThemeWebSecurityCustomizer() {
        return web -> web.ignoring().antMatchers("/swagger-ui-theme/**");
    }
}