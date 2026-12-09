package jprova.util;

import java.awt.Image;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

import javax.swing.ImageIcon;

/**
 * Versão atual, configuração da prova (opcao.sim) e métodos gerais.
 *
 * @author Fernando Anselmo
 */
public final class Atributo {

    public static final String COPYRIGHT = "2026 © Fernando Anselmo";
    public static final String CFVERSAO = "Versão 2.8";
    public static final String OPCAO_E = "Todas as questões acima.";
    public static final String OPCAO_F = "Nenhuma das questões acima.";
    public static final String OPCAO_VERDADEIRO = "Verdadeiro";
    public static final String OPCAO_FALSO = "Falso";

    /** Título da prova. */
    public static String titulo = "Prova OnLine";
    /** Tempo total da prova, em segundos. */
    public static int tempo = 14400;
    /** Quantidade de questões objetivas. */
    public static int totQuestaoO = -1;
    /** Quantidade de questões subjetivas. */
    public static int totQuestaoS = -1;
    /** Quantidade de questões binárias. */
    public static int totQuestaoB = -1;
    /** Semestre máximo das questões (ex.: 2 abrange também o 1). */
    public static int semestre = -1;
    /** Valor da nota das objetivas. */
    public static int notaObj = 0;
    /** Valor da nota das subjetivas. */
    public static int notaSub = 0;
    /** Valor da nota das binárias. */
    public static int notaBin = 0;
    /** Verifica processos antes/depois quando maior que zero. */
    public static boolean veFraude = false;
    /** Áreas de conhecimento da prova. */
    public static final List<String> ac = new ArrayList<>();
    /** Área escolhida (vazio = todas). */
    public static String areaEsc = "";

    private static final String ARQ_OPCAO = "opcao.sim";

    private Atributo() {
    }

    /** Lê opcao.sim da pasta atual; se não existir, usa a cópia do classpath. */
    public static void carAtributo() {
        titulo = "Prova OnLine";
        tempo = 14400;
        totQuestaoO = -1;
        totQuestaoS = -1;
        totQuestaoB = -1;
        semestre = -1;
        notaObj = 0;
        notaSub = 0;
        notaBin = 0;
        veFraude = false;
        areaEsc = "";
        ac.clear();

        for (String linha : abreArquivo()) {
            if (linha == null) {
                continue;
            }
            linha = linha.replace("\uFEFF", "").strip();
            if (linha.isEmpty() || linha.startsWith("%") || linha.startsWith("#")) {
                continue;
            }
            int igual = linha.indexOf('=');
            if (igual <= 0) {
                continue;
            }
            String chave = linha.substring(0, igual).trim();
            String valor = linha.substring(igual + 1).trim();
            try {
                switch (chave) {
                    case "TITULO" -> titulo = valor.isEmpty() ? titulo : valor;
                    case "TEMPO" -> tempo = multiplicar(valor);
                    case "TOTAL_QUESTAO_O" -> totQuestaoO = Integer.parseInt(valor);
                    case "TOTAL_QUESTAO_S" -> totQuestaoS = Integer.parseInt(valor);
                    case "TOTAL_QUESTAO_B" -> totQuestaoB = Integer.parseInt(valor);
                    case "AREA_ESCOLHIDA" -> areaEsc = valor;
                    case "AC" -> {
                        ac.clear();
                        StringTokenizer tok = new StringTokenizer(valor, ";");
                        while (tok.hasMoreTokens()) {
                            String area = tok.nextToken().trim();
                            if (!area.isEmpty()) {
                                ac.add(area);
                            }
                        }
                    }
                    case "SEMESTRE" -> semestre = Integer.parseInt(valor);
                    case "NOTA_OBJ" -> notaObj = Integer.parseInt(valor);
                    case "NOTA_SUB" -> notaSub = Integer.parseInt(valor);
                    case "NOTA_BIN" -> notaBin = Integer.parseInt(valor);
                    case "VE_FRAUDE" -> veFraude = Integer.parseInt(valor) > 0;
                    default -> {
                        // Chave desconhecida: ignorada para permitir arquivos mais novos.
                    }
                }
            } catch (NumberFormatException ex) {
                System.err.println("Valor inválido em opcao.sim: " + chave + "=" + valor);
            }
        }
    }

    /** Aceita o formato 1*60*60 (multiplicação de fatores). */
    private static int multiplicar(String valor) {
        int total = 1;
        StringTokenizer tok = new StringTokenizer(valor, "*");
        boolean encontrou = false;
        while (tok.hasMoreTokens()) {
            total *= Integer.parseInt(tok.nextToken().trim());
            encontrou = true;
        }
        return encontrou ? total : 14400;
    }

    /**
     * Devolve a imagem solicitada, ou {@code null} se não existir.
     *
     * @param s nome da imagem (ex.: "ProvaOnLine2.png")
     */
    public static ImageIcon getImage(String s) {
        URL url = getResource("jprova/imagens/" + s);
        return url != null ? new ImageIcon(url) : null;
    }

    /** Devolve a imagem ajustada para caber em uma caixa, mantendo a proporção. */
    public static ImageIcon getImagemEscalada(String nome, int larguraMaxima, int alturaMaxima) {
        ImageIcon original = getImage(nome);
        if (original == null) {
            return null;
        }
        int largura = original.getIconWidth();
        int altura = original.getIconHeight();
        if (largura <= 0 || altura <= 0) {
            return original;
        }
        double escala = Math.min((double) larguraMaxima / largura, (double) alturaMaxima / altura);
        int nova = Math.max(1, (int) Math.round(largura * escala));
        int nova2 = Math.max(1, (int) Math.round(altura * escala));
        Image imagem = original.getImage().getScaledInstance(nova, nova2, Image.SCALE_SMOOTH);
        return new ImageIcon(imagem);
    }

    public static URL getResource(String s) {
        URL url = Atributo.class.getResource("/" + s);
        return url != null ? url : ClassLoader.getSystemResource(s);
    }

    public static String colocaZero(int num, int tam) {
        return String.format("%0" + Math.max(1, tam) + "d", num);
    }

    public static String montarTam(String texto, int tam) {
        String ret = texto == null ? "" : texto;
        if (ret.length() > tam + 3) {
            return ret.substring(0, tam) + "...";
        }
        StringBuilder sb = new StringBuilder(ret);
        while (sb.length() < tam + 3) {
            sb.append(' ');
        }
        return sb.toString();
    }

    public static List<String> abreArquivo() {
        List<String> lista = new ArrayList<>();
        try (InputStream entrada = abrirFluxo();
                BufferedReader arquivo = new BufferedReader(
                        new InputStreamReader(entrada, StandardCharsets.UTF_8))) {
            for (String linha; (linha = arquivo.readLine()) != null;) {
                lista.add(linha);
            }
        } catch (IOException | NullPointerException e) {
            System.out.println("Erro no arquivo '" + ARQ_OPCAO + "': " + e.getMessage()
                    + " — usando valores padrão.");
        }
        return lista;
    }

    private static InputStream abrirFluxo() throws IOException {
        File arquivo = new File(ARQ_OPCAO);
        if (arquivo.isFile()) {
            return new FileInputStream(arquivo);
        }
        InputStream recurso = Atributo.class.getResourceAsStream("/opcao.sim");
        if (recurso == null) {
            throw new IOException("arquivo não encontrado");
        }
        return recurso;
    }
}
