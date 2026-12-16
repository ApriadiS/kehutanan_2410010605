/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package features.dashboard;

import core.UIHelper;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.text.DecimalFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 *
 * @author Apriadi Salim
 */
public class BarChartPanel extends JPanel {

    private String title;
    private String unitSuffix;
    private Color barColor;
    private boolean formatJuta;
    private final Map<String, Double> data = new LinkedHashMap<>();
    private final DecimalFormat df = new DecimalFormat("#,##0.##");

    public BarChartPanel(String title, String unitSuffix, Color barColor, boolean formatJuta) {
        this.title = title;
        this.unitSuffix = unitSuffix;
        this.barColor = barColor;
        this.formatJuta = formatJuta;
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(UIHelper.BORDER_COLOR));
        setPreferredSize(new Dimension(380, 210));
    }

    public void setData(Map<String, Double> newData) {
        data.clear();
        if (newData != null) {
            data.putAll(newData);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Judul Grafik
        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g2.setColor(UIHelper.TEXT_DARK);
        g2.drawString(title, 16, 24);

        if (data.isEmpty()) {
            g2.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            g2.setColor(UIHelper.TEXT_MUTED);
            g2.drawString("Belum ada data untuk ditampilkan.", 16, h / 2);
            g2.dispose();
            return;
        }

        int padLeft = 20;
        int padRight = 20;
        int padTop = 48;
        int padBottom = 34;

        int chartW = Math.max(w - padLeft - padRight, 50);
        int chartH = Math.max(h - padTop - padBottom, 50);

        double maxVal = 0;
        for (double val : data.values()) {
            if (val > maxVal) maxVal = val;
        }
        if (maxVal <= 0) maxVal = 1;

        // Garis dasar & grid tipis
        g2.setColor(UIHelper.BORDER_COLOR);
        g2.drawLine(padLeft, padTop + chartH, padLeft + chartW, padTop + chartH);
        g2.drawLine(padLeft, padTop + chartH / 2, padLeft + chartW, padTop + chartH / 2);

        int count = data.size();
        int slotW = chartW / count;
        int barW = Math.min(48, Math.max(18, slotW - 18));

        Font labelFont = new Font("Segoe UI", Font.PLAIN, 11);
        Font valueFont = new Font("Segoe UI", Font.BOLD, 10);

        int idx = 0;
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            String key = entry.getKey();
            double val = entry.getValue();

            int barH = (int) Math.round((val / maxVal) * (chartH - 16));
            int x = padLeft + idx * slotW + (slotW - barW) / 2;
            int y = padTop + chartH - barH;

            // Batang grafik
            g2.setColor(barColor);
            g2.fillRoundRect(x, y, barW, barH, 6, 6);

            // Nilai di atas batang
            g2.setFont(valueFont);
            g2.setColor(UIHelper.TEXT_DARK);
            String valStr = formatJuta
                    ? df.format(val / 1_000_000.0) + " Jt"
                    : df.format(val) + unitSuffix;
            FontMetrics fmVal = g2.getFontMetrics();
            int vx = x + (barW - fmVal.stringWidth(valStr)) / 2;
            g2.drawString(valStr, vx, Math.max(padTop - 2, y - 5));

            // Label sumbu X
            g2.setFont(labelFont);
            g2.setColor(UIHelper.TEXT_MUTED);
            String shortKey = key.length() > 11 ? key.substring(0, 10) + "…" : key;
            FontMetrics fmLbl = g2.getFontMetrics();
            int lx = x + (barW - fmLbl.stringWidth(shortKey)) / 2;
            g2.drawString(shortKey, lx, padTop + chartH + 18);

            idx++;
        }

        g2.dispose();
    }
}