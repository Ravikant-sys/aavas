package com.archura3d.planningservice;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HouseProjectRepository extends JpaRepository<HouseProject, Long> {
    List<HouseProject> findByUserId(String userId);
}
