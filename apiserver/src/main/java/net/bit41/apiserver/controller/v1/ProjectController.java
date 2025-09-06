package net.bit41.apiserver.controller.v1;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.dto.v1.project.CopyProjectRequest;
import net.bit41.apiserver.dto.v1.project.ProjectResponse;
import net.bit41.apiserver.dto.v1.project.ProjectSimpleResponse;
import net.bit41.apiserver.dto.v1.project.UpdateProjectRequest;
import net.bit41.apiserver.entity.ProjectEntity;
import net.bit41.apiserver.exception.ApiProjectNotFoundException;
import net.bit41.apiserver.repository.ProjectRepository;
import net.bit41.apiserver.security.user.ApiUserDetails;
import net.bit41.blockdata.modeldto.ProjectConfig;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/projects")
@Tag(name = "projects", description = "프로젝트 관련 API입니다.")
@Slf4j
@RequiredArgsConstructor
@Transactional
public class ProjectController {

    private final ObjectMapper jsonMapper;

    private final ProjectRepository projectRepository;

    @GetMapping(
            path = "",
            produces = "application/json"
    )
    @Operation(
            summary = "현재 로그인된 사용자의 저장된 프로젝트 목록을 불러옵니다.",
            description = "현재 로그인된 사용자의 저장된 프로젝트 목록을 불러옵니다. 프로젝트 JSON 데이터는 제외합니다.",
            tags = {"projects"},
            security = {@SecurityRequirement(name = "securityCookie")}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "성공적인 응답입니다.", content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProjectSimpleResponse.class))))
    })
    public List<ProjectSimpleResponse> getProjects(@AuthenticationPrincipal ApiUserDetails user) {
        var projects = projectRepository.findAllByUser(user.getUser());

        return projects.stream()
                .map(ProjectSimpleResponse::fromEntity)
                .toList();
    }

    @GetMapping(
            path = "/{id}",
            produces = "application/json"
    )
    @Operation(
            summary = "프로젝트 정보를 불러옵니다.",
            description = "프로젝트 정보를 불러옵니다. 로그인된 사용자가 만든 프로젝트에만 접근 가능합니다.",
            tags = {"projects"},
            security = {@SecurityRequirement(name = "securityCookie")}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "성공적인 응답입니다.", content = @Content(schema = @Schema(implementation = ProjectResponse.class)))
    })
    public ProjectResponse getProject(
            @AuthenticationPrincipal ApiUserDetails user,
            @PathVariable UUID id)
            throws JsonProcessingException {
        var project = projectRepository.findByIdAndUser(id, user.getUser())
                .orElseThrow(() -> new ApiProjectNotFoundException(id));

        var data = jsonMapper.readValue(project.getData(), ProjectConfig.class);
        return ProjectResponse.fromEntity(project, data);
    }

    @PostMapping(
            path = "",
            produces = "application/json"
    )
    @Operation(
            summary = "프로젝트를 생성하고 저장합니다.",
            description = "프로젝트를 생성하고 저장합니다.",
            tags = {"projects"},
            security = {@SecurityRequirement(name = "securityCookie")}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "성공적인 응답입니다.",
                    headers = @Header(name = "Location", description = "새 프로젝트 정보를 구할 수 있는 주소입니다.", schema = @Schema(implementation = URI.class))
            )
    })
    public ResponseEntity<Void> createProject(
            @AuthenticationPrincipal ApiUserDetails user,
            @RequestBody ProjectConfig body,
            HttpServletRequest request
    ) throws JsonProcessingException, URISyntaxException {
        var projectString = jsonMapper.writeValueAsString(body);

        var project = ProjectEntity.builder()
                .user(user.getUser())
                .name(body.metadata.name)
                .description(body.metadata.description)
                .data(projectString)
                .build();
        var savedProject = projectRepository.save(project);

        var userUri = new URI(String.format("%s/%s", request.getRequestURI(), savedProject.getId()));
        return ResponseEntity.created(userUri).build();
    }

    @PatchMapping(
            path = "/{id}",
            produces = "application/json"
    )
    @Operation(
            summary = "저장된 프로젝트를 수정합니다.",
            description = "저장된 프로젝트를 수정합니다. 제공된 필드만 수정합니다. 로그인된 사용자가 만든 프로젝트에만 접근 가능합니다.",
            tags = {"projects"},
            security = {@SecurityRequirement(name = "securityCookie")}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "성공적인 응답입니다.", content = @Content)
    })
    public void updateProject(
            @AuthenticationPrincipal ApiUserDetails user,
            @PathVariable UUID id,
            @RequestBody @Valid UpdateProjectRequest body
    ) throws JsonProcessingException {
        var project = projectRepository.findByIdAndUser(id, user.getUser())
                .orElseThrow(() -> new ApiProjectNotFoundException(id));

        if (body.name() != null) {
            project.setName(body.name());
        }
        if (body.description() != null) {
            project.setDescription(body.description());
        }
        if (body.data() != null) {
            var projectString = jsonMapper.writeValueAsString(body.data());
            project.setData(projectString);
        }

        projectRepository.save(project);
    }

    @DeleteMapping(
            path = "/{id}",
            produces = "application/json"
    )
    @Operation(
            summary = "저장된 프로젝트를 삭제합니다.",
            description = "저장된 프로젝트를 삭제합니다. 로그인된 사용자가 만든 프로젝트에만 접근 가능합니다.",
            tags = {"projects"},
            security = {@SecurityRequirement(name = "securityCookie")}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "성공적인 응답입니다.", content = @Content)
    })
    public void deleteProject(@AuthenticationPrincipal ApiUserDetails user, @PathVariable UUID id) {
        var project = projectRepository.findByIdAndUser(id, user.getUser())
                .orElseThrow(() -> new ApiProjectNotFoundException(id));

        projectRepository.delete(project);
    }

    @DeleteMapping(
            path = "",
            produces = "application/json"
    )
    @Operation(
            summary = "저장된 모든 프로젝트를 삭제합니다.",
            description = "저장된 모든 프로젝트를 삭제합니다. 로그인된 사용자가 만든 프로젝트에만 접근 가능합니다.",
            tags = {"projects"},
            security = {@SecurityRequirement(name = "securityCookie")}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "성공적인 응답입니다. 삭제된 프로젝트가 없어도, 반환됩니다.", content = @Content)
    })
    public void deleteProjects(@AuthenticationPrincipal ApiUserDetails user) {
        projectRepository.deleteAllByUser(user.getUser());
    }

    @PostMapping(
            path = "/copy",
            produces = "application/json"
    )
    @Operation(
            summary = "기존 프로젝트 기반으로 새 프로젝트를 복제합니다.",
            description = "기존 프로젝트 기반으로 새 프로젝트를 복제합니다.",
            tags = {"projects"},
            security = {@SecurityRequirement(name = "securityCookie")}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "성공적인 응답입니다.",
                    headers = @Header(name = "Location", description = "복제된 새 프로젝트 정보를 구할 수 있는 주소입니다.", schema = @Schema(implementation = URI.class))
            )
    })
    public ResponseEntity<Void> copyProject(
            @AuthenticationPrincipal ApiUserDetails user,
            @RequestBody CopyProjectRequest body,
            HttpServletRequest request
    ) throws URISyntaxException {
        var project = projectRepository.findByIdAndUser(body.id(), user.getUser())
                .orElseThrow(() -> new ApiProjectNotFoundException(body.id()));

        var newProject = ProjectEntity.builder()
                .user(user.getUser())
                .name(body.name())
                .description(project.getDescription())
                .data(project.getData())
                .build();
        var copiedProject = projectRepository.save(newProject);

        var userUri = new URI(String.format("%s/%s", request.getRequestURI(), copiedProject.getId()));
        return ResponseEntity.created(userUri).build();
    }
}
