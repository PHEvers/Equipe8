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

import com.novacode.gmud.dto.request.ContratoRequestDto;
import com.novacode.gmud.dto.response.ContratoResponseDto;
import com.novacode.gmud.model.Contrato;

class ContratoMapperTest {

    private final ContratoMapper mapper = Mappers.getMapper(ContratoMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        Contrato target = new Contrato();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear ContratoRequestDto completo e com campos nulos para Contrato")
    void deveMapearRequestParaModel() {
        // Arrange
        ContratoRequestDto completo = populatedRecord(ContratoRequestDto.class);
        ContratoRequestDto nulo = nullRecord(ContratoRequestDto.class);

        // Stub

        // Act
        Contrato modelCompleto = mapper.toModel(completo);
        Contrato modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear Contrato vazio e populado para ContratoResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        Contrato vazio = emptyModel(Contrato.class);
        Contrato populado = populatedModel(Contrato.class);

        // Stub

        // Act
        ContratoResponseDto responseVazio = mapper.toResponse(vazio);
        ContratoResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar Contrato vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        ContratoRequestDto completo = populatedRecord(ContratoRequestDto.class);
        ContratoRequestDto nulo = nullRecord(ContratoRequestDto.class);
        Contrato targetVazio = emptyModel(Contrato.class);
        Contrato targetPopulado = populatedModel(Contrato.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}