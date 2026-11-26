package com.tecsup.petclinic.webs;

import static org.hamcrest.CoreMatchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import com.tecsup.petclinic.dtos.VisitDTO;

import lombok.extern.slf4j.Slf4j;

@AutoConfigureMockMvc
@SpringBootTest
@Slf4j
public class VisitControllerTest {

	private static final ObjectMapper om = new ObjectMapper().findAndRegisterModules();

	@Autowired
	private MockMvc mockMvc;

	@Test
	public void testFindAllVisits() throws Exception {
		mockMvc.perform(get("/visits"))
				.andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
				.andExpect(jsonPath("$[0].id", is(1)))
				.andExpect(jsonPath("$[0].petId", is(7)));
	}

	@Test
	public void testFindVisitOK() throws Exception {
		mockMvc.perform(get("/visits/1"))
				.andExpect(content().contentType(MediaType.APPLICATION_JSON))
				.andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id", is(1)))
				.andExpect(jsonPath("$.petId", is(7)));
	}

	@Test
	public void testFindVisitKO() throws Exception {
		mockMvc.perform(get("/visits/666"))
				.andExpect(status().isNotFound());
	}

	@Test
	public void testCreateVisit() throws Exception {
		VisitDTO newVisit = new VisitDTO(null, 1, LocalDate.of(2025, 6, 15), "Control anual");

		ResultActions mvcActions = mockMvc.perform(post("/visits")
				.content(om.writeValueAsString(newVisit))
				.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
				.andDo(print())
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.petId", is(1)))
				.andExpect(jsonPath("$.description", is("Control anual")));

		String response = mvcActions.andReturn().getResponse().getContentAsString();
		Integer id = JsonPath.parse(response).read("$.id");

		mockMvc.perform(delete("/visits/" + id))
				.andExpect(status().isOk());
	}

	@Test
	public void testUpdateVisit() throws Exception {
		VisitDTO newVisit = new VisitDTO(null, 1, LocalDate.of(2025, 6, 20), "Vacunacion");

		ResultActions mvcActions = mockMvc.perform(post("/visits")
				.content(om.writeValueAsString(newVisit))
				.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
				.andExpect(status().isCreated());

		String response = mvcActions.andReturn().getResponse().getContentAsString();
		Integer id = JsonPath.parse(response).read("$.id");

		VisitDTO updatedVisit = new VisitDTO(id.longValue(), 1, LocalDate.of(2025, 6, 21), "Vacunacion antirrabica");
		mockMvc.perform(put("/visits/" + id)
				.content(om.writeValueAsString(updatedVisit))
				.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
				.andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.description", is("Vacunacion antirrabica")));

		mockMvc.perform(delete("/visits/" + id))
				.andExpect(status().isOk());
	}

	@Test
	public void testDeleteVisitKO() throws Exception {
		mockMvc.perform(delete("/visits/1000"))
				.andExpect(status().isNotFound());
	}
}
