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

import com.novacode.gmud.dto.request.KanbanCardComentarioRequestDto;
import com.novacode.gmud.dto.response.KanbanCardComentarioResponseDto;
import com.novacode.gmud.model.KanbanCardComentario;

class KanbanCardComentarioMapperTest {

    private final KanbanCardComentarioMapper mapper = Mappers.getMapper(KanbanCardComentarioMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        KanbanCardComentario target = new KanbanCardComentario();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear KanbanCardComentarioRequestDto completo e com campos nulos para KanbanCardComentario")
    void deveMapearRequestParaModel() {
        // Arrange
        KanbanCardComentarioRequestDto completo = populatedRecord(KanbanCardComentarioRequestDto.class);
        KanbanCardComentarioRequestDto nulo = nullRecord(KanbanCardComentarioRequestDto.class);

        // Stub

        // Act
        KanbanCardComentario modelCompleto = mapper.toModel(completo);
        KanbanCardComentario modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear KanbanCardComentario vazio e populado para KanbanCardComentarioResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        KanbanCardComentario vazio = emptyModel(KanbanCardComentario.class);
        KanbanCardComentario populado = populatedModel(KanbanCardComentario.class);

        // Stub

        // Act
        KanbanCardComentarioResponseDto responseVazio = mapper.toResponse(vazio);
        KanbanCardComentarioResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar KanbanCardComentario vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        KanbanCardComentarioRequestDto completo = populatedRecord(KanbanCardComentarioRequestDto.class);
        KanbanCardComentarioRequestDto nulo = nullRecord(KanbanCardComentarioRequestDto.class);
        KanbanCardComentario targetVazio = emptyModel(KanbanCardComentario.class);
        KanbanCardComentario targetPopulado = populatedModel(KanbanCardComentario.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}