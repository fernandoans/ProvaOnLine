package jprova.util;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.Window;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.prefs.Preferences;

import javax.swing.UIManager;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

/**
 * Aparência do sistema: tema claro/escuro, fonte e ajustes visuais.
 *
 * <p>O tema escolhido é lembrado entre execuções. Depois de alternar, a árvore
 * de todos os componentes é atualizada pelo próprio FlatLaf, sem perder o
 * estado da prova.</p>
 */
public final class Tema {

    private static final String CHAVE_TEMA = "tema.escuro";
    private static final Preferences PREFERENCIAS = Preferences.userNodeForPackage(Tema.class);

    private static boolean escuro;
    private static String familia;
    private static boolean iniciado;

    private Tema() {
    }

    /** Deve ser chamado uma única vez, antes de criar qualquer janela. */
    public static void iniciar() {
        if (iniciado) {
            return;
        }
        iniciado = true;
        escuro = PREFERENCIAS.getBoolean(CHAVE_TEMA, false);
        familia = escolherFamilia();
        aplicar();
    }

    public static boolean isEscuro() {
        return escuro;
    }

    /** Alterna claro/escuro, salva a preferência e atualiza as janelas abertas. */
    public static void alternar() {
        escuro = !escuro;
        PREFERENCIAS.putBoolean(CHAVE_TEMA, escuro);
        aplicar();
    }

    private static void aplicar() {
        FlatLaf.setPreferredFontFamily(familia);
        FlatLaf.setPreferredMonospacedFontFamily(escolherFonteMonoespacada());
        try {
            UIManager.setLookAndFeel(escuro ? new FlatDarkLaf() : new FlatLightLaf());
        } catch (Exception ex) {
            // Mantém o look-and-feel atual; o app continua usável.
            System.err.println("Não foi possível aplicar o tema: " + ex.getMessage());
        }

        UIManager.put("defaultFont", new Font(familia, Font.PLAIN, 14));
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 1);
        UIManager.put("Component.arc", 12);
        UIManager.put("Button.arc", 12);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 0));
        UIManager.put("Table.rowHeight", 28);
        UIManager.put("Table.selectionArc", 8);

        FlatLaf.updateUI();
        for (Window janela : Window.getWindows()) {
            janela.repaint();
        }
    }

    public static Font fonte(float tamanho) {
        return new Font(familia, Font.PLAIN, Math.round(tamanho));
    }

    public static Font fonte(float tamanho, int estilo) {
        return new Font(familia, estilo, Math.round(tamanho));
    }

    public static Color cor(String chave, Color padrao) {
        Color cor = UIManager.getColor(chave);
        return cor != null ? cor : padrao;
    }

    /** Cor de destaque usada em botões primários e realces. */
    public static Color destaque() {
        return cor("Component.accentColor", new Color(0x25, 0x63, 0xEB));
    }

    public static String destaqueHex() {
        return String.format("#%06x", destaque().getRGB() & 0xFFFFFF);
    }

    public static Color fundoCartao() {
        return cor("TextField.background", escuro ? new Color(0x2B, 0x2B, 0x2B) : Color.WHITE);
    }

    public static Color bordaCartao() {
        return cor("Component.borderColor", escuro ? new Color(0x4A, 0x4A, 0x4A) : new Color(0xD8, 0xDC, 0xE2));
    }

    public static Color textoSecundario() {
        return cor("Label.disabledForeground", escuro ? new Color(0xA0, 0xA0, 0xA0) : new Color(0x6B, 0x72, 0x80));
    }

    private static String escolherFamilia() {
        Set<String> disponiveis = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String preferida : new String[]{"Inter", "Noto Sans", "Segoe UI", "Roboto", "Cantarell", "DejaVu Sans"}) {
            if (disponiveis.contains(preferida)) {
                return preferida;
            }
        }
        Font padrao = UIManager.getFont("Label.font");
        return padrao != null ? padrao.getFamily() : Font.SANS_SERIF;
    }

    private static String escolherFonteMonoespacada() {
        Set<String> disponiveis = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String preferida : new String[]{"JetBrains Mono", "Cascadia Mono", "Consolas", "DejaVu Sans Mono", "Liberation Mono"}) {
            if (disponiveis.contains(preferida)) {
                return preferida;
            }
        }
        return Font.MONOSPACED;
    }
}
