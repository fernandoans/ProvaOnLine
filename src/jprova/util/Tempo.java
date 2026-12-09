package jprova.util;

/**
 * Contagem regressiva da prova.
 *
 * <p>O cálculo de formatação é puro: {@link #transHora()} pode ser chamado
 * quantas vezes for necessário sem alterar o tempo restante. Isso corrige o
 * comportamento antigo, em que exibir o relógio consumia segundos e duas telas
 * (prova e resumo) disputavam o mesmo contador.</p>
 */
public final class Tempo {

    private final int totalSegundos;
    private int restantes;

    public Tempo() {
        this(0);
    }

    public Tempo(int totalSegundos) {
        this.totalSegundos = Math.max(0, totalSegundos);
        this.restantes = this.totalSegundos;
    }

    public boolean isMaiorZero() {
        return restantes > 0;
    }

    public void reduz() {
        if (restantes > 0) {
            restantes--;
        }
    }

    /** Segundos restantes (nome mantido por compatibilidade). */
    public int getIntHora() {
        return restantes;
    }

    public int getTotalSegundos() {
        return totalSegundos;
    }

    /** Segundos já transcorridos desde o início. */
    public int getGastos() {
        return totalSegundos - restantes;
    }

    /** Tempo restante no formato HH:MM:SS. */
    public String transHora() {
        return formatar(restantes);
    }

    /** Formata uma quantidade de segundos como HH:MM:SS. */
    public static String formatar(int segundos) {
        int total = Math.max(0, segundos);
        int horas = total / 3600;
        int minutos = (total % 3600) / 60;
        int seg = total % 60;
        return String.format("%02d:%02d:%02d", horas, minutos, seg);
    }
}
