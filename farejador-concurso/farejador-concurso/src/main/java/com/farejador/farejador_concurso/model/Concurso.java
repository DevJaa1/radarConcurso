package com.farejador.farejador_concurso.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.farejador.farejador_concurso.Enum.StatusConcurso;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(name = "concurso")
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Concurso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long concursoID;

    private String nomeConcurso;

    private String orgao;

    private String bancaOrganizadora;

    @Enumerated(EnumType.STRING)
    private StatusConcurso status;

    @Column(name = "link_concurso", unique = true)
    private String linkConcurso;

    @Column(name = "data_inscricao")
    private LocalDate dataInscricao;

    @Column(name = "data_fim_inscricao")
    private String dataFimInscricao;

    @Column(name = "data_da_prova")
    private LocalDate dataDaProva;

    @Column(name = "valor_taxa", precision = 10, scale = 2)
    private BigDecimal taxaInscricao;

    private String estado;
    private String vagas;
    private String salario;

    @Builder.Default
    private boolean notificado = false;




}
