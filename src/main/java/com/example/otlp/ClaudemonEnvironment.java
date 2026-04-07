package com.example.otlp;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * claudemon 홈 디렉토리 결정 로직
 *
 * 우선순위:
 *   1. 환경변수 CLAUDEMON_HOME_DIR 있으면 → 그 값 사용
 *   2. 없으면 → user.home + dirName
 *
 * dirName 결정:
 *   CLAUDEMON_WORKSPACE_NAME=claudemon (또는 미설정) → .claudemon
 *   CLAUDEMON_WORKSPACE_NAME=dev                     → .claudemon-dev
 *
 * 경로 예시:
 *   ~/.claudemon/
 *   ~/.claudemon-dev/
 *   /custom/path/  (CLAUDEMON_HOME_DIR 직접 지정 시)
 */
@Component
public class ClaudemonEnvironment {

    private static final Logger log = LoggerFactory.getLogger(ClaudemonEnvironment.class);

    public final String homeDir;
    public final String hooksDir;
    public final String workspace;

    public ClaudemonEnvironment() {
        this.workspace = resolveWorkspace();

        String dirName = workspace != null
                ? ".claudemon-" + workspace
                : ".claudemon";

        String fromEnv = System.getenv("CLAUDEMON_HOME_DIR");
        this.homeDir = (fromEnv != null && !fromEnv.isBlank())
                ? fromEnv
                : System.getProperty("user.home") + "/" + dirName;

        this.hooksDir = homeDir + "/hooks";
    }

    @PostConstruct
    void logResolved() {
        log.info("[Env] CLAUDEMON_HOME_DIR={} workspace={}", homeDir, workspace != null ? workspace : "(default)");
    }

    /**
     * SUPERSET_HOME_DIR 패턴과 동일:
     *   "claudemon" 또는 미설정 → null (프로덕션 기본값)
     *   그 외 → 소문자 영숫자-하이픈, 32자 제한
     */
    private String resolveWorkspace() {
        String name = System.getenv("CLAUDEMON_WORKSPACE_NAME");
        if (name == null || name.isBlank() || "claudemon".equalsIgnoreCase(name)) {
            return null;
        }
        return name.toLowerCase()
                   .replaceAll("[^a-z0-9-]", "-")
                   .substring(0, Math.min(name.length(), 32));
    }
}
