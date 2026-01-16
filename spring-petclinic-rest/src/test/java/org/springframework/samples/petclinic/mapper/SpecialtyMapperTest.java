package org.springframework.samples.petclinic.mapper;

import java.util.Arrays;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.samples.petclinic.model.Specialty;
import org.springframework.samples.petclinic.rest.dto.SpecialtyDto;

class SpecialtyMapperTest {

    private final SpecialtyMapper mapper = Mappers.getMapper(SpecialtyMapper.class);

    @Test
    void shouldMapSpecialtyToDto() {
        Specialty specialty = new Specialty();
        specialty.setId(5);
        specialty.setName("surgery");

        SpecialtyDto dto = mapper.toSpecialtyDto(specialty);

        assertThat(dto.getName()).isEqualTo("surgery");
        assertThat(dto.getId()).isEqualTo(5);
    }

    @Test
    void shouldMapDtoToSpecialtyAndCollections() {
        SpecialtyDto dto = new SpecialtyDto();
        dto.setId(7);
        dto.setName("dentistry");

        Specialty s = mapper.toSpecialty(dto);
        assertThat(s).isNotNull();
        assertThat(s.getName()).isEqualTo("dentistry");
        assertThat(s.getId()).isEqualTo(7);

        var list = mapper.toSpecialtys(Arrays.asList(dto));
        assertThat(list).hasSize(1);
    }

    @Test
    void shouldHandleNullsAndEmptyCollections() {
        assertThat(mapper.toSpecialtyDto(null)).isNull();
        assertThat(mapper.toSpecialty((SpecialtyDto) null)).isNull();
        assertThat(mapper.toSpecialtyDtos(null)).isNull();
        assertThat(mapper.toSpecialtys(null)).isNull();

        assertThat(mapper.toSpecialtyDtos(Collections.emptyList())).isEmpty();
        assertThat(mapper.toSpecialtys(Collections.emptyList())).isEmpty();
    }
}
