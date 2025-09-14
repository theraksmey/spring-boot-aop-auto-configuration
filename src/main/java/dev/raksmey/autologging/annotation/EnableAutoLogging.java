package dev.raksmey.autologging.annotation;

import dev.raksmey.autologging.configuration.AutoLoggingAutoConfiguration;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import(AutoLoggingAutoConfiguration.class)
public @interface EnableAutoLogging {
}
