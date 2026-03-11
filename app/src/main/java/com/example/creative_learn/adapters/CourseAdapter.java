package com.example.creative_learn.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creative_learn.R;
import com.example.creative_learn.models.Course;

import java.util.List;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.ViewHolder> {
    private List<Course> courses;
    private List<Course> fullList;
    private OnCourseClickListener listener;
    private OnBookmarkClickListener bookmarkListener;

    public interface OnCourseClickListener {
        void onCourseClick(Course course);
    }

    public interface OnBookmarkClickListener {
        void onBookmarkClick(Course course, int position);
    }

    public CourseAdapter(List<Course> courses, OnCourseClickListener listener) {
        this.courses = courses;
        this.fullList = new java.util.ArrayList<>(courses);
        this.listener = listener;
    }

    public void filter(String text) {
        courses.clear();
        if (text.isEmpty()) {
            courses.addAll(fullList);
        } else {
            text = text.toLowerCase();
            for (Course course : fullList) {
                if (course.getTitle().toLowerCase().contains(text) || 
                    (course.getDescription() != null && course.getDescription().toLowerCase().contains(text))) {
                    courses.add(course);
                }
            }
        }
        notifyDataSetChanged();
    }

    public void updateList(List<Course> newList) {
        this.fullList = new java.util.ArrayList<>(newList);
        this.courses = newList;
        notifyDataSetChanged();
    }

    public void setBookmarkListener(OnBookmarkClickListener bookmarkListener) {
        this.bookmarkListener = bookmarkListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_course, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Course course = courses.get(position);
        holder.bind(course);
    }

    @Override
    public int getItemCount() {
        return courses.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView titleText, descriptionText, progressText;
        ImageView thumbnailImage;
        ImageButton bookmarkButton;
        ProgressBar courseProgressBar;
        LinearLayout progressSection;

        ViewHolder(View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.courseTitle);
            descriptionText = itemView.findViewById(R.id.courseDescription);
            thumbnailImage = itemView.findViewById(R.id.courseThumbnail);
            bookmarkButton = itemView.findViewById(R.id.bookmarkButton);
            courseProgressBar = itemView.findViewById(R.id.courseProgressBar);
            progressText = itemView.findViewById(R.id.progressText);
            progressSection = itemView.findViewById(R.id.progressSection);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onCourseClick(courses.get(position));
                }
            });

            bookmarkButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && bookmarkListener != null) {
                    bookmarkListener.onBookmarkClick(courses.get(position), position);
                }
            });
        }

        void bind(Course course) {
            titleText.setText(course.getTitle());
            if (descriptionText != null) {
                descriptionText.setText(course.getDescription());
            }

            com.bumptech.glide.Glide.with(itemView.getContext()).clear(thumbnailImage);
            com.bumptech.glide.Glide.with(itemView.getContext())
                .load(course.getThumbnailResId())
                .placeholder(R.drawable.ic_courses)
                .error(R.drawable.ic_courses)
                .into(thumbnailImage);

            // Bookmark icon
            bookmarkButton.setImageResource(
                course.isBookmarked()
                    ? android.R.drawable.btn_star_big_on
                    : android.R.drawable.btn_star_big_off
            );

            // Progress bar
            if (course.getTotalLessons() > 0) {
                progressSection.setVisibility(View.VISIBLE);
                courseProgressBar.setMax(100);
                courseProgressBar.setProgress(course.getProgressPercent());
                progressText.setText(course.getCompletedLessons() + "/" + course.getTotalLessons() + " lessons completed");
            } else {
                progressSection.setVisibility(View.GONE);
            }
        }
    }
}