package net.bit41.apiserver.controller.v1;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.dto.v1.model.ModelResponse;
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
@Tag(name = "datasets", description = "학습 모델 관련 API입니다.")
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
    public List<ModelResponse> getModels() throws JsonProcessingException {
        var models = new ArrayList<ModelResponse>();

        for (var model : modelRepository.findAll()) {
            models.add(ModelResponse.fromEntity(model, mapper.readValue(model.getData(), ProjectConfig.class)));
        }

        return models;
    }
}
