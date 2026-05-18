package mta.computers.taskmanagerapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.parse.ParseUser;

public class ProfileFragment extends Fragment {

    private static final String PREF_AVATAR = "selected_avatar";

    private static final String[] EMOJIS = {
            "🐱", "🐶", "🐸", "🦊",
            "🐼", "🦁", "🐧", "🦋",
            "🌸", "🌟", "🦄", "🐬",
            "🦅", "🐉", "🌵", "🐙"
    };

    private static final String[] COLORS = {
            "#FF8C42", "#FFD166", "#06D6A0", "#EF6C00",
            "#78909C", "#F9A825", "#42A5F5", "#AB47BC",
            "#F48FB1", "#FFCA28", "#CE93D8", "#29B6F6",
            "#5C6BC0", "#EF5350", "#66BB6A", "#EC407A"
    };

    private TextView profileName, profileEmail, profilePicTV;
    private Button logoutBtn, settingsBtn;
    private SharedPreferences prefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        profileName = view.findViewById(R.id.idTVProfileName);
        profileEmail = view.findViewById(R.id.idTVProfileEmail);
        profilePicTV = view.findViewById(R.id.idTVProfilePic);
        logoutBtn = view.findViewById(R.id.idBtnLogout);
        settingsBtn = view.findViewById(R.id.idBtnSettings);
        Button fabChange = view.findViewById(R.id.idFABChangeAvatar);

        prefs = requireActivity().getSharedPreferences("Settings", Context.MODE_PRIVATE);

        ParseUser currentUser = ParseUser.getCurrentUser();
        if (currentUser != null) {
            profileName.setText(currentUser.getUsername());
            profileEmail.setText(currentUser.getEmail());
        }

        applyAvatar();

        fabChange.setOnClickListener(v -> showAvatarPicker());
        view.findViewById(R.id.idCardAvatar).setOnClickListener(v -> showAvatarPicker());

        logoutBtn.setOnClickListener(v -> {
            ParseUser.logOutInBackground(e -> {
                if (e == null) {
                    Toast.makeText(getContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();
                    Intent i = new Intent(getContext(), MainActivity.class);
                    startActivity(i);
                    requireActivity().finish();
                }
            });
        });

        settingsBtn.setOnClickListener(v -> {
            FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
            transaction.replace(R.id.idFragmentContainer, new SettingsFragment());
            transaction.addToBackStack(null);
            transaction.commit();
        });

        return view;
    }

    private void applyAvatar() {
        int index = prefs.getInt(PREF_AVATAR, 0);
        profilePicTV.setText(EMOJIS[index]);
    }

    private void showAvatarPicker() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View sheetView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_avatar_picker, null);
        dialog.setContentView(sheetView);

        int currentIndex = prefs.getInt(PREF_AVATAR, 0);
        RecyclerView rv = sheetView.findViewById(R.id.idRVAvatars);
        rv.setLayoutManager(new GridLayoutManager(requireContext(), 4));

        AvatarAdapter adapter = new AvatarAdapter(requireContext(), EMOJIS, COLORS, currentIndex, index -> {
            prefs.edit().putInt(PREF_AVATAR, index).apply();
            profilePicTV.setText(EMOJIS[index]);
            dialog.dismiss();
        });
        rv.setAdapter(adapter);

        dialog.show();
    }
}
