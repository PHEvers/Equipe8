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

import com.novacode.gmud.dto.request.KanbanCardRequestDto;
import com.novacode.gmud.dto.response.KanbanCardResponseDto;
import com.novacode.gmud.model.KanbanCard;

class KanbanCardMapperTest {

    private final KanbanCardMapper mapper = Mappers.getMapper(KanbanCardMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        KanbanCard target = new KanbanCard();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear KanbanCardRequestDto completo e com campos nulos para KanbanCard")
    void deveMapearRequestParaModel() {
        // Arrange
        KanbanCardRequestDto completo = populatedRecord(KanbanCardRequestDto.class);
        KanbanCardRequestDto nulo = nullRecord(KanbanCardRequestDto.class);

        // Stub

        // Act
        KanbanCard modelCompleto = mapper.toModel(completo);
        KanbanCard modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear KanbanCard vazio e populado para KanbanCardResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        KanbanCard vazio = emptyModel(KanbanCard.class);
        KanbanCard populado = populatedModel(KanbanCard.class);

        // Stub

        // Act
        KanbanCardResponseDto responseVazio = mapper.toResponse(vazio);
        KanbanCardResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar KanbanCard vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        KanbanCardRequestDto completo = populatedRecord(KanbanCardRequestDto.class);
        KanbanCardRequestDto nulo = nullRecord(KanbanCardRequestDto.class);
        KanbanCard targetVazio = emptyModel(KanbanCard.class);
        KanbanCard targetPopulado = populatedModel(KanbanCard.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}