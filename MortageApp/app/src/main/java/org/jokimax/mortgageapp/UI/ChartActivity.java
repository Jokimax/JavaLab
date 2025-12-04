package org.jokimax.mortgageapp.UI;

import android.graphics.Color;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import org.jokimax.mortgageapp.R;
import org.jokimax.mortgageapp.model.Payment;
import java.util.ArrayList;
import java.util.List;

/**
 * Aktivumas skirtas parodyti paskolos mokėjimų grafiką (stulpelinė diagrama).
 */
public class ChartActivity extends AppCompatActivity {

    /**
     * Inicijuoja veiklą ir sukuria stulpelinę diagramą pagal perduotus mokėjimus.
     * @param savedInstanceState ankstesnės veiklos būsena
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chart);

        List<Payment> records = (List<Payment>) getIntent().getSerializableExtra("RECORDS");
        BarChart barChart = findViewById(R.id.barChart);

        List<BarEntry> entries = new ArrayList<>();

        for (int i = 0; i < records.size(); i++) {
            Payment p = records.get(i);
            float interest = p.getInterestAmount().floatValue();
            float principal = p.getPrincipalAmount().floatValue();
            entries.add(new BarEntry(i, new float[]{interest, principal}));
        }

        BarDataSet set = new BarDataSet(entries, "Payments");
        set.setStackLabels(new String[]{"Interest", "Principal"});
        set.setColors(Color.RED, Color.GREEN);

        BarData data = new BarData(set);
        barChart.setData(data);
        barChart.getDescription().setEnabled(false);
        barChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        barChart.invalidate();
    }
}