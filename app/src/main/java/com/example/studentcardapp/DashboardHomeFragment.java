package com.example.studentcardapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;

/**
 * Tab 0: DashboardHomeFragment
 * Displays the personalized student welcome banner and 2-column GridLayout
 * of module cards (preserving Assignment 2 & 3 GridLayout while adding Task 4 modules).
 */
public class DashboardHomeFragment extends Fragment {

    private static final String ARG_USER_NAME = "arg_user_name";
    private static final String ARG_USER_EMAIL = "arg_user_email";

    private String userName;
    private String userEmail;

    public static DashboardHomeFragment newInstance(String userName, String userEmail) {
        DashboardHomeFragment fragment = new DashboardHomeFragment();
        Bundle args = new Bundle();
        args.putString(ARG_USER_NAME, userName);
        args.putString(ARG_USER_EMAIL, userEmail);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            userName = getArguments().getString(ARG_USER_NAME, AuthManager.DEFAULT_NAME);
            userEmail = getArguments().getString(ARG_USER_EMAIL, AuthManager.DEFAULT_EMAIL);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvWelcome = view.findViewById(R.id.tvDashboardWelcome);
        MaterialCardView cardHeaderProfile = view.findViewById(R.id.cardHeaderProfile);
        MaterialCardView cardStudentCard = view.findViewById(R.id.cardStudentCard);
        MaterialCardView cardCourses = view.findViewById(R.id.cardCourses);
        MaterialCardView cardAttendance = view.findViewById(R.id.cardAttendance);
        MaterialCardView cardResults = view.findViewById(R.id.cardResults);
        MaterialCardView cardProfile = view.findViewById(R.id.cardProfile);
        MaterialCardView cardSettings = view.findViewById(R.id.cardSettings);
        MaterialCardView cardWebServices = view.findViewById(R.id.cardWebServices);
        MaterialCardView cardMiniBrowser = view.findViewById(R.id.cardMiniBrowser);
        MaterialCardView cardCampusMap = view.findViewById(R.id.cardCampusMap);
        MaterialCardView cardOcrScanner = view.findViewById(R.id.cardOcrScanner);

        tvWelcome.setText(getString(R.string.welcome_format, userName));

        View.OnClickListener profileClick = v -> {
            Intent intent = new Intent(requireContext(), ProfileActivity.class);
            intent.putExtra(AuthManager.EXTRA_USER_NAME, userName);
            intent.putExtra(AuthManager.EXTRA_USER_EMAIL, userEmail);
            startActivity(intent);
        };
        cardHeaderProfile.setOnClickListener(profileClick);
        cardProfile.setOnClickListener(profileClick);

        cardStudentCard.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), StudentCardActivity.class);
            intent.putExtra(AuthManager.EXTRA_USER_NAME, userName);
            intent.putExtra(AuthManager.EXTRA_USER_EMAIL, userEmail);
            startActivity(intent);
        });

        cardCourses.setOnClickListener(v -> selectDashboardTab(1));
        cardAttendance.setOnClickListener(v -> selectDashboardTab(2));
        cardResults.setOnClickListener(v -> selectDashboardTab(3));
        cardSettings.setOnClickListener(v -> CourseDialogHelper.showAppearanceSettingsDialog(requireContext()));

        cardWebServices.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), WebServicesActivity.class)));
        cardMiniBrowser.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), MiniBrowserActivity.class)));
        cardCampusMap.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), CampusMapActivity.class)));
        cardOcrScanner.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), OcrScannerActivity.class)));
    }

    private void selectDashboardTab(int tabIndex) {
        if (getActivity() instanceof DashboardActivity) {
            ((DashboardActivity) getActivity()).navigateToTab(tabIndex);
        }
    }
}
