package com.taskflow.taskflow_api;

import com.taskflow.taskflow_api.repository.TaskRepository;
import com.taskflow.taskflow_api.repository.AlarmRepository;
import com.taskflow.taskflow_api.repository.EventRepository;
import com.taskflow.taskflow_api.repository.TimerRepository;
import com.taskflow.taskflow_api.repository.UserRepository;
import com.taskflow.taskflow_api.repository.UserSettingsRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:taskflow;DB_CLOSE_DELAY=-1",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.jpa.open-in-view=false",
		"jwt.secret=taskflow-test-secret-key-that-is-at-least-32-bytes-long"
})
class TaskflowApiApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private TaskRepository taskRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private EventRepository eventRepository;

	@Autowired
	private AlarmRepository alarmRepository;

	@Autowired
	private TimerRepository timerRepository;

	@Autowired
	private UserSettingsRepository settingsRepository;


	@BeforeEach
	void clearDatabase() {
		settingsRepository.deleteAll();
		timerRepository.deleteAll();
		alarmRepository.deleteAll();
		eventRepository.deleteAll();
		taskRepository.deleteAll();
		userRepository.deleteAll();
	}

	@Test
	void supportsTaskCrudAndPartialStatusUpdates() throws Exception {
		String token = registerAndGetToken("ana@example.com");

		mockMvc.perform(post("/api/tasks")
					.header("Authorization", "Bearer " + token)
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
							{"name":"Entrega","description":"Proyecto","dueDate":"2026-12-10","status":"Pendiente"}
							"""))
				.andExpect(status().isCreated())
				.andExpect(header().exists("Location"))
				.andExpect(jsonPath("$.id", notNullValue()))
				.andExpect(jsonPath("$.name").value("Entrega"));

		Long taskId = taskRepository.findAll().get(0).getId();

		mockMvc.perform(get("/api/tasks").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].description").value("Proyecto"));

		mockMvc.perform(put("/api/tasks/{id}", taskId)
					.header("Authorization", "Bearer " + token)
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"status\":\"DONE\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("DONE"))
				.andExpect(jsonPath("$.name").value("Entrega"));

		mockMvc.perform(delete("/api/tasks/{id}", taskId).header("Authorization", "Bearer " + token))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/tasks").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isEmpty());
	}

	@Test
	void rejectsTasksWithMissingRequiredFields() throws Exception {
		String token = registerAndGetToken("validacion@example.com");
		mockMvc.perform(post("/api/tasks")
					.header("Authorization", "Bearer " + token)
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"name\":\"\",\"status\":\"Pendiente\"}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void returnsNotFoundForUnknownTask() throws Exception {
		String token = registerAndGetToken("noexiste@example.com");
		mockMvc.perform(put("/api/tasks/{id}", Long.MAX_VALUE)
					.header("Authorization", "Bearer " + token)
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"status\":\"DONE\"}"))
				.andExpect(status().isNotFound());

		mockMvc.perform(delete("/api/tasks/{id}", Long.MAX_VALUE).header("Authorization", "Bearer " + token))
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

	@Test
	void registersLogsInAndReturnsTheAuthenticatedProfile() throws Exception {
		String token = registerAndGetToken("profile@example.com");
		mockMvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("profile@example.com"))
				.andExpect(jsonPath("$.passwordHash").doesNotExist());

		mockMvc.perform(post("/api/auth/login")
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"email\":\"PROFILE@example.com\",\"password\":\"password123\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accessToken").isNotEmpty());
	}

	@Test
	void requiresAuthenticationAndKeepsTasksPrivatePerUser() throws Exception {
		mockMvc.perform(get("/api/tasks"))
				.andExpect(status().isUnauthorized())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.fieldErrors").isMap());
		String firstToken = registerAndGetToken("first@example.com");
		String secondToken = registerAndGetToken("second@example.com");
		mockMvc.perform(post("/api/tasks")
					.header("Authorization", "Bearer " + firstToken)
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"name\":\"Privada\",\"dueDate\":\"2026-12-10\",\"status\":\"PENDING\"}"))
				.andExpect(status().isCreated());
		mockMvc.perform(get("/api/tasks").header("Authorization", "Bearer " + secondToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isEmpty());
	}

	@Test
	void movesEventsToTrashAndRestoresThem() throws Exception {
		String token = registerAndGetToken("events@example.com");
		String eventResponse = mockMvc.perform(post("/api/events")
					.header("Authorization", "Bearer " + token)
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"title\":\"Reunión\",\"startAt\":\"2026-12-10T10:00:00Z\"}"))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		long id = ((Number) JsonPath.read(eventResponse, "$.id")).longValue();

		mockMvc.perform(delete("/api/events/{id}", id).header("Authorization", "Bearer " + token))
				.andExpect(status().isNoContent());
		mockMvc.perform(get("/api/events").header("Authorization", "Bearer " + token))
				.andExpect(jsonPath("$").isEmpty());
		mockMvc.perform(get("/api/events/trash").header("Authorization", "Bearer " + token))
				.andExpect(jsonPath("$[0].title").value("Reunión"));
		mockMvc.perform(put("/api/events/{id}/restore", id).header("Authorization", "Bearer " + token))
				.andExpect(status().isOk());
		mockMvc.perform(get("/api/events").header("Authorization", "Bearer " + token))
				.andExpect(jsonPath("$[0].title").value("Reunión"));
	}

	@Test
	void managesAlarmTimerAndSettingsForTheAuthenticatedUser() throws Exception {
		String token = registerAndGetToken("modules@example.com");
		mockMvc.perform(post("/api/alarms")
					.header("Authorization", "Bearer " + token)
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"label\":\"Despertar\",\"triggerAt\":\"2026-12-11T07:00:00Z\",\"enabled\":true}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.label").value("Despertar"));

		mockMvc.perform(post("/api/timer")
					.header("Authorization", "Bearer " + token)
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"durationSeconds\":3600}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("RUNNING"));
		mockMvc.perform(post("/api/timer/pause").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("PAUSED"));

		mockMvc.perform(put("/api/settings")
					.header("Authorization", "Bearer " + token)
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"theme\":\"dark\",\"notificationsEnabled\":false}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.theme").value("dark"))
				.andExpect(jsonPath("$.notificationsEnabled").value(false));
	}

	private String registerAndGetToken(String email) throws Exception {
		String response = mockMvc.perform(post("/api/auth/register")
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"name\":\"Prueba\",\"email\":\"" + email
							+ "\",\"password\":\"password123\"}"))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(response, "$.accessToken");
	}

}
