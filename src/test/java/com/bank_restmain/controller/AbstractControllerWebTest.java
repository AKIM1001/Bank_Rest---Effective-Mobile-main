package com.bank_restmain.controller;

import com.bank_restmain.dto.UserDto;
import com.bank_restmain.entity.User;
import com.bank_restmain.request.UserRequest;
import com.bank_restmain.service.ServiceContract;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AbstractControllerWebTest.TestUserAbstractController.class)
class AbstractControllerWebTest {
	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private ServiceContract<UserDto, User, UserRequest> serviceContract;

	@RestController
	@RequestMapping("/api/v1/test-abstract")
	static class TestUserAbstractController extends AbstractController<UserDto, User, UserRequest> {
		public TestUserAbstractController(ServiceContract<UserDto, User, UserRequest> service) {
			super(service);
		}
	}

	@Test
	@WithMockUser
	void save_returnsOk_andDelegatesToService() throws Exception {
		String body = "{" +
			"\"id\":1," +
			"\"name\":\"John\"," +
			"\"email\":\"john@example.com\"," +
			"\"hashPassword\":\"hash\"," +
			"\"createdAt\":\"2025-01-01T10:00:00\"," +
			"\"role\":\"ADMIN\"}";

		mockMvc.perform(post("/api/v1/test-abstract/save")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
				.andExpect(status().isOk());

		verify(serviceContract).save(any());
	}

	@Test
	@WithMockUser
	void findAll_returnsOk() throws Exception {
		when(serviceContract.findAll()).thenReturn(List.of());
		mockMvc.perform(get("/api/v1/test-abstract/all").accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk());
	}

	@Test
	@WithMockUser
	void findById_returnsOk() throws Exception {
		when(serviceContract.findById(5L)).thenReturn(new UserDto(5L, "J", "e", "h", LocalDateTime.now(), null));
		mockMvc.perform(get("/api/v1/test-abstract/find/{id}", 5))
				.andExpect(status().isOk());
	}

	@Test
	@WithMockUser
	void deleteById_returnsOk() throws Exception {
		mockMvc.perform(delete("/api/v1/test-abstract/delete/{id}", 7))
				.andExpect(status().isOk());
		verify(serviceContract).deleteById(7L);
	}
} 