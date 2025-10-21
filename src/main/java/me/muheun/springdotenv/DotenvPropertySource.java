package me.muheun.springdotenv;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.PropertyResolver;
import org.springframework.core.env.PropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.log.LogMessage;

import java.util.Objects;
import java.util.Properties;

public class DotenvPropertySource extends PropertySource<DotenvPropertyLoader> {

    private static final Log log = LogFactory.getLog(DotenvPropertySource.class);

    /**
     * Name of the env {@link PropertySource}.
     */
    public static final String DOTENV_PROPERTY_SOURCE_NAME = "env";

    public DotenvPropertySource(String name, DotenvConfig dotenvConfig) {
        super(name, new DotenvPropertyLoader(dotenvConfig));
    }

    public DotenvPropertySource(DotenvConfig dotenvConfig) {
        this(DOTENV_PROPERTY_SOURCE_NAME, dotenvConfig);
    }

    /**
     * Return the value associated with the given name, or {@code null} if not found.
     *
     * @param name the property to find
     * @see PropertyResolver#getRequiredProperty(String)
     */
    @Override
    public Object getProperty(String name) {
        Object value = getSource().getValue(name);

        if (Objects.nonNull(value)) {
            log.trace(LogMessage.format("Got env property for \"%s\"", name));
        }

        return value;
    }

    public static void addToEnvironment(ConfigurableEnvironment environment) {
        // Properties 로드 및 플레이스홀더 해석
        Properties properties = DotenvConfigProperties.loadProperties();
        Properties resolvedProperties = resolvePlaceholders(environment, properties);

        DotenvConfig dotenvConfig = new DotenvConfig(resolvedProperties);
        DotenvPropertySource dotenvPropertySource = new DotenvPropertySource(dotenvConfig);

        log.info(LogMessage.format("Initialized Dotenv with %s", dotenvConfig));

        if (dotenvConfig.systemProperties()) {
            log.trace("Dotenv environment available as system properties");
        } else {
            environment.getPropertySources()
                    .addAfter(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME, dotenvPropertySource);

            log.trace("DotenvPropertySource added to Environment");
        }
    }

    /**
     * Properties의 각 값에서 Spring 플레이스홀더 (${...}) 를 해석합니다.
     * 예: ${ENVIRONMENT:dev} -> 환경 변수 ENVIRONMENT 값 또는 기본값 'dev'
     *
     * @param environment Spring ConfigurableEnvironment
     * @param properties  해석할 Properties
     * @return 플레이스홀더가 해석된 Properties
     */
    private static Properties resolvePlaceholders(ConfigurableEnvironment environment, Properties properties) {

        Properties resolved = new Properties();

        for (String key : properties.stringPropertyNames()) {
            String value = properties.getProperty(key);

            if (Objects.nonNull(value)) {
                try {
                    // Spring의 resolvePlaceholders 사용하여 ${...} 형태의 플레이스홀더 해석
                    String resolvedValue = environment.resolvePlaceholders(value);
                    resolved.setProperty(key, resolvedValue);

                    if (!value.equals(resolvedValue)) {
                        log.trace(LogMessage.format(
                                "Resolved placeholder in '%s': '%s' -> '%s'",
                                key, value, resolvedValue));
                    }
                } catch (Exception e) {
                    // 플레이스홀더 해석 실패 시 원본 값 사용
                    log.warn(LogMessage.format(
                            "Failed to resolve placeholder in '%s' with value '%s': %s, using original value",
                            key, value, e.getMessage()));
                    resolved.setProperty(key, value);
                }
            } else {
                resolved.setProperty(key, value);
            }
        }

        return resolved;
    }
}
