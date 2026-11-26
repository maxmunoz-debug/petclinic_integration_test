package com.tecsup.petclinic.webs;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.tecsup.petclinic.dtos.VetDTO;
import com.tecsup.petclinic.entities.Vet;
import com.tecsup.petclinic.repositories.VetRepository;

@RestController
@RequestMapping("/vets")
public class VetController {

	private final VetRepository vetRepository;

	public VetController(VetRepository vetRepository) {
		this.vetRepository = vetRepository;
	}

	private VetDTO toDTO(Vet v) {
		return new VetDTO(v.getId(), v.getFirstName(), v.getLastName());
	}

	@GetMapping
	public ResponseEntity<List<VetDTO>> findAll() {
		List<VetDTO> list = vetRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
		return ResponseEntity.ok(list);
	}

	@GetMapping("/{id}")
	public ResponseEntity<VetDTO> findById(@PathVariable Integer id) {
		return vetRepository.findById(id)
				.map(v -> ResponseEntity.ok(toDTO(v)))
				.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping
	public ResponseEntity<VetDTO> create(@RequestBody VetDTO dto) {
		Vet vet = new Vet();
		vet.setFirstName(dto.getFirstName());
		vet.setLastName(dto.getLastName());
		Vet saved = vetRepository.save(vet);
		return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
	}

	@PutMapping("/{id}")
	public ResponseEntity<VetDTO> update(@PathVariable Integer id, @RequestBody VetDTO dto) {
		return vetRepository.findById(id).map(existing -> {
			existing.setFirstName(dto.getFirstName());
			existing.setLastName(dto.getLastName());
			return ResponseEntity.ok(toDTO(vetRepository.save(existing)));
		}).orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> delete(@PathVariable Integer id) {
		if (!vetRepository.existsById(id)) {
			return ResponseEntity.notFound().build();
		}
		vetRepository.deleteById(id);
		return ResponseEntity.ok("Deleted ID: " + id);
	}
}
