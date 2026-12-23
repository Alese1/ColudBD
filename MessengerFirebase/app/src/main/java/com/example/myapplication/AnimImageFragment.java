package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class AnimImageFragment extends Fragment {

    private ImageView imageForLoaded;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_anime_image, container, false);
        Init(rootView);
        return rootView;
    }

    private void Init(View view) {
        imageForLoaded = view.findViewById(R.id.imageForLoaded);
        Animation animation = AnimationUtils.loadAnimation(requireContext(), R.anim.logo_rotate_animation);
        imageForLoaded.startAnimation(animation);
    }
}
