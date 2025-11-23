package com.jignesh.messminder.ui.schedule;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.jignesh.messminder.DBHelper;
import com.jignesh.messminder.Utilities;
import com.jignesh.messminder.databinding.FragmentDashboardBinding;

public class DashboardFragment extends Fragment {
    private TextView monMenu, tueMenu, wedMenu, thuMenu, friMenu, satMenu, sunMenu;
    private TextView breakfastTitle, lunchTitle, dinnerTitle;
    private TextView monBreakfast, tueBreakfast, wedBreakfast, thuBreakfast, friBreakfast, satBreakfast, sunBreakfast;
    private TextView monLunch, tueLunch, wedLunch, thuLunch, friLunch, satLunch, sunLunch;
    private TextView monDinner, tueDinner, wedDinner, thuDinner, friDinner, satDinner, sunDinner;
    private FragmentDashboardBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        DashboardViewModel dashboardViewModel =
                new ViewModelProvider(this).get(DashboardViewModel.class);

        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // Initialize TextViews for Breakfast
        monBreakfast = binding.monBreakfast;
        tueBreakfast = binding.tueBreakfast;
        wedBreakfast = binding.wedBreakfast;
        thuBreakfast = binding.thuBreakfast;
        friBreakfast = binding.friBreakfast;
        satBreakfast = binding.satBreakfast;
        sunBreakfast = binding.sunBreakfast;

        // Initialize TextViews for Lunch
        monLunch = binding.monLunch;
        tueLunch = binding.tueLunch;
        wedLunch = binding.wedLunch;
        thuLunch = binding.thuLunch;
        friLunch = binding.friLunch;
        satLunch = binding.satLunch;
        sunLunch = binding.sunLunch;

        // Initialize TextViews for Dinner
        monDinner = binding.monDinner;
        tueDinner = binding.tueDinner;
        wedDinner = binding.wedDinner;
        thuDinner = binding.thuDinner;
        friDinner = binding.friDinner;
        satDinner = binding.satDinner;
        sunDinner = binding.sunDinner;

        // Load all menu data
        loadAllMenuData();

        try {
            String email = Utilities.getEmail(requireContext());
        } catch (Exception e) {
            Toast.makeText(requireContext(), e.toString(), Toast.LENGTH_SHORT).show();
        }

        return root;
    }

    private void loadAllMenuData() {
        DBHelper db = new DBHelper(getContext());

        // Load Breakfast menus
        loadMealData(db, "breakfast",
                monBreakfast, tueBreakfast, wedBreakfast, thuBreakfast,
                friBreakfast, satBreakfast, sunBreakfast);

        // Load Lunch menus
        loadMealData(db, "lunch",
                monLunch, tueLunch, wedLunch, thuLunch,
                friLunch, satLunch, sunLunch);

        // Load Dinner menus
        loadMealData(db, "dinner",
                monDinner, tueDinner, wedDinner, thuDinner,
                friDinner, satDinner, sunDinner);
    }

    private void loadMealData(DBHelper db, String mealType,
                              TextView mon, TextView tue, TextView wed, TextView thu,
                              TextView fri, TextView sat, TextView sun) {

        String[] days = {"monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday"};
        TextView[] textViews = {mon, tue, wed, thu, fri, sat, sun};

        for (int i = 0; i < days.length; i++) {
            String menuData = db.getSetting(days[i] + "_" + mealType);
            textViews[i].setText(menuData != null && !menuData.isEmpty() ? menuData : "No menu set");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}