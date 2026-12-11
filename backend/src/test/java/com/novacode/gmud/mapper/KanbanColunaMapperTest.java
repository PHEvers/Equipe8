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

import com.novacode.gmud.dto.request.KanbanColunaRequestDto;
import com.novacode.gmud.dto.response.KanbanColunaResponseDto;
import com.novacode.gmud.model.KanbanColuna;

class KanbanColunaMapperTest {

    private final KanbanColunaMapper mapper = Mappers.getMapper(KanbanColunaMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        KanbanColuna target = new KanbanColuna();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear KanbanColunaRequestDto completo e com campos nulos para KanbanColuna")
    void deveMapearRequestParaModel() {
        // Arrange
        KanbanColunaRequestDto completo = populatedRecord(KanbanColunaRequestDto.class);
        KanbanColunaRequestDto nulo = nullRecord(KanbanColunaRequestDto.class);

        // Stub

        // Act
        KanbanColuna modelCompleto = mapper.toModel(completo);
        KanbanColuna modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear KanbanColuna vazio e populado para KanbanColunaResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        KanbanColuna vazio = emptyModel(KanbanColuna.class);
        KanbanColuna populado = populatedModel(KanbanColuna.class);

        // Stub

        // Act
        KanbanColunaResponseDto responseVazio = mapper.toResponse(vazio);
        KanbanColunaResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar KanbanColuna vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        KanbanColunaRequestDto completo = populatedRecord(KanbanColunaRequestDto.class);
        KanbanColunaRequestDto nulo = nullRecord(KanbanColunaRequestDto.class);
        KanbanColuna targetVazio = emptyModel(KanbanColuna.class);
        KanbanColuna targetPopulado = populatedModel(KanbanColuna.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}