package com.bank_restmain.controller;

import com.bank_restmain.dto.UserDto;
import com.bank_restmain.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;
import org.springframework.security.test.context.support.WithMockUser;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@WithMockUser
class UserControllerUnitTest {
	private UserService userService;
	private UserController controller;

	@BeforeEach
	void setUp() {
		userService = Mockito.mock(UserService.class);
		controller = new UserController(userService);
	}

	@Test
	void findByEmail_returnsOkWithBody() {
		UserDto dto = new UserDto(1L, "John", "john@example.com", "h", LocalDateTime.now(), null);
		when(userService.findByEmail("john@example.com")).thenReturn(dto);

		ResponseEntity<UserDto> resp = controller.findByEmail("john@example.com");

		assertEquals(200, resp.getStatusCode().value());
		assertEquals(dto, resp.getBody());
	}

	@Test
	void deleteByEmail_returnsNoContent() {
		ResponseEntity<Void> resp = controller.deleteByEmail("john@example.com");
		assertEquals(204, resp.getStatusCode().value());
		verify(userService).deleteByEmail("john@example.com");
	}
} 