package service;

import dao.EquipamentoDAO;
import model.Equipamento;

import java.sql.SQLException;
import java.util.List;

public class EquipamentoService {
    private final EquipamentoDAO dao = new EquipamentoDAO();

    public void salvar(Equipamento eq) throws SQLException, BusinessException {
        validar(eq);
        if (eq.getId() == null) {
            dao.inserir(eq);
        } else {
            dao.atualizar(eq);
        }
    }

    public void excluir(int id) throws SQLException {
        dao.excluir(id);
    }

    public List<Equipamento> listarTodos() throws SQLException {
        return dao.listarTodos();
    }

    public Equipamento buscarPorId(int id) throws SQLException {
        return dao.buscarPorId(id);
    }

    private void validar(Equipamento eq) throws BusinessException {
        if (eq.getNome() == null || eq.getNome().trim().isEmpty()) {
            throw new BusinessException("O nome do equipamento é obrigatório.");
        }
        if (eq.getPatrimonio() == null || eq.getPatrimonio().trim().isEmpty()) {
            throw new BusinessException("O número de patrimônio é obrigatório.");
        }
        if (eq.getStatus() == null || eq.getStatus().trim().isEmpty()) {
            throw new BusinessException("O status do equipamento é obrigatório.");
        }
        String status = eq.getStatus();
        if (!status.equals("DISPONIVEL") && !status.equals("MANUTENCAO")) {
            throw new BusinessException("Status inválido. Deve ser DISPONIVEL ou MANUTENCAO.");
        }
    }
}
