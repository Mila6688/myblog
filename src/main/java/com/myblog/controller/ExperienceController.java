package com.myblog.controller;

import com.myblog.model.ExperienceRequest;
import com.myblog.dto.Result;
import com.myblog.model.Experience;
import com.myblog.service.ExperienceService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
public class ExperienceController {
    private final ExperienceService experienceService;

    public ExperienceController(ExperienceService experienceService) {
        this.experienceService = experienceService;
    }

    @PostMapping("/experiences")
    public Result<Experience> create(@RequestBody ExperienceRequest request) {
        try {
            return Result.ok(experienceService.create(request));
        } catch (IllegalArgumentException e) {
            return Result.fail(400, e.getMessage());
        }
    }

    @GetMapping("/experiences")
    public Result<List<Experience>> list(
            @RequestParam(name = "sort", required = false, defaultValue = "desc") String sort) {
        return Result.ok(experienceService.list(sort));
    }

    @GetMapping("/experiences/categories")   // 注意：放 /{id} 前面
    public Result<List<String>> categories() {
        return Result.ok(experienceService.categories());
    }

    @GetMapping("/experiences/{id}")
    public Result<Experience> getOne(@PathVariable Long id) {
        Optional<Experience> found = experienceService.findById(id);
        if (!found.isPresent()) return Result.fail(404, "experience not found: id=" + id);
        return Result.ok(found.get());
    }

    @PutMapping("/experiences/{id}")
    public Result<Experience> update(@PathVariable Long id, @RequestBody ExperienceRequest request) {
        try {
            if (!experienceService.update(id, request)) {
                return Result.fail(404, "experience not found: id=" + id);
            }
            return Result.ok(experienceService.findById(id).get());
        } catch (IllegalArgumentException e) {
            return Result.fail(400, e.getMessage());
        }
    }

    @DeleteMapping("/experiences/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        if (!experienceService.deleteById(id)) {
            return Result.fail(404, "experience not found: id=" + id);
        }
        return Result.ok(null);
    }
}
