package com.training.tasks.api.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.Instant;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class Task {
    @Id
    private Long id;
    private String title;
    private String description;
    private Instant completionDate;
    private boolean completed;
}
