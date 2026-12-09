package com.example.stroski.repository;

import com.example.stroski.model.MesecniLimit;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MesecniLimitRepository extends JpaRepository<MesecniLimit, Long> {
    Optional<MesecniLimit> findByLetoMesec(String letoMesec);
}
