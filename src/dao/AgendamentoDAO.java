package dao;

import db.ConnectionFactory;
import model.Agendamento;
import model.Equipamento;
import model.Sala;
import model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AgendamentoDAO {

    public void inserir(Agendamento agendamento) throws SQLException {
        String sqlAgendamento = "INSERT INTO agendamentos (usuario_id, sala_id, data_reserva, hora_inicio, hora_fim, status, objetivo) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlEquipamento = "INSERT INTO agendamento_equipamentos (agendamento_id, equipamento_id) VALUES (?, ?)";

        Connection conn = null;
        PreparedStatement stmtAgendamento = null;
        PreparedStatement stmtEquipamento = null;

        try {
            conn = ConnectionFactory.getConnection();
            conn.setAutoCommit(false); // Inicia Transação

            // Inserir agendamento
            stmtAgendamento = conn.prepareStatement(sqlAgendamento, Statement.RETURN_GENERATED_KEYS);
            stmtAgendamento.setInt(1, agendamento.getUsuario().getId());
            stmtAgendamento.setInt(2, agendamento.getSala().getId());
            stmtAgendamento.setString(3, agendamento.getDataReserva());
            stmtAgendamento.setString(4, agendamento.getHoraInicio());
            stmtAgendamento.setString(5, agendamento.getHoraFim());
            stmtAgendamento.setString(6, agendamento.getStatus());
            stmtAgendamento.setString(7, agendamento.getObjetivo());
            stmtAgendamento.executeUpdate();

            // Obter ID gerado
            try (ResultSet generatedKeys = stmtAgendamento.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    agendamento.setId(generatedKeys.getInt(1));
                }
            }

            // Inserir relacionamentos N:N com Equipamentos
            if (!agendamento.getEquipamentos().isEmpty()) {
                stmtEquipamento = conn.prepareStatement(sqlEquipamento);
                for (Equipamento eq : agendamento.getEquipamentos()) {
                    stmtEquipamento.setInt(1, agendamento.getId());
                    stmtEquipamento.setInt(2, eq.getId());
                    stmtEquipamento.addBatch();
                }
                stmtEquipamento.executeBatch();
            }

            conn.commit(); // Confirma Transação
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Desfaz alterações em caso de erro
                } catch (SQLException ex) {
                    System.err.println("Erro ao realizar rollback: " + ex.getMessage());
                }
            }
            throw e;
        } finally {
            if (stmtAgendamento != null) stmtAgendamento.close();
            if (stmtEquipamento != null) stmtEquipamento.close();
            if (conn != null) conn.close();
        }
    }

    public void atualizar(Agendamento agendamento) throws SQLException {
        String sqlAgendamento = "UPDATE agendamentos SET usuario_id = ?, sala_id = ?, data_reserva = ?, hora_inicio = ?, hora_fim = ?, status = ?, objetivo = ? WHERE id = ?";
        String sqlDeleteEquipamentos = "DELETE FROM agendamento_equipamentos WHERE agendamento_id = ?";
        String sqlInsertEquipamento = "INSERT INTO agendamento_equipamentos (agendamento_id, equipamento_id) VALUES (?, ?)";

        Connection conn = null;
        PreparedStatement stmtAgendamento = null;
        PreparedStatement stmtDelEq = null;
        PreparedStatement stmtInsEq = null;

        try {
            conn = ConnectionFactory.getConnection();
            conn.setAutoCommit(false); // Inicia Transação

            // 1. Atualizar agendamento
            stmtAgendamento = conn.prepareStatement(sqlAgendamento);
            stmtAgendamento.setInt(1, agendamento.getUsuario().getId());
            stmtAgendamento.setInt(2, agendamento.getSala().getId());
            stmtAgendamento.setString(3, agendamento.getDataReserva());
            stmtAgendamento.setString(4, agendamento.getHoraInicio());
            stmtAgendamento.setString(5, agendamento.getHoraFim());
            stmtAgendamento.setString(6, agendamento.getStatus());
            stmtAgendamento.setString(7, agendamento.getObjetivo());
            stmtAgendamento.setInt(8, agendamento.getId());
            stmtAgendamento.executeUpdate();

            // 2. Limpar equipamentos antigos
            stmtDelEq = conn.prepareStatement(sqlDeleteEquipamentos);
            stmtDelEq.setInt(1, agendamento.getId());
            stmtDelEq.executeUpdate();

            // 3. Inserir novos relacionamentos N:N
            if (!agendamento.getEquipamentos().isEmpty()) {
                stmtInsEq = conn.prepareStatement(sqlInsertEquipamento);
                for (Equipamento eq : agendamento.getEquipamentos()) {
                    stmtInsEq.setInt(1, agendamento.getId());
                    stmtInsEq.setInt(2, eq.getId());
                    stmtInsEq.addBatch();
                }
                stmtInsEq.executeBatch();
            }

            conn.commit(); // Confirma Transação
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Erro ao realizar rollback: " + ex.getMessage());
                }
            }
            throw e;
        } finally {
            if (stmtAgendamento != null) stmtAgendamento.close();
            if (stmtDelEq != null) stmtDelEq.close();
            if (stmtInsEq != null) stmtInsEq.close();
            if (conn != null) conn.close();
        }
    }

    public void excluir(int id) throws SQLException {
        // Devido ao ON DELETE CASCADE configurado no banco de dados,
        // a exclusão na tabela associativa 'agendamento_equipamentos'
        // ocorrerá automaticamente na remoção do agendamento pai.
        String sql = "DELETE FROM agendamentos WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public Agendamento buscarPorId(int id) throws SQLException {
        String sql = "SELECT a.*, " +
                "u.nome AS u_nome, u.email AS u_email, u.telefone AS u_telefone, u.perfil AS u_perfil, " +
                "s.nome AS s_nome, s.capacidade AS s_capacidade, s.tipo AS s_tipo, s.localizacao AS s_localizacao " +
                "FROM agendamentos a " +
                "JOIN usuarios u ON a.usuario_id = u.id " +
                "JOIN salas s ON a.sala_id = s.id " +
                "WHERE a.id = ?";
        
        Agendamento agendamento = null;

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    agendamento = mapearResultSet(rs);
                }
            }
        }

        if (agendamento != null) {
            agendamento.setEquipamentos(buscarEquipamentosDoAgendamento(agendamento.getId()));
        }

        return agendamento;
    }

    public List<Agendamento> listarTodos() throws SQLException {
        List<Agendamento> agendamentos = new ArrayList<>();
        String sql = "SELECT a.*, " +
                "u.nome AS u_nome, u.email AS u_email, u.telefone AS u_telefone, u.perfil AS u_perfil, " +
                "s.nome AS s_nome, s.capacidade AS s_capacidade, s.tipo AS s_tipo, s.localizacao AS s_localizacao " +
                "FROM agendamentos a " +
                "JOIN usuarios u ON a.usuario_id = u.id " +
                "JOIN salas s ON a.sala_id = s.id " +
                "ORDER BY a.data_reserva DESC, a.hora_inicio DESC";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Agendamento a = mapearResultSet(rs);
                agendamentos.add(a);
            }
        }

        // Carrega equipamentos para cada agendamento listado
        for (Agendamento a : agendamentos) {
            a.setEquipamentos(buscarEquipamentosDoAgendamento(a.getId()));
        }

        return agendamentos;
    }

    private List<Equipamento> buscarEquipamentosDoAgendamento(int agendamentoId) throws SQLException {
        List<Equipamento> equipamentos = new ArrayList<>();
        String sql = "SELECT e.* FROM equipamentos e " +
                "JOIN agendamento_equipamentos ae ON e.id = ae.equipamento_id " +
                "WHERE ae.agendamento_id = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, agendamentoId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    equipamentos.add(new Equipamento(
                            rs.getInt("id"),
                            rs.getString("nome"),
                            rs.getString("patrimonio"),
                            rs.getString("status")
                    ));
                }
            }
        }
        return equipamentos;
    }

    private Agendamento mapearResultSet(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario(
                rs.getInt("usuario_id"),
                rs.getString("u_nome"),
                rs.getString("u_email"),
                rs.getString("u_telefone"),
                rs.getString("u_perfil")
        );

        Sala sala = new Sala(
                rs.getInt("sala_id"),
                rs.getString("s_nome"),
                rs.getInt("s_capacidade"),
                rs.getString("s_tipo"),
                rs.getString("s_localizacao")
        );

        return new Agendamento(
                rs.getInt("id"),
                usuario,
                sala,
                rs.getString("data_reserva"),
                rs.getString("hora_inicio"),
                rs.getString("hora_fim"),
                rs.getString("status"),
                rs.getString("objetivo")
        );
    }
}
