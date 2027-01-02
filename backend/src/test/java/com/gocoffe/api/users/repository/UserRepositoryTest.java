package com.gocoffe.api.users.repository;

import com.gocoffe.api.TestcontainersConfiguration;
import com.gocoffe.api.users.model.Role;
import com.gocoffe.api.users.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldFindUserByEmail() {
        userRepository.saveAndFlush(new User("Ana", "Ana@Cafe.com", "hash-de-teste", Role.ADMIN));

        User user = userRepository.findByEmail("ana@cafe.com").orElseThrow();

        assertEquals("Ana", user.getName());
        assertTrue(userRepository.findByEmail("bia@cafe.com").isEmpty());
    }

    @Test
    void shouldStoreRoleAsText() {
        userRepository.saveAndFlush(new User("Ana", "ana@cafe.com", "hash-de-teste", Role.ADMIN));

        assertEquals("ADMIN", jdbcTemplate.queryForObject("SELECT role FROM users", String.class));
    }

    @Test
    void shouldRejectDuplicatedEmailEvenWithDifferentCase() {
        userRepository.saveAndFlush(new User("Ana", "ana@cafe.com", "hash-de-teste", Role.ADMIN));

        assertThrows(DataIntegrityViolationException.class, () -> userRepository.saveAndFlush(
                new User("Outra Ana", "ANA@cafe.com", "hash-de-teste", Role.EMPLOYEE)));
    }
}
