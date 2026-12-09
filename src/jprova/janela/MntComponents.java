package jprova.janela;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.table.DefaultTableCellRenderer;

import com.formdev.flatlaf.FlatClientProperties;

import jprova.util.Tema;

/**
 * Fábrica de componentes com o visual do sistema.
 *
 * <p>Concentra tipografia, espaçamento, botões e cartões para que as telas não
 * repitam cores, fontes e tamanhos fixos.</p>
 */
public final class MntComponents {

    private MntComponents() {
    }

    // ------------------------------------------------------------------ texto

    public static JLabel titulo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(Tema.fonte(22, java.awt.Font.BOLD));
        return label;
    }

    public static JLabel subtitulo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(Tema.fonte(15, java.awt.Font.BOLD));
        return label;
    }

    public static JLabel corpo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(Tema.fonte(14));
        return label;
    }

    public static JLabel legenda(String texto) {
        JLabel label = new RotuloDinamico(texto, false);
        label.setFont(Tema.fonte(12));
        return label;
    }

    public static JLabel destaque(String texto) {
        JLabel label = new RotuloDinamico(texto, true);
        label.setFont(Tema.fonte(20, java.awt.Font.BOLD));
        return label;
    }

    // ------------------------------------------------------------- entrada

    public static JTextField campo(int colunas) {
        JTextField campo = new JTextField(colunas);
        campo.setFont(Tema.fonte(14));
        return campo;
    }

    public static JTextArea areaTexto(boolean editavel) {
        JTextArea area = new JTextArea();
        area.setFont(Tema.fonte(15));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(editavel);
        area.setOpaque(false);
        area.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        area.setCaretPosition(0);
        return area;
    }

    public static JScrollPane rolagem(Component view) {
        JScrollPane scroll = new JScrollPane(view);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        return scroll;
    }

    // -------------------------------------------------------------- botões

    public static JButton primario(String texto, ActionListener acao) {
        return primario(texto, null, acao);
    }

    public static JButton primario(String texto, Icon icone, ActionListener acao) {
        JButton botao = base(texto, icone, acao);
        Color destaque = Tema.destaque();
        botao.putClientProperty(FlatClientProperties.STYLE,
                "arc: 12; borderWidth: 0; focusWidth: 0; innerFocusWidth: 0;"
                + " background: " + hex(destaque) + ";"
                + " foreground: #ffffff;"
                + " hoverBackground: " + hex(destaque.darker()) + ";"
                + " pressedBackground: " + hex(destaque.darker().darker()) + ";"
                + " focusedBackground: " + hex(destaque) + ";");
        botao.setForeground(Color.WHITE);
        return botao;
    }

    public static JButton secundario(String texto, ActionListener acao) {
        return secundario(texto, null, acao);
    }

    public static JButton secundario(String texto, Icon icone, ActionListener acao) {
        JButton botao = base(texto, icone, acao);
        botao.putClientProperty(FlatClientProperties.STYLE, "arc: 12;");
        return botao;
    }

    public static JButton fantasma(String texto, Icon icone, ActionListener acao) {
        JButton botao = base(texto, icone, acao);
        botao.putClientProperty(FlatClientProperties.BUTTON_TYPE,
                FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        botao.setForeground(Tema.textoSecundario());
        return botao;
    }

    public static JButton somenteIcone(Icon icone, String dica, ActionListener acao) {
        JButton botao = new JButton(icone);
        botao.setToolTipText(dica);
        botao.addActionListener(acao);
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botao.setFocusable(false);
        botao.putClientProperty(FlatClientProperties.BUTTON_TYPE,
                FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        return botao;
    }

    private static JButton base(String texto, Icon icone, ActionListener acao) {
        JButton botao = new JButton(texto, icone);
        botao.addActionListener(acao);
        botao.setFont(Tema.fonte(14, java.awt.Font.BOLD));
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botao.setFocusPainted(false);
        return botao;
    }

    // ------------------------------------------------------------ seletores

    public static JRadioButton radio(String texto, ActionListener acao) {
        JRadioButton radio = new JRadioButton(texto);
        radio.setFont(Tema.fonte(15));
        radio.setOpaque(false);
        radio.setFocusPainted(false);
        radio.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (acao != null) {
            radio.addActionListener(acao);
        }
        return radio;
    }

    public static JCheckBox check(String texto, ActionListener acao) {
        JCheckBox check = new JCheckBox(texto);
        check.setFont(Tema.fonte(14));
        check.setOpaque(false);
        check.setFocusPainted(false);
        check.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (acao != null) {
            check.addActionListener(acao);
        }
        return check;
    }

    // -------------------------------------------------------------- cartões

    /** Painel com fundo arredondado e borda sutil, que acompanha o tema. */
    public static JPanel cartao(LayoutManager layout) {
        return new Cartao(layout);
    }

    public static void estilizarTabela(JTable tabela) {
        tabela.setFont(Tema.fonte(14));
        tabela.setRowHeight(30);
        tabela.setShowVerticalLines(false);
        tabela.setFillsViewportHeight(true);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setDefaultEditor(Object.class, null);
        tabela.getTableHeader().setFont(Tema.fonte(13, java.awt.Font.BOLD));
        tabela.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        tabela.setDefaultRenderer(Object.class, renderer);
    }

    private static String hex(Color cor) {
        return String.format("#%06x", cor.getRGB() & 0xFFFFFF);
    }

    /** Rótulo que reavalia a cor a cada pintura, acompanhando o tema. */
    private static final class RotuloDinamico extends JLabel {

        private static final long serialVersionUID = 1L;
        private final boolean destaque;

        private RotuloDinamico(String texto, boolean destaque) {
            super(texto);
            this.destaque = destaque;
        }

        @Override
        protected void paintComponent(Graphics g) {
            setForeground(destaque ? Tema.destaque() : Tema.textoSecundario());
            super.paintComponent(g);
        }
    }

    /** Cartão que desenha o próprio fundo; lê as cores a cada pintura. */
    public static final class Cartao extends JPanel {

        private static final long serialVersionUID = 1L;

        private Cartao(LayoutManager layout) {
            super(layout);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int largura = getWidth() - 1;
                int altura = getHeight() - 1;
                g2.setColor(Tema.fundoCartao());
                g2.fillRoundRect(0, 0, largura, altura, 18, 18);
                g2.setColor(Tema.bordaCartao());
                g2.drawRoundRect(0, 0, largura, altura, 18, 18);
            } finally {
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
