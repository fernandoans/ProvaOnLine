package jprova.janela;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

import jprova.banco.Questao;
import jprova.util.Atributo;
import jprova.util.Tempo;

import net.miginfocom.swing.MigLayout;

/**
 * Janela com a lista de questões, respostas marcadas e tempo restante.
 */
public class Resumo extends JDialog {

    private static final long serialVersionUID = 1L;

    private final List<Questao> questoes;
    private final Tempo tempo;
    private final JLabel labTempo = MntComponents.corpo("");
    private final Timer timer;

    private boolean finalizar;
    private int qstAtual = -1;

    public Resumo(List<Questao> questoes, Tempo tempo) {
        super((java.awt.Frame) null, "Resumo da prova", true);
        this.questoes = questoes;
        this.tempo = tempo;
        this.timer = new Timer(1000, e -> atualizarTempo());
        montar();
    }

    private void montar() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(760, 480));
        setSize(900, 580);
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel raiz = new JPanel(new MigLayout("fill, insets 18, gap 12", "[grow]", "[][grow][]"));
        raiz.add(cabecalho(), "growx, wrap");
        raiz.add(cartaoTabela(), "grow, wrap");
        raiz.add(rodape(), "growx");
        setContentPane(raiz);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                aoFechar();
            }
        });
        getRootPane().registerKeyboardAction(e -> aoFechar(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        atualizarTempo();
        timer.start();
        setVisible(true);
    }

    private JPanel cabecalho() {
        JPanel painel = new JPanel(new MigLayout("fillx, insets 0", "[grow][]"));
        JPanel textos = new JPanel(new MigLayout("insets 0, gap 2", "[grow]", "[]"));
        textos.add(MntComponents.titulo("Resumo da prova"), "wrap");
        textos.add(MntComponents.legenda("Selecione uma questão para voltar diretamente a ela."), "wrap");
        painel.add(textos, "growx");
        labTempo.setFont(jprova.util.Tema.fonte(15, java.awt.Font.BOLD));
        painel.add(labTempo, "aligny center, right");
        return painel;
    }

    private JPanel cartaoTabela() {
        JPanel cartao = MntComponents.cartao(new MigLayout("fill, insets 0, gap 0", "[grow]", "[grow]"));
        JTable tabela = new JTable(new ResumoTableModel(questoes));
        MntComponents.estilizarTabela(tabela);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);

        DefaultTableCellRenderer centralizado = new DefaultTableCellRenderer();
        centralizado.setHorizontalAlignment(SwingConstants.CENTER);
        tabela.getColumnModel().getColumn(0).setCellRenderer(centralizado);
        tabela.getColumnModel().getColumn(3).setCellRenderer(centralizado);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(55);
        tabela.getColumnModel().getColumn(0).setMaxWidth(70);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(440);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(180);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(90);

        tabela.getColumnModel().getColumn(1).setCellRenderer(new TooltipRenderer());
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabela.getSelectedRow() >= 0) {
                    qstAtual = tabela.getSelectedRow() + 1;
                    aoFechar();
                }
            }
        });

        JScrollPane scroll = MntComponents.rolagem(tabela);
        cartao.add(scroll, "grow");
        return cartao;
    }

    private JPanel rodape() {
        JPanel painel = new JPanel(new MigLayout("fillx, insets 0, gap 8", "[grow][][]"));
        painel.add(MntComponents.legenda("Duplo clique também abre a questão."), "aligny center");
        painel.add(MntComponents.secundario("Voltar", e -> aoFechar()), "h 36!, w 100!");
        JButton finalizar = MntComponents.primario("Finalizar", e -> {
            this.finalizar = true;
            aoFechar();
        });
        painel.add(finalizar, "h 36!, w 110!");
        return painel;
    }

    private void atualizarTempo() {
        labTempo.setText("Tempo restante: " + tempo.transHora());
    }

    public int getQstAtual() {
        return qstAtual;
    }

    public boolean isFinalizar() {
        return finalizar;
    }

    private void aoFechar() {
        timer.stop();
        dispose();
    }

    private static final class ResumoTableModel extends AbstractTableModel {

        private static final long serialVersionUID = 1L;
        private static final String[] COLUNAS = {"Nº", "Pergunta", "Sua resposta", "Revisão"};
        private final transient List<Questao> questoes;

        private ResumoTableModel(List<Questao> questoes) {
            this.questoes = questoes;
        }

        @Override
        public int getRowCount() {
            return questoes.size();
        }

        @Override
        public int getColumnCount() {
            return COLUNAS.length;
        }

        @Override
        public String getColumnName(int coluna) {
            return COLUNAS[coluna];
        }

        @Override
        public Object getValueAt(int linha, int coluna) {
            Questao questao = questoes.get(linha);
            return switch (coluna) {
                case 0 -> Atributo.colocaZero(questao.getNumQuestao(), 3);
                case 1 -> resumir(questao.getPergunta());
                case 2 -> {
                    String resposta = questao.getOpcaoEscolhidaDescricao();
                    yield resposta.isEmpty() ? "—" : resumir(resposta);
                }
                case 3 -> questao.isMarcar() ? "Sim" : "Não";
                default -> "";
            };
        }

        private static String resumir(String texto) {
            return texto == null ? "" : texto.replace('\n', ' ').replace('\r', ' ').strip();
        }
    }

    private static final class TooltipRenderer extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionado,
                boolean foco, int linha, int coluna) {
            Component componente = super.getTableCellRendererComponent(tabela, valor, selecionado, foco, linha, coluna);
            setToolTipText(valor == null ? null : valor.toString());
            return componente;
        }
    }
}
