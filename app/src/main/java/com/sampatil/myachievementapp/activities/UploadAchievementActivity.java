package com.sampatil.myachievementapp.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.sampatil.myachievementapp.api.ApiClient;
import com.sampatil.myachievementapp.api.StorageApiService;
import com.sampatil.myachievementapp.api.SupabaseApiService;
import com.sampatil.myachievementapp.databinding.ActivityUploadAchievementBinding;
import com.sampatil.myachievementapp.models.Achievement;
import com.sampatil.myachievementapp.models.User;
import com.sampatil.myachievementapp.utils.Constants;
import com.sampatil.myachievementapp.utils.SessionManager;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Calendar;
import java.util.List;
import java.util.UUID;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class UploadAchievementActivity extends AppCompatActivity {
    private ActivityUploadAchievementBinding binding;
    private SessionManager sessionManager;
    private SupabaseApiService apiService;
    private StorageApiService storageApiService;

    private String selectedDate = "";
    private Uri selectedFileUri = null;
    private String selectedFileName = "";
    private List<User> teachersList;

    private final ActivityResultLauncher<Intent> filePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedFileUri = result.getData().getData();
                    selectedFileName = getFileName(selectedFileUri);
                    binding.tvFilename.setText(selectedFileName);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUploadAchievementBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        Retrofit retrofit = ApiClient.getClient();
        apiService = retrofit.create(SupabaseApiService.class);
        storageApiService = retrofit.create(StorageApiService.class);

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Academic", "Sports", "Cultural", "Other"});
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerCategory.setAdapter(categoryAdapter);

        loadTeachers();

        binding.btnDate.setOnClickListener(v -> showDatePicker());

        binding.btnFile.setOnClickListener(v -> openFilePicker());

        binding.btnSubmit.setOnClickListener(v -> submitAchievement());
    }

    private void loadTeachers() {
        showLoading(true);
        String authHeader = "Bearer " + sessionManager.getToken();
        apiService.getTeachers(authHeader, "eq.teacher", "id,name").enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    teachersList = response.body();
                    ArrayAdapter<User> teacherAdapter = new ArrayAdapter<>(UploadAchievementActivity.this,
                            android.R.layout.simple_spinner_item, teachersList);
                    teacherAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    binding.spinnerTeacher.setAdapter(teacherAdapter);
                } else {
                    Toast.makeText(UploadAchievementActivity.this, "Failed to load teachers", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
                showLoading(false);
                Toast.makeText(UploadAchievementActivity.this, "Error loading teachers", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, month1, dayOfMonth) -> {
                    selectedDate = year1 + "-" + (month1 + 1) + "-" + dayOfMonth;
                    binding.btnDate.setText(selectedDate);
                }, year, month, day);
        datePickerDialog.show();
    }

    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        String[] mimeTypes = {"image/*", "application/pdf"};
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
        filePickerLauncher.launch(intent);
    }

    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (index != -1) {
                        result = cursor.getString(index);
                    }
                }
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) {
                result = result.substring(cut + 1);
            }
        }
        return result;
    }

    private void submitAchievement() {
        String title = binding.etTitle.getText().toString().trim();
        String description = binding.etDescription.getText().toString().trim();
        String category = binding.spinnerCategory.getSelectedItem().toString();
        User selectedTeacher = (User) binding.spinnerTeacher.getSelectedItem();

        if (title.isEmpty() || description.isEmpty() || selectedDate.isEmpty() || selectedTeacher == null || selectedFileUri == null) {
            Toast.makeText(this, "Please complete all fields and select a file", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);

        try {
            InputStream inputStream = getContentResolver().openInputStream(selectedFileUri);
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            int nRead;
            byte[] data = new byte[16384];
            while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
                buffer.write(data, 0, nRead);
            }
            byte[] fileBytes = buffer.toByteArray();
            
            String mimeType = getContentResolver().getType(selectedFileUri);
            if (mimeType == null) mimeType = "application/octet-stream";
            
            RequestBody requestBody = RequestBody.create(MediaType.parse(mimeType), fileBytes);
            
            String fileExt = selectedFileName.substring(selectedFileName.lastIndexOf("."));
            String uuidFilename = UUID.randomUUID().toString() + fileExt;

            String authHeader = "Bearer " + sessionManager.getToken();

            storageApiService.uploadFile(authHeader, uuidFilename, mimeType, requestBody).enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    if (response.isSuccessful()) {
                        String publicUrl = Constants.SUPABASE_URL + "storage/v1/object/public/achievements-files/" + uuidFilename;
                        saveAchievementData(title, category, description, selectedTeacher.getId(), publicUrl);
                    } else {
                        showLoading(false);
                        try {
                            String errorMsg = response.errorBody() != null ? response.errorBody().string() : "File upload failed";
                            Toast.makeText(UploadAchievementActivity.this, "Error " + response.code() + ": " + errorMsg, Toast.LENGTH_LONG).show();
                        } catch (Exception e) {
                            Toast.makeText(UploadAchievementActivity.this, "Failed with Code: " + response.code(), Toast.LENGTH_SHORT).show();
                        }
                    }
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    showLoading(false);
                    Toast.makeText(UploadAchievementActivity.this, "File upload error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });

        } catch (Exception e) {
            showLoading(false);
            Toast.makeText(this, "Error reading file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void saveAchievementData(String title, String category, String description, String teacherId, String fileUrl) {
        String authHeader = "Bearer " + sessionManager.getToken();
        Achievement achievement = new Achievement(
                sessionManager.getUid(),
                teacherId,
                title,
                category,
                description,
                selectedDate,
                fileUrl,
                "pending"
        );

        apiService.createAchievement(authHeader, "return=minimal", achievement).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                showLoading(false);
                if (response.isSuccessful()) {
                    Toast.makeText(UploadAchievementActivity.this, "Achievement uploaded successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(UploadAchievementActivity.this, "Failed to save achievement data", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                showLoading(false);
                Toast.makeText(UploadAchievementActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.scrollView.setVisibility(isLoading ? View.GONE : View.VISIBLE);
    }
}
