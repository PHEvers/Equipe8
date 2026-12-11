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

import com.novacode.gmud.dto.request.IntegracaoRequestDto;
import com.novacode.gmud.dto.response.IntegracaoResponseDto;
import com.novacode.gmud.model.Integracao;

class IntegracaoMapperTest {

    private final IntegracaoMapper mapper = Mappers.getMapper(IntegracaoMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        Integracao target = new Integracao();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear IntegracaoRequestDto completo e com campos nulos para Integracao")
    void deveMapearRequestParaModel() {
        // Arrange
        IntegracaoRequestDto completo = populatedRecord(IntegracaoRequestDto.class);
        IntegracaoRequestDto nulo = nullRecord(IntegracaoRequestDto.class);

        // Stub

        // Act
        Integracao modelCompleto = mapper.toModel(completo);
        Integracao modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear Integracao vazio e populado para IntegracaoResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        Integracao vazio = emptyModel(Integracao.class);
        Integracao populado = populatedModel(Integracao.class);

        // Stub

        // Act
        IntegracaoResponseDto responseVazio = mapper.toResponse(vazio);
        IntegracaoResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar Integracao vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        IntegracaoRequestDto completo = populatedRecord(IntegracaoRequestDto.class);
        IntegracaoRequestDto nulo = nullRecord(IntegracaoRequestDto.class);
        Integracao targetVazio = emptyModel(Integracao.class);
        Integracao targetPopulado = populatedModel(Integracao.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}