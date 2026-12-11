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

import com.novacode.gmud.dto.request.TarefaRequestDto;
import com.novacode.gmud.dto.response.TarefaResponseDto;
import com.novacode.gmud.model.Tarefa;

class TarefaMapperTest {

    private final TarefaMapper mapper = Mappers.getMapper(TarefaMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        Tarefa target = new Tarefa();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear TarefaRequestDto completo e com campos nulos para Tarefa")
    void deveMapearRequestParaModel() {
        // Arrange
        TarefaRequestDto completo = populatedRecord(TarefaRequestDto.class);
        TarefaRequestDto nulo = nullRecord(TarefaRequestDto.class);

        // Stub

        // Act
        Tarefa modelCompleto = mapper.toModel(completo);
        Tarefa modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear Tarefa vazio e populado para TarefaResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        Tarefa vazio = emptyModel(Tarefa.class);
        Tarefa populado = populatedModel(Tarefa.class);

        // Stub

        // Act
        TarefaResponseDto responseVazio = mapper.toResponse(vazio);
        TarefaResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar Tarefa vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        TarefaRequestDto completo = populatedRecord(TarefaRequestDto.class);
        TarefaRequestDto nulo = nullRecord(TarefaRequestDto.class);
        Tarefa targetVazio = emptyModel(Tarefa.class);
        Tarefa targetPopulado = populatedModel(Tarefa.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}