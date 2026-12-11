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

import com.novacode.gmud.dto.request.ProjetoRequestDto;
import com.novacode.gmud.dto.response.ProjetoResponseDto;
import com.novacode.gmud.model.Projeto;

class ProjetoMapperTest {

    private final ProjetoMapper mapper = Mappers.getMapper(ProjetoMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        Projeto target = new Projeto();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear ProjetoRequestDto completo e com campos nulos para Projeto")
    void deveMapearRequestParaModel() {
        // Arrange
        ProjetoRequestDto completo = populatedRecord(ProjetoRequestDto.class);
        ProjetoRequestDto nulo = nullRecord(ProjetoRequestDto.class);

        // Stub

        // Act
        Projeto modelCompleto = mapper.toModel(completo);
        Projeto modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear Projeto vazio e populado para ProjetoResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        Projeto vazio = emptyModel(Projeto.class);
        Projeto populado = populatedModel(Projeto.class);

        // Stub

        // Act
        ProjetoResponseDto responseVazio = mapper.toResponse(vazio);
        ProjetoResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar Projeto vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        ProjetoRequestDto completo = populatedRecord(ProjetoRequestDto.class);
        ProjetoRequestDto nulo = nullRecord(ProjetoRequestDto.class);
        Projeto targetVazio = emptyModel(Projeto.class);
        Projeto targetPopulado = populatedModel(Projeto.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}