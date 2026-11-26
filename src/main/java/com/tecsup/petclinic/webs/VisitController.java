package com.tecsup.petclinic.webs;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.tecsup.petclinic.dtos.VisitDTO;
import com.tecsup.petclinic.entities.Pet;
import com.tecsup.petclinic.entities.Visit;
import com.tecsup.petclinic.repositories.PetRepository;
import com.tecsup.petclinic.repositories.VisitRepository;

@RestController
@RequestMapping("/visits")
public class VisitController {

	private final VisitRepository visitRepository;
	private final PetRepository petRepository;

	public VisitController(VisitRepository visitRepository, PetRepository petRepository) {
		this.visitRepository = visitRepository;
		this.petRepository = petRepository;
	}

	private VisitDTO toDTO(Visit v) {
		Integer petId = (v.getPet() != null) ? v.getPet().getId() : null;
		return new VisitDTO(v.getId(), petId, v.getVisitDate(), v.getDescription());
	}

	@GetMapping
	public ResponseEntity<List<VisitDTO>> findAll() {
		List<VisitDTO> list = visitRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
		return ResponseEntity.ok(list);
	}

	@GetMapping("/{id}")
	public ResponseEntity<VisitDTO> findById(@PathVariable Long id) {
		return visitRepository.findById(id)
				.map(v -> ResponseEntity.ok(toDTO(v)))
				.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping
	public ResponseEntity<VisitDTO> create(@RequestBody VisitDTO dto) {
		Pet pet = petRepository.findById(dto.getPetId()).orElse(null);
		if (pet == null) {
			return ResponseEntity.badRequest().build();
		}
		Visit visit = new Visit();
		visit.setPet(pet);
		visit.setVisitDate(dto.getVisitDate());
		visit.setDescription(dto.getDescription());
		Visit saved = visitRepository.save(visit);
		return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
	}

	@PutMapping("/{id}")
	public ResponseEntity<VisitDTO> update(@PathVariable Long id, @RequestBody VisitDTO dto) {
		return visitRepository.findById(id).map(existing -> {
			if (dto.getPetId() != null) {
				petRepository.findById(dto.getPetId()).ifPresent(existing::setPet);
			}
			existing.setVisitDate(dto.getVisitDate());
			existing.setDescription(dto.getDescription());
			return ResponseEntity.ok(toDTO(visitRepository.save(existing)));
		}).orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> delete(@PathVariable Long id) {
		if (!visitRepository.existsById(id)) {
			return ResponseEntity.notFound().build();
		}
		visitRepository.deleteById(id);
		return ResponseEntity.ok("Deleted ID: " + id);
	}
}
