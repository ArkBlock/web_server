package net.bit41.apiserver.controller.test;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.config.props.AppProps;
import net.bit41.apiserver.dto.test.TestRunRequest;
import net.bit41.apiserver.dto.test.TestRunResponse;
import net.bit41.apiserver.manager.FileManager;
import net.bit41.apiserver.task.ContainerRunner;
import net.bit41.arkmanager.ArkManager;
import net.bit41.blockdata.modelcode.ModelCode;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.UUID;

/**
 * Only for the debug mode.
 */
@RestController
@ConditionalOnProperty("app.debug")
@RequestMapping("/test")
@Tag(name = "test", description = "테스트용 API입니다.")
@Slf4j
@RequiredArgsConstructor
public class TestController {

    private final AppProps appProps;
    private final ArkManager arkManager;
    private final FileManager fileManager;

    @GetMapping("/hello")
    @Operation(
            summary = "첫 테스트 주소입니다.",
            description = "서버 로그에 Hello, World!를 출력합니다. 또한, 응답으로 클라이언트 아이피를 반환합니다.",
            tags = {"test"}
    )
    public String hello(HttpServletRequest request) {
        log.info("!!!!!!!!!! Hello World !!!!!!!!!!");
        log.info("Remote IP: {}", request.getRemoteAddr());

        return "Hello, World! " + request.getRemoteAddr();
    }

    @PostMapping("/code")
    @Operation(
            summary = "학습 파이썬 코드를 생성합니다.",
            description = "학습 파이썬 코드 생성하여 반환합니다.",
            tags = {"test"}
    )
    public ModelCode code(@RequestBody TestRunRequest body) throws JsonProcessingException {
        return arkManager.getTrainModelCode(body.project(), body.codeLang());
    }

    @PostMapping("/run")
    @Operation(
            summary = "학습 파이썬 코드를 생성하고, 실행합니다.",
            description = "학습 파이썬 코드를 생성하고, 종료 코드, 표준 출력, 표준 오류 출력을 반환합니다. 실행이 종료될 때까지 블로킹이 발생하기 때문에 응답까지 오래 걸릴 수도 있습니다.",
            tags = {"test"}
    )
    public TestRunResponse run(@RequestBody TestRunRequest body) throws Exception {
        var code = arkManager.getTrainModelCode(body.project(), body.codeLang());

        var runner = new ContainerRunner(
                UUID.randomUUID(),
                fileManager,
                appProps.getDocker().getImages().getAiTrainImage(),
                code.getCode(),
                Collections.emptyMap(),
                true
        );
        runner.init();

        var result = runner.run();

        return new TestRunResponse(result.getExitCode(), result.getStdout(), result.getStderr());
    }
}
