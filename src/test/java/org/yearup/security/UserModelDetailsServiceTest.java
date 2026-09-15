package org.yearup.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.yearup.data.UserDao;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserModelDetailsServiceTest {
    @Test void unknownUserIsAnAuthenticationFailure() {
        UserDao users = mock(UserDao.class);
        UserModelDetailsService service = new UserModelDetailsService(users);
        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("missing"));
    }
}
