package com.example.sahil.SignDocs.repository;

import com.example.sahil.SignDocs.model.Signature;
import com.example.sahil.SignDocs.model.SigningRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SignatureRepository extends JpaRepository<Signature, Long> {
    List<Signature> findBySigningRequest(SigningRequest signingRequest);
}
