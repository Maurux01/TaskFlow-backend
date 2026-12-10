package com.taskflow.taskflow_api;

import com.taskflow.taskflow_api.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:taskflow;DB_CLOSE_DELAY=-1",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.hibernate.ddl-auto=create-drop"
})
class TaskflowApiApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private TaskRepository taskRepository;

	@Test
	void supportsTaskCrudAndPartialStatusUpdates() throws Exception {
		taskRepository.deleteAll();

		mockMvc.perform(post("/api/tasks")
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
							{"name":"Entrega","description":"Proyecto","dueDate":"2026-12-10","status":"Pendiente"}
							"""))
				.andExpect(status().isCreated())
				.andExpect(header().exists("Location"))
				.andExpect(jsonPath("$.id", notNullValue()))
				.andExpect(jsonPath("$.name").value("Entrega"));

		Long taskId = taskRepository.findAll().get(0).getId();

		mockMvc.perform(get("/api/tasks"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].description").value("Proyecto"));

		mockMvc.perform(put("/api/tasks/{id}", taskId)
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"status\":\"DONE\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("DONE"))
				.andExpect(jsonPath("$.name").value("Entrega"));

		mockMvc.perform(delete("/api/tasks/{id}", taskId))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/tasks"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isEmpty());
	}

	@Test
	void rejectsTasksWithMissingRequiredFields() throws Exception {
		mockMvc.perform(post("/api/tasks")
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"name\":\"\",\"status\":\"Pendiente\"}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void returnsNotFoundForUnknownTask() throws Exception {
		mockMvc.perform(put("/api/tasks/{id}", Long.MAX_VALUE)
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"status\":\"DONE\"}"))
				.andExpect(status().isNotFound());

		mockMvc.perform(delete("/api/tasks/{id}", Long.MAX_VALUE))
				.andExpect(status().isNotFound());
	}

	@Test
	void allowsCrossOriginRequests() throws Exception {
		mockMvc.perform(options("/api/tasks")
					.header("Origin", "http://localhost:5500")
					.header("Access-Control-Request-Method", "POST"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "*"));
	}

}
