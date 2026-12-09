package jprova.janela;

import java.awt.Color;
import java.awt.Font;
import java.awt.Rectangle;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

import jprova.util.Atributo;

/**
 * Tela de abertura com a identificação do sistema.
 *
 * <p>Mantém o formato original: logo grande, título, copyright e o botão de
 * início, em uma janela fixa.</p>
 */
public class SobreSistema extends JDialog {

    private static final long serialVersionUID = 1L;

    public SobreSistema() {
        setTitle(Atributo.CFVERSAO);
        getContentPane().setLayout(null);
        getContentPane().setBackground(Color.WHITE);
        setSize(400, 550);
        setLocationRelativeTo(null);
        setModal(true);
        setResizable(false);

        JLabel labLogo = new JLabel("", Atributo.getImage("ProvaOnLine2.png"), SwingConstants.CENTER);
        labLogo.setBounds(new Rectangle(10, 17, 380, 400));
        getContentPane().add(labLogo, null);

        JLabel lab01 = new JLabel(Atributo.titulo, null, SwingConstants.CENTER);
        lab01.setBounds(new Rectangle(10, 410, 350, 38));
        lab01.setFont(new Font("Arial", Font.BOLD, 20));
        lab01.setForeground(Color.BLACK);
        getContentPane().add(lab01, null);

        JLabel lab02 = new JLabel(Atributo.COPYRIGHT, null, SwingConstants.CENTER);
        lab02.setBounds(new Rectangle(10, 450, 350, 13));
        lab02.setFont(new Font("Arial", Font.ITALIC, 12));
        lab02.setForeground(Color.BLACK);
        getContentPane().add(lab02, null);

        JButton iniciar = new JButton("Iniciar Simulado");
        iniciar.setBounds(new Rectangle(110, 480, 150, 25));
        iniciar.addActionListener(e -> dispose());
        getContentPane().add(iniciar, null);

        getRootPane().setDefaultButton(iniciar);
        setVisible(true);
    }
}
