package org.springframework.samples.petclinic.mapper;

import java.util.Arrays;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.samples.petclinic.model.PetType;
import org.springframework.samples.petclinic.rest.dto.PetTypeDto;

class PetTypeMapperTest {

    private final PetTypeMapper mapper = Mappers.getMapper(PetTypeMapper.class);

    @Test
    void shouldMapPetTypeToDto() {
        PetType type = new PetType();
        type.setId(1);
        type.setName("cat");

        PetTypeDto dto = mapper.toPetTypeDto(type);

        assertThat(dto.getName()).isEqualTo("cat");
        assertThat(dto.getId()).isEqualTo(1);
    }

    @Test
    void shouldMapDtoToPetType() {
        PetTypeDto dto = new PetTypeDto();
        dto.setId(7);
        dto.setName("bird");

        PetType t = mapper.toPetType(dto);
        assertThat(t).isNotNull();
        assertThat(t.getName()).isEqualTo("bird");
        assertThat(t.getId()).isEqualTo(7);
    }

    @Test
    void shouldMapCollectionsAndHandleNulls() {
        PetType type = new PetType();
        type.setId(9);
        type.setName("ferret");

        var dtos = mapper.toPetTypeDtos(Arrays.asList(type));
        assertThat(dtos).hasSize(1);

        assertThat(mapper.toPetTypeDto(null)).isNull();
        assertThat(mapper.toPetType((PetTypeDto) null)).isNull();
        assertThat(mapper.toPetTypeDtos(null)).isNull();

        assertThat(mapper.toPetTypeDtos(Collections.emptyList())).isEmpty();
    }
}
