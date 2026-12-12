package com.novacode.gmud.validation;

import static org.assertj.core.api.Assertions.assertThat;

import com.novacode.gmud.dto.request.DecisaoExecutivaRequestDto;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ExactlyOneDecisionScopeValidatorTest {
    private final ExactlyOneDecisionScopeValidator validator = new ExactlyOneDecisionScopeValidator();

    @Test
    void acceptsExactlyOneScope() {
        assertThat(validator.isValid(request(UUID.randomUUID(), null, null, null), null)).isTrue();
    }

    @Test
    void rejectsMissingOrMultipleScopes() {
        assertThat(validator.isValid(request(null, null, null, null), null)).isFalse();
        assertThat(validator.isValid(request(UUID.randomUUID(), UUID.randomUUID(), null, null), null)).isFalse();
    }

    private DecisaoExecutivaRequestDto request(UUID unit, UUID project, UUID overlap, UUID risk) {
        return new DecisaoExecutivaRequestDto(unit, project, overlap, risk, UUID.randomUUID(), "CONSOLIDAR_ESCOPO", "Teste", null, false);
    }
}
