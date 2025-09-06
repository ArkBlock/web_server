package net.bit41.apiserver.repository;

import net.bit41.apiserver.entity.DatasetEntity;
import net.bit41.apiserver.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DatasetRepository extends JpaRepository<DatasetEntity, UUID> {

    List<DatasetEntity> findAllByUser(UserEntity user);

    Optional<DatasetEntity> findByIdAndUser(UUID id, UserEntity user);
}
