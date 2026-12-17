package com.example.kondate.repository;

import com.example.kondate.entity.Ingredient;
import com.example.kondate.entity.Substitute;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubstituteRepository extends JpaRepository<Substitute, Long> {

	Optional<Substitute> findByIngredientAndName(Ingredient ingredient, String name);

	List<Substitute> findByIngredientInOrderById(Collection<Ingredient> ingredients);
}
