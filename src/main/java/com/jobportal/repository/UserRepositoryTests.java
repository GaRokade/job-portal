//package com.jobportal.repository;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertFalse;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//import static org.junit.jupiter.api.Assertions.assertTrue;
//
//import java.util.Optional;
//
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.dao.DataIntegrityViolationException;
//import org.springframework.transaction.annotation.Transactional;
//
//import com.jobportal.entity.Role;
//import com.jobportal.entity.User;
//import com.jobportal.enums.RoleName;
//
//@SpringBootTest
//@Transactional   // every test is rolled back, so no test data stays in MySQL
//class UserRepositoryTests {
//
//    @Autowired
//    private UserRepository userRepository;
//
//    @Autowired
//    private RoleRepository roleRepository;
//
//    private User buildUser(String email) {
//        Role role = roleRepository.findByName(RoleName.ROLE_CANDIDATE).orElseThrow();
//        User user = new User();
//        user.setFullName("Test Candidate");
//        user.setEmail(email);
//        user.setPassword("dummy-hash");
//        user.setRole(role);
//        return user;
//    }
//
//    @Test
//    void shouldSaveAndFindUserByEmail() {
//        userRepository.save(buildUser("test1@example.com"));
//
//        Optional<User> found = userRepository.findByEmail("test1@example.com");
//
//        assertTrue(found.isPresent());
//        assertEquals("Test Candidate", found.get().getFullName());
//        assertTrue(found.get().isEnabled());
//    }
//
//    @Test
//    void shouldReturnFalseWhenEmailDoesNotExist() {
//        assertFalse(userRepository.existsByEmail("nobody@example.com"));
//    }
//
//    @Test
//    void shouldRejectDuplicateEmail() {
//        userRepository.saveAndFlush(buildUser("dup@example.com"));
//
//        assertThrows(DataIntegrityViolationException.class,
//                () -> userRepository.saveAndFlush(buildUser("dup@example.com")));
//    }
//}