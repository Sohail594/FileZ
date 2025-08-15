package com.zedai.filez.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.zedai.filez.MainActivity;
import com.zedai.filez.R;
import com.zedai.filez.adapters.SearchResultAdapter;
import com.zedai.filez.model.SearchResult;

import java.util.ArrayList;
import java.util.List;

public class SearchResultsFragment extends Fragment {

    private final List<SearchResult> results = new ArrayList<>();
    private RecyclerView recyclerView;
    private TextView emptyText;
    private ProgressBar progressBar;
    private SearchResultAdapter adapter;

    public void updateResults(List<SearchResult> newResults) {
        results.clear();
        results.addAll(newResults);
        if (adapter != null) adapter.notifyDataSetChanged();

        progressBar.setVisibility(View.GONE);
        recyclerView.setVisibility(results.isEmpty() ? View.GONE : View.VISIBLE);
        emptyText.setVisibility(results.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search_results, container, false);

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        recyclerView = view.findViewById(R.id.searchResultsRecyclerView);
        emptyText = view.findViewById(R.id.emptyText);
        progressBar = view.findViewById(R.id.searchProgressBar); // add this in XML

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new SearchResultAdapter(results, getContext());
        recyclerView.setAdapter(adapter);

        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        emptyText.setVisibility(View.GONE);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).setToolbarTitle("Search Results");
            ((MainActivity) getActivity()).setToolbarMenu(0);
        }
    }
}
