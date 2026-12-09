package jprova.janela;

import java.awt.Dimension;
import java.awt.event.KeyEvent;
import java.io.File;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

import jprova.banco.ResultadoProva;
import jprova.util.Icones;

import net.miginfocom.swing.MigLayout;

/**
 * Tela de desempenho: tempo, acertos, nota e resultado por área.
 */
public class Desempenho extends JDialog {

    private static final long serialVersionUID = 1L;

    private final ResultadoProva resultado;
    private final JTextField edtNome = MntComponents.campo(24);

    public Desempenho(ResultadoProva resultado) {
        super((java.awt.Frame) null, "Desempenho", true);
        this.resultado = resultado;
        montar();
    }

    private void montar() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(720, 560));
        setSize(780, 640);
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel raiz = new JPanel(new MigLayout("fill, insets 20, gap 14", "[grow]", "[][][grow][]"));
        raiz.add(cabecalho(), "growx, wrap");
        raiz.add(cartoesResumo(), "growx, wrap");
        raiz.add(cartaoAreas(), "grow, wrap");
        raiz.add(rodape(), "growx");
        setContentPane(raiz);

        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().setDefaultButton(null);
        setVisible(true);
    }

    private JPanel cabecalho() {
        JPanel painel = new JPanel(new MigLayout("fillx, insets 0", "[grow][]"));
        JPanel textos = new JPanel(new MigLayout("insets 0, gap 2", "[grow]", "[]"));
        textos.add(MntComponents.titulo("Desempenho"), "wrap");
        textos.add(MntComponents.legenda("Resumo do seu simulado"), "wrap");
        painel.add(textos, "growx");
        painel.add(MntComponents.destaque("Nota " + resultado.getNotaFormatada()), "aligny top, right");
        return painel;
    }

    private JPanel cartoesResumo() {
        JPanel painel = new JPanel(new MigLayout("fill, insets 0, gap 14", "[grow][grow]"));
        painel.add(cartaoTempo(), "grow");
        painel.add(cartaoQuestoes(), "grow");
        return painel;
    }

    private JPanel cartaoTempo() {
        JPanel cartao = MntComponents.cartao(new MigLayout("fill, insets 0, gap 4", "[grow]", "[]"));
        cartao.add(MntComponents.legenda("Tempo gasto"), "wrap");
        cartao.add(MntComponents.destaque(resultado.getTempoGastoFormatado()), "wrap");
        cartao.add(MntComponents.corpo("Média por questão: " + resultado.getTempoMedioFormatado()),
                "growx, wrap");
        cartao.add(MntComponents.legenda("Tempo total da prova: "
                + jprova.util.Tempo.formatar(resultado.getTempoTotal())), "growx");
        return cartao;
    }

    private JPanel cartaoQuestoes() {
        JPanel cartao = MntComponents.cartao(new MigLayout("fill, insets 0, gap 4", "[grow]", "[]"));
        cartao.add(MntComponents.legenda("Questões acertadas"), "wrap");
        cartao.add(MntComponents.destaque(resultado.getAcertos() + " de " + resultado.getTotal()), "wrap");
        cartao.add(MntComponents.corpo("Percentual: " + resultado.getPercentualAcertoFormatado() + " %"),
                "growx, wrap");
        cartao.add(MntComponents.legenda("Respondidas: " + resultado.getRespondidas()),
                "growx");
        return cartao;
    }

    private JPanel cartaoAreas() {
        JPanel cartao = MntComponents.cartao(new MigLayout("fill, insets 0, gap 8", "[grow]", "[][grow]"));
        cartao.add(MntComponents.subtitulo("Por área de conhecimento"), "growx, wrap");

        JTable tabela = new JTable(new AreasTableModel(resultado));
        MntComponents.estilizarTabela(tabela);
        tabela.setFillsViewportHeight(true);
        DefaultTableCellRenderer direita = new DefaultTableCellRenderer();
        direita.setHorizontalAlignment(SwingConstants.RIGHT);
        tabela.getColumnModel().getColumn(1).setCellRenderer(direita);
        tabela.getColumnModel().getColumn(2).setCellRenderer(direita);
        tabela.getColumnModel().getColumn(3).setCellRenderer(direita);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(320);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(70);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(60);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(70);

        JScrollPane scroll = MntComponents.rolagem(tabela);
        scroll.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        cartao.add(scroll, "grow");
        return cartao;
    }

    private JPanel rodape() {
        JPanel painel = new JPanel(new MigLayout("fillx, insets 0, gap 8", "[][grow][][]"));
        painel.add(MntComponents.corpo("Seu nome:"), "aligny center");
        painel.add(edtNome, "growx, h 36!");
        JButton salvar = MntComponents.primario("Salvar PDF", Icones.salvar(18), e -> salvar());
        // Larguras fixas com folga: sem isso o arredondamento do layout pode
        // deixar o botão estreito demais e o texto virar "Fec...".
        painel.add(salvar, "h 36!, w 140!");
        painel.add(MntComponents.secundario("Fechar", e -> dispose()), "h 36!, w 100!");
        return painel;
    }

    private void salvar() {
        String nome = edtNome.getText().strip();
        if (nome.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe seu nome para gerar o relatório.",
                    "Nome obrigatório", JOptionPane.WARNING_MESSAGE);
            edtNome.requestFocusInWindow();
            return;
        }

        File destino = new File(System.getProperty("user.dir"),
                "Desemp_" + Relatorio.iniciais(nome) + ".pdf");
        // Sem escolha de local: se já existir um arquivo com esse nome,
        // gera um nome livre para não sobrescrever resultados anteriores.
        destino = nomeLivre(destino);

        try {
            new Relatorio(resultado).salvar(destino, nome);
            JOptionPane.showMessageDialog(this,
                    "Relatório salvo em:\n" + destino.getAbsolutePath(),
                    "Relatório gerado", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao gerar o relatório:\n" + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Devolve um nome de arquivo ainda inexistente na pasta informada. */
    private static File nomeLivre(File desejado) {
        if (!desejado.exists()) {
            return desejado;
        }
        String nome = desejado.getName();
        int ponto = nome.toLowerCase(java.util.Locale.ROOT).lastIndexOf(".pdf");
        String base = ponto > 0 ? nome.substring(0, ponto) : nome;
        String extensao = ponto > 0 ? nome.substring(ponto) : ".pdf";
        for (int i = 2; ; i++) {
            File alternativa = new File(desejado.getParentFile(), base + " (" + i + ")" + extensao);
            if (!alternativa.exists()) {
                return alternativa;
            }
        }
    }

    private static final class AreasTableModel extends AbstractTableModel {

        private static final long serialVersionUID = 1L;
        private static final String[] COLUNAS = {"Área", "Acertos", "Total", "%"};
        private final transient ResultadoProva resultado;

        private AreasTableModel(ResultadoProva resultado) {
            this.resultado = resultado;
        }

        @Override
        public int getRowCount() {
            return resultado.getAreas().size();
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
            ResultadoProva.Area area = resultado.getAreas().get(linha);
            return switch (coluna) {
                case 0 -> area.nome();
                case 1 -> area.acertos();
                case 2 -> area.total();
                case 3 -> ResultadoProva.formatarPercentual(area.acertos(), area.total()) + " %";
                default -> "";
            };
        }
    }
}
