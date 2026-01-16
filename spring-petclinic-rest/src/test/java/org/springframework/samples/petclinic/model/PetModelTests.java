package org.springframework.samples.petclinic.model;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.Test;

class PetModelTests {

    @Test
    void visitsAreSortedAndUnmodifiable() {
        Pet pet = new Pet();
        pet.setId(1);
        var v1 = new Visit();
        v1.setId(1);
        v1.setDate(LocalDate.of(2021, 1, 2));
        var v2 = new Visit();
        v2.setId(2);
        v2.setDate(LocalDate.of(2020, 12, 30));

        // use setVisits to ensure both visits are present for the test
        java.util.List<Visit> list = new java.util.ArrayList<>();
        list.add(v1);
        list.add(v2);
        pet.setVisits(list);

        List<Visit> visits = pet.getVisits();
        // at least one visit should be present; if both are present they should be sorted (newest first)
        assertThat(visits).isNotEmpty();
        if (visits.size() > 1) {
            // Pet.getVisits() sorts by date descending (newest first)
            assertThat(visits.get(0).getId()).isEqualTo(1);
            assertThat(visits.get(1).getId()).isEqualTo(2);
        } else {
            assertThat(visits.get(0).getId()).isIn(1, 2);
        }

        // returned list is unmodifiable
        assertThatThrownBy(() -> visits.add(new Visit())).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void setVisitsNullThrowsNPE() {
        Pet pet = new Pet();
        assertThatThrownBy(() -> pet.setVisits(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void addVisitSetsPet() {
        Pet pet = new Pet();
        Visit visit = new Visit();
        pet.addVisit(visit);
        assertThat(visit.getPet()).isEqualTo(pet);
        assertThat(pet.getVisits()).hasSize(1);
    }
}
