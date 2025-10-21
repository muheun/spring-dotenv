package me.muheun.springdotenv;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Properties;
import org.junit.jupiter.api.Test;

/**
 * systemProperties 내부 고정 설정 테스트.
 *
 * <p>systemProperties는 사용자가 변경할 수 없으며 항상 false입니다.
 * Spring PropertySource만 사용하고 Java 시스템 프로퍼티에는 등록하지 않습니다.
 */
class DotenvSystemPropertiesTest {

  /**
   * systemProperties는 항상 false로 고정되어 있음을 검증
   */
  @Test
  void systemPropertiesAlwaysFalse() {
    Properties properties = new Properties();

    DotenvConfig config = new DotenvConfig(properties);

    assertThat(config.systemProperties())
        .as("systemProperties는 내부 고정 설정으로 항상 false")
        .isFalse();
  }

  /**
   * 사용자가 systemProperties를 설정해도 무시되고 항상 false
   */
  @Test
  void systemPropertiesIgnoresUserSetting() {
    Properties properties = new Properties();
    // 사용자가 설정을 시도해도 무시됨
    properties.setProperty("systemProperties", "true");

    DotenvConfig config = new DotenvConfig(properties);

    // 사용자 설정과 무관하게 항상 false
    assertThat(config.systemProperties())
        .as("사용자 설정을 무시하고 항상 false")
        .isFalse();
  }

  /**
   * DotenvConfig.SYSTEM_PROPERTIES 상수 값 검증
   */
  @Test
  void systemPropertiesConstantIsFalse() {
    assertThat(DotenvConfig.SYSTEM_PROPERTIES)
        .as("내부 상수 SYSTEM_PROPERTIES는 false")
        .isFalse();
  }
}
