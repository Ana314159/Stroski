package com.example.stroski.repository;

import com.example.stroski.model.Strosek;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.time.LocalDate;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface StrosekRepository extends JpaRepository<Strosek, Long> {



    List<Strosek> findByNazivContainingIgnoreCase(String naziv);

    
    List<Strosek> findByKategorijaId(Long kategorijaId);

    List<Strosek> findByUporabnikId(Long uporabnikId);

    List<Strosek> findByUporabnikIdAndNazivContainingIgnoreCase(Long uporabnikId, String naziv);

    List<Strosek> findByUporabnikIdAndKategorijaId(Long uporabnikId, Long kategorijaId);

    @Query("select coalesce(sum(cast(s.znesek as bigdecimal)), 0) from Strosek s where s.datum >= :od and s.datum < :do")
    BigDecimal vsotaZaObdobje(@Param("od") LocalDate od, @Param("do") LocalDate doDatuma);
}
