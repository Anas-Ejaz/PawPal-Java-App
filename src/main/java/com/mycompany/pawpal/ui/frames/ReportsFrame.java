package com.mycompany.pawpal.ui.frames;

import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.data.SampleData.Doctor;
import com.mycompany.pawpal.data.SampleData.Species;
import com.mycompany.pawpal.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Clinic reports with clean Graphics2D bar charts (pure Java Swing).
 */
public class ReportsFrame extends BaseInternalFrame {

    private final JPanel content = new JPanel(new BorderLayout(14, 14));

    public ReportsFrame() {
        super("Reports & Charts", 820, 500);
        content.setBackground(Theme.BG_PANEL);
        content.setBorder(new EmptyBorder(16, 18, 16, 18));
        setContentPane(content);
        refreshData();
    }

    @Override
    public void refreshData() {
        content.removeAll();
        content.add(Theme.titleLabel("Clinic Reports & Analytics"), BorderLayout.NORTH);

        JPanel charts = new JPanel(new GridLayout(1, 2, 16, 0));
        charts.setOpaque(false);

        Map<String, Integer> bySpecies = new LinkedHashMap<>();
        for (Species sp : Species.values()) {
            int count = (int) SampleData.PETS.stream().filter(p -> p.species == sp).count();
            bySpecies.put(sp.name(), count);
        }
        charts.add(new BarChartPanel("Patients by Species", bySpecies, Theme.PRIMARY));

        Map<String, Integer> byDoctor = new LinkedHashMap<>();
        for (Doctor d : SampleData.DOCTORS) {
            byDoctor.put(d.name.replace("Dr. ", ""), SampleData.approvedFor(d).size());
        }
        charts.add(new BarChartPanel("Today's Approved Visits / Doctor", byDoctor, Theme.SUCCESS));

        content.add(charts, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    private static class BarChartPanel extends JPanel {
        private final String title;
        private final Map<String, Integer> data;
        private final Color barColor;

        BarChartPanel(String title, Map<String, Integer> data, Color barColor) {
            this.title = title;
            this.data = data;
            this.barColor = barColor;
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setFont(Theme.FONT_HEADER);
            g2.setColor(Theme.TEXT_DARK);
            g2.drawString(title, 18, 30);

            if (data.isEmpty()) { g2.dispose(); return; }
            int max = Math.max(1, data.values().stream().mapToInt(Integer::intValue).max().orElse(1));
            int left = 24, right = getWidth() - 24, top = 56, bottom = getHeight() - 48;
            int chartW = right - left;
            int chartH = bottom - top;
            int barW = Math.max(24, (chartW / data.size()) - 24);
            int step = chartW / data.size();

            int i = 0;
            for (Map.Entry<String, Integer> e : data.entrySet()) {
                int val = e.getValue();
                int h = (int) ((val / (double) max) * (chartH - 20));
                int x = left + i * step + (step - barW) / 2;
                int y = bottom - h;

                g2.setColor(barColor);
                g2.fillRoundRect(x, y, barW, h, 8, 8);

                g2.setColor(Theme.TEXT_DARK);
                g2.setFont(Theme.FONT_BOLD);
                g2.drawString(String.valueOf(val), x + barW / 2 - 4, y - 6);

                g2.setFont(Theme.FONT_SMALL);
                g2.setColor(Theme.TEXT_MUTED);
                g2.drawString(e.getKey(), x, bottom + 18);
                i++;
            }
            g2.dispose();
        }
    }
}
