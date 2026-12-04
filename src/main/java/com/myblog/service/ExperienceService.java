package com.myblog.service;

import com.myblog.model.ExperienceRequest;
import com.myblog.model.Experience;
import com.myblog.repository.ExperienceRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExperienceService {
    private final ExperienceRepository experienceRepository;

    public ExperienceService(ExperienceRepository experienceRepository) {
        this.experienceRepository = experienceRepository;
    }

    public Experience create(ExperienceRequest request) {
        validate(request);
        return experienceRepository.save(toEntity(request));
    }

    /** 列表：按「发生时间」排序，不按 createdAt */
    public List<Experience> list(String sort) {
        List<Experience> all = experienceRepository.findAll();
        all.sort((a, b) -> {
            int c = a.getYear().compareTo(b.getYear());                       // ① 先比年份
            if (c == 0) c = compareDate(a.getHappenedDate(), b.getHappenedDate()); // ② 同年比日期
            if (c == 0) c = a.getId().compareTo(b.getId());                   // ③ 都没日期比添加顺序
            return "asc".equals(sort) ? c : -c;   // asc=远→近；其余(desc)=近→远
        });
        return all;
    }

    // 空日期兜底：返回 -1 让它在升序时排前面、降序时排后面（上面统一取反）
    private int compareDate(LocalDate da, LocalDate db) {
        if (da == null && db == null) return 0;
        if (da == null) return -1;
        if (db == null) return 1;
        return da.compareTo(db);
    }

    public Optional<Experience> findById(Long id) {
        return experienceRepository.findById(id);
    }

    public boolean update(Long id, ExperienceRequest request) {
        validate(request);
        Optional<Experience> found = experienceRepository.findById(id);
        if (!found.isPresent()) return false;
        Experience e = found.get();
        e.setYear(request.year);
        e.setHappenedDate(request.happenedDate);
        e.setTitle(request.title);
        e.setCategory(request.category);
        e.setDescription(request.description);
        e.setLinkUrl(request.linkUrl);
        e.setPhotoUrl(request.photoUrl);
        e.setPhotoUrls(request.photoUrls);   // ★新增

        experienceRepository.update(e);
        return true;
    }

    public boolean deleteById(Long id) {
        return experienceRepository.deleteById(id);
    }

    /** 类别候选：所有填过的类别去重，给前端 datalist 提示用 */
    public List<String> categories() {
        return experienceRepository.findAll().stream()
                .map(Experience::getCategory)
                .filter(c -> c != null && !c.isBlank())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    private void validate(ExperienceRequest request) {
        if (request.year == null) throw new IllegalArgumentException("年份不能为空");
        if (request.title == null || request.title.isBlank()) throw new IllegalArgumentException("标题不能为空");
        if (request.category == null || request.category.isBlank()) throw new IllegalArgumentException("类别不能为空");
    }

    private Experience toEntity(ExperienceRequest request) {
        Experience e = new Experience(request.year, request.happenedDate, request.title,
                request.category, request.description, request.linkUrl);
        e.setPhotoUrl(request.photoUrl);
        e.setPhotoUrls(request.photoUrls);   // ★新增
        return e;
    }

}
