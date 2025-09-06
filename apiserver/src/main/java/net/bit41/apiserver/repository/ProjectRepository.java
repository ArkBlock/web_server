package net.bit41.apiserver.repository;

import net.bit41.apiserver.entity.ProjectEntity;
import net.bit41.apiserver.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<ProjectEntity, UUID> {

    List<ProjectEntity> findAllByUser(UserEntity user);

    Optional<ProjectEntity> findByIdAndUser(UUID id, UserEntity user);

    void deleteAllByUser(UserEntity user);
}
