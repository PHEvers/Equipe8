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

import com.novacode.gmud.dto.request.RiscoProjetoRequestDto;
import com.novacode.gmud.dto.response.RiscoProjetoResponseDto;
import com.novacode.gmud.model.RiscoProjeto;

class RiscoProjetoMapperTest {

    private final RiscoProjetoMapper mapper = Mappers.getMapper(RiscoProjetoMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        RiscoProjeto target = new RiscoProjeto();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear RiscoProjetoRequestDto completo e com campos nulos para RiscoProjeto")
    void deveMapearRequestParaModel() {
        // Arrange
        RiscoProjetoRequestDto completo = populatedRecord(RiscoProjetoRequestDto.class);
        RiscoProjetoRequestDto nulo = nullRecord(RiscoProjetoRequestDto.class);

        // Stub

        // Act
        RiscoProjeto modelCompleto = mapper.toModel(completo);
        RiscoProjeto modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear RiscoProjeto vazio e populado para RiscoProjetoResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        RiscoProjeto vazio = emptyModel(RiscoProjeto.class);
        RiscoProjeto populado = populatedModel(RiscoProjeto.class);

        // Stub

        // Act
        RiscoProjetoResponseDto responseVazio = mapper.toResponse(vazio);
        RiscoProjetoResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar RiscoProjeto vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        RiscoProjetoRequestDto completo = populatedRecord(RiscoProjetoRequestDto.class);
        RiscoProjetoRequestDto nulo = nullRecord(RiscoProjetoRequestDto.class);
        RiscoProjeto targetVazio = emptyModel(RiscoProjeto.class);
        RiscoProjeto targetPopulado = populatedModel(RiscoProjeto.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}