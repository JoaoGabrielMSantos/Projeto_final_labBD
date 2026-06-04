import db.ConnectionFactory;
import ui.MainFrame;

import javax.swing.SwingUtilities;
import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("Inicializando o SisReserva...");
        System.out.println("=================================================");

        try {
            Connection conn = ConnectionFactory.getConnection();
            conn.close();
            System.out.println("Banco de dados verificado e conectado com sucesso.");
        } catch (Exception e) {
            System.err.println("Erro crítico ao inicializar banco de dados: " + e.getMessage());
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
