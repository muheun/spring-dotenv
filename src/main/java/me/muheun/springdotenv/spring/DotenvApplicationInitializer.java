package me.muheun.springdotenv.spring;

import me.muheun.springdotenv.DotenvPropertySource;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Spring Framework용 .env 파일 자동 로더
 *
 * <p>일반 Spring Framework 애플리케이션에서 {@link DotenvPropertySource}를 자동으로 등록합니다.
 * Spring Boot가 아닌 환경에서 사용됩니다.
 *
 * <p>사용 방법: {@code web.xml}이나 {@code AbstractContextLoaderInitializer}에서 등록
 */
public class DotenvApplicationInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    /**
     * 기본 생성자
     */
    public DotenvApplicationInitializer() {
    }

    /**
     * Initialize the given application context.
     *
     * @param applicationContext the application to configure
     */
    @Override
    public void initialize(final ConfigurableApplicationContext applicationContext) {
        DotenvPropertySource.addToEnvironment(applicationContext.getEnvironment());
    }
}
