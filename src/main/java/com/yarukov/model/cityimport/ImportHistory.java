package com.yarukov.model.cityimport;

import com.yarukov.model.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "import_history")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ImportHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ImportStatus importStatus;

    private Integer addedCount;

    @Column(length = 1000)
    private String errorMessage;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void makeCreationDate() {
        createdAt = LocalDateTime.now();
    }
}