package com.example.creative_learn.ui.explore;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creative_learn.MainActivity;
import com.example.creative_learn.R;
import com.example.creative_learn.adapters.CourseAdapter;
import com.example.creative_learn.database.DatabaseHelper;
import com.example.creative_learn.models.Course;
import com.example.creative_learn.utils.SessionManager;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ExploreFragment extends Fragment {
    private CourseAdapter courseAdapter;
    private ProgressBar progressBar;
    private RecyclerView recyclerView;
    private Handler mainHandler = new Handler(Looper.getMainLooper());
    private ExecutorService executorService = Executors.newSingleThreadExecutor();
    private String userEmail;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_explore, container, false);

        progressBar = root.findViewById(R.id.progressBar);
        recyclerView = root.findViewById(R.id.coursesRecyclerView);

        SessionManager sessionManager = new SessionManager(requireContext());
        userEmail = sessionManager.getUserEmail();

        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        }

        loadCourses();

        return root;
    }

    private void setupRecyclerView(List<Course> courses) {
        if (recyclerView != null && isAdded()) {
            courseAdapter = new CourseAdapter(courses, course -> {
                // Collapse search before navigating
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).collapseSearch();
                }

                Bundle args = new Bundle();
                args.putString("title", course.getTitle());
                args.putString("url", course.getUrl());
                args.putInt("thumbnail", course.getThumbnailResId());

                Navigation.findNavController(requireView())
                    .navigate(R.id.nav_course_details, args);
            });

            courseAdapter.setBookmarkListener((course, position) -> {
                executorService.execute(() -> {
                    DatabaseHelper db = new DatabaseHelper(requireContext());
                    db.toggleBookmark(userEmail, course.getId());
                    boolean nowBookmarked = db.isBookmarked(userEmail, course.getId());
                    db.close();

                    mainHandler.post(() -> {
                        if (isAdded()) {
                            course.setBookmarked(nowBookmarked);
                            courseAdapter.notifyItemChanged(position);
                            Toast.makeText(requireContext(),
                                nowBookmarked ? "⭐ Bookmarked!" : "Bookmark removed",
                                Toast.LENGTH_SHORT).show();
                        }
                    });
                });
            });

            recyclerView.setAdapter(courseAdapter);
        }
    }

    private void loadCourses() {
        if (progressBar != null) {
            progressBar.setVisibility(View.VISIBLE);
        }

        executorService.execute(() -> {
            DatabaseHelper databaseHelper = new DatabaseHelper(requireContext());
            List<Course> courses = databaseHelper.getAllCourses();

            // Load progress and bookmark status for each course
            for (Course course : courses) {
                int total = databaseHelper.getTotalSections(course.getTitle());
                int completed = 0; // Video progress monitoring system is disabled
                course.setTotalLessons(total);
                course.setCompletedLessons(completed);
                course.setBookmarked(databaseHelper.isBookmarked(userEmail, course.getId()));
            }
            databaseHelper.close();

            mainHandler.post(() -> {
                if (isAdded()) {
                    for (Course course : courses) {
                        android.util.Log.d("E_LEARNING_DEBUG", "Course title: " + course.getTitle() + " Thumbnail ID: " + course.getThumbnailResId());
                    }
                    setupRecyclerView(courses);
                    if (progressBar != null) {
                        progressBar.setVisibility(View.GONE);
                    }
                }
            });
        });
    }

    public void filterCourses(String query) {
        if (courseAdapter != null) {
            courseAdapter.filter(query);
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}