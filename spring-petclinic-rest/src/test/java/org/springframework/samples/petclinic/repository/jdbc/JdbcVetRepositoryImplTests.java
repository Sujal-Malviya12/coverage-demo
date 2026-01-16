package org.springframework.samples.petclinic.repository.jdbc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.samples.petclinic.model.Specialty;
import org.springframework.samples.petclinic.model.Vet;
import org.springframework.samples.petclinic.repository.VetRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles({"h2", "jdbc"})
@TestPropertySource(properties = {
        "spring.sql.init.platform=h2",
        "spring.h2.console.enabled=false"
})
class JdbcVetRepositoryImplTests {

    @Autowired
    VetRepository vetRepository;

    @Test
    void findByIdExistingAndNotFound() {
        // existing vet (data loaded from SQL scripts)
        Vet v = vetRepository.findById(1);
        assertThat(v).isNotNull();
        assertThat(v.getFirstName()).isNotNull();

        // not found should throw ObjectRetrievalFailureException
        assertThatThrownBy(() -> vetRepository.findById(-1)).isInstanceOf(RuntimeException.class);
    }

    @Test
    @Transactional
    void saveNewAndUpdateExisting() {
        Vet newVet = new Vet();
        newVet.setFirstName("New");
        newVet.setLastName("Vet");
        // specialty with null id should not be inserted
        Specialty s = new Specialty();
        s.setName("Temp");
        newVet.addSpecialty(s);

        vetRepository.save(newVet);
        assertThat(newVet.getId()).isNotNull();

        // add a real specialty id and update
        Specialty existing = new Specialty();
        existing.setId(1);
        newVet.clearSpecialties();
        newVet.addSpecialty(existing);
        vetRepository.save(newVet);

        Vet fetched = vetRepository.findById(newVet.getId());
        assertThat(fetched.getSpecialties()).isNotEmpty();

        // update existing vet
        fetched.setLastName("Updated");
        vetRepository.save(fetched);
        Vet updated = vetRepository.findById(fetched.getId());
        assertThat(updated.getLastName()).isEqualTo("Updated");
    }
}
