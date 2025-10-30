package edu.software.PBL_Management_System.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@Table(name = "demands")
public class Demand {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //需求版本号
    @Version
    private Long version;

    //需求标题——不为空
    @Column(nullable = false)
    private String title;

    //需求描述，使用TEXT文档形式存储
    @Column(columnDefinition = "TEXT")
    private String description;

    //脑图数据，同样是使用TEXT文档存储
    @Column(columnDefinition = "TEXT", name = "mind_map_data")
    private String mindMapData;

    //文档创作者，关系为一对多
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    //文档创造时间
    @Column(name = "created_time")
    private LocalDateTime createdTime;

    //文档更新时间
    @Column(name = "updated_time")
    private LocalDateTime updatedTime;

    //使用枚举管理状态
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DemandStatus status;

    //父需求id，用于需求层级管理
    @Column(name = "parent_id")
    private Long parentId;  // 用于子需求，如果是主需求则为null

    //需求标签保存
    @ElementCollection
    @CollectionTable(
            name = "demand_tags",
            joinColumns = @JoinColumn(name = "demand_id")
    )
    @Column(name = "tag")
    private Set<String> tags = new HashSet<>();

    //需求状态枚举
    public enum DemandStatus {
        DRAFT,          // 草稿
        PUBLISHED,      // 已发布
        IN_PROGRESS,    // 进行中
        COMPLETED,      // 已完成
        ARCHIVED        // 已归档
    }

    //这里是不是可以提出去？
    //自动更新的文件方法
    @PrePersist
    protected void onCreate() {
        createdTime = LocalDateTime.now();
        updatedTime = LocalDateTime.now();
        if (status == null) {
            status = DemandStatus.DRAFT;
        }
    }
    @PreUpdate
    protected void onUpdate() {
        updatedTime = LocalDateTime.now();
    }

    // 添加和删除标签的便捷方法
    public void addTag(String tag) {
        tags.add(tag);
    }
    public void removeTag(String tag) {
        tags.remove(tag);
    }
}
