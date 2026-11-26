package com.tecsup.petclinic.webs;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.tecsup.petclinic.dtos.PetTypeDTO;
import com.tecsup.petclinic.entities.PetType;
import com.tecsup.petclinic.repositories.PetTypeRepository;

@RestController
@RequestMapping("/types")
public class TypesController {

	private final PetTypeRepository petTypeRepository;

	public TypesController(PetTypeRepository petTypeRepository) {
		this.petTypeRepository = petTypeRepository;
	}

	private PetTypeDTO toDTO(PetType t) {
		return new PetTypeDTO(t.getId(), t.getName());
	}

	@GetMapping
	public ResponseEntity<List<PetTypeDTO>> findAll() {
		List<PetTypeDTO> list = petTypeRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
		return ResponseEntity.ok(list);
	}

	@GetMapping("/{id}")
	public ResponseEntity<PetTypeDTO> findById(@PathVariable Integer id) {
		return petTypeRepository.findById(id)
				.map(t -> ResponseEntity.ok(toDTO(t)))
				.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping
	public ResponseEntity<PetTypeDTO> create(@RequestBody PetTypeDTO dto) {
		PetType type = new PetType();
		type.setName(dto.getName());
		PetType saved = petTypeRepository.save(type);
		return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
	}

	@PutMapping("/{id}")
	public ResponseEntity<PetTypeDTO> update(@PathVariable Integer id, @RequestBody PetTypeDTO dto) {
		return petTypeRepository.findById(id).map(existing -> {
			existing.setName(dto.getName());
			return ResponseEntity.ok(toDTO(petTypeRepository.save(existing)));
		}).orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> delete(@PathVariable Integer id) {
		if (!petTypeRepository.existsById(id)) {
			return ResponseEntity.notFound().build();
		}
		petTypeRepository.deleteById(id);
		return ResponseEntity.ok("Deleted ID: " + id);
	}
}
