package com.my.first.facerecognation.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.my.first.facerecognation.databinding.FragmentAnalyticsBinding;
import com.my.first.facerecognation.model.EmotionRecord;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnalyticsFragment extends Fragment {

    private FragmentAnalyticsBinding binding;
    private EmotionViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAnalyticsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(EmotionViewModel.class);

        // Add loading state or initial empty charts
        setupEmptyCharts();

        viewModel.getAllRecords().observe(getViewLifecycleOwner(), records -> {
            if (binding != null) {
                updateCharts(records);
            }
        });
    }

    private void setupEmptyCharts() {
        binding.barChart.setNoDataText("No emotion data available yet.");
        binding.pieChart.setNoDataText("No emotion data available yet.");
        binding.barChart.invalidate();
        binding.pieChart.invalidate();
    }

    private void updateCharts(List<EmotionRecord> records) {
        if (binding == null) return;
        if (records == null || records.isEmpty()) {
            setupEmptyCharts();
            return;
        }

        try {
            Map<String, Integer> counts = new HashMap<>();
            for (EmotionRecord record : records) {
                String emotion = record.getEmotion();
                if (emotion == null) emotion = "Unknown";
                counts.put(emotion, counts.getOrDefault(emotion, 0) + 1);
            }

            setupBarChart(counts);
            setupPieChart(counts);
        } catch (Exception e) {
            Log.e("AnalyticsFragment", "Error updating charts", e);
        }
    }

    private void setupBarChart(Map<String, Integer> counts) {
        if (binding == null) return;
        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int i = 0;
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            entries.add(new BarEntry(i, entry.getValue().floatValue()));
            labels.add(entry.getKey());
            i++;
        }

        BarDataSet dataSet = new BarDataSet(entries, "Emotions");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextSize(10f);
        
        BarData barData = new BarData(dataSet);
        binding.barChart.setData(barData);
        
        XAxis xAxis = binding.barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(labels.size());
        
        binding.barChart.getDescription().setEnabled(false);
        binding.barChart.getLegend().setEnabled(true);
        binding.barChart.animateY(1000);
        binding.barChart.invalidate();
    }

    private void setupPieChart(Map<String, Integer> counts) {
        if (binding == null) return;
        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            entries.add(new PieEntry(entry.getValue().floatValue(), entry.getKey()));
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(ColorTemplate.COLORFUL_COLORS);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(12f);
        dataSet.setSliceSpace(3f);

        PieData pieData = new PieData(dataSet);
        binding.pieChart.setData(pieData);
        binding.pieChart.getDescription().setEnabled(false);
        binding.pieChart.setCenterText("Total Emotions");
        binding.pieChart.setHoleColor(Color.TRANSPARENT);
        binding.pieChart.animateXY(1000, 1000);
        binding.pieChart.invalidate();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
