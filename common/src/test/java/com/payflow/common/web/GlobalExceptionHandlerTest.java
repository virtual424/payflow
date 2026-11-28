package com.payflow.common.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.payflow.common.error.ResourceNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.*;

class GlobalExceptionHandlerTest {

	private final MockMvc mvc = MockMvcBuilders
		.standaloneSetup(new TestController())
		.setControllerAdvice(new GlobalExceptionHandler())
		.build();

	@Test
	void notFound_isProblemDetailWithCodeAndDetails() throws Exception {
		mvc
			.perform(get("/test/items/42"))
			.andExpect(status().isNotFound())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.errorCode").value("RESOURCE_NOT_FOUND"))
			.andExpect(jsonPath("$.resourceId").value("42"))
			.andExpect(jsonPath("$.instance").value("/test/items/42"));
	}

	@Test
	void invalidBody_returns400WithEveryFieldError() throws Exception {
		mvc
			.perform(post("/test/items").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\",\"qty\":0}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.errors.length()").value(2));
	}

	@Test
	void unexpected_returns500WithoutLeakingMessage() throws Exception {
		mvc
			.perform(get("/test/boom"))
			.andExpect(status().isInternalServerError())
			.andExpect(
				jsonPath("$.detail").value(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("secret")))
			);
	}

	@RestController
	@RequestMapping("/test")
	static class TestController {

		@GetMapping("/items/{id}")
		void get(@PathVariable long id) {
			throw new ResourceNotFoundException("Item", id);
		}

		@PostMapping("/items")
		void create(@Valid @RequestBody Item item) {}

		@GetMapping("/boom")
		void boom() {
			throw new IllegalStateException("secret internals");
		}
	}

	record Item(@NotBlank String name, @Min(1) int qty) {}
}
