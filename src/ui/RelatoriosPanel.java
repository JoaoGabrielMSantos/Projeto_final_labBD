package ui;

import db.ConnectionFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Vector;

public class RelatoriosPanel extends JPanel {
    private JComboBox<String> cbRelatorios;
    private JTable tblRelatorio;
    private DefaultTableModel tableModel;
    private JLabel lblDescricao;

    public RelatoriosPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Painel Superior: Seleção de Relatórios
        JPanel panelSelect = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelSelect.add(new JLabel("Selecione o Relatório / Visão:"));

        String[] relatorios = {
                "Agendamentos Detalhados (Visão vw_agendamentos_detalhados)",
                "Uso de Salas (Total de Reservas por Sala)",
                "Uso de Equipamentos (Total de Reservas por Equipamento)"
        };
        cbRelatorios = new JComboBox<>(relatorios);
        panelSelect.add(cbRelatorios);
        
        JButton btnAtualizar = new JButton("Gerar Relatório");
        panelSelect.add(btnAtualizar);

        add(panelSelect, BorderLayout.NORTH);

        // Painel Central: Tabela de Resultados
        tableModel = new DefaultTableModel();
        tblRelatorio = new JTable(tableModel);
        JScrollPane scrollTable = new JScrollPane(tblRelatorio);
        add(scrollTable, BorderLayout.CENTER);

        // Painel Inferior: Descrição do Relatório Rodado
        JPanel panelFooter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        lblDescricao = new JLabel("");
        lblDescricao.setFont(new Font("Arial", Font.ITALIC, 11));
        panelFooter.add(lblDescricao);
        add(panelFooter, BorderLayout.SOUTH);

        // Eventos
        btnAtualizar.addActionListener(e -> executarRelatorio());
        cbRelatorios.addActionListener(e -> executarRelatorio());

        // Executa o primeiro relatório ao iniciar
        executarRelatorio();
    }

    public void recarregarDadosExternos() {
        executarRelatorio();
    }

    private void executarRelatorio() {
        int indice = cbRelatorios.getSelectedIndex();
        String sql = "";
        String desc = "";

        switch (indice) {
            case 0:
                sql = "SELECT agendamento_id AS 'Cód. Reserva', data_reserva AS 'Data', " +
                      "hora_inicio AS 'Início', hora_fim AS 'Término', " +
                      "agendamento_status AS 'Status', usuario_nome AS 'Usuário', " +
                      "usuario_perfil AS 'Perfil Usuário', sala_nome AS 'Sala', " +
                      "sala_localizacao AS 'Localização' " +
                      "FROM vw_agendamentos_detalhados " +
                      "ORDER BY data_reserva DESC, hora_inicio DESC";
                desc = "Consulta realizada sobre a VIEW 'vw_agendamentos_detalhados' que unifica dados das reservas, salas e solicitantes.";
                break;
            case 1:
                sql = "SELECT s.nome AS 'Sala / Laboratório', s.tipo AS 'Tipo', s.capacidade AS 'Capacidade', " +
                      "COUNT(a.id) AS 'Total Agendamentos' " +
                      "FROM salas s " +
                      "LEFT JOIN agendamentos a ON s.id = a.sala_id AND a.status = 'CONFIRMADO' " +
                      "GROUP BY s.id, s.nome, s.tipo, s.capacidade " +
                      "ORDER BY COUNT(a.id) DESC";
                desc = "Métricas agrupadas de ocupação: mostra a contagem de agendamentos com status CONFIRMADO por sala.";
                break;
            case 2:
                sql = "SELECT e.nome AS 'Equipamento', e.patrimonio AS 'Patrimônio', e.status AS 'Situação Atual', " +
                      "COUNT(ae.agendamento_id) AS 'Total de Alocações' " +
                      "FROM equipamentos e " +
                      "LEFT JOIN agendamento_equipamentos ae ON e.id = ae.equipamento_id " +
                      "GROUP BY e.id, e.nome, e.patrimonio, e.status " +
                      "ORDER BY COUNT(ae.agendamento_id) DESC";
                desc = "Métricas agrupadas de uso de equipamentos: contagem de vezes em que cada patrimônio foi associado a um agendamento.";
                break;
        }

        lblDescricao.setText(desc);
        carregarTabela(sql);
    }

    private void carregarTabela(String querySql) {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(querySql);
             ResultSet rs = stmt.executeQuery()) {

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            // Configurar Colunas
            Vector<String> columnNames = new Vector<>();
            for (int col = 1; col <= columnCount; col++) {
                columnNames.add(metaData.getColumnLabel(col));
            }

            // Configurar Dados
            Vector<Vector<Object>> data = new Vector<>();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                for (int col = 1; col <= columnCount; col++) {
                    row.add(rs.getObject(col));
                }
                data.add(row);
            }

            tableModel.setDataVector(data, columnNames);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao gerar relatório: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
