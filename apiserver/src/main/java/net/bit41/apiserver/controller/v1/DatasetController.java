package net.bit41.apiserver.controller.v1;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.config.props.AppProps;
import net.bit41.apiserver.dto.v1.dataset.*;
import net.bit41.apiserver.entity.DatasetEntity;
import net.bit41.apiserver.exception.ApiDatasetAlreadyUploadedException;
import net.bit41.apiserver.exception.ApiDatasetNotFoundException;
import net.bit41.apiserver.manager.FileManager;
import net.bit41.apiserver.repository.DatasetRepository;
import net.bit41.apiserver.security.user.ApiUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.UploadPartPresignRequest;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/datasets")
@Tag(name = "datasets", description = "학습 데이터셋 관련 API입니다.")
@Slf4j
@RequiredArgsConstructor
@Transactional
public class DatasetController {

    private final AppProps appProps;
    private final DatasetRepository datasetRepository;
    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final FileManager fileManager;

    @GetMapping(
            path = "",
            produces = "application/json"
    )
    @Operation(
            summary = "로그인된 사용자의 모든 데이터셋 목록을 불러옵니다.",
            description = "로그인된 사용자의 모든 데이터셋 목록을 불러옵니다.",
            tags = {"datasets"},
            security = {@SecurityRequirement(name = "securityCookie")}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "성공적인 응답입니다.", content = @Content(array = @ArraySchema(schema = @Schema(implementation = DatasetResponse.class))))
    })
    public List<DatasetResponse> getDatasets(@AuthenticationPrincipal ApiUserDetails user) {
        var datasets = datasetRepository.findAllByUser(user.getUser());

        return datasets.stream()
                .filter(DatasetEntity::isUploaded)
                .map(DatasetResponse::fromEntity)
                .toList();
    }

    @GetMapping(
            path = "/{id}",
            produces = "application/json"
    )
    @Operation(
            summary = "로그인된 사용자의 데이터셋을 불러옵니다.",
            description = "로그인된 사용자의 데이터셋을 불러옵니다.",
            tags = {"datasets"},
            security = {@SecurityRequirement(name = "securityCookie")}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "성공적인 응답입니다.", content = @Content(schema = @Schema(implementation = DatasetResponse.class)))
    })
    public DatasetResponse getDataset(
            @AuthenticationPrincipal ApiUserDetails user,
            @PathVariable UUID id
    ) {
        var dataset = datasetRepository.findByIdAndUser(id, user.getUser())
                .orElseThrow(() -> new ApiDatasetNotFoundException(id));

        return DatasetResponse.fromEntity(dataset);
    }

    @PatchMapping(
            path = "/{id}",
            produces = "application/json"
    )
    @Operation(
            summary = "데이터셋을 수정합니다.",
            description = "데이터셋을 수정합니다. 제공된 필드만 수정합니다. 로그인된 사용자의 데이터셋만 허용합니다.",
            tags = {"datasets"},
            security = {@SecurityRequirement(name = "securityCookie")}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "성공적인 응답입니다.", content = @Content)
    })
    public void updateDataset(
            @AuthenticationPrincipal ApiUserDetails user,
            @PathVariable UUID id,
            @RequestBody @Valid UpdateDatasetRequest body
    ) {
        var entity = datasetRepository.findByIdAndUser(id, user.getUser())
                .orElseThrow(() -> new ApiDatasetNotFoundException(id));

        if (body.name() != null) {
            entity.setName(body.name());
        }

        datasetRepository.save(entity);
    }

    @DeleteMapping(
            path = "/{id}",
            produces = "application/json"
    )
    @Operation(
            summary = "데이터셋을 삭제합니다.",
            description = "데이터셋을 삭제합니다. 로그인된 사용자의 데이터셋만 허용합니다.",
            tags = {"datasets"},
            security = {@SecurityRequirement(name = "securityCookie")}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "성공적인 응답입니다.", content = @Content)
    })
    public void deleteDataset(
            @AuthenticationPrincipal ApiUserDetails user,
            @PathVariable UUID id
    ) {
        var entity = datasetRepository.findByIdAndUser(id, user.getUser())
                .orElseThrow(() -> new ApiDatasetNotFoundException(id));
        if (entity.isUploaded()) {
            var deleteObjectRequest = DeleteObjectRequest.builder()
                    .bucket(appProps.getS3().getBuckets().getDataset())
                    .key(fileManager.getS3DatasetKey(id))
                    .build();

            s3Client.deleteObject(deleteObjectRequest);
        }

        datasetRepository.delete(entity);
    }

    @PostMapping(
            path = "/upload/init",
            produces = "application/json"
    )
    @Operation(
            summary = "데이터셋 업로드를 시작하기 위한 데이터셋 ID 정보를 제공합니다.",
            description = "데이터셋 업로드를 시작하기 위한 데이터셋 ID 정보를 제공합니다. 업로드, 업로드 완료, 업로드 중단시 데이터셋 ID가 필수적으로 필요하니, 클라이언트는 저장해야 합니다.",
            tags = {"datasets"},
            security = {@SecurityRequirement(name = "securityCookie")}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "성공적인 응답입니다.", content = @Content(schema = @Schema(implementation = DatasetUploadInitResponse.class)))
    })
    public DatasetUploadInitResponse uploadInit(
            @AuthenticationPrincipal ApiUserDetails user,
            @RequestBody @Valid DatasetUploadInitRequest body
    ) {
        var entity = DatasetEntity.builder()
                .user(user.getUser())
                .name(body.name())
                .isUploaded(false)
                .imageSize(body.imageSize())
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();
        var savedEntity = datasetRepository.save(entity);

        var createMultipartUploadRequest = CreateMultipartUploadRequest.builder()
                .bucket(appProps.getS3().getBuckets().getDataset())
                .key(fileManager.getS3DatasetKey(savedEntity.getId()))
                .contentType("application/zip")
                .build();

        var createMultipartUploadResponse = s3Client.createMultipartUpload(createMultipartUploadRequest);
        log.debug("The dataset with the ID {} multipart upload is created: {}", savedEntity.getId(), createMultipartUploadResponse);

        savedEntity.setUploadId(createMultipartUploadResponse.uploadId());
        datasetRepository.save(savedEntity);

        return new DatasetUploadInitResponse(savedEntity.getId());
    }

    @PostMapping(
            path = "/upload/presign",
            produces = "application/json"
    )
    @Operation(
            summary = "데이터셋 파일 업로드를 위한 Presigned URL을 발급 받습니다.",
            description = "데이터셋 파일 업로드를 위한 Presigned URL을 발급 받습니다. 데이터셋 ID가 필수적입니다.",
            tags = {"datasets"},
            security = {@SecurityRequirement(name = "securityCookie")}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "성공적인 응답입니다.", content = @Content(schema = @Schema(implementation = DatasetUploadPresignResponse.class)))
    })
    public DatasetUploadPresignResponse uploadPresign(
            @AuthenticationPrincipal ApiUserDetails user,
            @RequestBody @Valid DatasetUploadPresignRequest body
    ) {
        var entity = datasetRepository.findByIdAndUser(body.id(), user.getUser())
                .orElseThrow(() -> new ApiDatasetNotFoundException(body.id()));
        if (entity.isUploaded()) {
            throw new ApiDatasetAlreadyUploadedException(body.id());
        }

        var uploadPartRequest = UploadPartRequest.builder()
                .bucket(appProps.getS3().getBuckets().getDataset())
                .key(fileManager.getS3DatasetKey(body.id()))
                .uploadId(entity.getUploadId())
                .partNumber(body.partNumber())
                .build();

        var uploadPartPresignRequest = UploadPartPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(10))
                .uploadPartRequest(uploadPartRequest)
                .build();

        var presignedPutObjectRequest = s3Presigner.presignUploadPart(uploadPartPresignRequest);

        return new DatasetUploadPresignResponse(
                presignedPutObjectRequest.url().toExternalForm()
        );
    }

    @PostMapping(
            path = "/upload/complete",
            produces = "application/json"
    )
    @Operation(
            summary = "데이터셋 파일 업로드를 완전히 완료했을 때, 파일 서버의 파일 조각을 완성합니다.",
            description = "데이터셋 파일 업로드를 완전히 완료했을 때, 파일 서버의 파일 조각을 완성합니다. 데이터셋 ID가 필수적입니다.",
            tags = {"datasets"},
            security = {@SecurityRequirement(name = "securityCookie")}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "성공적인 응답입니다.", content = @Content)
    })
    public void uploadComplete(
            @AuthenticationPrincipal ApiUserDetails user,
            @RequestBody @Valid DatasetUploadCompleteRequest body
    ) {
        var entity = datasetRepository.findByIdAndUser(body.id(), user.getUser())
                .orElseThrow(() -> new ApiDatasetNotFoundException(body.id()));
        if (entity.isUploaded()) {
            throw new ApiDatasetAlreadyUploadedException(body.id());
        }

        var completeMultipartUploadRequest = CompleteMultipartUploadRequest.builder()
                .bucket(appProps.getS3().getBuckets().getDataset())
                .key(fileManager.getS3DatasetKey(body.id()))
                .uploadId(entity.getUploadId()).multipartUpload(
                        CompletedMultipartUpload.builder()
                                .parts(
                                        body.parts()
                                                .stream()
                                                .map(DatasetUploadCompleteRequest.Part::toAwsPart)
                                                .toList()
                                )
                                .build()
                )
                .build();

        var completeMultipartUploadResponse = s3Client.completeMultipartUpload(completeMultipartUploadRequest);
        log.debug("The dataset with the ID {} multipart upload is completed: {}", body.id(), completeMultipartUploadResponse);

        entity.setUploaded(true);
        entity.setUploadId(null);
        datasetRepository.save(entity);
    }

    @PostMapping(
            path = "/upload/abort",
            produces = "application/json"
    )
    @Operation(
            summary = "데이터셋 업로드를 시작했는데, 업로드를 중간에 취소하고 정리할 사용합니다.",
            description = "데이터셋 업로드를 시작했는데, 업로드를 중간에 취소하고 정리할 때 사용합니다. 데이터셋 ID가 필수적입니다.",
            tags = {"datasets"},
            security = {@SecurityRequirement(name = "securityCookie")}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "성공적인 응답입니다.", content = @Content)
    })
    public void uploadAbort(
            @AuthenticationPrincipal ApiUserDetails user,
            @RequestBody @Valid DatasetUploadAbortRequest body
    ) {
        var entity = datasetRepository.findByIdAndUser(body.id(), user.getUser())
                .orElseThrow(() -> new ApiDatasetNotFoundException(body.id()));
        if (entity.isUploaded()) {
            throw new ApiDatasetAlreadyUploadedException(body.id());
        }

        var abortMultipartUploadRequest = AbortMultipartUploadRequest.builder()
                .bucket(appProps.getS3().getBuckets().getDataset())
                .key(fileManager.getS3DatasetKey(body.id()))
                .uploadId(entity.getUploadId())
                .build();

        s3Client.abortMultipartUpload(abortMultipartUploadRequest);
        log.debug("The dataset with the ID {} multipart upload is aborted.", body.id());

        datasetRepository.delete(entity);
    }
}
