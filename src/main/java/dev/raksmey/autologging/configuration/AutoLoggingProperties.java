package dev.raksmey.autologging.configuration;


import org.springframework.boot.context.properties.ConfigurationProperties;



@ConfigurationProperties(prefix = "raksmey.auto-logging")
public class AutoLoggingProperties {
    private boolean enabled = true;
    private Level level = Level.INFO;
    private int maxPayloadLength = 1000;
    private boolean logHeaders = true;
    private boolean maskSensitiveData = true;
    private String[] sensitiveFields = {"password", "token", "secret", "authorization"};
    private String[] excludePatterns = {"/swagger-ui/**", "/v3/api-docs/**", "/webjars/**"};
    private boolean excludeTemplateExpressions = true; // Add this new property

    public enum Level {
        TRACE, DEBUG, INFO, WARN, ERROR
    }

    // Getters and setters
    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Level getLevel() {
        return level;
    }

    public void setLevel(Level level) {
        this.level = level;
    }

    public int getMaxPayloadLength() {
        return maxPayloadLength;
    }

    public void setMaxPayloadLength(int maxPayloadLength) {
        this.maxPayloadLength = maxPayloadLength;
    }

    public boolean isLogHeaders() {
        return logHeaders;
    }

    public void setLogHeaders(boolean logHeaders) {
        this.logHeaders = logHeaders;
    }

    public boolean isMaskSensitiveData() {
        return maskSensitiveData;
    }

    public void setMaskSensitiveData(boolean maskSensitiveData) {
        this.maskSensitiveData = maskSensitiveData;
    }

    public String[] getSensitiveFields() {
        return sensitiveFields;
    }

    public void setSensitiveFields(String[] sensitiveFields) {
        this.sensitiveFields = sensitiveFields;
    }

    public String[] getExcludePatterns() {
        return excludePatterns;
    }

    public void setExcludePatterns(String[] excludePatterns) {
        this.excludePatterns = excludePatterns;
    }

    public boolean isExcludeTemplateExpressions() {
        return excludeTemplateExpressions;
    }

    public void setExcludeTemplateExpressions(boolean excludeTemplateExpressions) {
        this.excludeTemplateExpressions = excludeTemplateExpressions;
    }
}