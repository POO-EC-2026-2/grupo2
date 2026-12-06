package model.entidades;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import com.j256.ormlite.table.DatabaseTable;
import com.j256.ormlite.field.DatabaseField;

@DatabaseTable(tableName = "DisponibilidadeMedico")
public class DisponibilidadeMedico
{
    @DatabaseField(generatedId = true)
    private int id;

    @DatabaseField(canBeNull = false, index = true)
    private int medicoId;

    @DatabaseField(canBeNull = false)
    private int diaSemana;

    @DatabaseField(canBeNull = false)
    private String horaInicio;

    @DatabaseField(canBeNull = false)
    private String horaFim;

    @DatabaseField(canBeNull = false)
    private int duracaoMinutos;

    @DatabaseField
    private String validoDe;

    @DatabaseField
    private String validoAte;

    public DisponibilidadeMedico() { }

    public DisponibilidadeMedico(int medicoId, DayOfWeek dia, LocalTime inicio, LocalTime fim,
                                 int duracaoMinutos, LocalDate validoDe, LocalDate validoAte) {
        if (medicoId <= 0)
            throw new IllegalArgumentException("ID do médico deve ser positivo");
        if (dia == null || inicio == null || fim == null)
            throw new IllegalArgumentException("Dia da semana, hora inicial e hora final são obrigatórios");
        if (!fim.isAfter(inicio))
            throw new IllegalArgumentException("Hora final deve ser depois da hora inicial");
        if (duracaoMinutos <= 0)
            throw new IllegalArgumentException("Duração da consulta deve ser positiva");
        if (duracaoMinutos > java.time.Duration.between(inicio, fim).toMinutes())
            throw new IllegalArgumentException("Duração da consulta maior que o turno");
        if (validoDe != null && validoAte != null && validoAte.isBefore(validoDe))
            throw new IllegalArgumentException("Período de validade inválido");
        this.medicoId = medicoId;
        this.diaSemana = dia.getValue();
        this.horaInicio = inicio.toString();
        this.horaFim = fim.toString();
        this.duracaoMinutos = duracaoMinutos;
        this.validoDe = validoDe == null ? null : validoDe.toString();
        this.validoAte = validoAte == null ? null : validoAte.toString();
    }

    public boolean valeNaData(LocalDate data) {
        if (data.getDayOfWeek().getValue() != diaSemana) return false;
        if (validoDe != null && data.isBefore(LocalDate.parse(validoDe))) return false;
        if (validoAte != null && data.isAfter(LocalDate.parse(validoAte))) return false;
        return true;
    }

    public int getId() { return id; }
    public int getMedicoId() { return medicoId; }
    public DayOfWeek getDiaSemana() { return DayOfWeek.of(diaSemana); }
    public LocalTime getHoraInicio() { return LocalTime.parse(horaInicio); }
    public LocalTime getHoraFim() { return LocalTime.parse(horaFim); }
    public int getDuracaoMinutos() { return duracaoMinutos; }
    public LocalDate getValidoDe() { return validoDe == null ? null : LocalDate.parse(validoDe); }
    public LocalDate getValidoAte() { return validoAte == null ? null : LocalDate.parse(validoAte); }

    @Override
    public String toString() {
        return getDiaSemana() + " " + horaInicio + "-" + horaFim + " (" + duracaoMinutos + " min)";
    }
}
