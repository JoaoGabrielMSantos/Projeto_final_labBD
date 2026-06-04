package ui;

import model.Equipamento;
import service.EquipamentoService;
import service.BusinessException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class EquipamentoPanel extends JPanel {
    private final EquipamentoService service = new EquipamentoService();

    // Campos do formulário
    private JTextField txtId;
    private JTextField txtNome;
    private JTextField txtPatrimonio;
    private JComboBox<String> cbStatus;

    private JButton btnSalvar;
    private JButton btnLimpar;
    private JButton btnExcluir;

    private JTable tblEquipamentos;
    private DefaultTableModel tableModel;

    public EquipamentoPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. Painel Superior: Formulário
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createTitledBorder("Cadastro de Equipamento"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ID
        gbc.gridx = 0; gbc.gridy = 0;
        panelForm.add(new JLabel("Código:"), gbc);
        txtId = new JTextField(5);
        txtId.setEditable(false);
        gbc.gridx = 1;
        panelForm.add(txtId, gbc);

        // Nome
        gbc.gridx = 0; gbc.gridy = 1;
        panelForm.add(new JLabel("Nome:"), gbc);
        txtNome = new JTextField(30);
        gbc.gridx = 1;
        panelForm.add(txtNome, gbc);

        // Patrimônio
        gbc.gridx = 0; gbc.gridy = 2;
        panelForm.add(new JLabel("Patrimônio:"), gbc);
        txtPatrimonio = new JTextField(20);
        gbc.gridx = 1;
        panelForm.add(txtPatrimonio, gbc);

        // Status
        gbc.gridx = 0; gbc.gridy = 3;
        panelForm.add(new JLabel("Status:"), gbc);
        cbStatus = new JComboBox<>(new String[]{"DISPONIVEL", "MANUTENCAO"});
        gbc.gridx = 1;
        panelForm.add(cbStatus, gbc);

        // Painel de Botões
        JPanel panelBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnSalvar = new JButton("Salvar");
        btnLimpar = new JButton("Limpar");
        btnExcluir = new JButton("Excluir");
        panelBotoes.add(btnSalvar);
        panelBotoes.add(btnLimpar);
        panelBotoes.add(btnExcluir);

        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        panelForm.add(panelBotoes, gbc);

        add(panelForm, BorderLayout.NORTH);

        // 2. Painel Central: Tabela
        String[] colunas = {"Código", "Nome", "Patrimônio", "Status"};
        tableModel = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblEquipamentos = new JTable(tableModel);
        tblEquipamentos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tblEquipamentos.getSelectionModel().addListSelectionListener(e -> {
            int linha = tblEquipamentos.getSelectedRow();
            if (linha >= 0) {
                txtId.setText(tableModel.getValueAt(linha, 0).toString());
                txtNome.setText(tableModel.getValueAt(linha, 1).toString());
                txtPatrimonio.setText(tableModel.getValueAt(linha, 2).toString());
                cbStatus.setSelectedItem(tableModel.getValueAt(linha, 3).toString());
            }
        });

        JScrollPane scrollTable = new JScrollPane(tblEquipamentos);
        scrollTable.setBorder(BorderFactory.createTitledBorder("Equipamentos Cadastrados"));
        add(scrollTable, BorderLayout.CENTER);

        // 3. Eventos
        btnSalvar.addActionListener(e -> acaoSalvar());
        btnLimpar.addActionListener(e -> limparCampos());
        btnExcluir.addActionListener(e -> acaoExcluir());

        atualizarTabela();
    }

    private void atualizarTabela() {
        tableModel.setRowCount(0);
        try {
            List<Equipamento> lista = service.listarTodos();
            for (Equipamento eq : lista) {
                tableModel.addRow(new Object[]{
                        eq.getId(),
                        eq.getNome(),
                        eq.getPatrimonio(),
                        eq.getStatus()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar equipamentos: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void acaoSalvar() {
        try {
            Equipamento eq = new Equipamento();
            if (!txtId.getText().isEmpty()) {
                eq.setId(Integer.parseInt(txtId.getText()));
            }
            eq.setNome(txtNome.getText());
            eq.setPatrimonio(txtPatrimonio.getText());
            eq.setStatus((String) cbStatus.getSelectedItem());

            service.salvar(eq);
            JOptionPane.showMessageDialog(this, "Equipamento salvo com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            limparCampos();
            atualizarTabela();
            
            MainFrame.notificarAtualizacaoGeral();
        } catch (BusinessException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validação", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro de Banco de Dados: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void acaoExcluir() {
        String idStr = txtId.getText();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecione um equipamento na tabela para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, 
                "Tem certeza que deseja excluir este equipamento? Associações a reservas serão removidas.", 
                "Confirmação de Exclusão", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int id = Integer.parseInt(idStr);
                service.excluir(id);
                JOptionPane.showMessageDialog(this, "Equipamento excluído com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                limparCampos();
                atualizarTabela();
                
                MainFrame.notificarAtualizacaoGeral();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao excluir equipamento: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void recarregarDadosExternos() {
        atualizarTabela();
    }

    private void limparCampos() {
        txtId.setText("");
        txtNome.setText("");
        txtPatrimonio.setText("");
        cbStatus.setSelectedIndex(0);
        tblEquipamentos.clearSelection();
    }
}
