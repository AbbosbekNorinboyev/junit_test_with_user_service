package uz.pdp.mock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    UserService userService;
    @Mock
    UserRepository userRepository;

    @BeforeEach
    void setUp() {
//        userRepository = Mockito.mock(UserRepository.class); // mock object create
        userService = new UserService(userRepository);
    }

    @Test
    void successFullyCreated() {
        User user = User.builder()
                .email("user@gmail.com")
                .username("user")
                .password("user123")
                .build();
        Mockito.when(userRepository.save(user)).thenReturn(User.builder()
                .id(3)
                .email(user.getEmail())
                .username(user.getUsername())
                .password(user.getPassword())
                .build());
        User actual = userService.create(user);
        assertEquals(3, actual.getId());
        assertEquals("user@gmail.com", actual.getEmail());
        assertEquals("user", actual.getUsername());
        Mockito.verify(userRepository, atLeast(1)).save(user);
        Mockito.verify(userRepository, atLeast(1)).findByEmail(user.getEmail());
    }

    @Test
    void canNotBeNull() {
//        User user = null;
//        Mockito.when(userRepository.save(null))
//                .thenThrow(new RuntimeException("Persistent object can not be null"));
        assertThrows(RuntimeException.class, () -> userService.create(null))
                .printStackTrace();
//        Mockito.verify(userRepository, times(1)).save(null);
    }

    @Test
    void emailAlreadyTakenTest() {
        User user = User.builder().email("john@gmail.com").build();
        Mockito.when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(new User()));
        assertThrows(RuntimeException.class, () -> userService.create(user)).printStackTrace();
        Mockito.verify(userRepository, times(1)).findByEmail(anyString());
    }

    @Test
    void usernameAlreadyTakenTest() {
        User user = User.builder().username("john").email("jlkesh@gmail.com").build();
        Mockito.when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        Mockito.when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(new User()));
        assertThrows(RuntimeException.class, () -> userService.create(user)).printStackTrace();
        Mockito.verify(userRepository, times(1)).findByEmail(anyString());
        Mockito.verify(userRepository, times(1)).findByUsername(anyString());
    }

    @Test
    void successfullySaveTest() {
        User user = User.builder().username("jlkesh").email("jlkesh@gmail.com").build();
        Mockito.when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        Mockito.when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());
        Mockito.when(userRepository.save(user)).thenReturn(User.builder()
                .id(10)
                .username("jlkesh")
                .email("jlkesh@gmail.com")
                .build()
        );
        User actual = userService.create(user);
        assertEquals(10, actual.getId());
        assertEquals("jlkesh", actual.getUsername());
        Mockito.verify(userRepository, times(1)).findByEmail(anyString());
        Mockito.verify(userRepository, times(1)).findByUsername(anyString());
        Mockito.verify(userRepository, times(1)).save(user);
    }

    @Test
    void successfulGetTest() {
        User user = new User(1, "john", "john@gmail.com", "john123");
        when(userRepository.findById(1)).thenReturn(Optional.of(user));
        User actual = userService.get(1);
        assertEquals(1, actual.getId());
        assertEquals(user.getEmail(), actual.getEmail());
        assertEquals(user.getUsername(), actual.getUsername());
        assertEquals(user.getPassword(), actual.getPassword());
        verify(userRepository, times(1)).findById(1);
    }

    @Test
    void failedGetTest() {
        when(userRepository.findById(anyInt())).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> userService.get(anyInt())).printStackTrace();
        verify(userRepository, times(1)).findById(anyInt());
    }
}