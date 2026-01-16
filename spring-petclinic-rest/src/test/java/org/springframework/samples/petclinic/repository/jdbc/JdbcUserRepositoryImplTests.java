package org.springframework.samples.petclinic.repository.jdbc;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.samples.petclinic.model.Role;
import org.springframework.samples.petclinic.model.User;
import org.springframework.samples.petclinic.repository.UserRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles({"h2", "jdbc"})
@TestPropertySource(properties = {
        "spring.sql.init.platform=h2",
        "spring.h2.console.enabled=false"
})
class JdbcUserRepositoryImplTests {

    @Autowired
    UserRepository userRepository;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    @Transactional
    void saveNewUserAndUpdateExistingAndSkipNullRole() {
        User u = new User();
        u.setUsername("test_user_1");
        u.setPassword("pass1");
        u.setEnabled(true);
        Role r = new Role();
        r.setName("ROLE_USER");
        u.setRoles(java.util.Set.of(r));

        userRepository.save(u);

        Integer countUsers = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users WHERE username='test_user_1'", Integer.class);
        assertThat(countUsers).isEqualTo(1);

        Integer countRoles = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM roles WHERE username='test_user_1'", Integer.class);
        assertThat(countRoles).isEqualTo(1);

        // now update existing user (change password)
        u.setPassword("newpass");
        userRepository.save(u);

        Integer countUsersAfterUpdate = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users WHERE username='test_user_1'", Integer.class);
        assertThat(countUsersAfterUpdate).isEqualTo(1);

        String pw = jdbcTemplate.queryForObject("SELECT password FROM users WHERE username='test_user_1'", String.class);
        assertThat(pw).isEqualTo("newpass");

        // test skipping insertion of roles with null name
        User u2 = new User();
        u2.setUsername("test_user_2");
        u2.setPassword("p2");
        u2.setEnabled(false);
        Role r2 = new Role();
        r2.setName(null);
        u2.setRoles(java.util.Set.of(r2));
        userRepository.save(u2);

        Integer rolesCountForU2 = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM roles WHERE username='test_user_2'", Integer.class);
        assertThat(rolesCountForU2).isEqualTo(0);
    }
}
