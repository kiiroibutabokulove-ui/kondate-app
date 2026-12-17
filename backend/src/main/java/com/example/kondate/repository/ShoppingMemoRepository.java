package com.example.kondate.repository;

import com.example.kondate.entity.ShoppingMemo;
import com.example.kondate.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShoppingMemoRepository extends JpaRepository<ShoppingMemo, Long> {

	List<ShoppingMemo> findByUserOrderById(User user);

	/** 自分のメモだけを探す。他の家庭のメモは、無いのと同じにする。 */
	Optional<ShoppingMemo> findByIdAndUser(Long id, User user);

	void deleteByUserAndBoughtTrue(User user);
}
