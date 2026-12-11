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

import com.novacode.gmud.dto.request.EquipeRequestDto;
import com.novacode.gmud.dto.response.EquipeResponseDto;
import com.novacode.gmud.model.Equipe;

class EquipeMapperTest {

    private final EquipeMapper mapper = Mappers.getMapper(EquipeMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        Equipe target = new Equipe();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear EquipeRequestDto completo e com campos nulos para Equipe")
    void deveMapearRequestParaModel() {
        // Arrange
        EquipeRequestDto completo = populatedRecord(EquipeRequestDto.class);
        EquipeRequestDto nulo = nullRecord(EquipeRequestDto.class);

        // Stub

        // Act
        Equipe modelCompleto = mapper.toModel(completo);
        Equipe modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear Equipe vazio e populado para EquipeResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        Equipe vazio = emptyModel(Equipe.class);
        Equipe populado = populatedModel(Equipe.class);

        // Stub

        // Act
        EquipeResponseDto responseVazio = mapper.toResponse(vazio);
        EquipeResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar Equipe vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        EquipeRequestDto completo = populatedRecord(EquipeRequestDto.class);
        EquipeRequestDto nulo = nullRecord(EquipeRequestDto.class);
        Equipe targetVazio = emptyModel(Equipe.class);
        Equipe targetPopulado = populatedModel(Equipe.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}