package com.openclassrooms.starterjwt.security.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

class UserDetailsImplTest {

    private static final Long USER_ID = 1L;
    private static final String USERNAME = "user@example.com";
    private static final String PASSWORD = "encoded-password";

    private UserDetailsImpl userDetails;

    @BeforeEach
    void setUp() {
        userDetails = createUserDetails(USER_ID, false);
    }

    // ==================================================
    // AUTHORITIES
    // ==================================================

    @Test
    void shouldReturnUserAndAdminAuthoritiesForAdmin() {

        // Arrange
        UserDetailsImpl admin = createUserDetails(USER_ID, true);

        // Act
        List<String> authorities = getAuthorityNames(admin);

        // Assert
        assertEquals(
                List.of("ROLE_USER", "ROLE_ADMIN"),
                authorities
        );
    }

    @Test
    void shouldReturnUserAuthorityForStandardUser() {

        // Act
        List<String> authorities = getAuthorityNames(userDetails);

        // Assert
        assertEquals(List.of("ROLE_USER"), authorities);
    }

    @Test
    void shouldReturnUserAuthorityWhenAdminIsNull() {

        // Arrange
        UserDetailsImpl user = createUserDetails(USER_ID, null);

        // Act
        List<String> authorities = getAuthorityNames(user);

        // Assert
        assertEquals(List.of("ROLE_USER"), authorities);
    }

    // ==================================================
    // EQUALS
    // ==================================================

    @Test
    @SuppressWarnings({"EqualsWithItself", "SimplifiableAssertion"})
    void shouldBeEqualToItself() {

        assertTrue(userDetails.equals(userDetails));
    }

    @Test
    void shouldBeEqualWhenIdsAreIdentical() {

        // Arrange
        UserDetailsImpl otherUser = UserDetailsImpl.builder()
                .id(USER_ID)
                .username("other@example.com")
                .firstName("Other")
                .lastName("User")
                .password("other-password")
                .admin(true)
                .build();

        // Assert
        assertEquals(userDetails, otherUser);
        assertEquals(otherUser, userDetails);
    }

    @Test
    void shouldNotBeEqualWhenIdsAreDifferent() {

        // Arrange
        UserDetailsImpl otherUser = createUserDetails(2L, false);

        // Assert
        assertNotEquals(userDetails, otherUser);
    }

    @Test
    @SuppressWarnings({"ConstantValue", "SimplifiableAssertion"})
    void shouldNotBeEqualToNull() {

        assertFalse(userDetails.equals(null));
    }

    @Test
    @SuppressWarnings({"EqualsBetweenInconvertibleTypes", "SimplifiableAssertion"})
    void shouldNotBeEqualToAnotherObjectType() {

        assertFalse(userDetails.equals(USERNAME));
    }

    @Test
    void shouldNotBeEqualToSubclassWithSameId() {

        // Arrange
        UserDetailsImpl subclass = new UserDetailsImpl(
                USER_ID,
                USERNAME,
                "Test",
                "User",
                false,
                PASSWORD
        ) {
        };

        // Assert
        assertNotEquals(userDetails, subclass);
        assertNotEquals(subclass, userDetails);
    }

    @Test
    void shouldBeEqualWhenBothIdsAreNull() {

        // Arrange
        UserDetailsImpl firstUser = createUserDetails(null, false);
        UserDetailsImpl secondUser = createUserDetails(null, true);

        // Assert
        assertEquals(firstUser, secondUser);
    }

    @Test
    void shouldNotBeEqualWhenOnlyOneIdIsNull() {

        // Arrange
        UserDetailsImpl otherUser = createUserDetails(null, false);

        // Assert
        assertNotEquals(userDetails, otherUser);
        assertNotEquals(otherUser, userDetails);
    }

    // ==================================================
    // HASHCODE
    // ==================================================

    @Test
    void shouldReturnSameHashCodeForIdenticalIds() {

        // Arrange
        UserDetailsImpl otherUser = createUserDetails(USER_ID, true);

        // Assert
        assertEquals(
                userDetails.hashCode(),
                otherUser.hashCode()
        );

        assertEquals(
                Objects.hash(USER_ID),
                userDetails.hashCode()
        );
    }

    @Test
    void shouldReturnExpectedHashCodeWhenIdIsNull() {

        // Arrange
        UserDetailsImpl user = createUserDetails(null, false);

        // Assert
        assertEquals(
                Objects.hash((Long) null),
                user.hashCode()
        );
    }

    @Test
    void shouldReturnEncodedPassword() {

        // Act
        String result = userDetails.getPassword();

        // Assert
        assertEquals(PASSWORD, result);
    }

    // ==================================================
    // JSON SERIALIZATION
    // ==================================================

    @Test
    void shouldNotExposePasswordDuringJsonSerialization()
            throws Exception {

        // Arrange
        ObjectMapper objectMapper = new ObjectMapper();

        // Act
        String json = objectMapper.writeValueAsString(userDetails);
        JsonNode result = objectMapper.readTree(json);

        // Assert
        assertAll(
                () -> assertFalse(result.has("password")),
                () -> assertFalse(json.contains(PASSWORD)),
                () -> assertEquals(
                        USER_ID.longValue(),
                        result.get("id").asLong()
                ),
                () -> assertEquals(
                        USERNAME,
                        result.get("username").asText()
                ),
                () -> assertEquals(
                        "Test",
                        result.get("firstName").asText()
                ),
                () -> assertEquals(
                        "User",
                        result.get("lastName").asText()
                ),
                () -> assertFalse(
                        result.get("admin").asBoolean()
                )
        );
    }

    // ==================================================
    // HELPERS
    // ==================================================

    private UserDetailsImpl createUserDetails(
            Long id,
            Boolean admin) {

        return UserDetailsImpl.builder()
                .id(id)
                .username(USERNAME)
                .firstName("Test")
                .lastName("User")
                .password(PASSWORD)
                .admin(admin)
                .build();
    }

    private List<String> getAuthorityNames(
            UserDetailsImpl user) {

        return user.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
    }
}
