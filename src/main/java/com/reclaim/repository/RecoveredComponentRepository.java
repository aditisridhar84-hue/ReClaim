package com.reclaim.repository;

import com.reclaim.model.RecoveredComponent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecoveredComponentRepository extends JpaRepository<RecoveredComponent, Long> {
    List<RecoveredComponent> findByLifecycleEventId(Long lifecycleEventId);
}
