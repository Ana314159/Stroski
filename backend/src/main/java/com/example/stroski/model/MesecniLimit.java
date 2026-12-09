package com.example.stroski.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;

@Entity
@Table(name = "mesecni_limit", uniqueConstraints = @UniqueConstraint(columnNames = "leto_mesec"))
public class MesecniLimit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "leto_mesec", nullable = false, length = 7)
    private String letoMesec;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal znesek;

    public Long getId() { return id; }
    public String getLetoMesec() { return letoMesec; }
    public void setLetoMesec(String letoMesec) { this.letoMesec = letoMesec; }
    public BigDecimal getZnesek() { return znesek; }
    public void setZnesek(BigDecimal znesek) { this.znesek = znesek; }
}
