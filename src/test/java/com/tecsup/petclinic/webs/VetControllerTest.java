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
import com.tecsup.petclinic.dtos.VetDTO;

import lombok.extern.slf4j.Slf4j;

@AutoConfigureMockMvc
@SpringBootTest
@Slf4j
public class VetControllerTest {

	private static final ObjectMapper om = new ObjectMapper();

	@Autowired
	private MockMvc mockMvc;

	@Test
	public void testFindAllVets() throws Exception {
		mockMvc.perform(get("/vets"))
				.andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
				.andExpect(jsonPath("$[0].id", is(1)))
				.andExpect(jsonPath("$[0].firstName", is("James")))
				.andExpect(jsonPath("$[0].lastName", is("Carter")));
	}

	@Test
	public void testFindVetOK() throws Exception {
		mockMvc.perform(get("/vets/1"))
				.andExpect(content().contentType(MediaType.APPLICATION_JSON))
				.andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id", is(1)))
				.andExpect(jsonPath("$.firstName", is("James")))
				.andExpect(jsonPath("$.lastName", is("Carter")));
	}

	@Test
	public void testFindVetKO() throws Exception {
		mockMvc.perform(get("/vets/666"))
				.andExpect(status().isNotFound());
	}

	@Test
	public void testCreateVet() throws Exception {
		VetDTO newVet = new VetDTO(null, "Carlos", "Mendoza");

		ResultActions mvcActions = mockMvc.perform(post("/vets")
				.content(om.writeValueAsString(newVet))
				.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
				.andDo(print())
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.firstName", is("Carlos")))
				.andExpect(jsonPath("$.lastName", is("Mendoza")));

		String response = mvcActions.andReturn().getResponse().getContentAsString();
		Integer id = JsonPath.parse(response).read("$.id");

		mockMvc.perform(delete("/vets/" + id))
				.andExpect(status().isOk());
	}

	@Test
	public void testUpdateVet() throws Exception {
		VetDTO newVet = new VetDTO(null, "Ana", "Torres");

		ResultActions mvcActions = mockMvc.perform(post("/vets")
				.content(om.writeValueAsString(newVet))
				.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
				.andExpect(status().isCreated());

		String response = mvcActions.andReturn().getResponse().getContentAsString();
		Integer id = JsonPath.parse(response).read("$.id");

		VetDTO updatedVet = new VetDTO(id, "Ana Maria", "Torres Silva");
		mockMvc.perform(put("/vets/" + id)
				.content(om.writeValueAsString(updatedVet))
				.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
				.andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.firstName", is("Ana Maria")))
				.andExpect(jsonPath("$.lastName", is("Torres Silva")));

		mockMvc.perform(delete("/vets/" + id))
				.andExpect(status().isOk());
	}

	@Test
	public void testDeleteVetKO() throws Exception {
		mockMvc.perform(delete("/vets/1000"))
				.andExpect(status().isNotFound());
	}
}
