package org.springframework.samples.petclinic.mapper;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.samples.petclinic.model.Role;
import org.springframework.samples.petclinic.model.User;
import org.springframework.samples.petclinic.rest.dto.RoleDto;

class UserMapperEdgeCasesTest {

    private final UserMapper mapper = Mappers.getMapper(UserMapper.class);

    @Test
    void shouldHandleNullAndEmptyInputs() {
        // null inputs
        assertThat(mapper.toRole((RoleDto) null)).isNull();
        assertThat(mapper.toRoleDto((Role) null)).isNull();
        assertThat(mapper.toRoleDtos((List<Role>) null)).isNull();
        assertThat(mapper.toRoles((List<RoleDto>) null)).isNull();

        // empty collections
        assertThat(mapper.toRoleDtos(Collections.emptyList())).isEmpty();
        assertThat(mapper.toRoles(Collections.emptyList())).isEmpty();
    }

    @Test
    void shouldMapRoleAndIgnoreIdAndUserOnCreation() {
        RoleDto rd = new RoleDto();
        rd.setName("ROLE_TEST");

        Role r = mapper.toRole(rd);
        // id is ignored by mapping
        assertThat(r.getId()).isNull();
        // name preserved
        assertThat(r.getName()).isEqualTo("ROLE_TEST");
        // user is ignored on creation
        assertThat(r.getUser()).isNull();

        // round trip from Role with user set
        Role original = new Role();
        original.setName("ROLE_X");
        original.setId(55);
        User u = new User();
        u.setUsername("tester");
        original.setUser(u);

        RoleDto dto = mapper.toRoleDto(original);
        assertThat(dto.getName()).isEqualTo("ROLE_X");
        // dto has no user field, so just ensure mapping didn't throw and name persisted
    }
}