package com.esignature.document_service.document.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name="documents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private String filePath;

    private String status;

    private LocalDateTime createdAt;

    // @ManyToOne
    // @JoinColumn(name="owner_id")
    // private User owner;

    @Column(name="ownerEmail")
    private String ownerEmail;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.status="DRAFT";
    }



}
