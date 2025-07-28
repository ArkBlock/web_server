package net.bit41.apiserver.controller.v1;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.config.props.AppProps;
import net.bit41.apiserver.dto.sse.optimize.OptimizeRuntimeErrorAckPacket;
import net.bit41.apiserver.dto.v1.train.TrainCodeRequest;
import net.bit41.apiserver.dto.v1.train.TrainCodeResponse;
import net.bit41.apiserver.dto.v1.train.TrainErrorRequest;
import net.bit41.apiserver.dto.v1.train.TrainErrorResponse;
import net.bit41.apiserver.manager.FileManager;
import net.bit41.apiserver.manager.UnixSocketManager;
import net.bit41.apiserver.task.CodeRunner;
import net.bit41.apiserver.task.InOptimizeSocketRunnable;
import net.bit41.arkmanager.ArkManager;
import net.bit41.blockdata.modeldto.ModelConfig;
import org.springframework.core.task.TaskExecutor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/v1/train")
@Tag(name = "train", description = "학습 관련 API입니다.")
@Slf4j
@RequiredArgsConstructor
public class TrainController {

    private final AppProps appProps;
    private final ArkManager arkManager;
    private final TaskExecutor taskExecutor;
    private final FileManager fileManager;
    private final UnixSocketManager unixSocketManager;
    private final ObjectMapper jsonMapper;

    @PostMapping(
            path = "/code",
            produces = "application/json"
    )
    @Operation(
            summary = "학습 파이썬 코드를 생성합니다.",
            description = "학습 파이썬 코드 생성하여 반환합니다.",
            tags = {"train"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "성공적인 응답입니다.", content = @Content(schema = @Schema(implementation = TrainCodeResponse.class)))
    })
    public TrainCodeResponse getCode(@RequestBody TrainCodeRequest body) throws JsonProcessingException {
        var modelCode = arkManager.getClientModelCode(body.project(), body.codeLang());

        return TrainCodeResponse.fromModelCode(modelCode);
    }

    @PostMapping(
            path = "/error",
            produces = "application/json"
    )
    @Operation(
            summary = "프로젝트에 오류가 발생할 수 있는지 확인합니다.",
            description = "프로젝트에 오류가 발생할 수 있는지 확인합니다.",
            tags = {"train"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "성공적인 응답입니다.", content = @Content(schema = @Schema(implementation = TrainErrorResponse.class)))
    })
    public TrainErrorResponse getError(@RequestBody TrainErrorRequest body) throws JsonProcessingException {
        var errors = arkManager.getModelErrors(body.project(), body.codeLang());

        return TrainErrorResponse.fromModelErrors(errors);
    }

    @PostMapping(
            path = "/optimize",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    @Operation(
            summary = "[미구현, 임의 값으로 변경 중] (SSE) 제공된 프로젝트를 최적화합니다.",
            description = "[미구현, 임의 값으로 변경 중] 제공된 프로젝트를 최적화합니다. 최적화된 프로젝트를 응답합니다. 응답하는데 시간이 걸릴 수 있기 때문에 SSE를 사용합니다.",
            tags = {"train"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "성공적인 응답입니다.", content = @Content(schema = @Schema(implementation = ModelConfig.class)))
    })
    public SseEmitter getOptimize(@RequestBody ModelConfig body, HttpServletRequest request) throws IOException {
        var emitter = new SseEmitter(30L * 60 * 1000); // 30 mins

        // TODO: 최적화 기능 추가되면 적용
        var runner = new CodeRunner(
                fileManager,
                appProps.getDocker().getImages().getAiTrainImage(),
                String.format("""
                        from modules.optimizer_api_sender import OptimizerApiSender
                        import time
                        
                        sender = OptimizerApiSender()
                        
                        print('Hello, Optimizer!')
                        sender.send_init()
                        
                        time.sleep(3)
                        
                        sender.send_end(%s)
                        """.trim(), jsonMapper.writeValueAsString(body).replaceAll("null", "None")),
                Map.of()
        );
        runner.init();

        var serverChannel = unixSocketManager.init(runner.getRunId());

        var runTask = CompletableFuture.runAsync(() -> {
            try {
                runner.run();
            } catch (Exception ex) {
                var errAck = OptimizeRuntimeErrorAckPacket.builder()
                        .message(ex.getLocalizedMessage())
                        .build();
                try {
                    emitter.send(errAck, MediaType.APPLICATION_JSON);
                } catch (IOException ignored) {
                    // no-op
                }
            }
        }, taskExecutor);

        var sockTask = CompletableFuture.runAsync(new InOptimizeSocketRunnable(
                unixSocketManager,
                jsonMapper,
                runner.getRunId(),
                emitter
        ));

        CompletableFuture.allOf(runTask, sockTask).thenAccept((result) -> {
            log.info("The SSE optimize connection({}) tasks are completed!", request.getRemoteAddr());

            emitter.complete();
        });

        emitter.onCompletion(() -> {
            log.info("The SSE optimize connection({}) is completed. Closing the container.", request.getRemoteAddr());

            runner.exit();
            runTask.cancel(true);
            sockTask.cancel(true);
        });

        return emitter;
    }
}
