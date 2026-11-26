package com.tecsup.petclinic.webs;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import com.tecsup.petclinic.dtos.VetSpecialtyDTO;
import com.tecsup.petclinic.entities.Specialty;
import com.tecsup.petclinic.entities.Vet;
import com.tecsup.petclinic.repositories.SpecialtyRepository;
import com.tecsup.petclinic.repositories.VetRepository;

@RestController
@RequestMapping("/vet-specialties")
@Transactional
public class VetSpecialtyController {

	private final VetRepository vetRepository;
	private final SpecialtyRepository specialtyRepository;

	public VetSpecialtyController(VetRepository vetRepository, SpecialtyRepository specialtyRepository) {
		this.vetRepository = vetRepository;
		this.specialtyRepository = specialtyRepository;
	}

	@GetMapping
	public ResponseEntity<List<VetSpecialtyDTO>> findAll() {
		List<VetSpecialtyDTO> relations = new ArrayList<>();
		for (Vet vet : vetRepository.findAll()) {
			for (Specialty spec : vet.getSpecialties()) {
				relations.add(new VetSpecialtyDTO(vet.getId(), spec.getId()));
			}
		}
		return ResponseEntity.ok(relations);
	}

	@GetMapping("/{vetId}")
	public ResponseEntity<List<VetSpecialtyDTO>> findByVetId(@PathVariable Integer vetId) {
		Optional<Vet> vetOpt = vetRepository.findById(vetId);
		if (vetOpt.isEmpty()) {
			return ResponseEntity.notFound().build();
		}
		List<VetSpecialtyDTO> relations = new ArrayList<>();
		for (Specialty spec : vetOpt.get().getSpecialties()) {
			relations.add(new VetSpecialtyDTO(vetId, spec.getId()));
		}
		return ResponseEntity.ok(relations);
	}

	@PostMapping
	public ResponseEntity<VetSpecialtyDTO> create(@RequestBody VetSpecialtyDTO dto) {
		Optional<Vet> vetOpt = vetRepository.findById(dto.getVetId());
		Optional<Specialty> specOpt = specialtyRepository.findById(dto.getSpecialtyId());
		if (vetOpt.isEmpty() || specOpt.isEmpty()) {
			return ResponseEntity.notFound().build();
		}
		Vet vet = vetOpt.get();
		vet.getSpecialties().add(specOpt.get());
		vetRepository.save(vet);
		return ResponseEntity.status(HttpStatus.CREATED).body(dto);
	}

	@DeleteMapping("/{vetId}/{specialtyId}")
	public ResponseEntity<String> delete(@PathVariable Integer vetId, @PathVariable Integer specialtyId) {
		Optional<Vet> vetOpt = vetRepository.findById(vetId);
		if (vetOpt.isEmpty()) {
			return ResponseEntity.notFound().build();
		}
		Vet vet = vetOpt.get();
		boolean removed = vet.getSpecialties().removeIf(s -> s.getId().equals(specialtyId));
		if (!removed) {
			return ResponseEntity.notFound().build();
		}
		vetRepository.save(vet);
		return ResponseEntity.ok("Removed specialty " + specialtyId + " from vet " + vetId);
	}
}
