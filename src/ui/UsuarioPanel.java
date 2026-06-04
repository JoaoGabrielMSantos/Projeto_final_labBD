package ui;

import model.Usuario;
import service.UsuarioService;
import service.BusinessException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class UsuarioPanel extends JPanel {
    private final UsuarioService service = new UsuarioService();

    // Campos do formulário
    private JTextField txtId;
    private JTextField txtNome;
    private JTextField txtEmail;
    private JTextField txtTelefone;
    private JComboBox<String> cbPerfil;

    private JButton btnSalvar;
    private JButton btnLimpar;
    private JButton btnExcluir;

    private JTable tblUsuarios;
    private DefaultTableModel tableModel;

    public UsuarioPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. Painel Superior: Formulário
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createTitledBorder("Cadastro de Usuário"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ID (Invisível/Desabilitado)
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

        // E-mail
        gbc.gridx = 0; gbc.gridy = 2;
        panelForm.add(new JLabel("E-mail:"), gbc);
        txtEmail = new JTextField(30);
        gbc.gridx = 1;
        panelForm.add(txtEmail, gbc);

        // Telefone
        gbc.gridx = 0; gbc.gridy = 3;
        panelForm.add(new JLabel("Telefone:"), gbc);
        txtTelefone = new JTextField(15);
        gbc.gridx = 1;
        panelForm.add(txtTelefone, gbc);

        // Perfil
        gbc.gridx = 0; gbc.gridy = 4;
        panelForm.add(new JLabel("Perfil:"), gbc);
        cbPerfil = new JComboBox<>(new String[]{"ESTUDANTE", "PROFESSOR", "ADMINISTRADOR"});
        gbc.gridx = 1;
        panelForm.add(cbPerfil, gbc);

        // Painel de Botões do formulário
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

        // 2. Painel Central: Tabela de Listagem
        String[] colunas = {"Código", "Nome", "E-mail", "Telefone", "Perfil"};
        tableModel = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Bloqueia edição direta na célula
            }
        };
        tblUsuarios = new JTable(tableModel);
        tblUsuarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Listener de clique para carregar dados na tela
        tblUsuarios.getSelectionModel().addListSelectionListener(e -> {
            int linha = tblUsuarios.getSelectedRow();
            if (linha >= 0) {
                txtId.setText(tableModel.getValueAt(linha, 0).toString());
                txtNome.setText(tableModel.getValueAt(linha, 1).toString());
                txtEmail.setText(tableModel.getValueAt(linha, 2).toString());
                txtTelefone.setText(tableModel.getValueAt(linha, 3) != null ? tableModel.getValueAt(linha, 3).toString() : "");
                cbPerfil.setSelectedItem(tableModel.getValueAt(linha, 4).toString());
            }
        });

        JScrollPane scrollTable = new JScrollPane(tblUsuarios);
        scrollTable.setBorder(BorderFactory.createTitledBorder("Usuários Cadastrados"));
        add(scrollTable, BorderLayout.CENTER);

        // 3. Configurações de Eventos
        btnSalvar.addActionListener(e -> acaoSalvar());
        btnLimpar.addActionListener(e -> limparCampos());
        btnExcluir.addActionListener(e -> acaoExcluir());

        // Carrega os dados na inicialização
        atualizarTabela();
    }

    private void atualizarTabela() {
        tableModel.setRowCount(0);
        try {
            List<Usuario> lista = service.listarTodos();
            for (Usuario u : lista) {
                tableModel.addRow(new Object[]{
                        u.getId(),
                        u.getNome(),
                        u.getEmail(),
                        u.getTelefone(),
                        u.getPerfil()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar usuários: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void acaoSalvar() {
        try {
            Usuario u = new Usuario();
            if (!txtId.getText().isEmpty()) {
                u.setId(Integer.parseInt(txtId.getText()));
            }
            u.setNome(txtNome.getText());
            u.setEmail(txtEmail.getText());
            u.setTelefone(txtTelefone.getText());
            u.setPerfil((String) cbPerfil.getSelectedItem());

            service.salvar(u);
            JOptionPane.showMessageDialog(this, "Usuário salvo com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            limparCampos();
            atualizarTabela();
            
            // Força a atualização de outros painéis que dependam de usuários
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
            JOptionPane.showMessageDialog(this, "Selecione um usuário na tabela para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, 
                "Tem certeza que deseja excluir este usuário? Reservas associadas também serão apagadas.", 
                "Confirmação de Exclusão", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int id = Integer.parseInt(idStr);
                service.excluir(id);
                JOptionPane.showMessageDialog(this, "Usuário excluído com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                limparCampos();
                atualizarTabela();
                
                // Força a atualização de outros painéis
                MainFrame.notificarAtualizacaoGeral();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao excluir usuário: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void recarregarDadosExternos() {
        atualizarTabela();
    }

    private void limparCampos() {
        txtId.setText("");
        txtNome.setText("");
        txtEmail.setText("");
        txtTelefone.setText("");
        cbPerfil.setSelectedIndex(0);
        tblUsuarios.clearSelection();
    }
}
