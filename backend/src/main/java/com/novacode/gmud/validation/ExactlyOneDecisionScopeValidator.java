package com.novacode.gmud.validation;

import com.novacode.gmud.dto.request.DecisaoExecutivaRequestDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ExactlyOneDecisionScopeValidator implements ConstraintValidator<ExactlyOneDecisionScope, DecisaoExecutivaRequestDto> {
    @Override
    public boolean isValid(DecisaoExecutivaRequestDto value, ConstraintValidatorContext context) {
        if (value == null) return true;
        int selected = 0;
        if (value.unidadeNegocioId() != null) selected++;
        if (value.projetoId() != null) selected++;
        if (value.sobreposicaoId() != null) selected++;
        if (value.riscoId() != null) selected++;
        return selected == 1;
    }
}
