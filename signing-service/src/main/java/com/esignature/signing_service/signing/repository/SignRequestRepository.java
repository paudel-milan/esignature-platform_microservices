package com.esignature.signing_service.signing.repository;

import org.springframework.stereotype.Repository;
import com.esignature.signing_service.signing.entity.SignRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;


@Repository
public interface SignRequestRepository extends JpaRepository<SignRequest, Long> {
    List<SignRequest> findByDocumentId(Long documentId);

    Optional<SignRequest> findBySigningToken(String signingToken);

}
