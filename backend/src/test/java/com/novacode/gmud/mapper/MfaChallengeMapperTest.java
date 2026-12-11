package com.novacode.gmud.mapper;

import static com.novacode.gmud.mapper.MapperTestSupport.assertModelMatchesRequest;
import static com.novacode.gmud.mapper.MapperTestSupport.assertResponseMatchesModel;
import static com.novacode.gmud.mapper.MapperTestSupport.emptyModel;
import static com.novacode.gmud.mapper.MapperTestSupport.invokeProtectedNullGuards;
import static com.novacode.gmud.mapper.MapperTestSupport.nullRecord;
import static com.novacode.gmud.mapper.MapperTestSupport.populatedModel;
import static com.novacode.gmud.mapper.MapperTestSupport.populatedRecord;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import com.novacode.gmud.dto.request.MfaChallengeRequestDto;
import com.novacode.gmud.dto.response.MfaChallengeResponseDto;
import com.novacode.gmud.model.MfaChallenge;

class MfaChallengeMapperTest {

    private final MfaChallengeMapper mapper = Mappers.getMapper(MfaChallengeMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        MfaChallenge target = new MfaChallenge();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear MfaChallengeRequestDto completo e com campos nulos para MfaChallenge")
    void deveMapearRequestParaModel() {
        // Arrange
        MfaChallengeRequestDto completo = populatedRecord(MfaChallengeRequestDto.class);
        MfaChallengeRequestDto nulo = nullRecord(MfaChallengeRequestDto.class);

        // Stub

        // Act
        MfaChallenge modelCompleto = mapper.toModel(completo);
        MfaChallenge modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear MfaChallenge vazio e populado para MfaChallengeResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        MfaChallenge vazio = emptyModel(MfaChallenge.class);
        MfaChallenge populado = populatedModel(MfaChallenge.class);

        // Stub

        // Act
        MfaChallengeResponseDto responseVazio = mapper.toResponse(vazio);
        MfaChallengeResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar MfaChallenge vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        MfaChallengeRequestDto completo = populatedRecord(MfaChallengeRequestDto.class);
        MfaChallengeRequestDto nulo = nullRecord(MfaChallengeRequestDto.class);
        MfaChallenge targetVazio = emptyModel(MfaChallenge.class);
        MfaChallenge targetPopulado = populatedModel(MfaChallenge.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}