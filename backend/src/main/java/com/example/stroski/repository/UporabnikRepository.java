package com.example.stroski.repository;

import com.example.stroski.model.Uporabnik;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UporabnikRepository extends JpaRepository<Uporabnik, Long> {

    boolean existsByUporabniskoImeIgnoreCase(String uporabniskoIme);

    boolean existsByEmailIgnoreCase(String email);

    Optional<Uporabnik> findByUporabniskoImeIgnoreCase(String uporabniskoIme);

    Optional<Uporabnik> findByEmailIgnoreCase(String email);
}
