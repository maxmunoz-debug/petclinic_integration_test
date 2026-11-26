package com.tecsup.petclinic.webs;

import static org.hamcrest.CoreMatchers.hasItem;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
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
import com.tecsup.petclinic.dtos.PetTypeDTO;

import lombok.extern.slf4j.Slf4j;

@AutoConfigureMockMvc
@SpringBootTest
@Slf4j
public class TypesControllerTest {

	private static final ObjectMapper om = new ObjectMapper();

	@Autowired
	private MockMvc mockMvc;

	@Test
	public void testFindAllTypes() throws Exception {
		mockMvc.perform(get("/types"))
				.andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
				.andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(6))))
				.andExpect(jsonPath("$[*].name", hasItem("cat")));
	}

	@Test
	public void testFindTypeOK() throws Exception {
		mockMvc.perform(get("/types/1"))
				.andExpect(content().contentType(MediaType.APPLICATION_JSON))
				.andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id", is(1)))
				.andExpect(jsonPath("$.name", is("cat")));
	}

	@Test
	public void testFindTypeKO() throws Exception {
		mockMvc.perform(get("/types/666"))
				.andExpect(status().isNotFound());
	}

	@Test
	public void testCreateType() throws Exception {
		PetTypeDTO newType = new PetTypeDTO(null, "rabbit");

		ResultActions mvcActions = mockMvc.perform(post("/types")
				.content(om.writeValueAsString(newType))
				.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
				.andDo(print())
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.name", is("rabbit")));

		String response = mvcActions.andReturn().getResponse().getContentAsString();
		Integer id = JsonPath.parse(response).read("$.id");

		mockMvc.perform(delete("/types/" + id))
				.andExpect(status().isOk());
	}

	@Test
	public void testUpdateType() throws Exception {
		PetTypeDTO newType = new PetTypeDTO(null, "parrot");

		ResultActions mvcActions = mockMvc.perform(post("/types")
				.content(om.writeValueAsString(newType))
				.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
				.andExpect(status().isCreated());

		String response = mvcActions.andReturn().getResponse().getContentAsString();
		Integer id = JsonPath.parse(response).read("$.id");

		PetTypeDTO updatedType = new PetTypeDTO(id, "macaw");
		mockMvc.perform(put("/types/" + id)
				.content(om.writeValueAsString(updatedType))
				.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
				.andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name", is("macaw")));

		mockMvc.perform(delete("/types/" + id))
				.andExpect(status().isOk());
	}

	@Test
	public void testDeleteTypeKO() throws Exception {
		mockMvc.perform(delete("/types/1000"))
				.andExpect(status().isNotFound());
	}
}
