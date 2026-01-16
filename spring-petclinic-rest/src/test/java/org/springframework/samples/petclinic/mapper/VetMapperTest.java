package org.springframework.samples.petclinic.mapper;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.samples.petclinic.model.Specialty;
import org.springframework.samples.petclinic.model.Vet;
import org.springframework.samples.petclinic.rest.dto.VetDto;

class VetMapperTest {

    private final VetMapper mapper = Mappers.getMapper(VetMapper.class);

    private void initMapperDependencies() throws Exception {
        // VetMapperImpl expects a SpecialtyMapper to be injected; Mappers.getMapper does not perform Spring injection.
        java.lang.reflect.Field f = mapper.getClass().getDeclaredField("specialtyMapper");
        f.setAccessible(true);
        f.set(mapper, Mappers.getMapper(SpecialtyMapper.class));
    }

    @Test
    void shouldMapVetToDtoAndCollections() throws Exception {
        initMapperDependencies();

        Vet vet = new Vet();
        vet.setId(2);
        vet.setFirstName("Doc");
        Specialty s = new Specialty();
        s.setId(10);
        s.setName("surg");
        vet.addSpecialty(s);

        VetDto dto = mapper.toVetDto(vet);
        assertThat(dto.getFirstName()).isEqualTo("Doc");
        assertThat(mapper.toVetDtos(Arrays.asList(vet))).hasSize(1);
    }

    @Test
    void shouldMapFieldsDtoIgnoreId() throws Exception {
        initMapperDependencies();

        var fields = new org.springframework.samples.petclinic.rest.dto.VetFieldsDto();
        fields.setFirstName("F");
        fields.setLastName("L");
        var vet = mapper.toVet(fields);
        assertThat(vet.getId()).isNull();
    }

    @Test
    void shouldMapMultipleSpecialties() throws Exception {
        initMapperDependencies();

        Vet vet = new Vet();
        vet.setId(3);
        vet.setFirstName("Multi");
        Specialty s1 = new Specialty();
        s1.setId(11);
        s1.setName("dent");
        Specialty s2 = new Specialty();
        s2.setId(12);
        s2.setName("card");
        vet.addSpecialty(s1);
        vet.addSpecialty(s2);

        var dto = mapper.toVetDto(vet);
        assertThat(dto.getSpecialties()).hasSize(2);
        var dtos = mapper.toVetDtos(java.util.Arrays.asList(vet));
        assertThat(dtos.iterator().next().getSpecialties()).hasSize(2);
    }

    @Test
    void shouldHandleNullOrEmptySpecialties() throws Exception {
        initMapperDependencies();

        Vet vet = new Vet();
        vet.setId(4);
        vet.setFirstName("None");
        // specialties default to empty list, ensure mapping does not throw and returns empty list
        var dto = mapper.toVetDto(vet);
        assertThat(dto.getSpecialties()).isEmpty();

        // explicitly set empty specialties collection -> should remain empty after mapping
        vet.setSpecialties(java.util.Collections.emptyList());
        var dto2 = mapper.toVetDto(vet);
        assertThat(dto2.getSpecialties()).isEmpty();

        // setting null specialties on model throws NPE (model contract) - assert that behavior
        org.junit.jupiter.api.Assertions.assertThrows(NullPointerException.class, () -> vet.setSpecialties(null));
    }
}