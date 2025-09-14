package dev.raksmey.autologging.configuration;


import dev.raksmey.autologging.aspect.LoggingAspect;
import dev.raksmey.autologging.filter.RequestResponseLoggingFilter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableConfigurationProperties(AutoLoggingProperties.class)
@ConditionalOnProperty(value = "raksmey.auto-logging.enabled", havingValue = "true", matchIfMissing = true)
public class AutoLoggingAutoConfiguration {

    private final AutoLoggingProperties properties;

    public AutoLoggingAutoConfiguration(AutoLoggingProperties properties) {
        this.properties = properties;
    }

    @Bean
    @ConditionalOnMissingBean
    public LoggingAspect loggingAspect() {
        return new LoggingAspect(properties);
    }

    @Bean
    @ConditionalOnMissingBean
    public RequestResponseLoggingFilter requestResponseLoggingFilter() {
        return new RequestResponseLoggingFilter(properties);
    }
}
