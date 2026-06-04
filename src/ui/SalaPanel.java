package ui;

import model.Sala;
import service.SalaService;
import service.BusinessException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class SalaPanel extends JPanel {
    private final SalaService service = new SalaService();

    // Campos do formulário
    private JTextField txtId;
    private JTextField txtNome;
    private JTextField txtCapacidade;
    private JComboBox<String> cbTipo;
    private JTextField txtLocalizacao;

    private JButton btnSalvar;
    private JButton btnLimpar;
    private JButton btnExcluir;

    private JTable tblSalas;
    private DefaultTableModel tableModel;

    public SalaPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. Painel Superior: Formulário
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createTitledBorder("Cadastro de Sala / Laboratório"));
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

        // Capacidade
        gbc.gridx = 0; gbc.gridy = 2;
        panelForm.add(new JLabel("Capacidade:"), gbc);
        txtCapacidade = new JTextField(10);
        gbc.gridx = 1;
        panelForm.add(txtCapacidade, gbc);

        // Tipo
        gbc.gridx = 0; gbc.gridy = 3;
        panelForm.add(new JLabel("Tipo:"), gbc);
        cbTipo = new JComboBox<>(new String[]{"Laboratório", "Sala de Aula", "Auditório", "Sala de Estudos"});
        gbc.gridx = 1;
        panelForm.add(cbTipo, gbc);

        // Localização
        gbc.gridx = 0; gbc.gridy = 4;
        panelForm.add(new JLabel("Localização:"), gbc);
        txtLocalizacao = new JTextField(30);
        gbc.gridx = 1;
        panelForm.add(txtLocalizacao, gbc);

        // Painel de Botões
        JPanel panelBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnSalvar = new JButton("Salvar");
        btnLimpar = new JButton("Limpar");
        btnExcluir = new JButton("Excluir");
        panelBotoes.add(btnSalvar);
        panelBotoes.add(btnLimpar);
        panelBotoes.add(btnExcluir);

        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        panelForm.add(panelBotoes, gbc);

        add(panelForm, BorderLayout.NORTH);

        // 2. Painel Central: Tabela
        String[] colunas = {"Código", "Nome", "Capacidade", "Tipo", "Localização"};
        tableModel = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblSalas = new JTable(tableModel);
        tblSalas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tblSalas.getSelectionModel().addListSelectionListener(e -> {
            int linha = tblSalas.getSelectedRow();
            if (linha >= 0) {
                txtId.setText(tableModel.getValueAt(linha, 0).toString());
                txtNome.setText(tableModel.getValueAt(linha, 1).toString());
                txtCapacidade.setText(tableModel.getValueAt(linha, 2).toString());
                cbTipo.setSelectedItem(tableModel.getValueAt(linha, 3).toString());
                txtLocalizacao.setText(tableModel.getValueAt(linha, 4).toString());
            }
        });

        JScrollPane scrollTable = new JScrollPane(tblSalas);
        scrollTable.setBorder(BorderFactory.createTitledBorder("Salas / Laboratórios Cadastrados"));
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
            List<Sala> lista = service.listarTodos();
            for (Sala s : lista) {
                tableModel.addRow(new Object[]{
                        s.getId(),
                        s.getNome(),
                        s.getCapacidade(),
                        s.getTipo(),
                        s.getLocalizacao()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar salas: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void acaoSalvar() {
        try {
            Sala s = new Sala();
            if (!txtId.getText().isEmpty()) {
                s.setId(Integer.parseInt(txtId.getText()));
            }
            s.setNome(txtNome.getText());
            
            try {
                s.setCapacidade(Integer.parseInt(txtCapacidade.getText()));
            } catch (NumberFormatException e) {
                throw new BusinessException("A capacidade deve ser um número inteiro válido.");
            }
            
            s.setTipo((String) cbTipo.getSelectedItem());
            s.setLocalizacao(txtLocalizacao.getText());

            service.salvar(s);
            JOptionPane.showMessageDialog(this, "Sala salva com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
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
            JOptionPane.showMessageDialog(this, "Selecione uma sala na tabela para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, 
                "Tem certeza que deseja excluir esta sala? Reservas associadas também serão apagadas.", 
                "Confirmação de Exclusão", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int id = Integer.parseInt(idStr);
                service.excluir(id);
                JOptionPane.showMessageDialog(this, "Sala excluída com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                limparCampos();
                atualizarTabela();
                
                MainFrame.notificarAtualizacaoGeral();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao excluir sala: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void recarregarDadosExternos() {
        atualizarTabela();
    }

    private void limparCampos() {
        txtId.setText("");
        txtNome.setText("");
        txtCapacidade.setText("");
        cbTipo.setSelectedIndex(0);
        txtLocalizacao.setText("");
        tblSalas.clearSelection();
    }
}
