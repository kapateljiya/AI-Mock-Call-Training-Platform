package com.mockcall.backend.repository;

import com.mockcall.backend.entity.Industry;
import com.mockcall.backend.entity.Scenario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ScenarioRepository extends JpaRepository<Scenario, Long> {

    @Query("select s from Scenario s where s.createdBy.id = :userId "
            + "or (s.template = true and s.industry = :industry) order by s.createdAt desc")
    List<Scenario> findForTrainer(@Param("userId") Long userId, @Param("industry") Industry industry);

    List<Scenario> findByCreatedByIdOrderByCreatedAtDesc(Long userId);

    List<Scenario> findAllByOrderByCreatedAtDesc();
}