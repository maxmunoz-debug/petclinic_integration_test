package com.tecsup.petclinic.webs;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.tecsup.petclinic.dtos.SpecialtyDTO;
import com.tecsup.petclinic.entities.Specialty;
import com.tecsup.petclinic.repositories.SpecialtyRepository;

@RestController
@RequestMapping("/specialties")
public class SpecialtyController {

	private final SpecialtyRepository specialtyRepository;

	public SpecialtyController(SpecialtyRepository specialtyRepository) {
		this.specialtyRepository = specialtyRepository;
	}

	private SpecialtyDTO toDTO(Specialty s) {
		return new SpecialtyDTO(s.getId(), s.getName());
	}

	@GetMapping
	public ResponseEntity<List<SpecialtyDTO>> findAll() {
		List<SpecialtyDTO> list = specialtyRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
		return ResponseEntity.ok(list);
	}

	@GetMapping("/{id}")
	public ResponseEntity<SpecialtyDTO> findById(@PathVariable Integer id) {
		return specialtyRepository.findById(id)
				.map(s -> ResponseEntity.ok(toDTO(s)))
				.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping
	public ResponseEntity<SpecialtyDTO> create(@RequestBody SpecialtyDTO dto) {
		Specialty specialty = new Specialty();
		specialty.setName(dto.getName());
		Specialty saved = specialtyRepository.save(specialty);
		return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
	}

	@PutMapping("/{id}")
	public ResponseEntity<SpecialtyDTO> update(@PathVariable Integer id, @RequestBody SpecialtyDTO dto) {
		return specialtyRepository.findById(id).map(existing -> {
			existing.setName(dto.getName());
			return ResponseEntity.ok(toDTO(specialtyRepository.save(existing)));
		}).orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> delete(@PathVariable Integer id) {
		if (!specialtyRepository.existsById(id)) {
			return ResponseEntity.notFound().build();
		}
		specialtyRepository.deleteById(id);
		return ResponseEntity.ok("Deleted ID: " + id);
	}
}
