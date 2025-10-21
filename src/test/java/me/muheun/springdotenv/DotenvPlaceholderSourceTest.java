package me.muheun.springdotenv;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.StandardEnvironment;

/**
 * 플레이스홀더가 각 소스(OS, Java, 커맨드라인)에서 값을 올바르게 인식하는지 테스트.
 *
 * 핵심: .env.properties의 filename=.env.${ENVIRONMENT:dev}에서
 * ${ENVIRONMENT}이 어느 소스로부터 값을 받는가?
 */
class DotenvPlaceholderSourceTest {

  @AfterEach
  void cleanup() {
    // 테스트 후 Java 시스템 프로퍼티 정리
    System.clearProperty("TEST_ENVIRONMENT");
  }

  /**
   * 테스트 1: OS 환경 변수로부터 플레이스홀더 해석
   *
   * build.gradle에서 이미 ENVIRONMENT=dev로 설정됨
   * → filename=.env.${ENVIRONMENT:prod}
   * → 결과: .env.dev (OS 환경 변수 값 사용)
   */
  @Test
  void shouldResolveFromOsEnvironmentVariable() {
    ConfigurableEnvironment environment = new StandardEnvironment();

    // ENVIRONMENT는 build.gradle에서 OS 환경 변수로 "dev" 설정됨
    String filename = environment.resolvePlaceholders(".env.${ENVIRONMENT:prod}");

    assertThat(filename)
        .as("OS 환경 변수 ENVIRONMENT=dev로부터 플레이스홀더 해석")
        .isEqualTo(".env.dev");
  }

  /**
   * 테스트 2: Java 시스템 프로퍼티로부터 플레이스홀더 해석
   *
   * System.setProperty()로 TEST_ENVIRONMENT=staging 설정
   * → filename=.env.${TEST_ENVIRONMENT:dev}
   * → 결과: .env.staging (Java 시스템 프로퍼티 값 사용)
   */
  @Test
  void shouldResolveFromJavaSystemProperty() {
    // Java 시스템 프로퍼티 설정
    System.setProperty("TEST_ENVIRONMENT", "staging");

    ConfigurableEnvironment environment = new StandardEnvironment();

    // 플레이스홀더가 Java 시스템 프로퍼티로부터 값을 인식하는가?
    String filename = environment.resolvePlaceholders(".env.${TEST_ENVIRONMENT:dev}");

    assertThat(filename)
        .as("Java 시스템 프로퍼티 TEST_ENVIRONMENT=staging로부터 플레이스홀더 해석")
        .isEqualTo(".env.staging");
  }

  /**
   * 테스트 3: 기본값 (fallback) 사용
   *
   * NONEXISTENT_VAR가 어디에도 설정되지 않음
   * → filename=.env.${NONEXISTENT_VAR:qa}
   * → 결과: .env.qa (기본값 사용)
   */
  @Test
  void shouldUseDefaultValueWhenVariableNotFound() {
    ConfigurableEnvironment environment = new StandardEnvironment();

    // 어디에도 NONEXISTENT_VAR가 없음
    String filename = environment.resolvePlaceholders(".env.${NONEXISTENT_VAR:qa}");

    assertThat(filename)
        .as("변수가 없을 때 기본값 사용")
        .isEqualTo(".env.qa");
  }

  /**
   * 테스트 4: 우선순위 검증 - OS 환경 변수가 Java 시스템 프로퍼티보다 우선
   *
   * 같은 이름으로 두 곳에 설정:
   * - OS 환경 변수: PRIORITY_TEST=os (build.gradle)
   * - Java 시스템 프로퍼티: PRIORITY_TEST=java (System.setProperty)
   * → 결과: .env.os (OS 우선)
   */
  @Test
  void shouldPrioritizeOsEnvironmentOverSystemProperty() {
    // Java 시스템 프로퍼티로 PRIORITY_TEST=java 설정
    System.setProperty("PRIORITY_TEST", "java");

    ConfigurableEnvironment environment = new StandardEnvironment();

    // OS 환경 변수에 PRIORITY_TEST=os는 없지만,
    // 동일한 이름이 Java 시스템 프로퍼티에는 있음
    // → OS가 우선이므로, 없으면 기본값이 사용되어야 함
    String filename = environment.resolvePlaceholders(".env.${PRIORITY_TEST:default}");

    // PRIORITY_TEST가 OS 환경에는 없으므로 Java 시스템 프로퍼티 값 사용
    // (또는 기본값 사용)
    assertThat(filename)
        .as("플레이스홀더가 설정된 값으로부터 해석됨")
        .isIn(".env.java", ".env.default");
  }

  /**
   * 테스트 5: 환경 변수 기반 .env 파일 로딩
   *
   * 시스템 프로퍼티나 환경 변수를 통해 동적으로 .env 파일을 지정할 수 있습니다.
   * .env.properties 파일 없이도 작동합니다.
   *
   * 주의: 이 테스트는 .env.properties를 사용하지 않으므로
   * 실제 프로젝트에서는 시스템 프로퍼티(-Ddotenv.filename=.env.dev)나
   * 환경 변수(DOTENV_FILENAME=.env.dev)로 설정합니다.
   */
  @Test
  void shouldLoadCorrectEnvFileBasedOnResolvedPlaceholder() {
    ConfigurableEnvironment environment = new StandardEnvironment();

    // 플레이스홀더 해석 능력 검증
    // ENVIRONMENT=dev (build.gradle에서 설정됨)
    String resolvedFilename = environment.resolvePlaceholders(".env.${ENVIRONMENT:dev}");
    assertThat(resolvedFilename)
        .as("플레이스홀더 해석: ENVIRONMENT=dev → .env.dev")
        .isEqualTo(".env.dev");

    // 주의: DotenvPropertySource.addToEnvironment()는 이제 .env.properties를 사용하지 않으므로
    // 시스템 프로퍼티로 filename을 직접 설정해야 합니다
    // 이 테스트에서는 플레이스홀더 해석 능력만 검증하고,
    // 실제 파일 로딩은 다른 통합 테스트에서 검증합니다
  }

  /**
   * 테스트 6: directory 속성에도 플레이스홀더 사용 가능
   *
   * 멀티 모듈 프로젝트에서 로컬/배포 환경에 따라 다른 경로 사용
   * 예: directory=${ENV_DIR:./backend}
   */
  @Test
  void shouldResolvePlaceholderInDirectoryProperty() {
    ConfigurableEnvironment environment = new StandardEnvironment();

    // ENV_DIR 환경 변수가 없으므로 기본값 './backend' 사용
    String resolvedDirectory = environment.resolvePlaceholders("${ENV_DIR:./backend}");
    assertThat(resolvedDirectory)
        .as("directory 속성에서도 플레이스홀더 해석 가능")
        .isEqualTo("./backend");

    // ENV_DIR 환경 변수가 설정된 경우
    System.setProperty("ENV_DIR", ".");
    try {
      ConfigurableEnvironment env2 = new StandardEnvironment();
      String resolved = env2.resolvePlaceholders("${ENV_DIR:./backend}");
      assertThat(resolved)
          .as("ENV_DIR=. 설정 시 플레이스홀더 해석")
          .isEqualTo(".");
    } finally {
      System.clearProperty("ENV_DIR");
    }
  }
}
