package me.muheun.springdotenv;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.core.log.LogMessage;

import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * .env 파일 설정을 관리하는 유틸리티 클래스
 *
 * <p>설정 우선순위 (높음 → 낮음):
 * <ol>
 *   <li>시스템 프로퍼티: -Ddotenv.directory=... -Ddotenv.filename=...</li>
 *   <li>환경 변수: DOTENV_DIRECTORY=... DOTENV_FILENAME=...</li>
 *   <li>자동 감지: 클래스패스에서 모듈 루트 역추적</li>
 *   <li>기본값: directory=., filename=.env</li>
 * </ol>
 */
class DotenvConfigProperties {

    private DotenvConfigProperties() {
    }

    private static final Log log = LogFactory.getLog(DotenvConfigProperties.class);

    // 기본값
    private static final String DEFAULT_DIRECTORY = ".";
    private static final String DEFAULT_FILENAME = ".env";

    /**
     * .env 파일 설정을 로드합니다.
     * .env.properties 파일을 사용하지 않고, 환경 변수와 시스템 프로퍼티만 사용합니다.
     *
     * @return 설정 Properties (directory, filename)
     */
    static Properties loadProperties() {
        Properties properties = new Properties();

        // directory 결정 (우선순위: 시스템 프로퍼티 > 환경 변수 > 자동 감지)
        String directory = resolveDirectory();
        properties.setProperty("directory", directory);

        // filename 결정 (우선순위: 시스템 프로퍼티 > 환경 변수 > 기본값)
        String filename = resolveFilename();
        properties.setProperty("filename", filename);

        return properties;
    }

    /**
     * directory 속성을 우선순위에 따라 결정합니다.
     * 우선순위: 시스템 프로퍼티 > 환경 변수 > 자동 감지
     *
     * @return 결정된 directory 경로
     */
    private static String resolveDirectory() {
        // 1. 시스템 프로퍼티 체크 (최우선)
        String sysDirectory = System.getProperty("dotenv.directory");
        if (sysDirectory != null && !sysDirectory.isEmpty()) {
            log.debug(LogMessage.format("Using dotenv.directory from system property: %s", sysDirectory));
            return sysDirectory;
        }

        // 2. 환경 변수 체크
        String envDirectory = System.getenv("DOTENV_DIRECTORY");
        if (envDirectory != null && !envDirectory.isEmpty()) {
            log.debug(LogMessage.format("Using DOTENV_DIRECTORY from environment: %s", envDirectory));
            return envDirectory;
        }

        // 3. 모듈 루트 자동 감지
        String detectedDirectory = detectModuleRoot();
        log.debug(LogMessage.format("Using auto-detected directory: %s", detectedDirectory));
        return detectedDirectory;
    }

    /**
     * filename 속성을 우선순위에 따라 결정합니다.
     * 우선순위: 시스템 프로퍼티 > 환경 변수 > 기본값
     *
     * @return 결정된 filename
     */
    private static String resolveFilename() {
        // 1. 시스템 프로퍼티 체크 (최우선)
        String sysFilename = System.getProperty("dotenv.filename");
        if (sysFilename != null && !sysFilename.isEmpty()) {
            log.debug(LogMessage.format("Using dotenv.filename from system property: %s", sysFilename));
            return sysFilename;
        }

        // 2. 환경 변수 체크
        String envFilename = System.getenv("DOTENV_FILENAME");
        if (envFilename != null && !envFilename.isEmpty()) {
            log.debug(LogMessage.format("Using DOTENV_FILENAME from environment: %s", envFilename));
            return envFilename;
        }

        // 3. 기본값
        log.debug(LogMessage.format("Using default filename: %s", DEFAULT_FILENAME));
        return DEFAULT_FILENAME;
    }

    /**
     * 클래스패스에서 모듈 루트 디렉토리를 자동으로 감지합니다.
     *
     * <p>감지 로직:
     * <ol>
     *   <li>클래스가 로드된 경로 확인 (예: .../backend/build/classes/java/main/)</li>
     *   <li>build/, target/, out/ 디렉토리를 찾아 상위로 이동</li>
     *   <li>찾으면 해당 디렉토리의 부모가 모듈 루트</li>
     *   <li>찾지 못하면 현재 working directory 사용</li>
     * </ol>
     *
     * @return 감지된 모듈 루트 경로
     */
    private static String detectModuleRoot() {
        try {
            // 클래스가 로드된 위치 확인
            URL resource = DotenvConfigProperties.class.getResource("/");
            if (resource != null) {
                Path classesPath = Paths.get(resource.toURI());

                log.trace(LogMessage.format("Classpath location: %s", classesPath));

                // build/classes 상위로 올라가서 모듈 루트 찾기
                Path moduleRoot = findModuleRoot(classesPath);
                if (moduleRoot != null) {
                    log.debug(LogMessage.format("Module root detected: %s", moduleRoot));
                    return moduleRoot.toString();
                }
            }
        } catch (Exception e) {
            log.debug(LogMessage.format("Could not detect module root: %s, using working directory", e.getMessage()));
        }

        return DEFAULT_DIRECTORY;
    }

    /**
     * 주어진 경로에서 모듈 루트를 찾습니다.
     * build/, target/, out/ 디렉토리를 발견하면 그 상위 디렉토리가 모듈 루트입니다.
     *
     * @param startPath 검색 시작 경로
     * @return 모듈 루트 경로, 찾지 못하면 null
     */
    private static Path findModuleRoot(Path startPath) {
        Path current = startPath;

        while (current != null) {
            String dirName = current.getFileName().toString();

            // Gradle, Maven, IntelliJ 빌드 디렉토리 감지
            if ("build".equals(dirName) || "target".equals(dirName) || "out".equals(dirName)) {
                Path moduleRoot = current.getParent();
                log.trace(LogMessage.format("Found build directory '%s', module root: %s", dirName, moduleRoot));
                return moduleRoot;
            }

            current = current.getParent();
        }

        log.trace("No build directory found in classpath");
        return null;
    }
}
