package org.springframework.samples.petclinic.util;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.Test;
import org.springframework.orm.ObjectRetrievalFailureException;
import org.springframework.samples.petclinic.model.Owner;

class EntityUtilsTest {

    @Test
    void shouldReturnEntityWhenFound() {
        Owner owner = new Owner();
        owner.setId(1);

        Owner result = EntityUtils.getById(List.of(owner), Owner.class, 1);

        assertThat(result).isSameAs(owner);
    }

    @Test
    void shouldThrowExceptionWhenListIsEmpty() {
        assertThatThrownBy(() ->
            EntityUtils.getById(List.of(), Owner.class, 99)
        ).isInstanceOf(ObjectRetrievalFailureException.class);
    }

    @Test
    void shouldThrowExceptionWhenIdDoesNotMatch() {
        Owner owner = new Owner();
        owner.setId(1);

        assertThatThrownBy(() ->
            EntityUtils.getById(List.of(owner), Owner.class, 99)
        ).isInstanceOf(ObjectRetrievalFailureException.class);
    }
}
