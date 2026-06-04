package ui;

import javax.swing.*;

public class MainFrame extends JFrame {
    private static MainFrame instance;

    private final AgendamentoPanel panelAgendamentos;
    private final UsuarioPanel panelUsuarios;
    private final SalaPanel panelSalas;
    private final EquipamentoPanel panelEquipamentos;
    private final RelatoriosPanel panelRelatorios;

    public MainFrame() {
        instance = this;
        
        setTitle("SisReserva - Sistema de Reserva de Salas e Laboratórios");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1024, 700);
        setLocationRelativeTo(null); // Centraliza a janela na tela

        // Tenta definir o visual (Look and Feel) nativo do Sistema Operacional
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Aviso: Não foi possível definir o Look and Feel do sistema.");
        }

        JTabbedPane tabbedPane = new JTabbedPane();

        // Inicializar os painéis
        panelAgendamentos = new AgendamentoPanel();
        panelUsuarios = new UsuarioPanel();
        panelSalas = new SalaPanel();
        panelEquipamentos = new EquipamentoPanel();
        panelRelatorios = new RelatoriosPanel();

        // Organizar abas
        tabbedPane.addTab("Reservas & Agendamentos", panelAgendamentos);
        tabbedPane.addTab("Gerenciar Usuários", panelUsuarios);
        tabbedPane.addTab("Gerenciar Salas/Labs", panelSalas);
        tabbedPane.addTab("Gerenciar Equipamentos", panelEquipamentos);
        tabbedPane.addTab("Relatórios & Banco de Dados", panelRelatorios);

        // Listener para atualizar a aba selecionada quando houver troca de aba
        tabbedPane.addChangeListener(e -> {
            int selected = tabbedPane.getSelectedIndex();
            if (selected == 0) {
                panelAgendamentos.recarregarDadosExternos();
            } else if (selected == 1) {
                panelUsuarios.recarregarDadosExternos();
            } else if (selected == 2) {
                panelSalas.recarregarDadosExternos();
            } else if (selected == 3) {
                panelEquipamentos.recarregarDadosExternos();
            } else if (selected == 4) {
                panelRelatorios.recarregarDadosExternos();
            }
        });

        add(tabbedPane);
    }

    /**
     * Sincroniza em tempo real as abas auxiliares e as comboboxes de agendamento 
     * quando um cadastro de base (Usuário, Sala ou Equipamento) é modificado.
     */
    public static void notificarAtualizacaoGeral() {
        if (instance != null) {
            instance.panelAgendamentos.recarregarDadosExternos();
            instance.panelRelatorios.recarregarDadosExternos();
        }
    }
}
