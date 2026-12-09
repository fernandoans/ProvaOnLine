package jprova.banco;

import java.awt.Dimension;
import java.awt.Font;
import java.io.File;
import java.util.prefs.Preferences;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

import jprova.janela.MntComponents;
import jprova.util.Icones;
import jprova.util.Tema;

import net.miginfocom.swing.MigLayout;

/**
 * Ferramenta para criar o banco e importar arquivos de questões.
 */
public class Importar extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final Preferences PREFERENCIAS = Preferences.userNodeForPackage(Importar.class);

    private final JLabel arquivo = MntComponents.corpo("[nenhum arquivo selecionado]");
    private final JLabel registro = MntComponents.corpo("Registros: —");
    private final JLabel status = MntComponents.legenda("Pronto para importar.");
    private final JButton btSelecionar = MntComponents.secundario("Selecionar", e -> selecionar());
    private final JButton btCriar = MntComponents.secundario("Criar banco", e -> criar());
    private final JButton btImportar = MntComponents.primario("Importar", Icones.salvar(18), e -> importar());
    private File selecionado;

    public Importar() {
        super("Importar Questões");
        javax.swing.ImageIcon logo = jprova.util.Atributo.getImage("ProvaOnLine2.png");
        if (logo != null) {
            setIconImage(logo.getImage());
        }
        montar();
    }

    private void montar() {
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(640, 330));
        setSize(760, 390);
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel raiz = new JPanel(new MigLayout("fill, insets 18, gap 12", "[grow]", "[][grow][]"));
        raiz.add(cabecalho(), "growx, wrap");
        raiz.add(cartaoArquivo(), "grow, wrap");
        raiz.add(rodape(), "growx");
        setContentPane(raiz);

        verificarRegistros();
        setVisible(true);
    }

    private JPanel cabecalho() {
        JPanel painel = new JPanel(new MigLayout("fillx, insets 0", "[grow][]"));
        JPanel textos = new JPanel(new MigLayout("insets 0, gap 2", "[grow]", "[]"));
        textos.add(MntComponents.titulo("Importar Questões"), "wrap");
        textos.add(MntComponents.legenda(
                "Selecione um CSV delimitado por « ou crie um banco novo."), "wrap");
        painel.add(textos, "growx");
        painel.add(MntComponents.somenteIcone(
                Tema.isEscuro() ? Icones.sol(18) : Icones.lua(18),
                "Alternar tema",
                e -> {
                    Tema.alternar();
                    JButton botao = (JButton) e.getSource();
                    botao.setIcon(Tema.isEscuro() ? Icones.sol(18) : Icones.lua(18));
                    botao.setToolTipText(Tema.isEscuro() ? "Usar tema claro" : "Usar tema escuro");
                    repaint();
                }), "aligny top");
        return painel;
    }

    private JPanel cartaoArquivo() {
        JPanel cartao = MntComponents.cartao(new MigLayout("fill, insets 0, gap 8", "[][grow]", "[][]"));
        cartao.add(MntComponents.corpo("Arquivo:"), "aligny center");
        arquivo.setFont(Tema.fonte(14));
        cartao.add(arquivo, "growx, wrap");

        cartao.add(MntComponents.corpo("Banco:"), "aligny center");
        registro.setFont(Tema.fonte(14, Font.BOLD));
        cartao.add(registro, "growx");
        return cartao;
    }

    private JPanel rodape() {
        JPanel painel = new JPanel(new MigLayout("fillx, insets 0, gap 8", "[][grow][][][]"));
        painel.add(status, "growx, aligny center");
        painel.add(btSelecionar, "h 36!, w 115!");
        painel.add(btCriar, "h 36!, w 125!");
        painel.add(btImportar, "h 36!, w 125!");
        painel.add(MntComponents.fantasma("Fechar", null, e -> dispose()), "h 36!, w 100!");
        return painel;
    }

    private void selecionar() {
        JFileChooser escolha = new JFileChooser();
        escolha.setDialogTitle("Selecionar arquivo de questões");
        escolha.setFileFilter(new FileNameExtensionFilter("Arquivo CSV (*.csv)", "csv"));
        String ultimo = PREFERENCIAS.get("ultimoDiretorio", "");
        if (!ultimo.isEmpty()) {
            File pasta = new File(ultimo);
            if (pasta.isDirectory()) {
                escolha.setCurrentDirectory(pasta);
            }
        }
        if (escolha.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        selecionado = escolha.getSelectedFile();
        arquivo.setText(selecionado.getAbsolutePath());
        arquivo.setToolTipText(selecionado.getAbsolutePath());
        PREFERENCIAS.put("ultimoDiretorio", selecionado.getParent());
        status.setText("Arquivo selecionado. Clique em Importar.");
    }

    private void criar() {
        if (new TratarArquivo().criarDatabase()) {
            status.setText("Banco criado (ou já existente).");
            JOptionPane.showMessageDialog(this, "Banco de dados pronto para uso.",
                    "Banco de dados", JOptionPane.INFORMATION_MESSAGE);
            verificarRegistros();
        } else {
            status.setText("Não foi possível criar o banco.");
        }
    }

    private void importar() {
        if (selecionado == null || !selecionado.isFile()) {
            JOptionPane.showMessageDialog(this, "Selecione um arquivo CSV antes de importar.",
                    "Nenhum arquivo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (JOptionPane.showConfirmDialog(this,
                "Importar as questões de:\n" + selecionado.getName() + "?",
                "Confirmar importação", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }

        setBotoes(false);
        status.setText("Importando questões...");
        final File origem = selecionado;
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() {
                return new TratarArquivo().importarDados(origem.getAbsolutePath());
            }

            @Override
            protected void done() {
                try {
                    int linhas = get();
                    status.setText("Importação concluída.");
                    JOptionPane.showMessageDialog(Importar.this,
                            "Foram importadas " + linhas + " linha(s).",
                            "Importação concluída", JOptionPane.INFORMATION_MESSAGE);
                    verificarRegistros();
                } catch (Exception ex) {
                    status.setText("Falha na importação.");
                    JOptionPane.showMessageDialog(Importar.this,
                            "Erro ao importar:\n" + ex.getMessage(),
                            "Erro", JOptionPane.ERROR_MESSAGE);
                } finally {
                    setBotoes(true);
                }
            }
        }.execute();
    }

    private void setBotoes(boolean habilitados) {
        btSelecionar.setEnabled(habilitados);
        btCriar.setEnabled(habilitados);
        btImportar.setEnabled(habilitados);
    }

    private void verificarRegistros() {
        registro.setText("Registros: " + new TratarArquivo().totalRegistro());
    }

    public static void main(String[] args) {
        Tema.iniciar();
        SwingUtilities.invokeLater(Importar::new);
    }
}
