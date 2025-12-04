package org.jokimax.mortgage.UI;

import org.jokimax.mortgage.model.Payment;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import java.util.List;

/**
 * Sugeneruoja grafikus, vaizduojančius paskolos mokėjimų struktūrą (palūkanos ir pagrindinė suma).
 */
public class PaymentChart {

    /** @param records mokėjimų sąrašas, iš kurio kuriamas grafikas */
    public PaymentChart(List<Payment> records) {
        createChartUI(records);
    }

    /** Sukuria ir parodo grafikinę vartotojo sąsają su stulpeline diagrama. */
    private void createChartUI(List<Payment> records) {
        JFrame chartFrame = new JFrame("Loan Charts");
        chartFrame.setSize(800, 600);

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        for (Payment p : records) {
            dataset.addValue(p.getInterestAmount(), "Interest", p.getDate());
            dataset.addValue(p.getPrincipalAmount(), "Principal", p.getDate());
        }

        JFreeChart chart = ChartFactory.createStackedBarChart(
                "Loan payments",
                "Date",
                "Amount",
                dataset
        );

        ChartPanel chartPanel = new ChartPanel(chart);
        chartFrame.add(chartPanel);
        chartFrame.setVisible(true);
    }
}
