package service;

import dao.UsuarioDAO;
import model.Usuario;

import java.sql.SQLException;
import java.util.List;

public class UsuarioService {
    private final UsuarioDAO dao = new UsuarioDAO();

    public void salvar(Usuario u) throws SQLException, BusinessException {
        validar(u);
        if (u.getId() == null) {
            dao.inserir(u);
        } else {
            dao.atualizar(u);
        }
    }

    public void excluir(int id) throws SQLException, BusinessException {
        // Opcional: Impedir exclusão de administradores ou usuários ativos, 
        // mas para simplificar, apenas repassa. O banco tem ON DELETE CASCADE para agendamentos.
        dao.excluir(id);
    }

    public List<Usuario> listarTodos() throws SQLException {
        return dao.listarTodos();
    }

    public Usuario buscarPorId(int id) throws SQLException {
        return dao.buscarPorId(id);
    }

    private void validar(Usuario u) throws BusinessException {
        if (u.getNome() == null || u.getNome().trim().isEmpty()) {
            throw new BusinessException("O nome do usuário é obrigatório.");
        }
        if (u.getEmail() == null || u.getEmail().trim().isEmpty()) {
            throw new BusinessException("O e-mail é obrigatório.");
        }
        if (!u.getEmail().contains("@") || !u.getEmail().contains(".")) {
            throw new BusinessException("Formato de e-mail inválido.");
        }
        if (u.getPerfil() == null || u.getPerfil().trim().isEmpty()) {
            throw new BusinessException("O perfil do usuário é obrigatório.");
        }
        String p = u.getPerfil();
        if (!p.equals("ESTUDANTE") && !p.equals("PROFESSOR") && !p.equals("ADMINISTRADOR")) {
            throw new BusinessException("Perfil inválido. Deve ser ESTUDANTE, PROFESSOR ou ADMINISTRADOR.");
        }
    }
}
