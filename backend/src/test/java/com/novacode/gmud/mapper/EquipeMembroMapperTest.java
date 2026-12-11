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

import com.novacode.gmud.dto.request.EquipeMembroRequestDto;
import com.novacode.gmud.dto.response.EquipeMembroResponseDto;
import com.novacode.gmud.model.EquipeMembro;

class EquipeMembroMapperTest {

    private final EquipeMembroMapper mapper = Mappers.getMapper(EquipeMembroMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        EquipeMembro target = new EquipeMembro();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear EquipeMembroRequestDto completo e com campos nulos para EquipeMembro")
    void deveMapearRequestParaModel() {
        // Arrange
        EquipeMembroRequestDto completo = populatedRecord(EquipeMembroRequestDto.class);
        EquipeMembroRequestDto nulo = nullRecord(EquipeMembroRequestDto.class);

        // Stub

        // Act
        EquipeMembro modelCompleto = mapper.toModel(completo);
        EquipeMembro modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear EquipeMembro vazio e populado para EquipeMembroResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        EquipeMembro vazio = emptyModel(EquipeMembro.class);
        EquipeMembro populado = populatedModel(EquipeMembro.class);

        // Stub

        // Act
        EquipeMembroResponseDto responseVazio = mapper.toResponse(vazio);
        EquipeMembroResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar EquipeMembro vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        EquipeMembroRequestDto completo = populatedRecord(EquipeMembroRequestDto.class);
        EquipeMembroRequestDto nulo = nullRecord(EquipeMembroRequestDto.class);
        EquipeMembro targetVazio = emptyModel(EquipeMembro.class);
        EquipeMembro targetPopulado = populatedModel(EquipeMembro.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}