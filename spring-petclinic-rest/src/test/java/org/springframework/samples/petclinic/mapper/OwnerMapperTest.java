package org.springframework.samples.petclinic.mapper;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.samples.petclinic.model.Owner;
import org.springframework.samples.petclinic.model.Role;
import org.springframework.samples.petclinic.model.User;
import org.springframework.samples.petclinic.rest.dto.OwnerDto;
import org.springframework.samples.petclinic.rest.dto.OwnerFieldsDto;
import org.springframework.samples.petclinic.rest.dto.RoleDto;
import org.springframework.samples.petclinic.rest.dto.UserDto;

class OwnerMapperTest {

    private final OwnerMapper ownerMapper = Mappers.getMapper(OwnerMapper.class);

    @Test
    void shouldMapOwnerToDtoAndBack() {
        Owner owner = new Owner();
        owner.setId(11);
        owner.setFirstName("Jane");
        owner.setLastName("Doe");
        owner.setAddress("1 Main St");
        owner.setCity("Town");
        owner.setTelephone("1234567890");

        OwnerDto dto = ownerMapper.toOwnerDto(owner);

        assertThat(dto.getFirstName()).isEqualTo("Jane");
        assertThat(dto.getLastName()).isEqualTo("Doe");

        Owner round = ownerMapper.toOwner(dto);
        assertThat(round.getFirstName()).isEqualTo("Jane");
        assertThat(round.getLastName()).isEqualTo("Doe");
    }

    @Test
    void shouldIgnoreFieldsFromOwnerFieldsDto() {
        OwnerFieldsDto fields = new OwnerFieldsDto();
        fields.setFirstName("Ignored");
        fields.setLastName("Owner");
        fields.setAddress("Addr");
        fields.setCity("City");
        fields.setTelephone("0123456789");

        Owner owner = ownerMapper.toOwner(fields);

        // id and pets are ignored by mapping
        assertThat(owner.getId()).isNull();
        assertThat(owner.getPets()).isEmpty();
        assertThat(owner.getFirstName()).isEqualTo("Ignored");
    }

    @Test
    void shouldMapCollectionsAndNull() {
        Owner o1 = new Owner();
        o1.setId(2);
        Owner o2 = new Owner();
        o2.setId(3);

        var dtos = ownerMapper.toOwnerDtoCollection(Arrays.asList(o1, o2));
        assertThat(dtos).hasSize(2);
        assertThat(ownerMapper.toOwners(null)).isNull();
    }
}

class UserMapperTest {

    private final UserMapper mapper = Mappers.getMapper(UserMapper.class);

    @Test
    void shouldMapUserToDto() {
        User user = new User();
        user.setUsername("admin");

        UserDto dto = mapper.toUserDto(user);

        assertThat(dto.getUsername()).isEqualTo("admin");
    }

    @Test
    void shouldMapDtoToUserAndNulls() {
        UserDto dto = new UserDto();
        dto.setUsername("u1");

        User u = mapper.toUser(dto);
        assertThat(u).isNotNull();
        assertThat(u.getUsername()).isEqualTo("u1");

        assertThat(mapper.toUserDto((User) null)).isNull();
        assertThat(mapper.toUser((UserDto) null)).isNull();
    }

    @Test
    void shouldMapRoleCollections() {
        Role r1 = new Role();
        r1.setName("ROLE_USER");
        Role r2 = new Role();
        r2.setName("ROLE_ADMIN");

        var dtos = mapper.toRoleDtos(Arrays.asList(r1, r2));
        assertThat(dtos).hasSize(2);
        assertThat(dtos).extracting(RoleDto::getName).containsExactly("ROLE_USER", "ROLE_ADMIN");

        RoleDto rd = new RoleDto();
        rd.setName("R");
        var roles = mapper.toRoles(Arrays.asList(rd));
        assertThat(roles).hasSize(1);
        assertThat(roles.iterator().next().getName()).isEqualTo("R");
    }
}
