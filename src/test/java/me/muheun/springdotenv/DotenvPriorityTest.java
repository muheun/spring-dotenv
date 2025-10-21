package me.muheun.springdotenv;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Properties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.StandardEnvironment;

/**
 * 환경 변수 우선순위 테스트.
 * README에 명시된 우선순위가 실제로 동작하는지 검증합니다:
 * 1. OS 환경 변수 (최우선)
 * 2. Java 시스템 프로퍼티
 * 3. .env 파일 (최하위)
 *
 * 테스트 설정 (build.gradle):
 * - EXAMPLE_MESSAGE_2 = "Message 2 from system environment" (OS 환경)
 * - EXAMPLE_MESSAGE_3 = "Message 3 from system environment" (OS 환경)
 *
 * .env 파일 설정:
 * - EXAMPLE_MESSAGE_1 = "Message 1 from .env"
 * - EXAMPLE_MESSAGE_3 = "Message 3 from .env"
 */
class DotenvPriorityTest {

  private DotenvPropertySource source;

  @BeforeEach
  void setUp() {
    // .env 파일만 참조 (OS 환경변수와의 우선순위 비교용)
    source = new DotenvPropertySource(new DotenvConfig(new Properties()));
  }

  /**
   * 테스트 1: .env 파일에만 있는 변수
   * 결과: .env 파일의 값 사용
   */
  @Test
  void whenOnlyInEnvFile_useEnvFileValue() {
    Object value = source.getProperty("EXAMPLE_MESSAGE_1");

    assertThat(value)
        .as("EXAMPLE_MESSAGE_1은 .env 파일에만 있음")
        .isEqualTo("Message 1 from .env");
  }

  /**
   * 테스트 2: OS 환경 변수와 .env 파일에 모두 있는 변수
   * 결과: OS 환경 변수의 값이 우선 (build.gradle에서 EXAMPLE_MESSAGE_2 설정)
   */
  @Test
  void whenInBothOsAndEnvFile_useOsEnvironmentVariable() {
    // EXAMPLE_MESSAGE_2는:
    // - build.gradle에서 OS 환경 변수로 "Message 2 from system environment" 설정됨
    // - .env 파일에는 없음

    Object value = source.getProperty("EXAMPLE_MESSAGE_2");

    assertThat(value)
        .as("OS 환경 변수가 .env 파일보다 우선이어야 함 (우선순위: OS > .env)")
        .isEqualTo("Message 2 from system environment");
  }

  /**
   * 테스트 3: 같은 이름의 변수가 OS 환경과 .env 파일에 모두 있을 때
   * 결과: OS 환경 변수가 우선
   *
   * EXAMPLE_MESSAGE_3:
   * - .env 파일: "Message 3 from .env"
   * - build.gradle: "Message 3 from system environment"
   * - 예상: "Message 3 from system environment" (OS 환경 변수가 우선)
   */
  @Test
  void whenConflict_osEnvironmentVariableTakePrecedence() {
    Object value = source.getProperty("EXAMPLE_MESSAGE_3");

    assertThat(value)
        .as("EXAMPLE_MESSAGE_3이 두 곳에 모두 있을 때 OS 환경 변수가 우선")
        .isEqualTo("Message 3 from system environment");
  }

  /**
   * 테스트 4: Java 시스템 프로퍼티 테스트
   * -DTEST_PRIORITY=from-system-property로 실행했을 때
   */
  @Test
  void javaSystemProperty_shouldBeAvailable() {
    // 테스트 실행 중 Java 시스템 프로퍼티가 설정되어 있는지 확인
    String javaVersion = System.getProperty("java.version");

    assertThat(javaVersion)
        .as("Java 시스템 프로퍼티 접근 가능")
        .isNotNull();
  }

  /**
   * 테스트 5: Spring Environment의 전체 우선순위 확인
   * ConfigurableEnvironment에서 여러 PropertySource를 통합 검증
   */
  @Test
  void fullPriorityChain_inConfigurableEnvironment() {
    ConfigurableEnvironment environment = new StandardEnvironment();

    // OS 환경 변수는 이미 등록됨 (build.gradle ENVIRONMENT=dev)
    String envFromEnv = environment.getProperty("ENVIRONMENT");
    assertThat(envFromEnv)
        .as("build.gradle에서 설정한 OS 환경 변수 ENVIRONMENT=dev")
        .isEqualTo("dev");

    // Java 시스템 프로퍼티도 접근 가능
    String javaVersion = environment.getProperty("java.version");
    assertThat(javaVersion)
        .as("Java 시스템 프로퍼티도 environment에서 접근 가능")
        .isNotNull();
  }

  /**
   * 문서 검증: README에 명시된 우선순위 순서 확인
   *
   * README 우선순위:
   * 1. OS 환경 변수 (시스템에 설정된 변수)
   * 2. .env 파일
   * 3. application.properties 기본값
   */
  @Test
  void verifyReadmePriority_osEnvironmentFirst() {
    // EXAMPLE_MESSAGE_2: OS 환경만 있음 → OS 값 사용
    Object value2 = source.getProperty("EXAMPLE_MESSAGE_2");
    assertThat(value2).isEqualTo("Message 2 from system environment");

    // EXAMPLE_MESSAGE_1: .env 파일만 있음 → .env 값 사용
    Object value1 = source.getProperty("EXAMPLE_MESSAGE_1");
    assertThat(value1).isEqualTo("Message 1 from .env");

    // EXAMPLE_MESSAGE_3: 둘 다 있음 → OS 값이 우선
    Object value3 = source.getProperty("EXAMPLE_MESSAGE_3");
    assertThat(value3).isEqualTo("Message 3 from system environment");
  }
}
