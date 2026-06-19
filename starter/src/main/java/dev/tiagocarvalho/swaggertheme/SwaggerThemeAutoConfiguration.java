package dev.tiagocarvalho.swaggertheme;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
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
 * <p>Only activates when springdoc-openapi (webmvc-ui) is present on the
 * consumer's classpath.
 */
@AutoConfiguration
@ConditionalOnClass(name = "org.springdoc.core.properties.SwaggerUiConfigProperties")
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