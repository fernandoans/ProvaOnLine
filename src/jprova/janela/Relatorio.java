package jprova.janela;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

import jprova.banco.Questao;
import jprova.banco.ResultadoProva;
import jprova.util.Atributo;

/**
 * Gera o relatório em PDF com o resultado da prova.
 */
public class Relatorio {

    private static final BaseColor AZUL_ESCURO = new BaseColor(0, 69, 98);
    private static final BaseColor AZUL_CLARO = new BaseColor(0, 83, 117);
    private static final BaseColor CINZA_AZULADO = new BaseColor(120, 144, 156);

    private final ResultadoProva resultado;

    public Relatorio(ResultadoProva resultado) {
        this.resultado = resultado;
    }

    public void salvar(File destino, String nome) throws DocumentException, IOException {
        Document document = new Document(PageSize.A4, 50F, 50F, 50F, 50F);
        FileOutputStream saida = new FileOutputStream(destino);
        try {
            PdfWriter.getInstance(document, saida);
            document.open();

            adicionarLogo(document);
            gerarCapa(document, nome);
            gerarTotais(document);
            gerarResumoQuestoes(document);
        } finally {
            try {
                if (document.isOpen()) {
                    document.close();
                }
            } finally {
                saida.close();
            }
        }
    }

    private void adicionarLogo(Document document) throws DocumentException, IOException {
        URL url = Atributo.getResource("jprova/imagens/ProvaOnLine.jpg");
        if (url == null) {
            return;
        }
        Image logo = Image.getInstance(url);
        logo.scaleToFit(110, 110);
        logo.setAlignment(Image.ALIGN_CENTER);
        document.add(logo);
    }

    private void gerarCapa(Document document, String nome) throws DocumentException {
        Paragraph titulo = new Paragraph(Atributo.titulo, fonte(22, Font.BOLD, AZUL_CLARO));
        titulo.setAlignment(Paragraph.ALIGN_CENTER);
        titulo.setSpacingAfter(12);
        document.add(titulo);

        document.add(new Paragraph("Aluno: " + nome, fonte(15, Font.ITALIC, AZUL_ESCURO)));
        document.add(new Paragraph("Sua Nota foi: " + resultado.getNotaFormatada(),
                fonte(15, Font.ITALIC, AZUL_ESCURO)));
        document.add(new Paragraph(" "));
    }

    private void gerarTotais(Document document) throws DocumentException {
        document.add(new Paragraph("Desempenho", fonte(18, Font.BOLD, AZUL_ESCURO)));
        document.add(new Paragraph("De Tempo:", fonte(13, Font.BOLD, CINZA_AZULADO)));
        document.add(new Paragraph("Gasto: " + resultado.getTempoGastoFormatado()));
        document.add(new Paragraph("Média gasta por questão: " + resultado.getTempoMedioFormatado()));
        document.add(new Paragraph("De Questões:", fonte(13, Font.BOLD, CINZA_AZULADO)));
        document.add(new Paragraph("Quantidade Acertadas: " + resultado.getAcertos()
                + " de " + resultado.getTotal()));
        document.add(new Paragraph("Percentual Acertado: " + resultado.getPercentualAcertoFormatado() + " %"));
        document.add(new Paragraph(" "));

        document.add(new Paragraph("Por Área de Conhecimento:", fonte(13, Font.BOLD, CINZA_AZULADO)));
        for (ResultadoProva.Area area : resultado.getAreas()) {
            document.add(new Paragraph(area.nome() + ": " + area.acertos() + " de " + area.total()
                    + " (" + ResultadoProva.formatarPercentual(area.acertos(), area.total()) + " %)"));
        }
        document.add(new Paragraph(" "));
    }

    private void gerarResumoQuestoes(Document document) throws DocumentException {
        document.add(new Paragraph("Resumo das Questões", fonte(18, Font.BOLD, AZUL_ESCURO)));
        for (Questao questao : resultado.getQuestoes()) {
            document.add(new Paragraph(questao.getIdentificacao()
                    + " - " + situacao(questao)
                    + " - Área: " + questao.getArea(), fonte(11, Font.BOLD, AZUL_ESCURO)));
            document.add(new Paragraph(marcou(questao), fonte(10, Font.NORMAL, BaseColor.BLACK)));
            document.add(new Paragraph("Pergunta:", fonte(10, Font.BOLD, BaseColor.BLACK)));
            document.add(new Paragraph(questao.getPergunta(), fonte(9, Font.NORMAL, BaseColor.BLACK)));
            document.add(new Paragraph("Resposta Correta:", fonte(10, Font.BOLD, BaseColor.BLACK)));
            document.add(new Paragraph(questao.getRespostaDescricao(), fonte(9, Font.NORMAL, BaseColor.BLACK)));
            document.add(new Paragraph(" "));
        }
    }

    private String situacao(Questao questao) {
        if (questao.isCorrigir()) {
            return "Correta";
        }
        return questao.getOpcaoEscolhida().isEmpty() ? "Não respondida" : "Incorreta";
    }

    private String marcou(Questao questao) {
        if (questao.getOpcaoEscolhida().isEmpty()) {
            return "Você não respondeu";
        }
        if (questao.getTipo() == 'S') {
            return "Você escreveu: " + questao.getOpcaoEscolhidaDescricao();
        }
        String texto = "Você marcou: " + questao.getOpcaoEscolhidaDescricao();
        if (!questao.isCorrigir()) {
            texto += " (correta: " + questao.getRespostaDescricao() + ")";
        }
        return texto;
    }

    private static Font fonte(float tamanho, int estilo, BaseColor cor) {
        return FontFactory.getFont(FontFactory.HELVETICA, tamanho, estilo, cor);
    }

    /** Iniciais do nome, usadas no nome sugerido do arquivo. */
    public static String iniciais(String nome) {
        String limpo = nome == null ? "" : nome.strip();
        if (limpo.isEmpty()) {
            return "Aluno";
        }
        StringBuilder sb = new StringBuilder();
        for (String parte : limpo.split("\\s+")) {
            if (!parte.isEmpty()) {
                sb.append(Character.toUpperCase(parte.charAt(0)));
            }
        }
        return sb.length() > 6 ? sb.substring(0, 6) : sb.toString();
    }
}
