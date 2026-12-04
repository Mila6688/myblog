package com.myblog.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

/**
 * 岁月足迹：一条经历。
 * 字段和 experience 表一一对应。
 */
public class Experience {

    // 主键交给 MySQL 自增，避免雪花 id 的精度问题
    @TableId(type = IdType.AUTO)
    private Long id;

    private Integer year;              // 年份（分组 + 排序主依据）
    private LocalDate happenedDate;    // 具体日期，可空（对应 happened_date）
    private String title;              // 标题
    private String category;           // 类别，自由填写
    private String description;        // 描述，可空
    private String linkUrl;            // 跳转链接，可空（对应 link_url）
    private String photoUrl;      // 老字段，保留兼容
    private String photoUrls;     // ★新增：多张照片的JSON数组字符串
    // 二期照片，先预留（对应 photo_url）
    private String fileUrl;            // 二期文件，先预留（对应 file_url）
    private LocalDateTime createdAt;   // 记录创建时间（对应 created_at）

    public Experience() {
    }

    // 新增时用这个构造器：id 和 createdAt 由系统给，不用传
    public Experience(Integer year, LocalDate happenedDate, String title, String category,
                      String description, String linkUrl) {
        this.year = year;
        this.happenedDate = happenedDate;
        this.title = title;
        this.category = category;
        this.description = description;
        this.linkUrl = linkUrl;
    }

    // ===== 以下 getter / setter 全部照抄 =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public LocalDate getHappenedDate() { return happenedDate; }
    public void setHappenedDate(LocalDate happenedDate) { this.happenedDate = happenedDate; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLinkUrl() { return linkUrl; }
    public void setLinkUrl(String linkUrl) { this.linkUrl = linkUrl; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public String getPhotoUrls() { return photoUrls; }
    public void setPhotoUrls(String photoUrls) { this.photoUrls = photoUrls; }

    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
