package dev.tiagocarvalho.swaggertheme;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Auto-configuration that injects the theme toggle button (light/dark) and the
 * corresponding static resources into the Swagger UI HTML page, since
 * springdoc-openapi does not expose a native theming mechanism.
 *
 * <p>Legacy build for Spring Boot 2.x: uses the {@code javax.servlet} namespace,
 * registers through {@code META-INF/spring.factories} and only activates when
 * springdoc-openapi 1.x ({@code org.springdoc.core.SwaggerUiConfigProperties}) is
 * present on the consumer's classpath.
 */
@Configuration
@ConditionalOnClass(name = "org.springdoc.core.SwaggerUiConfigProperties")
public class SwaggerThemeAutoConfiguration implements WebMvcConfigurer {

    /**
     * Explicitly registers the theme resources directory, ensuring the mapping
     * even when the default static mapping of {@code classpath:/static/} is not
     * active in the consumer's context.
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/swagger-ui-theme/**")
                .addResourceLocations("classpath:/static/swagger-ui-theme/");
    }

    @Bean
    public FilterRegistrationBean<Filter> swaggerUiThemeFilter() {
        FilterRegistrationBean<Filter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new SwaggerUiThemeFilter());
        registration.addUrlPatterns("/swagger-ui/index.html");
        return registration;
    }

    /**
     * Filter that rewrites the Swagger UI HTML, inserting the theme CSS and the
     * toggle button script while honoring the consumer's context-path.
     */
    private static class SwaggerUiThemeFilter implements Filter {

        @Override
        public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
                throws IOException, ServletException {
            ContentCachingResponseWrapper wrappedResponse =
                    new ContentCachingResponseWrapper((HttpServletResponse) response);

            chain.doFilter(request, wrappedResponse);

            String contextPath = ((HttpServletRequest) request).getContextPath();
            String headInjection =
                    "<link rel=\"stylesheet\" type=\"text/css\" href=\""
                            + contextPath + "/swagger-ui-theme/theme.css\">"
                            + "<script>(function(){try{if(localStorage.getItem('swagger-ui-theme')==='dark')"
                            + "{document.documentElement.classList.add('dark-theme');}}catch(e){}})();</script>";
            String bodyInjection =
                    "<script src=\"" + contextPath + "/swagger-ui-theme/theme-toggle.js\"></script>";

            String html = new String(wrappedResponse.getContentAsByteArray(), StandardCharsets.UTF_8);
            html = html.replace("</head>", headInjection + "</head>");
            html = html.replace("</body>", bodyInjection + "</body>");

            byte[] modified = html.getBytes(StandardCharsets.UTF_8);
            response.setContentLength(modified.length);
            response.getOutputStream().write(modified);
        }
    }
}