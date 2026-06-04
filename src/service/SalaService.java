package service;

import dao.SalaDAO;
import model.Sala;

import java.sql.SQLException;
import java.util.List;

public class SalaService {
    private final SalaDAO dao = new SalaDAO();

    public void salvar(Sala sala) throws SQLException, BusinessException {
        validar(sala);
        if (sala.getId() == null) {
            dao.inserir(sala);
        } else {
            dao.atualizar(sala);
        }
    }

    public void excluir(int id) throws SQLException {
        dao.excluir(id);
    }

    public List<Sala> listarTodos() throws SQLException {
        return dao.listarTodos();
    }

    public Sala buscarPorId(int id) throws SQLException {
        return dao.buscarPorId(id);
    }

    private void validar(Sala s) throws BusinessException {
        if (s.getNome() == null || s.getNome().trim().isEmpty()) {
            throw new BusinessException("O nome da sala é obrigatório.");
        }
        if (s.getCapacidade() <= 0) {
            throw new BusinessException("A capacidade da sala deve ser maior que zero.");
        }
        if (s.getTipo() == null || s.getTipo().trim().isEmpty()) {
            throw new BusinessException("O tipo de sala é obrigatório.");
        }
        if (s.getLocalizacao() == null || s.getLocalizacao().trim().isEmpty()) {
            throw new BusinessException("A localização da sala é obrigatória.");
        }
    }
}
