package com.my.first.facerecognation.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.my.first.facerecognation.databinding.FragmentHistoryBinding;

public class HistoryFragment extends Fragment {

    private FragmentHistoryBinding binding;
    private EmotionViewModel viewModel;
    private EmotionAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHistoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(EmotionViewModel.class);
        adapter = new EmotionAdapter();
        binding.historyRecyclerView.setAdapter(adapter);

        viewModel.getAllRecords().observe(getViewLifecycleOwner(), records -> {
            if (records == null || records.isEmpty()) {
                binding.emptyView.setVisibility(View.VISIBLE);
                binding.historyRecyclerView.setVisibility(View.GONE);
            } else {
                binding.emptyView.setVisibility(View.GONE);
                binding.historyRecyclerView.setVisibility(View.VISIBLE);
                adapter.submitList(records);
            }
        });

        binding.toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == com.my.first.facerecognation.R.id.action_delete_all) {
                viewModel.clearHistory();
                return true;
            }
            return false;
        });
        
        binding.toolbar.inflateMenu(com.my.first.facerecognation.R.menu.history_menu);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
