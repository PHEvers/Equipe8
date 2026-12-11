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

import com.novacode.gmud.dto.request.RegistroExternoRequestDto;
import com.novacode.gmud.dto.response.RegistroExternoResponseDto;
import com.novacode.gmud.model.RegistroExterno;

class RegistroExternoMapperTest {

    private final RegistroExternoMapper mapper = Mappers.getMapper(RegistroExternoMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        RegistroExterno target = new RegistroExterno();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear RegistroExternoRequestDto completo e com campos nulos para RegistroExterno")
    void deveMapearRequestParaModel() {
        // Arrange
        RegistroExternoRequestDto completo = populatedRecord(RegistroExternoRequestDto.class);
        RegistroExternoRequestDto nulo = nullRecord(RegistroExternoRequestDto.class);

        // Stub

        // Act
        RegistroExterno modelCompleto = mapper.toModel(completo);
        RegistroExterno modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear RegistroExterno vazio e populado para RegistroExternoResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        RegistroExterno vazio = emptyModel(RegistroExterno.class);
        RegistroExterno populado = populatedModel(RegistroExterno.class);

        // Stub

        // Act
        RegistroExternoResponseDto responseVazio = mapper.toResponse(vazio);
        RegistroExternoResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar RegistroExterno vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        RegistroExternoRequestDto completo = populatedRecord(RegistroExternoRequestDto.class);
        RegistroExternoRequestDto nulo = nullRecord(RegistroExternoRequestDto.class);
        RegistroExterno targetVazio = emptyModel(RegistroExterno.class);
        RegistroExterno targetPopulado = populatedModel(RegistroExterno.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}