import java.util.ArrayList;
import java.util.List;

import net.sf.jasperreports.charts.JRChart;
import net.sf.jasperreports.charts.JRChartCustomizer;
import org.jfree.chart.JFreeChart;

public class ChartCapture implements JRChartCustomizer {
    static final List<JFreeChart> CHARTS = new ArrayList<>();

    @Override
    public void customize(JFreeChart chart, JRChart jasperChart) {
        CHARTS.add(chart);
    }
}
