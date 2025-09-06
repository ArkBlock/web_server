package net.bit41.apiserver.repository;

import net.bit41.apiserver.entity.ModelEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ModelRepository extends JpaRepository<ModelEntity, UUID> {
}
