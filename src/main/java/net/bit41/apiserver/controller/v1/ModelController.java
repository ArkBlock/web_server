package net.bit41.apiserver.controller.v1;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.dto.v1.model.ModelResponse;
import net.bit41.apiserver.dto.v1.model.ModelSimpleResponse;
import net.bit41.apiserver.exception.ApiDatasetNotFoundException;
import net.bit41.apiserver.repository.ModelRepository;
import net.bit41.blockdata.modeldto.ProjectConfig;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/models")
@Tag(name = "models", description = "학습 모델 관련 API입니다.")
@Slf4j
@RequiredArgsConstructor
@Transactional
public class ModelController {

    private final ModelRepository modelRepository;
    private final ObjectMapper mapper;

    @GetMapping(
            path = "/{id}",
            produces = "application/json"
    )
    @Operation(
            summary = "특정 모델을 불러옵니다.",
            description = "특정 모델을 불러옵니다. 레이어 정보까지 포함합니다.",
            tags = {"models"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "성공적인 응답입니다.", content = @Content(schema = @Schema(implementation = ModelResponse.class)))
    })
    public ModelResponse getModel(@PathVariable UUID id) throws JsonProcessingException {
        var model = modelRepository.findById(id)
                .orElseThrow(() -> new ApiDatasetNotFoundException(id));

        var layers = mapper.readValue(model.getData(), ProjectConfig.class);

        return ModelResponse.fromEntity(model, layers);
    }

    @GetMapping(
            path = "",
            produces = "application/json"
    )
    @Operation(
            summary = "모든 모델 목록을 불러옵니다.",
            description = "모든 모델 목록을 불러옵니다. 레이어 정보는 포함하지 않기 때문에, 필요시 단일 조회를 해야 합니다.",
            tags = {"models"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "성공적인 응답입니다.", content = @Content(array = @ArraySchema(schema = @Schema(implementation = ModelSimpleResponse.class))))
    })
    public List<ModelSimpleResponse> getModels() {
        var models = new ArrayList<ModelSimpleResponse>();

        for (var model : modelRepository.findAll()) {
            models.add(ModelSimpleResponse.fromEntity(model));
        }

        return models;
    }
}
