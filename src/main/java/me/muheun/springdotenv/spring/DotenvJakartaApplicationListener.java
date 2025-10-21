package me.muheun.springdotenv.spring;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import me.muheun.springdotenv.DotenvPropertySource;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.web.context.WebApplicationContext;

/**
 * Jakarta EE 환경에서 .env 파일을 자동으로 로드하는 리스너
 *
 * <p>웹 애플리케이션 컨텍스트 초기화 시 {@link DotenvPropertySource}를 등록합니다.
 * Jakarta Servlet API를 사용하는 Spring Framework 애플리케이션에서 사용됩니다.
 */
public class DotenvJakartaApplicationListener implements ServletContextListener {

    /**
     * 기본 생성자
     */
    public DotenvJakartaApplicationListener() {
    }

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        Object obj = sce.getServletContext().getAttribute(WebApplicationContext.ROOT_WEB_APPLICATION_CONTEXT_ATTRIBUTE);

        if (obj instanceof ConfigurableApplicationContext context) {
            DotenvPropertySource.addToEnvironment(context.getEnvironment());
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        ServletContextListener.super.contextDestroyed(sce);
    }
}
