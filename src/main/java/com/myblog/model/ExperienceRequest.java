package com.myblog.model;

import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonFormat;

public class ExperienceRequest {
    public Integer year;               // 年份（必填）
    @JsonFormat(pattern = "yyyy-MM-dd")   // 前端传 "2025-03-15" 这种格式
    public LocalDate happenedDate;     // 具体日期，可空
    public String title;               // 标题（必填）
    public String category;            // 类别（必填，自由填写）
    public String description;         // 描述，可空
    public String linkUrl;             // 链接，可空


    public String photoUrl;       // 老字段
    public String photoUrls;      // ★新增：多张照片的JSON数组字符串
}
