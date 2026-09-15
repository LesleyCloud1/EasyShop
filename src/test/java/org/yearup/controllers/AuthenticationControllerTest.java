package org.yearup.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.data.ProfileDao;
import org.yearup.data.UserDao;
import org.yearup.models.User;
import org.yearup.models.authentication.RegisterUserDto;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthenticationControllerTest {
    private UserDao users;
    private ProfileDao profiles;
    private AuthenticationController controller;
    private RegisterUserDto request;

    @BeforeEach void setup() {
        users = mock(UserDao.class);
        profiles = mock(ProfileDao.class);
        controller = new AuthenticationController(null, null, users, profiles);
        request = new RegisterUserDto();
        request.setUsername("new-user");
        request.setPassword("test-password");
        request.setConfirmPassword("test-password");
    }

    @Test void publicRegistrationCannotGrantAdmin() {
        request.setRole("ADMIN");
        when(users.create(any())).thenReturn(new User(7, "new-user", "", "ROLE_USER"));
        assertEquals(HttpStatus.CREATED, controller.register(request).getStatusCode());
        ArgumentCaptor<User> capture = ArgumentCaptor.forClass(User.class);
        verify(users).create(capture.capture());
        assertEquals("ROLE_USER", capture.getValue().getRole());
        verify(profiles).create(argThat(profile -> profile.getUserId() == 7));
    }

    @Test void mismatchedPasswordsDoNotCreateAccount() {
        request.setConfirmPassword("different");
        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> controller.register(request));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        verifyNoInteractions(users, profiles);
    }

    @Test void duplicateUsernameRemainsBadRequest() {
        when(users.exists("new-user")).thenReturn(true);
        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> controller.register(request));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        verify(users, never()).create(any());
    }
}
