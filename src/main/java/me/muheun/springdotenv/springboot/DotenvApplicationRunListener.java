package me.muheun.springdotenv.springboot;

import me.muheun.springdotenv.DotenvPropertySource;
import org.springframework.boot.ConfigurableBootstrapContext;
import org.springframework.boot.SpringApplicationRunListener;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.ConfigurableEnvironment;

/**
 * Spring Boot 애플리케이션 시작 시 .env 파일을 자동으로 로드하는 리스너
 *
 * <p>{@code META-INF/spring.factories}를 통해 자동으로 등록되며,
 * {@code environmentPrepared} 단계에서 {@link DotenvPropertySource}를 Spring 환경에 추가합니다.
 *
 * <p>이 리스너는 {@code application.properties/yml}이 로드되기 전에 실행되어
 * .env 파일의 환경 변수를 먼저 로드합니다.
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
public class DotenvApplicationRunListener implements SpringApplicationRunListener {

    /**
     * 기본 생성자
     */
    public DotenvApplicationRunListener() {
    }

    /**
     * Add the {@link DotenvPropertySource} to the application's environment.
     *
     * @param bootstrapContext the bootstrap context
     * @param environment      the environment
     */
    @Override
    public void environmentPrepared(ConfigurableBootstrapContext bootstrapContext, ConfigurableEnvironment environment) {
        DotenvPropertySource.addToEnvironment(environment);
        SpringApplicationRunListener.super.environmentPrepared(bootstrapContext, environment);
    }
}
