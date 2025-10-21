package me.muheun.springdotenv;

import io.github.cdimascio.dotenv.Dotenv;
import io.github.cdimascio.dotenv.DotenvBuilder;

import java.util.Optional;

/**
 * .env 파일을 실제로 로드하는 클래스
 *
 * <p>내부적으로 io.github.cdimascio:dotenv-java 라이브러리를 사용합니다.
 */
public class DotenvPropertyLoader {

    private final Dotenv dotenv;

    /**
     * DotenvConfig 설정을 기반으로 .env 파일을 로드합니다.
     *
     * @param dotenvConfig .env 파일 로드 설정
     */
    public DotenvPropertyLoader(DotenvConfig dotenvConfig) {
        DotenvBuilder dotenvBuilder = Dotenv.configure();

        // 디렉토리 설정 (null이 아닌 경우에만)
        Optional.ofNullable(dotenvConfig.getDirectory()).ifPresent(dotenvBuilder::directory);

        // 파일명 설정 (null이 아닌 경우에만)
        Optional.ofNullable(dotenvConfig.getFilename()).ifPresent(dotenvBuilder::filename);

        // 고정 설정: .env 파일이 없어도 에러 발생 안함
        dotenvBuilder.ignoreIfMissing();

        // 고정 설정: ignoreIfMalformed = false (잘못된 .env는 에러)
        // systemProperties = false (Spring PropertySource만 사용)
        // 위 설정들은 기본값이 false이므로 명시적 호출 불필요

        dotenv = dotenvBuilder.load();
    }

    /**
     * 환경 변수 값을 조회합니다.
     *
     * @param key 환경 변수 키
     * @return 환경 변수 값, 없으면 null
     */
    public Object getValue(String key) {
        return dotenv.get(key);
    }
}
