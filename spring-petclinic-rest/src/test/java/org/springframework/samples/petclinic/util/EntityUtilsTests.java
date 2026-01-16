package org.springframework.samples.petclinic.util;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.Test;
import org.springframework.orm.ObjectRetrievalFailureException;
import org.springframework.samples.petclinic.model.PetType;

class EntityUtilsTests {

    @Test
    void shouldFindEntityById() {
        PetType t1 = new PetType();
        t1.setId(1);
        PetType t2 = new PetType();
        t2.setId(2);
        List<PetType> list = Arrays.asList(t1, t2);

        PetType found = EntityUtils.getById(list, PetType.class, 2);

        assertThat(found).isSameAs(t2);
    }

    @Test
    void shouldThrowWhenNotFound() {
        PetType t1 = new PetType();
        t1.setId(1);
        List<PetType> list = Arrays.asList(t1);

        assertThatThrownBy(() -> EntityUtils.getById(list, PetType.class, 99))
                .isInstanceOf(ObjectRetrievalFailureException.class);
    }
}
