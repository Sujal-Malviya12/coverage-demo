package org.springframework.samples.petclinic.mapper;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.samples.petclinic.rest.dto.VisitDto;
import org.springframework.samples.petclinic.rest.dto.VisitFieldsDto;

class VisitMapperTest {

    private final VisitMapper mapper = Mappers.getMapper(VisitMapper.class);

    @Test
    void shouldMapVisitDtoToVisitAndBack() {
        VisitDto dto = new VisitDto();
        dto.setId(5);
        dto.setDescription("check");
        dto.setPetId(7);

        var visit = mapper.toVisit(dto);
        assertThat(visit.getId()).isEqualTo(5);
        assertThat(visit.getPet()).isNotNull();
        assertThat(visit.getPet().getId()).isEqualTo(7);

        var back = mapper.toVisitDto(visit);
        assertThat(back.getPetId()).isEqualTo(7);
    }

    @Test
    void shouldIgnoreFieldsFromVisitFieldsDto() {
        VisitFieldsDto fields = new VisitFieldsDto();
        fields.setDescription("d");

        var visit = mapper.toVisit(fields);
        assertThat(visit.getId()).isNull();
        assertThat(visit.getPet()).isNull();
    }

    @Test
    void shouldHandleNulls() {
        assertThat(mapper.toVisitDto(null)).isNull();
        assertThat(mapper.toVisit((VisitDto) null)).isNull();
    }

    @Test
    void shouldMapVisitWithNullPet() {
        var visit = new org.springframework.samples.petclinic.model.Visit();
        visit.setId(77);
        visit.setDescription("d");
        visit.setPet(null);

        var dto = mapper.toVisitDto(visit);
        // debug: print values if mapping returns unexpected results
        System.out.println("dto.petId class=" + (dto.getPetId()==null?"null":dto.getPetId().getClass()) + " value=" + dto.getPetId());
        System.out.println("dto.toString()=" + dto);
        assertThat(dto.getPetId()).isNull();

        // round-trip: dto with null petId -> visit.pet will be created with null id
        var round = mapper.toVisit(dto);
        assertThat(round.getPet()).isNotNull();
        assertThat(round.getPet().getId()).isNull();
    }
}