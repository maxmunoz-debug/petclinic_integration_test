package com.tecsup.petclinic.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.tecsup.petclinic.entities.PetType;

@Repository
public interface PetTypeRepository extends JpaRepository<PetType, Integer> {
	List<PetType> findByName(String name);
}
