package jprova.util;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Verificação simples de processos abertos durante a prova.
 *
 * <p>Só age quando {@code VE_FRAUDE=1} em opcao.sim. No Windows encerra alguns
 * aplicativos conhecidos no início; em qualquer sistema compara os processos
 * atuais com a linha de base capturada.</p>
 */
public class VerProcs {

    public static final int SO;
    private static final boolean WINDOWS;

    static {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        WINDOWS = os.contains("win");
        SO = WINDOWS ? 0 : (os.contains("mac") || os.contains("nix") || os.contains("nux") ? 1 : -1);
    }

    private final Set<String> procsIniciais = new HashSet<>();
    private final Set<String> procsAtuais = new HashSet<>();

    public String obterValor() {
        return "Processos: " + procsIniciais.size() + " → " + procsAtuais.size();
    }

    /** Captura a linha de base (e, no Windows, encerra apps de consulta). */
    public void iniciarContagem() {
        if (WINDOWS) {
            encerrarAplicativos();
        }
        obterProcs(procsIniciais);
    }

    public void procsAtuais() {
        obterProcs(procsAtuais);
    }

    /**
     * Considera alterado quando aparecem mais de dois processos novos em
     * relação à linha de base. Processos transitórios do sistema não contam.
     */
    public boolean isDiferente() {
        long novos = procsAtuais.stream().filter(p -> !procsIniciais.contains(p)).count();
        return novos > 2;
    }

    private void obterProcs(Set<String> destino) {
        destino.clear();
        List<String> comando = WINDOWS
                ? List.of("tasklist", "/fo", "csv", "/nh")
                : List.of("ps", "-eo", "comm");
        try (BufferedReader entrada = new BufferedReader(new InputStreamReader(
                new ProcessBuilder(comando).redirectErrorStream(true).start().getInputStream(),
                StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = entrada.readLine()) != null) {
                String nome = extrairNome(linha);
                if (!nome.isEmpty()) {
                    destino.add(nome);
                }
            }
        } catch (Exception ex) {
            System.err.println("Não foi possível listar processos: " + ex.getMessage());
        }
    }

    private String extrairNome(String linha) {
        String valor = linha.strip();
        if (valor.isEmpty()) {
            return "";
        }
        if (WINDOWS) {
            if (valor.startsWith("\"")) {
                int fim = valor.indexOf('"', 1);
                valor = fim > 0 ? valor.substring(1, fim) : valor.substring(1);
            } else if (valor.startsWith("INFO:")) {
                return "";
            } else {
                int virgula = valor.indexOf(',');
                valor = virgula > 0 ? valor.substring(0, virgula) : valor;
            }
        }
        return valor.toLowerCase(Locale.ROOT);
    }

    /**
     * Encerra aplicativos que não deveriam estar abertos durante a prova.
     * Mantido apenas no Windows, como no comportamento original.
     */
    private void encerrarAplicativos() {
        for (String processo : new String[]{"Notepad.exe", "chrome.exe", "WINWORD.exe",
                "identity_helper.exe", "Acrobat.exe", "draw.io.exe", "msedge.exe",
                "gpupdate.exe", "backgroundTaskHost.exe", "elevation_service.exe",
                "RuntimeBroker.exe", "smartscreen.exe"}) {
            try {
                new ProcessBuilder("taskkill", "/f", "/im", processo)
                        .redirectErrorStream(true)
                        .start();
            } catch (Exception ignored) {
                // Processo já encerrado ou sem permissão.
            }
        }
    }
}
