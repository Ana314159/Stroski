package com.example.stroski.service;

import com.example.stroski.dto.LimitOdgovor;
import com.example.stroski.dto.LimitZahteva;
import com.example.stroski.model.MesecniLimit;
import com.example.stroski.repository.MesecniLimitRepository;
import com.example.stroski.repository.StrosekRepository;
import java.math.BigDecimal;
import java.time.YearMonth;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LimitService {
    private final MesecniLimitRepository limitRepository;
    private final StrosekRepository strosekRepository;

    public LimitService(MesecniLimitRepository limitRepository, StrosekRepository strosekRepository) {
        this.limitRepository = limitRepository;
        this.strosekRepository = strosekRepository;
    }

    @Transactional(readOnly = true)
    public LimitOdgovor pridobi(String mesec) {
        YearMonth letoMesec = YearMonth.parse(mesec);
        BigDecimal porabljeno = strosekRepository.vsotaZaObdobje(letoMesec.atDay(1), letoMesec.plusMonths(1).atDay(1));
        BigDecimal limit = limitRepository.findByLetoMesec(mesec).map(MesecniLimit::getZnesek).orElse(null);
        BigDecimal preostanek = limit == null ? null : limit.subtract(porabljeno);
        return new LimitOdgovor(mesec, limit, porabljeno, preostanek, limit != null && porabljeno.compareTo(limit) > 0);
    }

    @Transactional
    public LimitOdgovor shrani(LimitZahteva zahteva) {
        YearMonth.parse(zahteva.letoMesec());
        MesecniLimit limit = limitRepository.findByLetoMesec(zahteva.letoMesec()).orElseGet(MesecniLimit::new);
        limit.setLetoMesec(zahteva.letoMesec());
        limit.setZnesek(zahteva.znesek().setScale(2));
        limitRepository.save(limit);
        return pridobi(zahteva.letoMesec());
    }
}
