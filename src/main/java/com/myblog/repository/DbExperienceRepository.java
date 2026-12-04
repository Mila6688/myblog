package com.myblog.repository;

import com.myblog.mapper.ExperienceMapper;
import com.myblog.model.Experience;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class DbExperienceRepository implements ExperienceRepository {
    private final ExperienceMapper experienceMapper;

    public DbExperienceRepository(ExperienceMapper experienceMapper) {
        this.experienceMapper = experienceMapper;
    }

    @Override
    public Experience save(Experience experience) {
        experienceMapper.insert(experience);   // 自增 id 回填
        return experience;
    }

    @Override
    public List<Experience> findAll() {
        return experienceMapper.selectList(null);
    }

    @Override
    public Optional<Experience> findById(Long id) {
        return Optional.ofNullable(experienceMapper.selectById(id));
    }

    @Override
    public void update(Experience experience) {
        experienceMapper.updateById(experience);
    }

    @Override
    public boolean deleteById(Long id) {
        return experienceMapper.deleteById(id) > 0;
    }
}
