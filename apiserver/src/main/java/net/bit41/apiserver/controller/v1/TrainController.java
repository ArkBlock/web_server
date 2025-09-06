package net.bit41.apiserver.controller.v1;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.config.props.AppProps;
import net.bit41.apiserver.dto.v1.train.TrainCodeRequest;
import net.bit41.apiserver.dto.v1.train.TrainCodeResponse;
import net.bit41.apiserver.dto.v1.train.TrainErrorRequest;
import net.bit41.apiserver.dto.v1.train.TrainErrorResponse;
import net.bit41.apiserver.manager.FileManager;
import net.bit41.apiserver.manager.UnixSocketManager;
import net.bit41.arkmanager.ArkManager;
import org.springframework.core.task.TaskExecutor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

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
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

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
}
