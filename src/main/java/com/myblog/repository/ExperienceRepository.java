package com.myblog.repository;

import com.myblog.model.Experience;
import java.util.List;
import java.util.Optional;

public interface ExperienceRepository {
    Experience save(Experience experience);
    List<Experience> findAll();
    Optional<Experience> findById(Long id);
    void update(Experience experience);
    boolean deleteById(Long id);
}
