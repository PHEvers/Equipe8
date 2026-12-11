package com.novacode.gmud.repository;

import static com.novacode.gmud.repository.RepositoryTestFixtures.FIXED_NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import com.novacode.gmud.model.AppUser;
import com.novacode.gmud.model.MfaChallenge;

@GmudDataJpaTest
class MfaChallengeRepositoryTest {

    @Autowired
    private MfaChallengeRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e buscar MfaChallenge por ID")
    void devePersistirEBuscarMfaChallenge() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);
        MfaChallenge challenge = new MfaChallenge();
        challenge.setUser(user);
        challenge.setTokenHash("hash-token-001");
        challenge.setChallengeType("LOGIN");
        challenge.setExpiresAt(FIXED_NOW.plusMinutes(10));
        challenge.setFailedAttempts(0);
        challenge.setCreatedAt(FIXED_NOW);

        // Stub

        // Act
        MfaChallenge saved = repository.saveAndFlush(challenge);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(MfaChallenge::getTokenHash, MfaChallenge::getChallengeType)
                .containsExactly("hash-token-001", "LOGIN");
    }

    @Test
    @DisplayName("Deve filtrar MfaChallenge por tipo via Specification e remover registro")
    void deveFiltrarERemoverMfaChallenge() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);
        MfaChallenge c1 = new MfaChallenge();
        c1.setUser(user);
        c1.setTokenHash("hash-enroll");
        c1.setChallengeType("ENROLLMENT");
        c1.setExpiresAt(FIXED_NOW.plusMinutes(5));
        c1.setCreatedAt(FIXED_NOW);
        repository.save(c1);

        MfaChallenge c2 = new MfaChallenge();
        c2.setUser(user);
        c2.setTokenHash("hash-login");
        c2.setChallengeType("LOGIN");
        c2.setExpiresAt(FIXED_NOW.plusMinutes(5));
        c2.setCreatedAt(FIXED_NOW);
        repository.saveAndFlush(c2);

        // Stub

        // Act
        var logins = repository.findAll((root, q, cb) -> cb.equal(root.get("challengeType"), "LOGIN"));
        repository.delete(c1);
        repository.flush();

        // Assert
        assertThat(logins).extracting(MfaChallenge::getTokenHash).containsExactly("hash-login");
        assertThat(repository.existsById(c1.getId())).isFalse();
    }

    @Test
    @DisplayName("Deve impedir tokenHash duplicado em MfaChallenge")
    void deveImpedirTokenHashDuplicado() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);
        MfaChallenge c1 = new MfaChallenge();
        c1.setUser(user);
        c1.setTokenHash("hash-dup");
        c1.setChallengeType("LOGIN");
        c1.setExpiresAt(FIXED_NOW.plusMinutes(5));
        c1.setCreatedAt(FIXED_NOW);
        repository.saveAndFlush(c1);

        MfaChallenge c2 = new MfaChallenge();
        c2.setUser(user);
        c2.setTokenHash("hash-dup");
        c2.setChallengeType("LOGIN");
        c2.setExpiresAt(FIXED_NOW.plusMinutes(5));
        c2.setCreatedAt(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(c2))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
