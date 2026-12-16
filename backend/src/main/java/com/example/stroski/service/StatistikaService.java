package com.example.stroski.service;

import com.example.stroski.dto.PorabaPoKategoriji;
import com.example.stroski.dto.PorabaPoMesecu;
import com.example.stroski.dto.PovzetekPorabe;
import com.example.stroski.dto.VsotaKategorija;
import com.example.stroski.dto.VsotaMesec;
import com.example.stroski.dto.VsotaPovzetek;
import com.example.stroski.repository.StrosekRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Agregacija porabe uporabnika za izbrano obdobje. Datuma "od" in "do" sta oba vključena.
 */
@Service
public class StatistikaService {

    private final StrosekRepository strosekRepository;

    public StatistikaService(StrosekRepository strosekRepository) {
        this.strosekRepository = strosekRepository;
    }

    /** Skupna poraba, povprečna dnevna poraba in število transakcij. */
    @Transactional(readOnly = true)
    public PovzetekPorabe povzetek(Long uporabnikId, LocalDate od, LocalDate doDatuma) {
        preveri(uporabnikId, od, doDatuma);
        VsotaPovzetek vsota = strosekRepository.povzetekZaObdobje(uporabnikId, od, doDatuma);

        long steviloDni = ChronoUnit.DAYS.between(od, doDatuma) + 1;
        BigDecimal skupaj = zaokrozi(vsota.vsota());
        BigDecimal povprecje = skupaj.divide(BigDecimal.valueOf(steviloDni), 2, RoundingMode.HALF_UP);
        return new PovzetekPorabe(od, doDatuma, steviloDni, skupaj, povprecje, vsota.steviloTransakcij());
    }

    /** Poraba po kategorijah, padajoče po znesku; delez je v odstotkih skupne porabe. */
    @Transactional(readOnly = true)
    public List<PorabaPoKategoriji> poKategorijah(Long uporabnikId, LocalDate od, LocalDate doDatuma) {
        preveri(uporabnikId, od, doDatuma);
        List<VsotaKategorija> vrstice = strosekRepository.vsotePoKategorijah(uporabnikId, od, doDatuma);

        double skupaj = vrstice.stream().mapToDouble(VsotaKategorija::vsota).sum();
        List<PorabaPoKategoriji> rezultat = new ArrayList<>();
        for (VsotaKategorija v : vrstice) {
            BigDecimal delez = skupaj == 0
                    ? BigDecimal.ZERO.setScale(2)
                    : BigDecimal.valueOf(v.vsota() * 100 / skupaj).setScale(2, RoundingMode.HALF_UP);
            rezultat.add(new PorabaPoKategoriji(v.kategorijaId(), v.kategorija(), zaokrozi(v.vsota()),
                    delez, v.steviloTransakcij()));
        }
        return rezultat;
    }

    /** Poraba po mesecih, od najstarejšega do najnovejšega. Meseci brez stroškov so vključeni z zneskom 0. */
    @Transactional(readOnly = true)
    public List<PorabaPoMesecu> poMesecih(Long uporabnikId, LocalDate od, LocalDate doDatuma) {
        preveri(uporabnikId, od, doDatuma);
        Map<YearMonth, VsotaMesec> poMesecih = new HashMap<>();
        for (VsotaMesec v : strosekRepository.vsotePoMesecih(uporabnikId, od, doDatuma)) {
            poMesecih.put(YearMonth.of(v.leto(), v.mesec()), v);
        }

        List<PorabaPoMesecu> rezultat = new ArrayList<>();
        YearMonth konec = YearMonth.from(doDatuma);
        for (YearMonth m = YearMonth.from(od); !m.isAfter(konec); m = m.plusMonths(1)) {
            VsotaMesec v = poMesecih.get(m);
            rezultat.add(v == null
                    ? new PorabaPoMesecu(m.toString(), zaokrozi(0.0), 0)
                    : new PorabaPoMesecu(m.toString(), zaokrozi(v.vsota()), v.steviloTransakcij()));
        }
        return rezultat;
    }

    private static void preveri(Long uporabnikId, LocalDate od, LocalDate doDatuma) {
        if (uporabnikId == null) {
            throw new IllegalArgumentException("Uporabnik mora biti podan.");
        }
        if (od == null || doDatuma == null) {
            throw new IllegalArgumentException("Začetni in končni datum morata biti podana.");
        }
        if (od.isAfter(doDatuma)) {
            throw new IllegalArgumentException("Začetni datum ne sme biti po končnem datumu.");
        }
    }

    private static BigDecimal zaokrozi(Double vrednost) {
        return BigDecimal.valueOf(vrednost == null ? 0.0 : vrednost).setScale(2, RoundingMode.HALF_UP);
    }
}
