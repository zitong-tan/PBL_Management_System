package edu.software.PBL_Management_System.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "demand_history")
public class DemandHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "demand_id", nullable = false)
    private Long demandId;

    @Column(name = "modifier_id", nullable = false)
    private Long modifierId;

    @Column(name = "modifier_name")
    private String modifierName;

    @Column(name = "modification_time", nullable = false)
    private LocalDateTime modificationTime;

    @Column(name = "original_content", columnDefinition = "TEXT")
    private String originalContent;

    @Column(name = "modified_content", columnDefinition = "TEXT")
    private String modifiedContent;

    @Column(name = "original_mindmap", columnDefinition = "TEXT")
    private String originalMindmap;

    @Column(name = "modified_mindmap", columnDefinition = "TEXT")
    private String modifiedMindmap;

    @Enumerated(EnumType.STRING)
    @Column(name = "modification_type")
    private ModificationType modificationType;

    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    @Getter
    public enum ModificationType {
        MINDMAP_UPDATE("脑图更新"),
        DESCRIPTION_UPDATE("描述更新"),
        BOTH_UPDATE("脑图和描述同时更新");

        private final String description;

        ModificationType(String description) {
            this.description = description;
        }
    }

    @PrePersist
    protected void onCreate() {
        modificationTime = LocalDateTime.now();
    }
}
