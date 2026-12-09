package jprova.banco;

import jprova.util.Atributo;

/**
 * Uma questão da prova (objetiva, subjetiva ou binária).
 */
public final class Questao {

    private int numQuestao;
    private char tipo;
    private String identificacao = "";
    private String pergunta = "";
    private String opcaoA = "";
    private String opcaoB = "";
    private String opcaoC = "";
    private String opcaoD = "";
    private String resposta = "";
    private String area = "";
    private int semestre;
    private String opcaoEscolhida = "";
    private boolean marcar;

    public Questao(char tipo, String identificacao, String pergunta, String opcaoA,
            String opcaoB, String opcaoC, String opcaoD, String resposta,
            String area, int semestre, int numQuestao) {
        setTipo(tipo);
        setIdentificacao(identificacao);
        setPergunta(pergunta);
        if (tipo == 'O') {
            setOpcaoA(opcaoA);
            setOpcaoB(opcaoB);
            setOpcaoC(opcaoC);
            setOpcaoD(opcaoD);
        } else if (tipo == 'B') {
            setOpcaoA(opcaoA);
            setOpcaoB(opcaoB);
        }
        setResposta(resposta);
        setArea(area);
        setSemestre(semestre);
        setNumQuestao(numQuestao);
    }

    public int getNumQuestao() {
        return numQuestao;
    }

    public void setNumQuestao(int numQuestao) {
        this.numQuestao = numQuestao;
    }

    public char getTipo() {
        return tipo;
    }

    public void setTipo(char tipo) {
        this.tipo = tipo;
    }

    public String getIdentificacao() {
        return identificacao;
    }

    public void setIdentificacao(String identificacao) {
        this.identificacao = texto(identificacao);
    }

    public String getPergunta() {
        return pergunta;
    }

    public void setPergunta(String pergunta) {
        String texto = texto(pergunta);
        // Substituições literais (o original usava regex sem necessidade).
        this.pergunta = texto.replace("%SL% ", "\n")
                .replace("%SL%", "\n")
                .replace("%TB% ", "    ")
                .replace("%TB%", "    ");
    }

    public String getOpcaoA() {
        return opcaoA;
    }

    public void setOpcaoA(String opcaoA) {
        this.opcaoA = texto(opcaoA);
    }

    public String getOpcaoB() {
        return opcaoB;
    }

    public void setOpcaoB(String opcaoB) {
        this.opcaoB = texto(opcaoB);
    }

    public String getOpcaoC() {
        return opcaoC;
    }

    public void setOpcaoC(String opcaoC) {
        this.opcaoC = texto(opcaoC);
    }

    public String getOpcaoD() {
        return opcaoD;
    }

    public void setOpcaoD(String opcaoD) {
        this.opcaoD = texto(opcaoD);
    }

    public String getOpcaoE() {
        return Atributo.OPCAO_E;
    }

    public String getOpcaoF() {
        return Atributo.OPCAO_F;
    }

    public String getResposta() {
        return resposta;
    }

    public void setResposta(String resposta) {
        this.resposta = texto(resposta);
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = texto(area);
    }

    public int getSemestre() {
        return semestre;
    }

    public void setSemestre(int semestre) {
        this.semestre = semestre;
    }

    public String getOpcaoEscolhida() {
        return opcaoEscolhida;
    }

    public void setOpcaoEscolhida(String opcaoEscolhida) {
        this.opcaoEscolhida = texto(opcaoEscolhida);
    }

    public boolean isMarcar() {
        return marcar;
    }

    public void setMarcar(boolean marcar) {
        this.marcar = marcar;
    }

    public boolean isCorrigir() {
        return !opcaoEscolhida.isEmpty() && resposta.equalsIgnoreCase(opcaoEscolhida);
    }

    /** Valor da questão conforme o tipo e a configuração da prova. */
    public double getValorQst() {
        return switch (tipo) {
            case 'O' -> dividir(Atributo.notaObj, Atributo.totQuestaoO);
            case 'B' -> dividir(Atributo.notaBin, Atributo.totQuestaoB);
            default -> dividir(Atributo.notaSub, Atributo.totQuestaoS);
        };
    }

    private static double dividir(int nota, int total) {
        return total > 0 ? (double) nota / total : 0.0;
    }

    /** Texto legível da opção marcada pelo aluno. */
    public String getOpcaoEscolhidaDescricao() {
        if (opcaoEscolhida.isEmpty()) {
            return "";
        }
        if (tipo == 'B') {
            return opcaoEscolhida.equalsIgnoreCase("A") ? Atributo.OPCAO_VERDADEIRO : Atributo.OPCAO_FALSO;
        }
        return opcaoEscolhida;
    }

    /** Texto legível da resposta correta. */
    public String getRespostaDescricao() {
        if (resposta.isEmpty()) {
            return "";
        }
        return switch (tipo) {
            case 'O' -> switch (resposta.charAt(0)) {
                case 'A' -> opcaoA;
                case 'B' -> opcaoB;
                case 'C' -> opcaoC;
                case 'D' -> opcaoD;
                case 'E' -> Atributo.OPCAO_E;
                case 'F' -> Atributo.OPCAO_F;
                default -> "";
            };
            case 'B' -> resposta.equalsIgnoreCase("A") ? Atributo.OPCAO_VERDADEIRO : Atributo.OPCAO_FALSO;
            default -> resposta;
        };
    }

    @Override
    public String toString() {
        return Atributo.colocaZero(numQuestao, 3)
                + "  " + identificacao
                + "  " + Atributo.montarTam(pergunta, 36)
                + "  " + Atributo.montarTam(getOpcaoEscolhidaDescricao(), 44)
                + "  " + (marcar ? "Sim" : "Não");
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }
}
