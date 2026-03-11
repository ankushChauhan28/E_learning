package com.example.creative_learn.ui.search;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creative_learn.R;
import com.example.creative_learn.adapters.CourseAdapter;
import com.example.creative_learn.database.DatabaseHelper;
import com.example.creative_learn.models.Course;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SearchFragment extends Fragment {
    private CourseAdapter courseAdapter;
    private List<Course> allCourses;
    private List<Course> filteredCourses;
    
    private Handler mainHandler = new Handler(Looper.getMainLooper());
    private ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_search, container, false);

        allCourses = new ArrayList<>();
        filteredCourses = new ArrayList<>();

        setupSearchView(root);
        setupRecyclerView(root);
        loadCoursesFromDatabase();

        return root;
    }

    private void loadCoursesFromDatabase() {
        executorService.execute(() -> {
            DatabaseHelper databaseHelper = new DatabaseHelper(requireContext());
            List<Course> courses = databaseHelper.getAllCourses();
            
            mainHandler.post(() -> {
                if (isAdded()) {
                    allCourses.clear();
                    allCourses.addAll(courses);
                    filteredCourses.clear();
                    filteredCourses.addAll(courses);
                    
                    if (courseAdapter != null) {
                        courseAdapter.notifyDataSetChanged();
                    }
                }
            });
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }

    private void setupSearchView(View root) {
        SearchView searchView = root.findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterCourses(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterCourses(newText);
                return true;
            }
        });
    }

    private void setupRecyclerView(View root) {
        RecyclerView recyclerView = root.findViewById(R.id.searchResultsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        courseAdapter = new CourseAdapter(filteredCourses, course -> {
            try {
                Bundle args = new Bundle();
                args.putString("title", course.getTitle());
                args.putString("url", course.getUrl());
                args.putInt("thumbnail", course.getThumbnailResId());
                
                Navigation.findNavController(requireView()).navigate(R.id.nav_course_details, args);
            } catch (Exception e) {
                Toast.makeText(getContext(), "Unable to open course: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        recyclerView.setAdapter(courseAdapter);
    }

    private void filterCourses(String query) {
        filteredCourses.clear();
        
        if (query.isEmpty()) {
            filteredCourses.addAll(allCourses);
        } else {
            String lowerCaseQuery = query.toLowerCase();
            for (Course course : allCourses) {
                if (course.getTitle().toLowerCase().contains(lowerCaseQuery) ||
                    course.getDescription().toLowerCase().contains(lowerCaseQuery)) {
                    filteredCourses.add(course);
                }
            }
        }
        
        courseAdapter.notifyDataSetChanged();
    }
} 