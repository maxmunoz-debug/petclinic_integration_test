package com.tecsup.petclinic.dtos;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VisitDTO {
	private Long id;
	private Integer petId;
	private LocalDate visitDate;
	private String description;
}
