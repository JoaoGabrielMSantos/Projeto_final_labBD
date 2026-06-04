package db;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConnectionFactory {
    private static final String DB_DIR = "db";
    private static final String DB_FILE = DB_DIR + "/reserva.db";
    private static final String SCHEMA_FILE = DB_DIR + "/schema.sql";
    private static final String URL = "jdbc:sqlite:" + DB_FILE;

    public static Connection getConnection() throws SQLException {
        try {
            // Garante que o driver do SQLite está no ClassPath
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver SQLite JDBC não encontrado no ClassPath.", e);
        }

        File dbDir = new File(DB_DIR);
        if (!dbDir.exists()) {
            dbDir.mkdirs();
        }

        boolean dbExists = new File(DB_FILE).exists();

        Connection conn = DriverManager.getConnection(URL);

        // Habilita suporte a chaves estrangeiras explicitamente para esta conexão
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }

        // Se o banco não existia, roda o schema.sql
        if (!dbExists) {
            initializeDatabase(conn);
        }

        return conn;
    }

    private static void initializeDatabase(Connection conn) {
        System.out.println("Banco de dados não encontrado. Inicializando banco com schema.sql...");
        File schema = new File(SCHEMA_FILE);
        if (!schema.exists()) {
            System.err.println("Aviso: arquivo '" + SCHEMA_FILE + "' não encontrado. Banco criado vazio.");
            return;
        }

        try {
            // Lê o conteúdo do schema.sql em UTF-8
            String content = new String(Files.readAllBytes(Paths.get(SCHEMA_FILE)), "UTF-8");
            
            // Remove comentários do SQL para evitar problemas no parser simples
            content = content.replaceAll("--.*", "");
            
            // Divide os comandos por ";"
            String[] commands = content.split(";");
            
            try (Statement stmt = conn.createStatement()) {
                for (String cmd : commands) {
                    String trimmedCmd = cmd.trim();
                    if (!trimmedCmd.isEmpty()) {
                        stmt.execute(trimmedCmd);
                    }
                }
            }
            System.out.println("Banco de dados inicializado com sucesso.");
        } catch (Exception e) {
            System.err.println("Erro crítico ao inicializar o banco de dados: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
