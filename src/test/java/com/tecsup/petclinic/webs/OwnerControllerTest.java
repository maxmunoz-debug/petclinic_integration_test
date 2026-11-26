package com.tecsup.petclinic.webs;

import static org.hamcrest.CoreMatchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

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
import com.tecsup.petclinic.dtos.OwnerDTO;

import lombok.extern.slf4j.Slf4j;

@AutoConfigureMockMvc
@SpringBootTest
@Slf4j
public class OwnerControllerTest {

	private static final ObjectMapper om = new ObjectMapper();

	@Autowired
	private MockMvc mockMvc;

	@Test
	public void testFindAllOwners() throws Exception {
		mockMvc.perform(get("/owners"))
				.andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
				.andExpect(jsonPath("$[0].id", is(1)))
				.andExpect(jsonPath("$[0].firstName", is("George")))
				.andExpect(jsonPath("$[0].lastName", is("Franklin")));
	}

	@Test
	public void testFindOwnerOK() throws Exception {
		mockMvc.perform(get("/owners/1"))
				.andExpect(content().contentType(MediaType.APPLICATION_JSON))
				.andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id", is(1)))
				.andExpect(jsonPath("$.firstName", is("George")))
				.andExpect(jsonPath("$.city", is("Madison")));
	}

	@Test
	public void testFindOwnerKO() throws Exception {
		mockMvc.perform(get("/owners/666"))
				.andExpect(status().isNotFound());
	}

	@Test
	public void testCreateOwner() throws Exception {
		OwnerDTO newOwner = new OwnerDTO(null, "Lucia", "Ramos", "Av. Arequipa 120", "Lima", "987654321");

		ResultActions mvcActions = mockMvc.perform(post("/owners")
				.content(om.writeValueAsString(newOwner))
				.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
				.andDo(print())
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.firstName", is("Lucia")))
				.andExpect(jsonPath("$.city", is("Lima")));

		String response = mvcActions.andReturn().getResponse().getContentAsString();
		Integer id = JsonPath.parse(response).read("$.id");

		mockMvc.perform(delete("/owners/" + id))
				.andExpect(status().isOk());
	}

	@Test
	public void testUpdateOwner() throws Exception {
		OwnerDTO newOwner = new OwnerDTO(null, "Mario", "Diaz", "Jr. Cusco 45", "Lima", "912345678");

		ResultActions mvcActions = mockMvc.perform(post("/owners")
				.content(om.writeValueAsString(newOwner))
				.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
				.andExpect(status().isCreated());

		String response = mvcActions.andReturn().getResponse().getContentAsString();
		Integer id = JsonPath.parse(response).read("$.id");

		OwnerDTO updatedOwner = new OwnerDTO(id.longValue(), "Mario", "Diaz Perez", "Jr. Cusco 99", "Arequipa", "999888777");
		mockMvc.perform(put("/owners/" + id)
				.content(om.writeValueAsString(updatedOwner))
				.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
				.andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.lastName", is("Diaz Perez")))
				.andExpect(jsonPath("$.city", is("Arequipa")));

		mockMvc.perform(delete("/owners/" + id))
				.andExpect(status().isOk());
	}

	@Test
	public void testDeleteOwnerKO() throws Exception {
		mockMvc.perform(delete("/owners/1000"))
				.andExpect(status().isNotFound());
	}
}
