package dao;

import db.ConnectionFactory;
import model.Sala;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SalaDAO {

    public void inserir(Sala sala) throws SQLException {
        String sql = "INSERT INTO salas (nome, capacidade, tipo, localizacao) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, sala.getNome());
            stmt.setInt(2, sala.getCapacidade());
            stmt.setString(3, sala.getTipo());
            stmt.setString(4, sala.getLocalizacao());
            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    sala.setId(generatedKeys.getInt(1));
                }
            }
        }
    }

    public void atualizar(Sala sala) throws SQLException {
        String sql = "UPDATE salas SET nome = ?, capacidade = ?, tipo = ?, localizacao = ? WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, sala.getNome());
            stmt.setInt(2, sala.getCapacidade());
            stmt.setString(3, sala.getTipo());
            stmt.setString(4, sala.getLocalizacao());
            stmt.setInt(5, sala.getId());
            stmt.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM salas WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public Sala buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM salas WHERE id = ?";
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

    public List<Sala> listarTodos() throws SQLException {
        List<Sala> salas = new ArrayList<>();
        String sql = "SELECT * FROM salas ORDER BY nome";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                salas.add(mapearResultSet(rs));
            }
        }
        return salas;
    }

    private Sala mapearResultSet(ResultSet rs) throws SQLException {
        return new Sala(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getInt("capacidade"),
                rs.getString("tipo"),
                rs.getString("localizacao")
        );
    }
}
