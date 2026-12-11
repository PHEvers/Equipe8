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

import com.novacode.gmud.dto.request.AlocacaoProfissionalRequestDto;
import com.novacode.gmud.dto.response.AlocacaoProfissionalResponseDto;
import com.novacode.gmud.model.AlocacaoProfissional;

class AlocacaoProfissionalMapperTest {

    private final AlocacaoProfissionalMapper mapper = Mappers.getMapper(AlocacaoProfissionalMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        AlocacaoProfissional target = new AlocacaoProfissional();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear AlocacaoProfissionalRequestDto completo e com campos nulos para AlocacaoProfissional")
    void deveMapearRequestParaModel() {
        // Arrange
        AlocacaoProfissionalRequestDto completo = populatedRecord(AlocacaoProfissionalRequestDto.class);
        AlocacaoProfissionalRequestDto nulo = nullRecord(AlocacaoProfissionalRequestDto.class);

        // Stub

        // Act
        AlocacaoProfissional modelCompleto = mapper.toModel(completo);
        AlocacaoProfissional modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear AlocacaoProfissional vazio e populado para AlocacaoProfissionalResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        AlocacaoProfissional vazio = emptyModel(AlocacaoProfissional.class);
        AlocacaoProfissional populado = populatedModel(AlocacaoProfissional.class);

        // Stub

        // Act
        AlocacaoProfissionalResponseDto responseVazio = mapper.toResponse(vazio);
        AlocacaoProfissionalResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar AlocacaoProfissional vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        AlocacaoProfissionalRequestDto completo = populatedRecord(AlocacaoProfissionalRequestDto.class);
        AlocacaoProfissionalRequestDto nulo = nullRecord(AlocacaoProfissionalRequestDto.class);
        AlocacaoProfissional targetVazio = emptyModel(AlocacaoProfissional.class);
        AlocacaoProfissional targetPopulado = populatedModel(AlocacaoProfissional.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}