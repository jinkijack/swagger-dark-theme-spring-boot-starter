package dev.tiagocarvalho.swaggertheme;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;

/**
 * Permits the theme static resources ({@code /swagger-ui-theme/**}) in the
 * consumer's security chain, preventing Spring Security from blocking the CSS/JS.
 *
 * <p>Only activates when Spring Security is present on the classpath. This way the
 * consumer does not need to add anything to its own {@code SecurityConfig}.
 */
@AutoConfiguration
@ConditionalOnClass(WebSecurityCustomizer.class)
public class SwaggerThemeSecurityConfiguration {

    @Bean
    public WebSecurityCustomizer swaggerThemeWebSecurityCustomizer() {
        return web -> web.ignoring().requestMatchers("/swagger-ui-theme/**");
    }
}