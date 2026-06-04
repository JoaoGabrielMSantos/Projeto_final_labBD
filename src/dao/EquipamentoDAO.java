package dao;

import db.ConnectionFactory;
import model.Equipamento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EquipamentoDAO {

    public void inserir(Equipamento eq) throws SQLException {
        String sql = "INSERT INTO equipamentos (nome, patrimonio, status) VALUES (?, ?, ?)";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, eq.getNome());
            stmt.setString(2, eq.getPatrimonio());
            stmt.setString(3, eq.getStatus());
            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    eq.setId(generatedKeys.getInt(1));
                }
            }
        }
    }

    public void atualizar(Equipamento eq) throws SQLException {
        String sql = "UPDATE equipamentos SET nome = ?, patrimonio = ?, status = ? WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, eq.getNome());
            stmt.setString(2, eq.getPatrimonio());
            stmt.setString(3, eq.getStatus());
            stmt.setInt(4, eq.getId());
            stmt.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM equipamentos WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public Equipamento buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM equipamentos WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearResultSet(rs);
                }
            }
        }
        return null;
    }

    public List<Equipamento> listarTodos() throws SQLException {
        List<Equipamento> equipamentos = new ArrayList<>();
        String sql = "SELECT * FROM equipamentos ORDER BY nome";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                equipamentos.add(mapearResultSet(rs));
            }
        }
        return equipamentos;
    }

    private Equipamento mapearResultSet(ResultSet rs) throws SQLException {
        return new Equipamento(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("patrimonio"),
                rs.getString("status")
        );
    }
}
