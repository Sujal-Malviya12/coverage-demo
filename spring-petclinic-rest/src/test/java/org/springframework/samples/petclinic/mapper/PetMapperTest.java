package org.springframework.samples.petclinic.mapper;

import java.time.LocalDate;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.PetType;
import org.springframework.samples.petclinic.rest.dto.PetDto;
import org.springframework.samples.petclinic.rest.dto.PetFieldsDto;

class PetMapperTest {

    private final PetMapper mapper = Mappers.getMapper(PetMapper.class);

    private void initMapperDependencies() {
        var impl = (org.springframework.samples.petclinic.mapper.PetMapperImpl) mapper;
        var visitMapper = Mappers.getMapper(org.springframework.samples.petclinic.mapper.VisitMapper.class);
        try {
            java.lang.reflect.Field f = impl.getClass().getDeclaredField("visitMapper");
            f.setAccessible(true);
            f.set(impl, visitMapper);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void shouldMapPetToPetDto() {
        PetType type = new PetType();
        type.setId(1);
        type.setName("dog");

        Pet pet = new Pet();
        pet.setId(10);
        pet.setName("Buddy");
        pet.setBirthDate(LocalDate.now());
        pet.setType(type);

        PetDto dto = mapper.toPetDto(pet);

        assertThat(dto.getName()).isEqualTo("Buddy");
        assertThat(dto.getType().getName()).isEqualTo("dog");
    }

    @Test
    void shouldMapPetDtoToPet() {
        PetDto dto = new PetDto();
        dto.setId(42);
        dto.setName("Rex");
        dto.setOwnerId(5);

        Pet pet = mapper.toPet(dto);

        assertThat(pet.getId()).isEqualTo(42);
        assertThat(pet.getName()).isEqualTo("Rex");
        assertThat(pet.getOwner()).isNotNull();
        assertThat(pet.getOwner().getId()).isEqualTo(5);
    }

    @Test
    void shouldIgnoreFieldsFromPetFieldsDto() {
        PetFieldsDto fields = new PetFieldsDto();
        fields.setName("IgnoredIdPet");

        Pet pet = mapper.toPet(fields);

        // mappings marked with ignore should not set these fields (fields DTO doesn't contain id/owner)
        assertThat(pet.getId()).isNull();
        assertThat(pet.getOwner()).isNull();
        assertThat(pet.getName()).isEqualTo("IgnoredIdPet");
    }

    @Test
    void shouldMapCollectionsAndHandleNulls() {
        Pet p1 = new Pet();
        p1.setId(1);
        Pet p2 = new Pet();
        p2.setId(2);

        var dtos = mapper.toPetsDto(Arrays.asList(p1, p2));
        assertThat(dtos).hasSize(2);

        assertThat(mapper.toPetDto(null)).isNull();
        assertThat(mapper.toPet((PetDto) null)).isNull();
        assertThat(mapper.toPet((PetFieldsDto) null)).isNull();
    }

    @Test
    void shouldHandleNullTypeAndRoundTrip() {
        Pet p = new Pet();
        p.setId(33);
        p.setName("NoType");
        p.setType(null);

        var dto = mapper.toPetDto(p);
        assertThat(dto.getType()).isNull();

        var back = mapper.toPet(dto);
        assertThat(back.getType()).isNull();
    }

    @Test
    void shouldMapPetWithVisits() {
        Pet p = new Pet();
        p.setId(50);
        p.setName("HasVisits");

        var visit = new org.springframework.samples.petclinic.model.Visit();
        visit.setId(101);
        visit.setDescription("shot");
        visit.setPet(p);
        var visits = new java.util.ArrayList<>(p.getVisits());
        visits.add(visit);
        p.setVisits(visits);

        initMapperDependencies();
        var dto = mapper.toPetDto(p);
        assertThat(dto.getVisits()).isNotNull();
        assertThat(dto.getVisits()).hasSize(1);
        assertThat(dto.getVisits().iterator().next().getPetId()).isEqualTo(50);
    }

    @Test
    void shouldMapPetTypeCollection() {
        PetType t = new PetType();
        t.setId(5);
        t.setName("cat");

        var dtos = mapper.toPetTypeDtos(java.util.List.of(t));
        assertThat(dtos).hasSize(1);
        var td = dtos.iterator().next();
        assertThat(td.getId()).isEqualTo(5);
        assertThat(td.getName()).isEqualTo("cat");
    }
}
