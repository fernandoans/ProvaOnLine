package jprova.banco;

import java.awt.GraphicsEnvironment;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.swing.JOptionPane;

import jprova.util.Atributo;

/**
 * Acesso ao banco de questões (HSQLDB).
 *
 * <p>Cada operação usa uma conexão própria, fechada automaticamente, e
 * consultas parametrizadas. Assim os recursos não vazam quando ocorre erro e
 * os valores de opcao.sim não são concatenados no SQL.</p>
 */
public class TratarArquivo {

    private static final String URL = "jdbc:hsqldb:file:SIMPMP.db";
    private static final String USUARIO = "sa";
    private static final String SENHA = "";
    private static final String SELECIONAR = "SELECT tipo, identificacao, pergunta, opcaoA, opcaoB, "
            + "opcaoC, opcaoD, resposta, area, semestre FROM questoes";

    static {
        // O jar antigo usa org.hsqldb.jdbcDriver; versões novas usam JDBCDriver.
        for (String driver : new String[]{"org.hsqldb.jdbc.JDBCDriver", "org.hsqldb.jdbcDriver"}) {
            try {
                Class.forName(driver);
                break;
            } catch (ClassNotFoundException ignored) {
                // Tenta o próximo nome.
            }
        }
    }

    /** Cria a tabela de questões se ela ainda não existir. */
    public boolean criarDatabase() {
        try (Connection con = abrirConexao()) {
            if (existeTabela(con)) {
                return true;
            }
            try (Statement stm = con.createStatement()) {
                stm.executeUpdate("CREATE TABLE questoes (id IDENTITY PRIMARY KEY, "
                        + "tipo CHAR(1), identificacao CHAR(6), pergunta VARCHAR, "
                        + "opcaoA VARCHAR, opcaoB VARCHAR, opcaoC VARCHAR, "
                        + "opcaoD VARCHAR, resposta VARCHAR(30), area VARCHAR(16), "
                        + "semestre int)");
            }
            return true;
        } catch (SQLException ex) {
            exibirErro("criar o banco de dados", ex);
            return false;
        }
    }

    /**
     * Carrega e embaralha as questões conforme a configuração da prova.
     */
    public List<Questao> obterDados(int totalQstO, int totalQstS, int totalQstB) {
        List<Questao> lista = new ArrayList<>();
        try (Connection con = abrirConexao()) {
            int numQst = 0;
            if (totalQstO > 0) {
                numQst = carregarQuestoes(con, lista, 'O', totalQstO, numQst);
            }
            if (totalQstS > 0) {
                numQst = carregarQuestoes(con, lista, 'S', totalQstS, numQst);
            }
            if (totalQstB > 0) {
                carregarQuestoes(con, lista, 'B', totalQstB, numQst);
            }
        } catch (SQLException ex) {
            exibirErro("carregar as questões", ex);
        }
        Collections.shuffle(lista);
        // Depois do embaralhamento, renumera para que a numeração exibida
        // (resumo e relatório) siga a ordem da prova.
        for (int i = 0; i < lista.size(); i++) {
            lista.get(i).setNumQuestao(i + 1);
        }
        return lista;
    }

    private int carregarQuestoes(Connection con, List<Questao> lista, char tipo,
            int total, int numQst) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECIONAR)
                .append(" WHERE tipo = ? AND semestre <= ?");
        boolean filtraArea = Atributo.areaEsc != null && !Atributo.areaEsc.isEmpty();
        if (filtraArea) {
            sql.append(" AND area = ?");
        }
        sql.append(" ORDER BY rand()");

        try (PreparedStatement pstm = con.prepareStatement(sql.toString())) {
            pstm.setMaxRows(total);
            pstm.setString(1, String.valueOf(tipo));
            pstm.setInt(2, Atributo.semestre);
            if (filtraArea) {
                pstm.setString(3, Atributo.areaEsc);
            }
            try (ResultSet res = pstm.executeQuery()) {
                while (res.next()) {
                    numQst++;
                    lista.add(new Questao(
                            tipo,
                            res.getString(2),
                            res.getString(3),
                            res.getString(4),
                            res.getString(5),
                            res.getString(6),
                            res.getString(7),
                            res.getString(8),
                            res.getString(9),
                            res.getInt(10),
                            numQst));
                }
            }
        }
        return numQst;
    }

    public int totalRegistro() {
        try (Connection con = abrirConexao();
                Statement stm = con.createStatement();
                ResultSet res = stm.executeQuery("SELECT count(*) FROM questoes")) {
            return res.next() ? res.getInt(1) : 0;
        } catch (SQLException ex) {
            exibirErro("contar as questões", ex);
            return 0;
        }
    }

    /**
     * Importa um arquivo CSV delimitado por «.
     *
     * @return quantidade de linhas importadas com sucesso
     */
    public int importarDados(String nomArq) {
        int total = 0;
        try (Connection con = abrirConexao()) {
            con.setAutoCommit(false);
            try (BufferedReader arquivo = new BufferedReader(new InputStreamReader(
                    new FileInputStream(nomArq), StandardCharsets.UTF_8));
                    PreparedStatement pstm = con.prepareStatement(
                            "INSERT INTO questoes (tipo, identificacao, pergunta, "
                            + "opcaoA, opcaoB, opcaoC, opcaoD, resposta, area, semestre) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                total = montarDados(arquivo, pstm);
                con.commit();
                try (Statement stm = con.createStatement()) {
                    stm.execute("CHECKPOINT");
                } catch (SQLException ignored) {
                    // Alguns drivers antigos não suportam CHECKPOINT via JDBC.
                }
            } catch (Exception ex) {
                con.rollback();
                throw ex;
            }
        } catch (Exception ex) {
            exibirErro("importar os dados", ex);
        }
        return total;
    }

    private int montarDados(BufferedReader arquivo, PreparedStatement pstm)
            throws SQLException, IOException {
        int total = 0;
        int ignoradas = 0;
        String linha;
        while ((linha = arquivo.readLine()) != null) {
            String limpa = linha.replace("\uFEFF", "").strip();
            if (limpa.isEmpty() || limpa.startsWith("%")) {
                continue;
            }
            String[] campos = limpa.split("«", -1);
            String tipo = campos[0].trim();
            try {
                if (tipo.equals("O")) {
                    if (campos.length < 10) {
                        ignoradas++;
                        continue;
                    }
                    pstm.setString(1, tipo);
                    pstm.setString(2, campos[1].trim());
                    pstm.setString(3, campos[2]);
                    pstm.setString(4, campos[3]);
                    pstm.setString(5, campos[4]);
                    pstm.setString(6, campos[5]);
                    pstm.setString(7, campos[6]);
                    pstm.setString(8, campos[7].trim());
                    pstm.setString(9, campos[8].trim());
                    pstm.setInt(10, Integer.parseInt(campos[9].trim()));
                } else if (tipo.equals("B") || tipo.equals("S")) {
                    if (campos.length < 6) {
                        ignoradas++;
                        continue;
                    }
                    pstm.setString(1, tipo);
                    pstm.setString(2, campos[1].trim());
                    pstm.setString(3, campos[2]);
                    pstm.setString(4, "");
                    pstm.setString(5, "");
                    pstm.setString(6, "");
                    pstm.setString(7, "");
                    pstm.setString(8, campos[3].trim());
                    pstm.setString(9, campos[4].trim());
                    pstm.setInt(10, Integer.parseInt(campos[5].trim()));
                } else {
                    ignoradas++;
                    continue;
                }
                pstm.executeUpdate();
                total++;
            } catch (RuntimeException ex) {
                ignoradas++;
            }
        }
        if (ignoradas > 0) {
            System.err.println(ignoradas + " linha(s) inválida(s) foram ignoradas na importação.");
        }
        return total;
    }

    private boolean existeTabela(Connection con) {
        try (Statement stm = con.createStatement();
                ResultSet res = stm.executeQuery("SELECT count(*) FROM questoes")) {
            return res.next();
        } catch (SQLException ex) {
            return false;
        }
    }

    private Connection abrirConexao() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }

    private void exibirErro(String contexto, Exception ex) {
        String mensagem = "Erro ao " + contexto + ": " + ex.getMessage();
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println(mensagem);
            return;
        }
        JOptionPane.showMessageDialog(null, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }
}
