package com.tecsup.petclinic.webs;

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

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tecsup.petclinic.dtos.VetSpecialtyDTO;

import lombok.extern.slf4j.Slf4j;

@AutoConfigureMockMvc
@SpringBootTest
@Slf4j
public class VetSpecialtyControllerTest {

	private static final ObjectMapper om = new ObjectMapper();

	@Autowired
	private MockMvc mockMvc;

	@Test
	public void testFindAllVetSpecialties() throws Exception {
		mockMvc.perform(get("/vet-specialties"))
				.andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
				.andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(5))));
	}

	@Test
	public void testFindByVetIdOK() throws Exception {
		mockMvc.perform(get("/vet-specialties/2"))
				.andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].vetId", is(2)))
				.andExpect(jsonPath("$[0].specialtyId", is(1)));
	}

	@Test
	public void testFindByVetIdKO() throws Exception {
		mockMvc.perform(get("/vet-specialties/666"))
				.andExpect(status().isNotFound());
	}

	@Test
	public void testCreateAndDeleteVetSpecialty() throws Exception {
		VetSpecialtyDTO dto = new VetSpecialtyDTO(1, 2);

		mockMvc.perform(post("/vet-specialties")
				.content(om.writeValueAsString(dto))
				.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
				.andDo(print())
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.vetId", is(1)))
				.andExpect(jsonPath("$.specialtyId", is(2)));

		mockMvc.perform(delete("/vet-specialties/1/2"))
				.andExpect(status().isOk());
	}

	@Test
	public void testDeleteVetSpecialtyKO() throws Exception {
		mockMvc.perform(delete("/vet-specialties/666/999"))
				.andExpect(status().isNotFound());
	}
}
