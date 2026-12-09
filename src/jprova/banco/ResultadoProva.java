package jprova.banco;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import jprova.util.Atributo;
import jprova.util.Tempo;

/**
 * Resultado calculado de uma prova, independente da interface.
 *
 * <p>Concentra a correção para que a tela de desempenho e o relatório em PDF
 * usem exatamente os mesmos números.</p>
 */
public final class ResultadoProva {

    /** Desempenho em uma área de conhecimento. */
    public record Area(String nome, int acertos, int total) {

        public double percentual() {
            return total > 0 ? (double) acertos * 100.0 / total : 0.0;
        }
    }

    private static final Locale BRASIL = Locale.forLanguageTag("pt-BR");
    private static final DecimalFormat DECIMAL = new DecimalFormat("##0.00",
            new DecimalFormatSymbols(BRASIL));

    private final List<Questao> questoes;
    private final List<Area> areas;
    private final int total;
    private final int respondidas;
    private final int acertos;
    private final double nota;
    private final int tempoTotal;
    private final int tempoGasto;

    private ResultadoProva(List<Questao> questoes, List<Area> areas, int total,
            int respondidas, int acertos, double nota, int tempoTotal, int tempoGasto) {
        this.questoes = List.copyOf(questoes);
        this.areas = List.copyOf(areas);
        this.total = total;
        this.respondidas = respondidas;
        this.acertos = acertos;
        this.nota = nota;
        this.tempoTotal = tempoTotal;
        this.tempoGasto = tempoGasto;
    }

    public static ResultadoProva calcular(List<Questao> questoes, int tempoTotal, int tempoRestante) {
        int respondidas = 0;
        int acertos = 0;
        double nota = 0.0;
        int[] totaisPorArea = new int[Atributo.ac.size()];
        int[] acertosPorArea = new int[Atributo.ac.size()];

        for (Questao questao : questoes) {
            if (!questao.getOpcaoEscolhida().isEmpty()) {
                respondidas++;
            }
            int area = Atributo.ac.indexOf(questao.getArea());
            if (area >= 0) {
                totaisPorArea[area]++;
            }
            if (questao.isCorrigir()) {
                acertos++;
                nota += questao.getValorQst();
                if (area >= 0) {
                    acertosPorArea[area]++;
                }
            }
        }

        List<Area> areas = new ArrayList<>(Atributo.ac.size());
        for (int i = 0; i < Atributo.ac.size(); i++) {
            areas.add(new Area(Atributo.ac.get(i), acertosPorArea[i], totaisPorArea[i]));
        }

        int gasto = Math.max(0, tempoTotal - tempoRestante);
        return new ResultadoProva(questoes, areas, questoes.size(), respondidas,
                acertos, nota, tempoTotal, gasto);
    }

    public List<Questao> getQuestoes() {
        return questoes;
    }

    public List<Area> getAreas() {
        return areas;
    }

    public int getTotal() {
        return total;
    }

    public int getRespondidas() {
        return respondidas;
    }

    public int getAcertos() {
        return acertos;
    }

    public double getNota() {
        return nota;
    }

    public int getTempoTotal() {
        return tempoTotal;
    }

    public int getTempoGasto() {
        return tempoGasto;
    }

    public int getTempoMedioPorQuestao() {
        return respondidas > 0 ? tempoGasto / respondidas : 0;
    }

    public double getPercentualAcerto() {
        return total > 0 ? (double) acertos * 100.0 / total : 0.0;
    }

    public String getNotaFormatada() {
        return DECIMAL.format(nota);
    }

    public String getPercentualAcertoFormatado() {
        return formatarPercentual(acertos, total);
    }

    public String getTempoGastoFormatado() {
        return Tempo.formatar(tempoGasto);
    }

    public String getTempoMedioFormatado() {
        return Tempo.formatar(getTempoMedioPorQuestao());
    }

    public static String formatarPercentual(int valor, int total) {
        return total > 0 ? DECIMAL.format((double) valor * 100.0 / total) : "0,00";
    }

    public static String formatarDecimal(double valor) {
        return DECIMAL.format(valor);
    }
}
