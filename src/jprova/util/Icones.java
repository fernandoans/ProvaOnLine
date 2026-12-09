package jprova.util;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

import javax.swing.Icon;
import javax.swing.UIManager;

/**
 * Ícones vetoriais desenhados em tempo de execução, para não depender de
 * arquivos de imagem e acompanhar automaticamente o tema claro/escuro.
 */
public final class Icones {

    private Icones() {
    }

    public static Icon seta(boolean esquerda, int tamanho) {
        return new Desenho(tamanho, tamanho, (g, cor) -> {
            float m = tamanho * 0.28f;
            Path2D p = new Path2D.Float();
            if (esquerda) {
                p.moveTo(tamanho - m, m);
                p.lineTo(m, tamanho / 2f);
                p.lineTo(tamanho - m, tamanho - m);
            } else {
                p.moveTo(m, m);
                p.lineTo(tamanho - m, tamanho / 2f);
                p.lineTo(m, tamanho - m);
            }
            g.setStroke(new BasicStroke(Math.max(1.6f, tamanho * 0.10f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(p);
        });
    }

    public static Icon sol(int tamanho) {
        return new Desenho(tamanho, tamanho, (g, cor) -> {
            float centro = tamanho / 2f;
            float raio = tamanho * 0.22f;
            g.setStroke(new BasicStroke(Math.max(1.5f, tamanho * 0.08f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Ellipse2D.Float(centro - raio, centro - raio, raio * 2, raio * 2));
            for (int i = 0; i < 8; i++) {
                double angulo = Math.PI * i / 4;
                float x1 = (float) (centro + Math.cos(angulo) * (raio + tamanho * 0.10f));
                float y1 = (float) (centro + Math.sin(angulo) * (raio + tamanho * 0.10f));
                float x2 = (float) (centro + Math.cos(angulo) * (raio + tamanho * 0.20f));
                float y2 = (float) (centro + Math.sin(angulo) * (raio + tamanho * 0.20f));
                g.drawLine(Math.round(x1), Math.round(y1), Math.round(x2), Math.round(y2));
            }
        });
    }

    public static Icon lua(int tamanho) {
        return new Desenho(tamanho, tamanho, (g, cor) -> {
            float m = tamanho * 0.16f;
            Ellipse2D cheia = new Ellipse2D.Float(m, m, tamanho - 2 * m, tamanho - 2 * m);
            Ellipse2D recorte = new Ellipse2D.Float(m + tamanho * 0.22f, m - tamanho * 0.06f,
                    tamanho - 2 * m, tamanho - 2 * m);
            Area lua = new Area(cheia);
            lua.subtract(new Area(recorte));
            g.fill(lua);
        });
    }

    public static Icon relogio(int tamanho) {
        return new Desenho(tamanho, tamanho, (g, cor) -> {
            float margem = tamanho * 0.14f;
            g.setStroke(new BasicStroke(Math.max(1.5f, tamanho * 0.08f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Ellipse2D.Float(margem, margem, tamanho - 2 * margem, tamanho - 2 * margem));
            float c = tamanho / 2f;
            g.drawLine(Math.round(c), Math.round(c), Math.round(c), Math.round(tamanho * 0.30f));
            g.drawLine(Math.round(c), Math.round(c), Math.round(tamanho * 0.68f), Math.round(tamanho * 0.58f));
        });
    }

    public static Icon check(int tamanho) {
        return new Desenho(tamanho, tamanho, (g, cor) -> {
            Path2D p = new Path2D.Float();
            p.moveTo(tamanho * 0.22f, tamanho * 0.52f);
            p.lineTo(tamanho * 0.42f, tamanho * 0.72f);
            p.lineTo(tamanho * 0.80f, tamanho * 0.28f);
            g.setStroke(new BasicStroke(Math.max(1.8f, tamanho * 0.12f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(p);
        });
    }

    public static Icon salvar(int tamanho) {
        return new Desenho(tamanho, tamanho, (g, cor) -> {
            float m = tamanho * 0.16f;
            g.setStroke(new BasicStroke(Math.max(1.4f, tamanho * 0.08f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawRoundRect(Math.round(m), Math.round(m), Math.round(tamanho - 2 * m), Math.round(tamanho - 2 * m), 4, 4);
            g.fillRoundRect(Math.round(tamanho * 0.30f), Math.round(m), Math.round(tamanho * 0.40f),
                    Math.round(tamanho * 0.22f), 2, 2);
            g.fillRoundRect(Math.round(tamanho * 0.28f), Math.round(tamanho * 0.52f),
                    Math.round(tamanho * 0.44f), Math.round(tamanho * 0.26f), 2, 2);
        });
    }

    private interface Traco {
        void desenhar(Graphics2D g, Color cor);
    }

    private static final class Desenho implements Icon {

        private final int largura;
        private final int altura;
        private final Traco traco;

        private Desenho(int largura, int altura, Traco traco) {
            this.largura = largura;
            this.altura = altura;
            this.traco = traco;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                Color cor = c != null && !c.isEnabled()
                        ? UIManager.getColor("Label.disabledForeground")
                        : c != null ? c.getForeground() : UIManager.getColor("Label.foreground");
                g2.setColor(cor != null ? cor : Color.GRAY);
                traco.desenhar(g2, g2.getColor());
            } finally {
                g2.dispose();
            }
        }

        @Override
        public int getIconWidth() {
            return largura;
        }

        @Override
        public int getIconHeight() {
            return altura;
        }
    }
}
