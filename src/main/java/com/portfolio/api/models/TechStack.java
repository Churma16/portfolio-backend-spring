package com.portfolio.api.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "tech_stacks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TechStack {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String slug;

    private String icon;

    @Column(name = "column_order")
    private Integer columnOrder;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tech_stack_category_id")
    private TechStackCategory techStackCategory;

    @Transient
    @JsonProperty("tech_stack_category_id")
    public Long getTechStackCategoryId() {
        return techStackCategory != null ? techStackCategory.getId() : null;
    }

    @Transient
    @JsonProperty("tech_stack_category_id")
    public void setTechStackCategoryId(Long categoryId) {
        if (categoryId != null) {
            this.techStackCategory = TechStackCategory.builder().id(categoryId).build();
        }
    }

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
