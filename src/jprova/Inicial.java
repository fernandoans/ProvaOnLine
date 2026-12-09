package jprova;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import jprova.banco.Questao;
import jprova.banco.ResultadoProva;
import jprova.banco.TratarArquivo;
import jprova.janela.Desempenho;
import jprova.janela.MntComponents;
import jprova.janela.Resumo;
import jprova.janela.SobreSistema;
import jprova.util.Atributo;
import jprova.util.Icones;
import jprova.util.Tema;
import jprova.util.Tempo;
import jprova.util.VerProcs;

import net.miginfocom.swing.MigLayout;

/**
 * Tela principal do simulado.
 *
 * <p>A interface usa layouts responsivos (MigLayout) e um
 * {@link javax.swing.Timer} para o relógio, mantendo toda a atualização da
 * interface na EDT.</p>
 *
 * @author Fernando Anselmo © Jun - 2011
 */
public class Inicial extends JFrame implements Runnable {

    private static final long serialVersionUID = 1L;

    private static final String CARD_OBJETIVA = "objetiva";
    private static final String CARD_SUBJETIVA = "subjetiva";
    private static final String CARD_BINARIA = "binaria";

    private final Tempo tempo;
    private final List<Questao> questoes;
    private final int qstTotal;
    private final VerProcs fraude;

    private int qstAtual = 1;
    private boolean finalizado;
    private boolean carregando;
    private Timer timer;

    private JLabel labQuestao;
    private JLabel labTempo;
    private JLabel labProcs;
    private JTextField edtIrQuestao;
    private JCheckBox chkMarcar;
    private JButton butTema;

    private JTextArea txaPerg;
    private JPanel pnRespostas;
    private CardLayout cardsRespostas;

    private JTextArea txaObjA;
    private JTextArea txaObjB;
    private JTextArea txaObjC;
    private JTextArea txaObjD;
    private ButtonGroup opcoesObj;
    private JRadioButton radObjA;
    private JRadioButton radObjB;
    private JRadioButton radObjC;
    private JRadioButton radObjD;
    private JRadioButton radObjE;
    private JRadioButton radObjF;

    private JTextArea txaSubjetiva;

    private ButtonGroup opcoesBin;
    private JRadioButton radBinA;
    private JRadioButton radBinB;

    public Inicial() {
        super(Atributo.titulo + " - " + Atributo.CFVERSAO);
        javax.swing.ImageIcon logo = Atributo.getImage("ProvaOnLine2.png");
        if (logo != null) {
            setIconImage(logo.getImage());
        }
        tempo = new Tempo(Atributo.tempo);
        questoes = new TratarArquivo().obterDados(
                Atributo.totQuestaoO, Atributo.totQuestaoS, Atributo.totQuestaoB);
        qstTotal = questoes.size();
        fraude = Atributo.veFraude ? new VerProcs() : null;
        montar();
    }

    public final void montar() {
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setSize(1180, 680);
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel raiz = new JPanel(new MigLayout("fill, insets 14 18 12 18, gap 10", "[grow]", "[][grow][]"));
        raiz.add(cabecalho(), "growx, wrap");
        raiz.add(corpo(), "grow, wrap");
        raiz.add(rodape(), "growx");
        setContentPane(raiz);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                finalizar();
            }
        });
        atalhosDeTeclado();
        controlarExplorer(false);

        if (fraude != null) {
            fraude.iniciarContagem();
            labProcs.setText(fraude.obterValor());
        }

        mostrarQuestao();
        timer = new Timer(1000, e -> tique());
        timer.start();
        atualizarTempo();

        setVisible(true);
    }

    // ------------------------------------------------------------- cabeçalho

    private JPanel cabecalho() {
        JPanel painel = new JPanel(new BorderLayout(12, 8));

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        nav.add(MntComponents.secundario("Anterior", Icones.seta(true, 16), e -> antQuestao()));
        nav.add(MntComponents.secundario("Próximo", Icones.seta(false, 16), e -> prxQuestao()));
        nav.add(espaco(4));
        nav.add(MntComponents.corpo("Ir para:"));
        edtIrQuestao = MntComponents.campo(5);
        edtIrQuestao.setToolTipText("Número da questão (Enter para ir)");
        edtIrQuestao.addActionListener(e -> pularQuestao());
        nav.add(edtIrQuestao);
        chkMarcar = MntComponents.check("Marcar para revisão", e -> marcarQuestao());
        nav.add(chkMarcar);
        painel.add(nav, BorderLayout.CENTER);

        JPanel info = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        labTempo = MntComponents.corpo("");
        labTempo.setFont(Tema.fonte(15, Font.BOLD));
        labTempo.setIcon(Icones.relogio(16));
        labTempo.setIconTextGap(6);
        info.add(labTempo);

        butTema = MntComponents.somenteIcone(
                Tema.isEscuro() ? Icones.sol(18) : Icones.lua(18),
                Tema.isEscuro() ? "Usar tema claro" : "Usar tema escuro",
                e -> alternarTema());
        info.add(butTema);
        info.add(MntComponents.secundario("Resumo", e -> mostrarResumo()));
        painel.add(info, BorderLayout.EAST);

        return painel;
    }

    // ----------------------------------------------------------------- corpo

    private JPanel corpo() {
        JPanel painel = new JPanel(new MigLayout("fill, insets 0, gap 12", "[grow]", "[grow 35][grow 65]"));
        painel.add(cartaoPergunta(), "grow, wrap");
        painel.add(cartaoRespostas(), "grow");
        return painel;
    }

    private JPanel cartaoPergunta() {
        JPanel cartao = MntComponents.cartao(new MigLayout("fill, insets 0, gap 6", "[grow]", "[][grow]"));
        labQuestao = MntComponents.subtitulo("Questão 001 de 000");
        cartao.add(labQuestao, "growx, wrap");
        txaPerg = MntComponents.areaTexto(false);
        txaPerg.setFont(Tema.fonte(16));
        cartao.add(MntComponents.rolagem(txaPerg), "grow");
        return cartao;
    }

    private JPanel cartaoRespostas() {
        JPanel cartao = MntComponents.cartao(new MigLayout("fill, insets 0, gap 6", "[grow]", "[][grow]"));
        cartao.add(MntComponents.subtitulo("Sua resposta"), "growx, wrap");
        cardsRespostas = new CardLayout();
        pnRespostas = new JPanel(cardsRespostas);
        pnRespostas.setOpaque(false);
        pnRespostas.add(montarObjetivas(), CARD_OBJETIVA);
        pnRespostas.add(montarSubjetivas(), CARD_SUBJETIVA);
        pnRespostas.add(montarBinarias(), CARD_BINARIA);
        cartao.add(pnRespostas, "grow");
        return cartao;
    }

    private JPanel montarObjetivas() {
        JPanel painel = new JPanel(new MigLayout("fill, insets 0, gap 4",
                "[][grow]", "[grow][grow][grow][grow][grow][grow]"));
        painel.setOpaque(false);

        opcoesObj = new ButtonGroup();
        txaObjA = opcaoArea();
        radObjA = opcaoRadio("A", "A", txaObjA, painel);
        txaObjB = opcaoArea();
        radObjB = opcaoRadio("B", "B", txaObjB, painel);
        txaObjC = opcaoArea();
        radObjC = opcaoRadio("C", "C", txaObjC, painel);
        txaObjD = opcaoArea();
        radObjD = opcaoRadio("D", "D", txaObjD, painel);

        radObjE = MntComponents.radio(Atributo.OPCAO_E, e -> marcarOpcao("E"));
        radObjE.setFont(Tema.fonte(15, Font.BOLD));
        opcoesObj.add(radObjE);
        painel.add(radObjE, "span 2, growx, wrap");

        radObjF = MntComponents.radio(Atributo.OPCAO_F, e -> marcarOpcao("F"));
        radObjF.setFont(Tema.fonte(15, Font.BOLD));
        opcoesObj.add(radObjF);
        painel.add(radObjF, "span 2, growx");
        return painel;
    }

    private JTextArea opcaoArea() {
        JTextArea area = MntComponents.areaTexto(false);
        area.setFont(Tema.fonte(15));
        return area;
    }

    private JRadioButton opcaoRadio(String texto, String opcao, JTextArea area, JPanel painel) {
        JRadioButton radio = MntComponents.radio(texto, e -> marcarOpcao(opcao));
        radio.setFont(Tema.fonte(15, Font.BOLD));
        opcoesObj.add(radio);
        painel.add(radio, "aligny top");
        painel.add(MntComponents.rolagem(area), "grow, wrap");
        return radio;
    }

    private JPanel montarSubjetivas() {
        JPanel painel = new JPanel(new MigLayout("fill, insets 0, gap 6", "[grow]", "[][grow]"));
        painel.setOpaque(false);
        painel.add(MntComponents.corpo("Digite sua resposta:"), "growx, wrap");
        txaSubjetiva = MntComponents.areaTexto(true);
        txaSubjetiva.setFont(Tema.fonte(15));
        txaSubjetiva.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                marcarSubjetiva();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                marcarSubjetiva();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                marcarSubjetiva();
            }
        });
        painel.add(MntComponents.rolagem(txaSubjetiva), "grow");
        return painel;
    }

    private JPanel montarBinarias() {
        JPanel painel = new JPanel(new MigLayout("fill, insets 0, gap 10", "[grow]", "[][grow][grow]"));
        painel.setOpaque(false);
        painel.add(MntComponents.corpo("Escolha uma opção:"), "growx, wrap");

        opcoesBin = new ButtonGroup();
        radBinA = MntComponents.radio(Atributo.OPCAO_VERDADEIRO, e -> marcarOpcao("A"));
        radBinB = MntComponents.radio(Atributo.OPCAO_FALSO, e -> marcarOpcao("B"));
        for (JRadioButton radio : new JRadioButton[]{radBinA, radBinB}) {
            radio.setFont(Tema.fonte(18, Font.BOLD));
            opcoesBin.add(radio);
            painel.add(radio, "growx, h 46!, wrap");
        }
        return painel;
    }

    // ---------------------------------------------------------------- rodapé

    private JPanel rodape() {
        JPanel painel = new JPanel(new MigLayout("fillx, insets 0", "[][grow][]"));
        labProcs = MntComponents.legenda("");
        labProcs.setVisible(Atributo.veFraude);
        painel.add(labProcs, "aligny center");

        JLabel copyright = MntComponents.legenda(Atributo.COPYRIGHT);
        copyright.setHorizontalAlignment(SwingConstants.CENTER);
        painel.add(copyright, "growx");

        JButton finalizar = MntComponents.primario("Finalizar", e -> finalizar());
        painel.add(finalizar, "h 38!, w 130!");
        return painel;
    }

    // -------------------------------------------------------------- navegação

    private void antQuestao() {
        if (qstAtual > 1) {
            qstAtual--;
            mostrarQuestao();
        }
    }

    private void prxQuestao() {
        if (qstAtual < qstTotal) {
            qstAtual++;
            mostrarQuestao();
        }
    }

    private void pularQuestao() {
        String texto = edtIrQuestao.getText().trim();
        try {
            irParaQuestao(Integer.parseInt(texto));
        } catch (NumberFormatException ex) {
            aviso("Informe um número de questão válido.");
            edtIrQuestao.requestFocusInWindow();
        }
    }

    private void irParaQuestao(int numero) {
        if (numero < 1 || numero > qstTotal) {
            aviso("O número deve estar entre 1 e " + qstTotal + ".");
            return;
        }
        qstAtual = numero;
        edtIrQuestao.setText("");
        mostrarQuestao();
    }

    private void mostrarQuestao() {
        if (questoes.isEmpty()) {
            labQuestao.setText("Nenhuma questão encontrada");
            return;
        }
        carregando = true;
        try {
            Questao qst = questoes.get(qstAtual - 1);
            chkMarcar.setSelected(qst.isMarcar());
            labQuestao.setText("Questão " + Atributo.colocaZero(qstAtual, 3)
                    + " de " + Atributo.colocaZero(qstTotal, 3));
            txaPerg.setText(qst.getPergunta());
            txaPerg.setCaretPosition(0);

            if (qst.getTipo() == 'O') {
                cardsRespostas.show(pnRespostas, CARD_OBJETIVA);
                txaObjA.setText(qst.getOpcaoA());
                txaObjB.setText(qst.getOpcaoB());
                txaObjC.setText(qst.getOpcaoC());
                txaObjD.setText(qst.getOpcaoD());
                selecionarOpcao(opcoesObj, qst.getOpcaoEscolhida(),
                        radObjA, radObjB, radObjC, radObjD, radObjE, radObjF);
            } else if (qst.getTipo() == 'B') {
                cardsRespostas.show(pnRespostas, CARD_BINARIA);
                selecionarOpcao(opcoesBin, qst.getOpcaoEscolhida(), radBinA, radBinB);
            } else {
                cardsRespostas.show(pnRespostas, CARD_SUBJETIVA);
                txaSubjetiva.setText(qst.getOpcaoEscolhida());
                txaSubjetiva.setCaretPosition(0);
            }
        } finally {
            carregando = false;
        }
    }

    private void selecionarOpcao(ButtonGroup grupo, String escolhida, JRadioButton... radios) {
        grupo.clearSelection();
        if (escolhida == null || escolhida.isEmpty()) {
            return;
        }
        for (JRadioButton radio : radios) {
            if (radio.getText().startsWith(escolhida)) {
                radio.setSelected(true);
                return;
            }
        }
        // Opções E/F têm texto descritivo; identifica pelo índice das letras.
        int indice = escolhida.charAt(0) - 'A';
        if (indice >= 0 && indice < radios.length) {
            radios[indice].setSelected(true);
        }
    }

    // -------------------------------------------------------------- respostas

    private void marcarOpcao(String opcao) {
        if (carregando || questoes.isEmpty()) {
            return;
        }
        questoes.get(qstAtual - 1).setOpcaoEscolhida(opcao);
    }

    private void marcarSubjetiva() {
        if (carregando || questoes.isEmpty()) {
            return;
        }
        questoes.get(qstAtual - 1).setOpcaoEscolhida(txaSubjetiva.getText());
    }

    private void marcarQuestao() {
        if (carregando || questoes.isEmpty()) {
            return;
        }
        questoes.get(qstAtual - 1).setMarcar(chkMarcar.isSelected());
    }

    // ------------------------------------------------------------- temporizador

    private void tique() {
        tempo.reduz();
        atualizarTempo();

        if (fraude != null && tempo.getGastos() % 5 == 0) {
            fraude.procsAtuais();
            labProcs.setText(fraude.obterValor());
            if (fraude.isDiferente()) {
                timer.stop();
                JOptionPane.showMessageDialog(this, "Processo MODIFICADO. A prova foi finalizada!",
                        "Atenção", JOptionPane.WARNING_MESSAGE);
                JOptionPane.showMessageDialog(this, "Seu resultado é ZERO!",
                        "Atenção", JOptionPane.WARNING_MESSAGE);
                // Anula as respostas para que o resultado seja realmente zero.
                for (Questao questao : questoes) {
                    questao.setOpcaoEscolhida("");
                }
                finalizado = true;
                encerrar();
                return;
            }
        }

        if (!tempo.isMaiorZero()) {
            timer.stop();
            JOptionPane.showMessageDialog(this, "Tempo terminado. O simulado será finalizado!");
            finalizado = true;
            encerrar();
        }
    }

    private void atualizarTempo() {
        labTempo.setText("Tempo restante: " + tempo.transHora());
    }

    // --------------------------------------------------------------- resumo

    private void mostrarResumo() {
        Resumo resumo = new Resumo(questoes, tempo);
        if (resumo.isFinalizar()) {
            finalizar();
            return;
        }
        int alvo = resumo.getQstAtual();
        if (alvo > 0) {
            qstAtual = alvo;
            mostrarQuestao();
        }
    }

    // ------------------------------------------------------------ encerramento

    private void finalizar() {
        if (finalizado) {
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Confirma o término do simulado?",
                "Finalizar?", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        finalizado = true;
        if (timer != null) {
            timer.stop();
        }
        encerrar();
    }

    private void encerrar() {
        if (timer != null) {
            timer.stop();
        }
        controlarExplorer(true);
        ResultadoProva resultado = ResultadoProva.calcular(
                questoes, tempo.getTotalSegundos(), tempo.getIntHora());
        dispose();
        new Desempenho(resultado);
        System.exit(0);
    }

    // ---------------------------------------------------------------- diversos

    private void alternarTema() {
        Tema.alternar();
        butTema.setIcon(Tema.isEscuro() ? Icones.sol(18) : Icones.lua(18));
        butTema.setToolTipText(Tema.isEscuro() ? "Usar tema claro" : "Usar tema escuro");
        butTema.repaint();
    }

    private void aviso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private void atalhosDeTeclado() {
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, KeyEvent.ALT_DOWN_MASK), e -> antQuestao());
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, KeyEvent.ALT_DOWN_MASK), e -> prxQuestao());
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_R, KeyEvent.CTRL_DOWN_MASK), e -> mostrarResumo());
    }

    private void bind(KeyStroke tecla, java.awt.event.ActionListener acao) {
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(tecla, tecla.toString());
        getRootPane().getActionMap().put(tecla.toString(), new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                acao.actionPerformed(e);
            }
        });
    }

    private JLabel espaco(int largura) {
        JLabel label = new JLabel();
        label.setPreferredSize(new Dimension(largura, 1));
        return label;
    }

    private void controlarExplorer(boolean abrir) {
        if (VerProcs.SO != 0) {
            return;
        }
        try {
            if (abrir) {
                new ProcessBuilder("explorer.exe").start();
            } else {
                String windir = System.getenv("windir");
                new ProcessBuilder(windir + "\\system32\\taskkill", "/f", "/im", "explorer.exe").start();
            }
        } catch (Exception ignored) {
            // Modo quiosque indisponível.
        }
    }

    @Override
    public void run() {
        // Mantido por compatibilidade: o relógio agora usa javax.swing.Timer.
        SwingUtilities.invokeLater(this::atualizarTempo);
    }

    public static void main(String[] args) {
        Tema.iniciar();
        Atributo.carAtributo();
        SwingUtilities.invokeLater(() -> {
            new SobreSistema();
            new Inicial();
        });
    }
}
