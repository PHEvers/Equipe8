package com.novacode.gmud.repository;

import com.novacode.gmud.model.MfaChallenge;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MfaChallengeRepository
        extends JpaRepository<MfaChallenge, UUID>,
                JpaSpecificationExecutor<MfaChallenge> {
}