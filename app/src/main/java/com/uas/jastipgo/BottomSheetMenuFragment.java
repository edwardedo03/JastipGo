package com.uas.jastipgo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.ArrayList;

public class BottomSheetMenuFragment extends BottomSheetDialogFragment {

    public static final String RESULT_KEY = "bottom_sheet_menu_result";
    public static final String RESULT_ITEM = "selected_item";
    private static final String ARG_TITLE = "title";
    private static final String ARG_ITEMS = "items";
    private static final String ARG_ICONS = "icons";

    public static BottomSheetMenuFragment newInstance(String title, ArrayList<String> items,
                                                       int[] icons) {
        BottomSheetMenuFragment fragment = new BottomSheetMenuFragment();
        Bundle args = new Bundle();
        args.putString(ARG_TITLE, title);
        args.putStringArrayList(ARG_ITEMS, items);
        args.putIntArray(ARG_ICONS, icons);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bottom_sheet_menu, container, false);
        Bundle args = requireArguments();
        ((TextView) view.findViewById(R.id.bottomSheetTitle)).setText(args.getString(ARG_TITLE));

        LinearLayout itemsContainer = view.findViewById(R.id.bottomSheetItems);
        ArrayList<String> items = args.getStringArrayList(ARG_ITEMS);
        int[] icons = args.getIntArray(ARG_ICONS);
        if (items != null) {
            for (int i = 0; i < items.size(); i++) {
                String item = items.get(i);
                View row = inflater.inflate(R.layout.bottom_sheet_menu_item, itemsContainer, false);
                ImageView icon = row.findViewById(R.id.bottomSheetItemIcon);
                if (icons != null && i < icons.length && icons[i] != 0) {
                    icon.setImageResource(icons[i]);
                } else {
                    icon.setVisibility(View.GONE);
                }
                ((TextView) row.findViewById(R.id.bottomSheetItemText)).setText(item);
                row.setContentDescription(item);
                row.setOnClickListener(clicked -> {
                    Bundle result = new Bundle();
                    result.putString(RESULT_ITEM, item);
                    getParentFragmentManager().setFragmentResult(RESULT_KEY, result);
                    dismiss();
                });
                itemsContainer.addView(row);
            }
        }
        return view;
    }
}
