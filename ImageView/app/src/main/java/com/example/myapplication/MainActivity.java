package com.example.myapplication;

import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ImageView imageView;
    private Button btnPrev;
    private Button btnNext;

    private HorizontalScrollView thumbScroll;
    private LinearLayout thumbnailsRow;
    private final List<ImageView> thumbnailViews = new ArrayList<>();

    private final int[] images = new int[]{
            R.drawable.image1,
            R.drawable.image2,
            R.drawable.image3
    };

    private int idx = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        imageView = findViewById(R.id.imageView);
        btnPrev = findViewById(R.id.btnPrev);
        btnNext = findViewById(R.id.btnNext);
        thumbScroll = findViewById(R.id.thumbScroll);
        thumbnailsRow = findViewById(R.id.thumbnailsRow);

        if (savedInstanceState != null) {
            idx = savedInstanceState.getInt("idx", 0);
        }

        btnPrev.setOnClickListener(v -> {
            if (idx > 0) {
                idx--;
                show(-1);
                centerThumb(idx);
            }
        });

        btnNext.setOnClickListener(v -> {
            if (idx < images.length - 1) {
                idx++;
                show(+1);
                centerThumb(idx);
            }
        });

        buildThumbnails();
        show(0);        // initial
        centerThumb(idx);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("idx", idx);
    }

    private void show(int direction) {
        int w = imageView.getWidth() > 0
                ? imageView.getWidth()
                : getResources().getDisplayMetrics().widthPixels;
        int h = imageView.getHeight() > 0
                ? imageView.getHeight()
                : (w * 9 / 16);

        Glide.with(this)
                .load(images[idx])
                .override(w, h)
                .centerCrop()
                .into(imageView);

        int animRes;
        if (direction > 0) {
            animRes = R.anim.slide_in_right;
        } else if (direction < 0) {
            animRes = R.anim.slide_in_left;
        } else {
            animRes = 0;
        }

        if (animRes != 0) {
            Animation anim = AnimationUtils.loadAnimation(this, animRes);
            imageView.startAnimation(anim);
        }

        btnPrev.setEnabled(idx > 0);
        btnNext.setEnabled(idx < images.length - 1);

        updateThumbSelection();
    }

    private void buildThumbnails() {
        thumbnailsRow.removeAllViews();
        thumbnailViews.clear();

        int size = getResources().getDimensionPixelSize(R.dimen.thumb_size);
        int margin = dp(6);

        for (int i = 0; i < images.length; i++) {
            final int index = i;
            int resId = images[i];

            ImageView iv = new ImageView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
            lp.setMargins(margin, margin, margin, margin);
            iv.setLayoutParams(lp);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setBackground(ContextCompat.getDrawable(this, R.drawable.thumb_bg));
            iv.setForeground(ContextCompat.getDrawable(
                    this,
                    android.R.drawable.list_selector_background
            ));
            iv.setClickable(true);
            iv.setFocusable(true);

            iv.setOnClickListener(v -> {
                if (index == idx) return;

                int dir = (index > idx) ? 1 : -1;
                idx = index;
                show(dir);
                centerThumb(index);
            });

            Glide.with(this)
                    .load(resId)
                    .override(size, size)
                    .centerCrop()
                    .into(iv);

            thumbnailsRow.addView(iv);
            thumbnailViews.add(iv);
        }

        updateThumbSelection();
    }

    private void updateThumbSelection() {
        for (int i = 0; i < thumbnailViews.size(); i++) {
            ImageView iv = thumbnailViews.get(i);
            iv.setBackground(ContextCompat.getDrawable(
                    this,
                    (i == idx) ? R.drawable.thumb_bg_selected : R.drawable.thumb_bg
            ));
        }
    }

    private void centerThumb(final int index) {
        if (index < 0 || index >= thumbnailViews.size()) return;

        final ImageView child = thumbnailViews.get(index);
        thumbScroll.post(() -> {
            int target = child.getLeft() - (thumbScroll.getWidth() - child.getWidth()) / 2;
            if (target < 0) target = 0;
            thumbScroll.smoothScrollTo(target, 0);
        });
    }

    private int dp(int v) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(v * density);
    }
}
