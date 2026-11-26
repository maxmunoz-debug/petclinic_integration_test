package com.tecsup.petclinic.webs;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.tecsup.petclinic.dtos.OwnerDTO;
import com.tecsup.petclinic.entities.Owner;
import com.tecsup.petclinic.repositories.OwnerRepository;

@RestController
@RequestMapping("/owners")
public class OwnerController {

	private final OwnerRepository ownerRepository;

	public OwnerController(OwnerRepository ownerRepository) {
		this.ownerRepository = ownerRepository;
	}

	private OwnerDTO toDTO(Owner o) {
		return new OwnerDTO(o.getId(), o.getFirstName(), o.getLastName(), o.getAddress(), o.getCity(), o.getTelephone());
	}

	@GetMapping
	public ResponseEntity<List<OwnerDTO>> findAll() {
		List<OwnerDTO> list = ownerRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
		return ResponseEntity.ok(list);
	}

	@GetMapping("/{id}")
	public ResponseEntity<OwnerDTO> findById(@PathVariable Long id) {
		return ownerRepository.findById(id)
				.map(o -> ResponseEntity.ok(toDTO(o)))
				.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping
	public ResponseEntity<OwnerDTO> create(@RequestBody OwnerDTO dto) {
		Owner owner = new Owner();
		owner.setFirstName(dto.getFirstName());
		owner.setLastName(dto.getLastName());
		owner.setAddress(dto.getAddress());
		owner.setCity(dto.getCity());
		owner.setTelephone(dto.getTelephone());
		Owner saved = ownerRepository.save(owner);
		return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
	}

	@PutMapping("/{id}")
	public ResponseEntity<OwnerDTO> update(@PathVariable Long id, @RequestBody OwnerDTO dto) {
		return ownerRepository.findById(id).map(existing -> {
			existing.setFirstName(dto.getFirstName());
			existing.setLastName(dto.getLastName());
			existing.setAddress(dto.getAddress());
			existing.setCity(dto.getCity());
			existing.setTelephone(dto.getTelephone());
			return ResponseEntity.ok(toDTO(ownerRepository.save(existing)));
		}).orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> delete(@PathVariable Long id) {
		if (!ownerRepository.existsById(id)) {
			return ResponseEntity.notFound().build();
		}
		ownerRepository.deleteById(id);
		return ResponseEntity.ok("Deleted ID: " + id);
	}
}
