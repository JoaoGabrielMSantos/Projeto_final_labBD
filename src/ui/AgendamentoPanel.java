package ui;

import model.Agendamento;
import model.Equipamento;
import model.Sala;
import model.Usuario;
import service.AgendamentoService;
import service.EquipamentoService;
import service.SalaService;
import service.UsuarioService;
import service.BusinessException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class AgendamentoPanel extends JPanel {
    private final AgendamentoService service = new AgendamentoService();
    private final UsuarioService usuarioService = new UsuarioService();
    private final SalaService salaService = new SalaService();
    private final EquipamentoService equipamentoService = new EquipamentoService();

    // Campos do formulário
    private JTextField txtId;
    private JComboBox<Usuario> cbUsuario;
    private JComboBox<Sala> cbSala;
    private JTextField txtData; // YYYY-MM-DD
    private JTextField txtHoraInicio; // HH:MM
    private JTextField txtHoraFim; // HH:MM
    private JComboBox<String> cbStatus;
    private JTextField txtObjetivo;
    
    // Componente de seleção múltipla (N:N)
    private JList<Equipamento> listEquipamentos;
    private DefaultListModel<Equipamento> listEquipamentosModel;

    private JButton btnSalvar;
    private JButton btnLimpar;
    private JButton btnExcluir;
    private JButton btnCancelar;

    private JTable tblAgendamentos;
    private DefaultTableModel tableModel;

    public AgendamentoPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. Painel Superior: Formulário
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createTitledBorder("Agendamento de Sala e Equipamentos"));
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

        // Usuário (ComboBox)
        gbc.gridx = 0; gbc.gridy = 1;
        panelForm.add(new JLabel("Usuário:"), gbc);
        cbUsuario = new JComboBox<>();
        gbc.gridx = 1;
        panelForm.add(cbUsuario, gbc);

        // Sala (ComboBox)
        gbc.gridx = 0; gbc.gridy = 2;
        panelForm.add(new JLabel("Sala / Lab:"), gbc);
        cbSala = new JComboBox<>();
        gbc.gridx = 1;
        panelForm.add(cbSala, gbc);

        // Data da Reserva
        gbc.gridx = 0; gbc.gridy = 3;
        panelForm.add(new JLabel("Data (AAAA-MM-DD):"), gbc);
        txtData = new JTextField(10);
        // Preenche com a data de hoje por padrão
        txtData.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        gbc.gridx = 1;
        panelForm.add(txtData, gbc);

        // Hora Início
        gbc.gridx = 0; gbc.gridy = 4;
        panelForm.add(new JLabel("Hora Início (HH:MM):"), gbc);
        txtHoraInicio = new JTextField("14:00", 5);
        gbc.gridx = 1;
        panelForm.add(txtHoraInicio, gbc);

        // Hora Fim
        gbc.gridx = 0; gbc.gridy = 5;
        panelForm.add(new JLabel("Hora Término (HH:MM):"), gbc);
        txtHoraFim = new JTextField("16:00", 5);
        gbc.gridx = 1;
        panelForm.add(txtHoraFim, gbc);

        // Status
        gbc.gridx = 0; gbc.gridy = 6;
        panelForm.add(new JLabel("Status:"), gbc);
        cbStatus = new JComboBox<>(new String[]{"CONFIRMADO", "CANCELADO"});
        gbc.gridx = 1;
        panelForm.add(cbStatus, gbc);

        // Objetivo
        gbc.gridx = 0; gbc.gridy = 7;
        panelForm.add(new JLabel("Objetivo:"), gbc);
        txtObjetivo = new JTextField(30);
        gbc.gridx = 1;
        panelForm.add(txtObjetivo, gbc);

        // Seleção de Equipamentos (N:N) - Lado Direito do Formulário
        gbc.gridx = 2; gbc.gridy = 0;
        gbc.gridheight = 8;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        
        JPanel panelEquips = new JPanel(new BorderLayout(5, 5));
        panelEquips.setBorder(BorderFactory.createTitledBorder("Equipamentos Adicionais (Segure CTRL para múltiplos)"));
        listEquipamentosModel = new DefaultListModel<>();
        listEquipamentos = new JList<>(listEquipamentosModel);
        listEquipamentos.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane scrollEq = new JScrollPane(listEquipamentos);
        panelEquips.add(scrollEq, BorderLayout.CENTER);
        
        panelForm.add(panelEquips, gbc);

        // Painel de Botões
        JPanel panelBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnSalvar = new JButton("Salvar Agendamento");
        btnLimpar = new JButton("Limpar");
        btnCancelar = new JButton("Cancelar Reserva");
        btnExcluir = new JButton("Excluir Histórico");
        panelBotoes.add(btnSalvar);
        panelBotoes.add(btnLimpar);
        panelBotoes.add(btnCancelar);
        panelBotoes.add(btnExcluir);

        // Reset constraints para os botões na parte inferior do form
        GridBagConstraints gbcBotoes = new GridBagConstraints();
        gbcBotoes.gridx = 0; gbcBotoes.gridy = 8;
        gbcBotoes.gridwidth = 3;
        gbcBotoes.fill = GridBagConstraints.HORIZONTAL;
        gbcBotoes.insets = new Insets(10, 5, 5, 5);
        panelForm.add(panelBotoes, gbcBotoes);

        add(panelForm, BorderLayout.NORTH);

        // 2. Painel Central: Tabela
        String[] colunas = {"Código", "Usuário", "Sala / Lab", "Data", "Início", "Fim", "Status", "Objetivo", "Equipamentos"};
        tableModel = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblAgendamentos = new JTable(tableModel);
        tblAgendamentos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tblAgendamentos.getSelectionModel().addListSelectionListener(e -> {
            int linha = tblAgendamentos.getSelectedRow();
            if (linha >= 0) {
                // Carrega campos simples
                txtId.setText(tableModel.getValueAt(linha, 0).toString());
                txtData.setText(tableModel.getValueAt(linha, 3).toString());
                txtHoraInicio.setText(tableModel.getValueAt(linha, 4).toString());
                txtHoraFim.setText(tableModel.getValueAt(linha, 5).toString());
                cbStatus.setSelectedItem(tableModel.getValueAt(linha, 6).toString());
                txtObjetivo.setText(tableModel.getValueAt(linha, 7) != null ? tableModel.getValueAt(linha, 7).toString() : "");

                // Carrega Usuario selecionado
                int id = Integer.parseInt(txtId.getText());
                try {
                    Agendamento a = service.buscarPorId(id);
                    if (a != null) {
                        // Seleciona ComboBox de Usuário
                        for (int i = 0; i < cbUsuario.getItemCount(); i++) {
                            if (cbUsuario.getItemAt(i).getId().equals(a.getUsuario().getId())) {
                                cbUsuario.setSelectedIndex(i);
                                break;
                            }
                        }
                        // Seleciona ComboBox de Sala
                        for (int i = 0; i < cbSala.getItemCount(); i++) {
                            if (cbSala.getItemAt(i).getId().equals(a.getSala().getId())) {
                                cbSala.setSelectedIndex(i);
                                break;
                            }
                        }
                        
                        // Seleciona Equipamentos na lista
                        listEquipamentos.clearSelection();
                        List<Integer> indices = new ArrayList<>();
                        for (Equipamento eq : a.getEquipamentos()) {
                            for (int i = 0; i < listEquipamentosModel.size(); i++) {
                                if (listEquipamentosModel.getElementAt(i).getId().equals(eq.getId())) {
                                    indices.add(i);
                                    break;
                                }
                            }
                        }
                        int[] selIndices = indices.stream().mapToInt(Integer::intValue).toArray();
                        listEquipamentos.setSelectedIndices(selIndices);
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Erro ao buscar detalhes da reserva: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JScrollPane scrollTable = new JScrollPane(tblAgendamentos);
        scrollTable.setBorder(BorderFactory.createTitledBorder("Agendamentos Registrados"));
        add(scrollTable, BorderLayout.CENTER);

        // 3. Eventos
        btnSalvar.addActionListener(e -> acaoSalvar());
        btnLimpar.addActionListener(e -> limparCampos());
        btnCancelar.addActionListener(e -> acaoCancelar());
        btnExcluir.addActionListener(e -> acaoExcluir());

        // Carregar comboboxes e dados
        recarregarDadosExternos();
    }

    public void recarregarDadosExternos() {
        try {
            // Recarregar Usuários
            cbUsuario.removeAllItems();
            for (Usuario u : usuarioService.listarTodos()) {
                cbUsuario.addItem(u);
            }

            // Recarregar Salas
            cbSala.removeAllItems();
            for (Sala s : salaService.listarTodos()) {
                cbSala.addItem(s);
            }

            // Recarregar Equipamentos
            listEquipamentosModel.clear();
            for (Equipamento eq : equipamentoService.listarTodos()) {
                listEquipamentosModel.addElement(eq);
            }

            // Recarregar Tabela de Agendamentos
            atualizarTabela();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar cadastros auxiliares: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarTabela() {
        tableModel.setRowCount(0);
        try {
            List<Agendamento> lista = service.listarTodos();
            for (Agendamento a : lista) {
                // Junta o nome dos equipamentos em uma string separada por vírgulas
                StringBuilder eqNomes = new StringBuilder();
                for (int i = 0; i < a.getEquipamentos().size(); i++) {
                    eqNomes.append(a.getEquipamentos().get(i).getNome());
                    if (i < a.getEquipamentos().size() - 1) {
                        eqNomes.append(", ");
                    }
                }

                tableModel.addRow(new Object[]{
                        a.getId(),
                        a.getUsuario().getNome(),
                        a.getSala().getNome(),
                        a.getDataReserva(),
                        a.getHoraInicio(),
                        a.getHoraFim(),
                        a.getStatus(),
                        a.getObjetivo(),
                        eqNomes.toString()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao listar agendamentos: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void acaoSalvar() {
        try {
            Agendamento a = new Agendamento();
            if (!txtId.getText().isEmpty()) {
                a.setId(Integer.parseInt(txtId.getText()));
            }
            a.setUsuario((Usuario) cbUsuario.getSelectedItem());
            a.setSala((Sala) cbSala.getSelectedItem());
            a.setDataReserva(txtData.getText());
            a.setHoraInicio(txtHoraInicio.getText());
            a.setHoraFim(txtHoraFim.getText());
            a.setStatus((String) cbStatus.getSelectedItem());
            a.setObjetivo(txtObjetivo.getText());

            // Capturar equipamentos selecionados
            List<Equipamento> selecionados = listEquipamentos.getSelectedValuesList();
            a.setEquipamentos(selecionados);

            service.salvar(a);
            JOptionPane.showMessageDialog(this, "Agendamento salvo com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            limparCampos();
            atualizarTabela();
            
            MainFrame.notificarAtualizacaoGeral();
        } catch (BusinessException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validação de Regra de Negócio", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro de Banco de Dados: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void acaoCancelar() {
        String idStr = txtId.getText();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecione uma reserva na tabela para cancelar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, 
                "Deseja realmente CANCELAR este agendamento?", 
                "Cancelar Agendamento", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int id = Integer.parseInt(idStr);
                service.cancelar(id);
                JOptionPane.showMessageDialog(this, "Reserva cancelada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                limparCampos();
                atualizarTabela();
                
                MainFrame.notificarAtualizacaoGeral();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao cancelar agendamento: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void acaoExcluir() {
        String idStr = txtId.getText();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecione uma reserva na tabela para remover do histórico.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, 
                "Tem certeza que deseja excluir esta reserva permanentemente do histórico?", 
                "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int id = Integer.parseInt(idStr);
                service.excluir(id);
                JOptionPane.showMessageDialog(this, "Reserva removida com sucesso do banco de dados!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                limparCampos();
                atualizarTabela();
                
                MainFrame.notificarAtualizacaoGeral();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao excluir agendamento: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limparCampos() {
        txtId.setText("");
        if (cbUsuario.getItemCount() > 0) cbUsuario.setSelectedIndex(0);
        if (cbSala.getItemCount() > 0) cbSala.setSelectedIndex(0);
        txtData.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        txtHoraInicio.setText("14:00");
        txtHoraFim.setText("16:00");
        cbStatus.setSelectedIndex(0);
        txtObjetivo.setText("");
        listEquipamentos.clearSelection();
        tblAgendamentos.clearSelection();
    }
}
