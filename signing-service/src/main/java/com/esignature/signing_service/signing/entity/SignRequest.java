package com.esignature.signing_service.signing.entity;

import jakarta.persistence.PrePersist;
import lombok.*;
import jakarta.persistence.*;
import java.time.LocalDateTime;
// import com.example.e_signature_Platform.document.entity.Document;


@Entity
@Table(name="sign_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SignRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String signerEmail;

    private String status; //PENDING, SIGNED

    private LocalDateTime signedAt;

    private String signingToken;

    private LocalDateTime tokenExpiry;

    // @ManyToOne
    // @JoinColumn(name="document_id")
    // private Document document;
    private Long documentId;

    @PrePersist
    public void prePersist(){
        this.status="PENDING";
    }


}
