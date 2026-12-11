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

import com.novacode.gmud.dto.request.KanbanBoardRequestDto;
import com.novacode.gmud.dto.response.KanbanBoardResponseDto;
import com.novacode.gmud.model.KanbanBoard;

class KanbanBoardMapperTest {

    private final KanbanBoardMapper mapper = Mappers.getMapper(KanbanBoardMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        KanbanBoard target = new KanbanBoard();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear KanbanBoardRequestDto completo e com campos nulos para KanbanBoard")
    void deveMapearRequestParaModel() {
        // Arrange
        KanbanBoardRequestDto completo = populatedRecord(KanbanBoardRequestDto.class);
        KanbanBoardRequestDto nulo = nullRecord(KanbanBoardRequestDto.class);

        // Stub

        // Act
        KanbanBoard modelCompleto = mapper.toModel(completo);
        KanbanBoard modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear KanbanBoard vazio e populado para KanbanBoardResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        KanbanBoard vazio = emptyModel(KanbanBoard.class);
        KanbanBoard populado = populatedModel(KanbanBoard.class);

        // Stub

        // Act
        KanbanBoardResponseDto responseVazio = mapper.toResponse(vazio);
        KanbanBoardResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar KanbanBoard vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        KanbanBoardRequestDto completo = populatedRecord(KanbanBoardRequestDto.class);
        KanbanBoardRequestDto nulo = nullRecord(KanbanBoardRequestDto.class);
        KanbanBoard targetVazio = emptyModel(KanbanBoard.class);
        KanbanBoard targetPopulado = populatedModel(KanbanBoard.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}