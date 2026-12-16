package com.example.stroski.repository;

import com.example.stroski.model.Strosek;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.time.LocalDate;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.example.stroski.dto.VsotaPovzetek;
import com.example.stroski.dto.VsotaKategorija;
import com.example.stroski.dto.VsotaMesec;
import com.example.stroski.dto.VsotaMesecKategorija;

@Repository
public interface StrosekRepository extends JpaRepository<Strosek, Long> {



    List<Strosek> findByNazivContainingIgnoreCase(String naziv);

    
    List<Strosek> findByKategorijaId(Long kategorijaId);

    List<Strosek> findByUporabnikId(Long uporabnikId);

    List<Strosek> findByUporabnikIdAndNazivContainingIgnoreCase(Long uporabnikId, String naziv);

    List<Strosek> findByUporabnikIdAndKategorijaId(Long uporabnikId, Long kategorijaId);

    @Query("select coalesce(sum(cast(s.znesek as bigdecimal)), 0) from Strosek s where s.datum >= :od and s.datum < :do")
    BigDecimal vsotaZaObdobje(@Param("od") LocalDate od, @Param("do") LocalDate doDatuma);

    // --- Agregacije za statistiko porabe (datuma "od" in "do" sta oba vključena) ---

    @Query("""
            select new com.example.stroski.dto.VsotaPovzetek(coalesce(sum(s.znesek), 0.0), count(s))
            from Strosek s
            where s.uporabnik.id = :uporabnikId and s.datum between :od and :do
            """)
    VsotaPovzetek povzetekZaObdobje(@Param("uporabnikId") Long uporabnikId,
                                    @Param("od") LocalDate od,
                                    @Param("do") LocalDate doDatuma);

    @Query("""
            select new com.example.stroski.dto.VsotaKategorija(k.id, coalesce(k.naziv, 'Brez kategorije'),
                                                               sum(s.znesek), count(s))
            from Strosek s left join s.kategorija k
            where s.uporabnik.id = :uporabnikId and s.datum between :od and :do
            group by k.id, k.naziv
            order by sum(s.znesek) desc
            """)
    List<VsotaKategorija> vsotePoKategorijah(@Param("uporabnikId") Long uporabnikId,
                                             @Param("od") LocalDate od,
                                             @Param("do") LocalDate doDatuma);

    @Query("""
            select new com.example.stroski.dto.VsotaMesec(year(s.datum), month(s.datum), sum(s.znesek), count(s))
            from Strosek s
            where s.uporabnik.id = :uporabnikId and s.datum between :od and :do
            group by year(s.datum), month(s.datum)
            order by year(s.datum), month(s.datum)
            """)
    List<VsotaMesec> vsotePoMesecih(@Param("uporabnikId") Long uporabnikId,
                                    @Param("od") LocalDate od,
                                    @Param("do") LocalDate doDatuma);

    @Query("""
            select new com.example.stroski.dto.VsotaMesecKategorija(
                year(s.datum), month(s.datum), s.kategorija.id, sum(s.znesek))
            from Strosek s
            where s.uporabnik.id = :uporabnikId
              and s.kategorija.id in :kategorijaIds
              and s.datum between :od and :do
            group by year(s.datum), month(s.datum), s.kategorija.id
            order by year(s.datum), month(s.datum), s.kategorija.id
            """)
    List<VsotaMesecKategorija> vsotePoMesecihInKategorijah(
            @Param("uporabnikId") Long uporabnikId,
            @Param("kategorijaIds") List<Long> kategorijaIds,
            @Param("od") LocalDate od,
            @Param("do") LocalDate doDatuma);
}
