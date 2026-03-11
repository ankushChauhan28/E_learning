package com.example.creative_learn.ui.coursedetails;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.creative_learn.R;
import com.example.creative_learn.adapters.CourseSectionAdapter;
import com.example.creative_learn.database.DatabaseHelper;
import com.example.creative_learn.models.CourseSection;

import java.util.List;
import java.util.ArrayList;

public class CourseDetailsFragment extends Fragment {
    private String courseTitleStr;
    private TextView courseTitleView;
    private ImageView courseHeaderImage;
    private DatabaseHelper databaseHelper;
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        databaseHelper = new DatabaseHelper(requireContext());
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_course_details, container, false);

        courseHeaderImage = root.findViewById(R.id.courseHeaderImage);
        courseTitleView = root.findViewById(R.id.courseTitle);

        if (getArguments() != null) {
            courseTitleStr = getArguments().getString("title");
            int thumbnailResId = getArguments().getInt("thumbnail", R.drawable.c_img);

            if (courseTitleView != null) {
                courseTitleView.setText(courseTitleStr);
            }
            if (courseHeaderImage != null && thumbnailResId != 0) {
                com.bumptech.glide.Glide.with(this)
                    .load(thumbnailResId)
                    .into(courseHeaderImage);
            }
            setupRecyclerView(root);
        }

        return root;
    }

    private void setupRecyclerView(View root) {
        RecyclerView recyclerView = root.findViewById(R.id.coursesRecyclerView);
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            // Fetch sections dynamically from DatabaseHelper
            List<CourseSection> sections = databaseHelper.getCourseSections(courseTitleStr);
            CourseSectionAdapter adapter = new CourseSectionAdapter(sections, this::onSectionClick);
            recyclerView.setAdapter(adapter);
        }
    }

    private void setupHeaderImage(String courseTitle) {
        if (courseHeaderImage != null) {
            int imageResId = getHeaderImageForCourse(courseTitle);
            courseHeaderImage.setImageResource(imageResId);
        }
    }

    private int getHeaderImageForCourse(String courseTitle) {
        switch (courseTitle) {
            case "C Language Tutorials":
                return R.drawable.c_img;
            case "Data Structures & Algorithms":
                return R.drawable.dsa_img;
            case "Java Tutorials For Beginners":
                return R.drawable.java_img;
            case "C++ Tutorials For Beginners":
                return R.drawable.cpp_img;
            case "Introduction to Python":
                return R.drawable.python_img;
            case "Basics Of Artificial Intelligence":
                return R.drawable.ai_img;
            case "Introduction to Machine Learning":
                return R.drawable.ml_img;
            case "Web Development Tutorials For Beginners":
                return R.drawable.web_img;
            default:
                return R.drawable.ic_courses;
        }
    }

    private void onSectionClick(CourseSection section) {
        // Quiz feature has been removed
    }

    // Hardcoded getSectionsForCourse method removed as sections are now fetched from DB directly.
} 
