package service;

import dao.AgendamentoDAO;
import model.Agendamento;
import model.Equipamento;

import java.sql.SQLException;
import java.util.List;

public class AgendamentoService {
    private final AgendamentoDAO dao = new AgendamentoDAO();

    public void salvar(Agendamento a) throws SQLException, BusinessException {
        validarCampos(a);
        
        if ("CONFIRMADO".equals(a.getStatus())) {
            // Regra 1: Conflito de Sala
            if (verificarConflitoSala(a.getSala().getId(), a.getDataReserva(), a.getHoraInicio(), a.getHoraFim(), a.getId())) {
                throw new BusinessException("Conflito de Horário: A sala '" + a.getSala().getNome() + 
                        "' já está reservada para outro usuário neste horário (" + a.getHoraInicio() + " às " + a.getHoraFim() + ").");
            }

            // Regra 2 & 3: Validações de Equipamentos
            for (Equipamento eq : a.getEquipamentos()) {
                // Regra 2: Equipamento em Manutenção
                if ("MANUTENCAO".equals(eq.getStatus())) {
                    throw new BusinessException("Equipamento Indisponível: O equipamento '" + eq.getNome() + 
                            "' (" + eq.getPatrimonio() + ") está em MANUTENÇÃO e não pode ser reservado.");
                }

                // Regra 3: Conflito de Horário do Equipamento
                if (verificarConflitoEquipamento(eq.getId(), a.getDataReserva(), a.getHoraInicio(), a.getHoraFim(), a.getId())) {
                    throw new BusinessException("Equipamento em Uso: O equipamento '" + eq.getNome() + 
                            "' já está alocado para outra sala ativa na mesma data e horário.");
                }
            }
        }

        // Persistência
        if (a.getId() == null) {
            dao.inserir(a);
        } else {
            dao.atualizar(a);
        }
    }

    public void cancelar(int id) throws SQLException, BusinessException {
        Agendamento a = dao.buscarPorId(id);
        if (a == null) {
            throw new BusinessException("Agendamento não encontrado para o ID fornecido.");
        }
        a.setStatus("CANCELADO");
        dao.atualizar(a);
    }

    public void excluir(int id) throws SQLException {
        dao.excluir(id);
    }

    public List<Agendamento> listarTodos() throws SQLException {
        return dao.listarTodos();
    }

    public Agendamento buscarPorId(int id) throws SQLException {
        return dao.buscarPorId(id);
    }

    // =========================================================================
    // MÉTODOS AUXILIARES DE VALIDAÇÃO
    // =========================================================================

    private void validarCampos(Agendamento a) throws BusinessException {
        if (a.getUsuario() == null) {
            throw new BusinessException("O preenchimento do Usuário é obrigatório.");
        }
        if (a.getSala() == null) {
            throw new BusinessException("O preenchimento da Sala é obrigatório.");
        }
        if (a.getDataReserva() == null || a.getDataReserva().trim().isEmpty()) {
            throw new BusinessException("A data da reserva é obrigatória.");
        }
        if (!a.getDataReserva().matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new BusinessException("Formato de data inválido. Use AAAA-MM-DD.");
        }
        if (a.getHoraInicio() == null || a.getHoraInicio().trim().isEmpty() ||
            a.getHoraFim() == null || a.getHoraFim().trim().isEmpty()) {
            throw new BusinessException("Os horários de início e término são obrigatórios.");
        }
        if (!a.getHoraInicio().matches("\\d{2}:\\d{2}") || !a.getHoraFim().matches("\\d{2}:\\d{2}")) {
            throw new BusinessException("Formato de hora inválido. Use HH:MM.");
        }

        int minInicio = parseToMinutes(a.getHoraInicio());
        int minFim = parseToMinutes(a.getHoraFim());

        if (minInicio >= minFim) {
            throw new BusinessException("O horário de início deve ser menor que o horário de término.");
        }
    }

    private boolean verificarConflitoSala(int salaId, String data, String inicio, String fim, Integer agendamentoIdIgnorar) throws SQLException {
        List<Agendamento> todos = dao.listarTodos();
        for (Agendamento a : todos) {
            if ("CONFIRMADO".equals(a.getStatus()) && a.getSala().getId() == salaId && a.getDataReserva().equals(data)) {
                if (agendamentoIdIgnorar != null && a.getId().equals(agendamentoIdIgnorar)) {
                    continue; // Ignora o próprio agendamento (modo edição)
                }
                if (horariosSobrepostos(inicio, fim, a.getHoraInicio(), a.getHoraFim())) {
                    return true; // Conflito encontrado
                }
            }
        }
        return false;
    }

    private boolean verificarConflitoEquipamento(int eqId, String data, String inicio, String fim, Integer agendamentoIdIgnorar) throws SQLException {
        List<Agendamento> todos = dao.listarTodos();
        for (Agendamento a : todos) {
            if ("CONFIRMADO".equals(a.getStatus()) && a.getDataReserva().equals(data)) {
                if (agendamentoIdIgnorar != null && a.getId().equals(agendamentoIdIgnorar)) {
                    continue; // Ignora o próprio agendamento (modo edição)
                }
                for (Equipamento eq : a.getEquipamentos()) {
                    if (eq.getId() == eqId) {
                        if (horariosSobrepostos(inicio, fim, a.getHoraInicio(), a.getHoraFim())) {
                            return true; // Conflito de equipamento
                        }
                    }
                }
            }
        }
        return false;
    }

    private int parseToMinutes(String horaStr) {
        String[] partes = horaStr.split(":");
        int horas = Integer.parseInt(partes[0]);
        int minutos = Integer.parseInt(partes[1]);
        return horas * 60 + minutos;
    }

    private boolean horariosSobrepostos(String inicio1, String fim1, String inicio2, String fim2) {
        int i1 = parseToMinutes(inicio1);
        int f1 = parseToMinutes(fim1);
        int i2 = parseToMinutes(inicio2);
        int f2 = parseToMinutes(fim2);
        return (i1 < f2) && (f1 > i2);
    }
}
