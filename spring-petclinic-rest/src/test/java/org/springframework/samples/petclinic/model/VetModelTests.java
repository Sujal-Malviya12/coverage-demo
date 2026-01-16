package org.springframework.samples.petclinic.model;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.Test;

class VetModelTests {

    @Test
    void specialtiesSortedAndUnmodifiable() {
        Vet vet = new Vet();
        Specialty a = new Specialty(); a.setName("zeta");
        Specialty b = new Specialty(); b.setName("alpha");
        vet.addSpecialty(a);
        vet.addSpecialty(b);

        List<Specialty> specs = vet.getSpecialties();
        assertThat(specs).hasSize(2);
        // sorted by name ascending
        assertThat(specs.get(0).getName()).isEqualTo("alpha");
        assertThatThrownBy(() -> specs.add(new Specialty())).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void setSpecialtiesNullThrowsNPE() {
        Vet vet = new Vet();
        assertThatThrownBy(() -> vet.setSpecialties(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void addAndClearSpecialties() {
        Vet vet = new Vet();
        Specialty s = new Specialty(); s.setName("s");
        vet.addSpecialty(s);
        assertThat(vet.getNrOfSpecialties()).isEqualTo(1);
        vet.clearSpecialties();
        assertThat(vet.getNrOfSpecialties()).isEqualTo(0);
    }
}