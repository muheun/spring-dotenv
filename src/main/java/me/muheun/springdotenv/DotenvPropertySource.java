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

/**
 * .env 파일의 환경 변수를 Spring {@link PropertySource}로 제공하는 클래스
 *
 * <p>이 PropertySource는 {@link DotenvPropertyLoader}를 사용하여 .env 파일을 로드하고,
 * Spring 환경에서 {@code ${VARIABLE}} 형식으로 사용할 수 있게 합니다.
 *
 * <p>우선순위: OS 환경 변수 다음으로 높은 우선순위를 가집니다.
 */
public class DotenvPropertySource extends PropertySource<DotenvPropertyLoader> {

    private static final Log log = LogFactory.getLog(DotenvPropertySource.class);

    /**
     * Name of the env {@link PropertySource}.
     */
    public static final String DOTENV_PROPERTY_SOURCE_NAME = "env";

    /**
     * 이름과 설정을 지정하여 DotenvPropertySource를 생성합니다.
     *
     * @param name PropertySource 이름
     * @param dotenvConfig .env 파일 로드 설정
     */
    public DotenvPropertySource(String name, DotenvConfig dotenvConfig) {
        super(name, new DotenvPropertyLoader(dotenvConfig));
    }

    /**
     * 기본 이름으로 DotenvPropertySource를 생성합니다.
     *
     * @param dotenvConfig .env 파일 로드 설정
     */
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

    /**
     * Spring 환경에 DotenvPropertySource를 추가합니다.
     *
     * <p>설정 우선순위에 따라 .env 파일 위치와 이름을 결정하고,
     * OS 환경 변수 다음 우선순위로 PropertySource를 등록합니다.
     *
     * @param environment Spring ConfigurableEnvironment
     */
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
