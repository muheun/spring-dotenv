package me.muheun.springdotenv;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

import java.util.Properties;
import org.junit.jupiter.api.Test;

/**
 * DotenvConfig 테스트
 *
 * <p>사용자 설정 가능한 속성:
 * <ul>
 *   <li>directory: .env 파일 위치</li>
 *   <li>filename: .env 파일 이름</li>
 * </ul>
 *
 * <p>내부 고정 설정 (항상 동일):
 * <ul>
 *   <li>ignoreIfMissing = true</li>
 *   <li>systemProperties = false</li>
 *   <li>ignoreIfMalformed = false</li>
 * </ul>
 */
class DotenvConfigTest {

  @Test
  void defaults() {
    DotenvConfig dotenvConfig = new DotenvConfig(new Properties());

    // 사용자 설정 속성 (기본값 null)
    assertNull(dotenvConfig.getDirectory());
    assertNull(dotenvConfig.getFilename());

    // 내부 고정 설정 (항상 동일한 값)
    assertTrue(dotenvConfig.ignoreIfMissing(), ".env 파일이 없어도 에러 발생 안함");
    assertFalse(dotenvConfig.systemProperties(), "Spring PropertySource만 사용");
    assertFalse(dotenvConfig.ignoreIfMalformed(), "잘못된 .env 파일은 에러 발생");
  }

  @Test
  void withUserSettings() {
    Properties properties = mock(Properties.class);

    // 사용자 설정 가능한 속성만 설정
    doReturn("./config").when(properties).getProperty("directory");
    doReturn(".env.prod").when(properties).getProperty("filename");

    DotenvConfig dotenvConfig = new DotenvConfig(properties);

    // 사용자 설정 속성 확인
    assertEquals("./config", dotenvConfig.getDirectory());
    assertEquals(".env.prod", dotenvConfig.getFilename());

    // 내부 고정 설정은 사용자 설정과 무관하게 항상 동일
    assertTrue(dotenvConfig.ignoreIfMissing());
    assertFalse(dotenvConfig.systemProperties());
    assertFalse(dotenvConfig.ignoreIfMalformed());
  }

  @Test
  void emptyStringDirectory() {
    Properties properties = new Properties();
    properties.setProperty("directory", "\"\"");

    DotenvConfig dotenvConfig = new DotenvConfig(properties);

    // 빈 문자열 처리 확인
    assertEquals("", dotenvConfig.getDirectory());
  }
}
