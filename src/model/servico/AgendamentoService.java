package model.servico;

import model.persistencia.*;
import model.entidades.*;
import com.j256.ormlite.misc.TransactionManager;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class AgendamentoService
{
    private final Database database;
    private final DisponibilidadeRepository disponibilidades;
    private final ConsultaRepository consultas;

    public AgendamentoService(Database database) {
        this.database = database;
        this.disponibilidades = new DisponibilidadeRepository(database);
        this.consultas = new ConsultaRepository(database);
    }

    public DisponibilidadeMedico adicionarDisponibilidade(int medicoId, DayOfWeek dia,
            LocalTime inicio, LocalTime fim, int duracaoMinutos,
            LocalDate validoDe, LocalDate validoAte) {
        DisponibilidadeMedico nova = new DisponibilidadeMedico(
                medicoId, dia, inicio, fim, duracaoMinutos, validoDe, validoAte);
        for (DisponibilidadeMedico d : disponibilidades.loadByMedico(medicoId)) {
            if (d.getDiaSemana() == dia && sobrepoeHorario(d, inicio, fim) && sobrepoePeriodo(d, validoDe, validoAte))
                throw new IllegalArgumentException("Já existe disponibilidade nesse horário: " + d);
        }
        return disponibilidades.create(nova);
    }

    public List<DisponibilidadeMedico> listarDisponibilidades(int medicoId) {
        return disponibilidades.loadByMedico(medicoId);
    }

    public void removerDisponibilidade(DisponibilidadeMedico d) {
        if (d == null) throw new IllegalArgumentException("Disponibilidade não pode ser nula");
        disponibilidades.delete(d);
    }

    public Map<LocalDate, List<LocalTime>> listarHorariosDisponiveis(int medicoId, LocalDate de, LocalDate ate) {
        if (de == null || ate == null || ate.isBefore(de))
            throw new IllegalArgumentException("Período de busca inválido");
        Map<LocalDate, List<LocalTime>> resultado = new TreeMap<LocalDate, List<LocalTime>>();
        List<DisponibilidadeMedico> agenda = disponibilidades.loadByMedico(medicoId);
        List<Consulta> ocupadas = consultas.loadAtivasDoMedico(medicoId, de, ate);
        LocalDateTime agora = LocalDateTime.now();

        for (LocalDate dia = de; !dia.isAfter(ate); dia = dia.plusDays(1)) {
            List<LocalTime> livres = new ArrayList<LocalTime>();
            for (DisponibilidadeMedico d : agenda) {
                if (!d.valeNaData(dia)) continue;
                int dur = d.getDuracaoMinutos();
                int fimBloco = d.getHoraFim().toSecondOfDay() / 60;
                for (int m = d.getHoraInicio().toSecondOfDay() / 60; m + dur <= fimBloco; m += dur) {
                    LocalTime hora = LocalTime.ofSecondOfDay(m * 60L);
                    LocalDateTime inicio = dia.atTime(hora);
                    LocalDateTime fim = inicio.plusMinutes(dur);
                    if (inicio.isAfter(agora) && !conflita(ocupadas, inicio, fim))
                        livres.add(hora);
                }
            }
            if (!livres.isEmpty()) {
                livres.sort(null);
                resultado.put(dia, livres);
            }
        }
        return resultado;
    }

    public synchronized Consulta agendar(int medicoId, int pacienteId, LocalDateTime dataHora) {
        if (medicoId <= 0 || pacienteId <= 0)
            throw new IllegalArgumentException("IDs de médico e paciente devem ser positivos");
        if (dataHora == null)
            throw new IllegalArgumentException("Data e hora são obrigatórias");
        if (dataHora.getSecond() != 0 || dataHora.getNano() != 0)
            throw new IllegalArgumentException("Horário fora da agenda do médico");
        LocalDate dia = dataHora.toLocalDate();
        DisponibilidadeMedico bloco = encontrarBloco(medicoId, dataHora);
        if (bloco == null)
            throw new IllegalArgumentException("Horário fora da agenda do médico");
        if (!dataHora.isAfter(LocalDateTime.now()))
            throw new IllegalArgumentException("Não é possível agendar no passado");

        LocalDateTime fim = dataHora.plusMinutes(bloco.getDuracaoMinutos());
        for (Consulta c : consultas.loadDoPaciente(pacienteId)) {
            if (c.isAtiva() && dataHora.isBefore(c.getFim()) && c.getDataHora().isBefore(fim))
                throw new IllegalStateException("Você já tem uma consulta nesse horário");
        }
        if (conflita(consultas.loadAtivasDoMedico(medicoId, dia, dia), dataHora, fim))
            throw new IllegalStateException("Horário já está ocupado");

        try {
            return consultas.create(new Consulta(medicoId, pacienteId, dataHora, bloco.getDuracaoMinutos()));
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar consulta", e);
        }
    }

    public void cancelar(Consulta consulta) {
        if (consulta == null) throw new IllegalArgumentException("Consulta não pode ser nula");
        consulta.cancelar();
        try {
            consultas.update(consulta);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao cancelar consulta", e);
        }
    }

    public synchronized Consulta agendarComPreConsulta(int medicoId, int pacienteId, LocalDateTime dataHora,
            String sintomas, String inicioSintomas, String medicamentos, String alergias, String observacoes) {
        try {
            return TransactionManager.callInTransaction(database.getConnection(), () -> {
                Consulta c = agendar(medicoId, pacienteId, dataHora);
                c.registrarPreConsulta(sintomas, inicioSintomas, medicamentos, alergias, observacoes);
                consultas.update(c);
                return c;
            });
        } catch (SQLException e) {
            if (e.getCause() instanceof RuntimeException)
                throw (RuntimeException) e.getCause();
            throw new RuntimeException("Erro ao agendar consulta", e);
        }
    }

    public void atualizarPreConsulta(Consulta c, String sintomas, String inicioSintomas,
            String medicamentos, String alergias, String observacoes) {
        if (c == null) throw new IllegalArgumentException("Consulta não pode ser nula");
        if (!c.isAtiva()) throw new IllegalStateException("A consulta está cancelada");
        c.registrarPreConsulta(sintomas, inicioSintomas, medicamentos, alergias, observacoes);
        salvar(c);
    }

    public void registrarPosConsulta(Consulta c, String anotacoes, String diagnostico, String prescricao) {
        if (c == null) throw new IllegalArgumentException("Consulta não pode ser nula");
        c.registrarPosConsulta(anotacoes, diagnostico, prescricao);
        salvar(c);
    }

    private void salvar(Consulta c) {
        try {
            consultas.update(c);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar consulta", e);
        }
    }

    public List<Consulta> consultasDoPaciente(int pacienteId) {
        return consultas.loadDoPaciente(pacienteId);
    }

    public List<Consulta> consultasDoMedico(int medicoId) {
        return consultas.loadDoMedico(medicoId);
    }

    private DisponibilidadeMedico encontrarBloco(int medicoId, LocalDateTime dataHora) {
        LocalTime hora = dataHora.toLocalTime();
        for (DisponibilidadeMedico d : disponibilidades.loadByMedico(medicoId)) {
            if (!d.valeNaData(dataHora.toLocalDate())) continue;
            if (hora.isBefore(d.getHoraInicio())) continue;
            if (hora.toSecondOfDay() / 60 + d.getDuracaoMinutos() > d.getHoraFim().toSecondOfDay() / 60) continue;
            long minutosDesdeInicio = java.time.Duration.between(d.getHoraInicio(), hora).toMinutes();
            if (minutosDesdeInicio % d.getDuracaoMinutos() == 0) return d;
        }
        return null;
    }

    private static boolean conflita(List<Consulta> ocupadas, LocalDateTime inicio, LocalDateTime fim) {
        for (Consulta c : ocupadas) {
            if (c.isAtiva() && inicio.isBefore(c.getFim()) && c.getDataHora().isBefore(fim))
                return true;
        }
        return false;
    }

    private static boolean sobrepoeHorario(DisponibilidadeMedico d, LocalTime inicio, LocalTime fim) {
        return inicio.isBefore(d.getHoraFim()) && d.getHoraInicio().isBefore(fim);
    }

    private static boolean sobrepoePeriodo(DisponibilidadeMedico d, LocalDate de, LocalDate ate) {
        LocalDate dDe = d.getValidoDe(), dAte = d.getValidoAte();
        boolean antes = ate != null && dDe != null && ate.isBefore(dDe);
        boolean depois = de != null && dAte != null && de.isAfter(dAte);
        return !(antes || depois);
    }
}
