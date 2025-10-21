package me.muheun.springdotenv;

import java.util.Properties;

/**
 * .env 파일 로딩 설정을 관리하는 클래스
 *
 * <p>사용자 설정 가능한 속성:
 * <ul>
 *   <li>directory: .env 파일 위치 (기본값: 모듈 루트 자동 감지)</li>
 *   <li>filename: .env 파일 이름 (기본값: .env)</li>
 * </ul>
 *
 * <p>내부 고정 설정 (변경 불가):
 * <ul>
 *   <li>IGNORE_IF_MISSING = true (.env 파일 없어도 에러 발생 안함)</li>
 *   <li>SYSTEM_PROPERTIES = false (Spring PropertySource만 사용)</li>
 *   <li>IGNORE_IF_MALFORMED = false (잘못된 .env 파일은 에러 발생)</li>
 * </ul>
 */
public class DotenvConfig {

    // 내부 고정 설정 (사용자 변경 불가)
    static final boolean IGNORE_IF_MISSING = true;
    static final boolean SYSTEM_PROPERTIES = false;
    static final boolean IGNORE_IF_MALFORMED = false;

    private final String directory;
    private final String filename;

    /**
     * Properties에서 설정을 읽어 DotenvConfig를 생성합니다.
     *
     * @param properties directory, filename 속성을 포함한 Properties
     */
    public DotenvConfig(Properties properties) {
        this.directory = getStringProperty(properties, "directory");
        this.filename = getStringProperty(properties, "filename");
    }

    /**
     * Properties에서 문자열 속성을 읽습니다.
     *
     * @param properties Properties 객체
     * @param key        속성 키
     * @return 속성 값, 없으면 null
     */
    private static String getStringProperty(Properties properties, String key) {
        String value = properties.getProperty(key);

        // 빈 문자열 ("") 처리
        if ("\"\"".equals(value)) {
            return "";
        }

        return value;
    }

    /**
     * .env 파일이 위치한 디렉토리 경로를 반환합니다.
     *
     * @return 디렉토리 경로
     */
    public String getDirectory() {
        return directory;
    }

    /**
     * .env 파일 이름을 반환합니다.
     *
     * @return 파일 이름
     */
    public String getFilename() {
        return filename;
    }

    /**
     * .env 파일이 없을 때 무시할지 여부를 반환합니다. (항상 true)
     *
     * @return true (고정값)
     */
    public boolean ignoreIfMissing() {
        return IGNORE_IF_MISSING;
    }

    /**
     * .env 파일이 잘못된 형식일 때 무시할지 여부를 반환합니다. (항상 false)
     *
     * @return false (고정값)
     */
    public boolean ignoreIfMalformed() {
        return IGNORE_IF_MALFORMED;
    }

    /**
     * Java 시스템 프로퍼티로도 등록할지 여부를 반환합니다. (항상 false)
     * Spring PropertySource만 사용합니다.
     *
     * @return false (고정값)
     */
    public boolean systemProperties() {
        return SYSTEM_PROPERTIES;
    }

    @Override
    public String toString() {
        return "DotenvConfig{" +
                "directory='" + directory + '\'' +
                ", filename='" + filename + '\'' +
                ", ignoreIfMissing=" + IGNORE_IF_MISSING +
                ", ignoreIfMalformed=" + IGNORE_IF_MALFORMED +
                ", systemProperties=" + SYSTEM_PROPERTIES +
                '}';
    }
}
