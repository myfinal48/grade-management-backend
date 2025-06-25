package com._projects.grade.repository.core;

import com._projects.grade.model.core.UniversityInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UniversityInfoRepository extends JpaRepository<UniversityInfo, Long> {

    Optional<UniversityInfo> findFirstByOrderByIdAsc();
}