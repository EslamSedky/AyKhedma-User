package com.aykhedma.view.settings;

import android.Manifest;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.net.Uri;
import android.preference.PreferenceManager;
import android.provider.MediaStore;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.OkHttpResponseAndJSONObjectRequestListener;
import com.androidnetworking.interfaces.OkHttpResponseListener;
import com.androidnetworking.interfaces.UploadProgressListener;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.api.API;
import com.aykhedma.helper.AppProvider;
import com.aykhedma.R;
import com.aykhedma.helper.Utils;
import com.aykhedma.model.Profile;
import com.aykhedma.view.home.HomeActivity;
import com.squareup.picasso.Picasso;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import okhttp3.Response;

public class PersonalInfoActivity extends AppCompatActivity implements View.OnClickListener {

    ImageView userIV;
    private ImageButton backImageButton;
    private Button saveButton , femaleButton, maleButton, uploadBtn;
    EditText firstNameET, lastNameET, phoneET, birthDateET, emailET;
    ProgressBar indicatorPB;

    Profile profile = new Profile();
    final Calendar calendar = Calendar.getInstance();
    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    
    String imgPath;
    Bitmap bitmap;
    
    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_personal_info);

        backImageButton = findViewById(R.id.backImageButton);
        backImageButton.setOnClickListener(this);

        saveButton = findViewById(R.id.saveButton);
        saveButton.setOnClickListener(this);

        uploadBtn = findViewById(R.id.uploadBtn);
        uploadBtn.setOnClickListener(this);

        femaleButton = findViewById(R.id.femaleButton);
        femaleButton.setOnClickListener(this);

        maleButton = findViewById(R.id.maleButton);
        maleButton.setOnClickListener(this);

        userIV = findViewById(R.id.userImageView);
        firstNameET = findViewById(R.id.firstNameET);
        lastNameET = findViewById(R.id.lastNameET);
        phoneET = findViewById(R.id.phoneET);
        birthDateET = findViewById(R.id.birthdateET);
        emailET = findViewById(R.id.emailET);

        indicatorPB = findViewById(R.id.indicatorPB);

        final DatePickerDialog.OnDateSetListener date = new DatePickerDialog.OnDateSetListener() {

            @Override
            public void onDateSet(DatePicker view, int year, int monthOfYear,
                                  int dayOfMonth) {
                // TODO Auto-generated method stub
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, monthOfYear);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateDateLbl();
            }

        };

        birthDateET.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                DatePickerDialog dialog = new DatePickerDialog(PersonalInfoActivity.this, date, calendar
                        .get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH));

                dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
                dialog.show();
            }
        });


        getProfileInfo();

    }

    @Override
    public void onClick(View v) {

        if (v == backImageButton) {
            finish();
        }
        else if (v == saveButton) {
            updateProfile();
        }
        else if (v == femaleButton) {
            femaleButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_picked_green)
                    ,null,null,null);
            maleButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_unpicked_dim)
                    ,null,null,null);
            femaleButton.setTextColor(getResources().getColor(R.color.colorAppGreen));
            maleButton.setTextColor(getResources().getColor(R.color.colorAppDark));
            profile.setGender(2);
        }
        else if (v == maleButton) {
            maleButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_picked_green)
                    ,null,null,null);
            femaleButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_unpicked_dim)
                    ,null,null,null);
            maleButton.setTextColor(getResources().getColor(R.color.colorAppGreen));
            femaleButton.setTextColor(getResources().getColor(R.color.colorAppDark));
            profile.setGender(1);
        }
        else if (v == uploadBtn) {

            if(!isGalleryPermissionGranted()){
                requestGalleryPermission();
            }
            else {
                pickImageFromGallery(111);
            }
        }

    }

    private void updateDateLbl() {
        birthDateET.setText(dateFormat.format(calendar.getTime()));
    }

    private void bindData() {

        Picasso.get()
                .load(API.SERVER + profile.getImg())
                .into(userIV);

        firstNameET.setText(profile.getFirstName());
        lastNameET.setText(profile.getLastName());
        phoneET.setText(profile.getPhone());
        birthDateET.setText(profile.getBirthDate());

        if (profile.getGender() == 1) {
            maleButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_picked_green)
                    ,null,null,null);
            femaleButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_unpicked_dim)
                    ,null,null,null);
            maleButton.setTextColor(getResources().getColor(R.color.colorAppGreen));
            femaleButton.setTextColor(getResources().getColor(R.color.colorAppDark));
        }
        else {
            femaleButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_picked_green)
                    ,null,null,null);
            maleButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_unpicked_dim)
                    ,null,null,null);
            femaleButton.setTextColor(getResources().getColor(R.color.colorAppGreen));
            maleButton.setTextColor(getResources().getColor(R.color.colorAppDark));
        }
    }

    private boolean validateData() {


        if (!Utils.isNetworkConnected(this)){
            Utils.showToast(getBaseContext(), getString(R.string.internet_error));
            return false;
        }

        String firstName = firstNameET.getText().toString().trim();
        String lastName = lastNameET.getText().toString().trim();
        String phone = phoneET.getText().toString().trim();
        String birthDate = birthDateET.getText().toString().trim();

        if (firstName.isEmpty()) {
            Utils.showToast(getBaseContext(), getString(R.string.enter_first_name));
            lockView(false);
            return false;
        }

        if (lastName.isEmpty()) {
            Utils.showToast(getBaseContext(), getString(R.string.enter_last_name));
            lockView(false);
            return false;
        }

        if (phone.isEmpty()) {
            Utils.showToast(getBaseContext(), getString(R.string.enter_phone_no));
            lockView(false);
            return false;
        }

        if (birthDate.isEmpty()) {
            Utils.showToast(getBaseContext(), getString(R.string.enter_birth_date));
            lockView(false);
            return false;
        }

        return true;
    }

    private void lockView(boolean lock) {

        firstNameET.setEnabled(!lock);
        lastNameET.setEnabled(!lock);
        phoneET.setEnabled(!lock);
        birthDateET.setEnabled(!lock);
        if (lock)
            indicatorPB.setVisibility(View.VISIBLE);
        else
            indicatorPB.setVisibility(View.GONE);
    }

    private void getProfileInfo() {

        lockView(true);

        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(this).getString("token", "");

        ANRequest.GetRequestBuilder getRequestBuilder = AndroidNetworking.get(API.PROFILE_INFO);

        getRequestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addHeaders("Content-Type", "application/json")
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .build()
                .getAsOkHttpResponse(new OkHttpResponseListener() {
                    @Override
                    public void onResponse(Response response) {


                        if (response.isSuccessful()) {

                            try {
                                JSONObject jsonObject = new JSONObject(response.body().string());
                                Log.d("profileRes", jsonObject.toString());

                                JSONObject userObj = jsonObject.getJSONObject("user");

                                profile.setId(userObj.getInt("id"));
                                if (userObj.has("first_name") && !userObj.get("first_name").toString().equals("null"))
                                    profile.setFirstName(userObj.getString("first_name"));

                                if (userObj.has("last_name") && !userObj.get("last_name").toString().equals("null"))
                                    profile.setLastName(userObj.getString("last_name"));

                                if (userObj.has("email") && !userObj.get("email").toString().equals("null"))
                                    profile.setEmail(userObj.getString("email"));

                                if (userObj.has("birthdate") && !userObj.get("birthdate").toString().equals("null")) {
                                    profile.setBirthDate(userObj.getString("birthdate"));

                                    Date date = dateFormat.parse(profile.getBirthDate());
                                    calendar.setTime(date);
                                }

                                if (userObj.has("phone") && !userObj.get("phone").toString().equals("null"))
                                    profile.setPhone(userObj.getString("phone"));

                                if (userObj.has("image") && !userObj.get("image").toString().equals("null"))
                                    profile.setImg(userObj.getString("image"));

                                if (userObj.has("gender") && !userObj.get("gender").toString().equals("null"))
                                    profile.setGender(userObj.getInt("gender"));

                                if (userObj.has("type") && !userObj.get("type").toString().equals("null"))
                                    profile.setType(userObj.getInt("type"));

                                if (userObj.has("notification") && !userObj.get("notification").toString().equals("null"))
                                    profile.setNotification(userObj.getInt("notification"));


                            } catch (JSONException e) {
                                e.printStackTrace();
                            } catch (IOException e) {
                                e.printStackTrace();
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }

                            bindData();
                            lockView(false);

                        }
                    }

                    @Override
                    public void onError(ANError anError) {

                        lockView(false);
                        Log.d("pointsErr", anError.getErrorDetail());
//                        Toast.makeText(getBaseContext(), getString(R.string.something_wrong), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void updateProfile() {

        lockView(true);

        if (!validateData())
            return;

        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(this).getString("token", "");

        ANRequest.PostRequestBuilder postRequestBuilder = AndroidNetworking.post(API.PROFILE_INFO);

        postRequestBuilder
                .addHeaders("Accept", "application/json")
                .addHeaders("Content-Type", "application/json")
                .addHeaders("auth", token)
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addBodyParameter("first_name", firstNameET.getText().toString())
                .addBodyParameter("last_name", lastNameET.getText().toString())
                .addBodyParameter("birthdate", birthDateET.getText().toString())
                .addBodyParameter("phone", phoneET.getText().toString())
                .addBodyParameter("email", emailET.getText().toString())
                .addBodyParameter("gender", String.valueOf(profile.getGender()))
                .setPriority(Priority.HIGH)
                .setTag("profile")
                .build()
                .getAsOkHttpResponseAndJSONObject(new OkHttpResponseAndJSONObjectRequestListener() {
                    @Override
                    public void onResponse(Response okHttpResponse, JSONObject response) {

                        Log.d("resProfile", response.toString());

                        try {
                            if (response.has("success") && response.getBoolean("success")) {
                                Utils.showToast(getBaseContext(), getString(R.string.update_successful));

                                Intent intent = new Intent(PersonalInfoActivity.this, HomeActivity.class);
                                intent.putExtra(AppProvider.fragment_key, AppProvider.settingsFragment);
                                startActivity(intent);
                                finish();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        lockView(false);
                    }

                    @Override
                    public void onError(ANError anError) {

                        Log.d("errProfile", anError.getErrorBody());
                        String err = getString(R.string.something_wrong);

                        try {
                            JSONObject errObj = new JSONObject(anError.getErrorBody()).getJSONObject("errors");
                            if (errObj.has("password")){
                                err = errObj.getJSONArray("password").getString(0);
                            }
                            else if (errObj.has("email")){
                                err = errObj.getJSONArray("email").getString(0);
                            }
                            else if (errObj.has("first_name")){
                                err = errObj.getJSONArray("first_name").getString(0);
                            }
                            else if (errObj.has("last_name")){
                                err = errObj.getJSONArray("last_name").getString(0);
                            }

                            Utils.showToast(getBaseContext(), err);

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        lockView(false);
                    }
                });
    }

    private void updateProfileImage(File file) {

        indicatorPB.setVisibility(View.VISIBLE);

        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(this).getString("token", "");

        ANRequest.MultiPartBuilder multiPartBuilder = AndroidNetworking.upload(API.PROFILE_IMG);


        multiPartBuilder
                .addHeaders("Accept", "application/json")
                .addHeaders("Content-Type", "application/json")
                .addHeaders("auth", token)
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addMultipartFile("image", file)
                .setPriority(Priority.HIGH)
                .setTag("profile")
                .build()
                .setUploadProgressListener(new UploadProgressListener() {
                    @Override
                    public void onProgress(long bytesUploaded, long totalBytes) {
                        // do anything with progress
                        Log.d("profileProg", String.valueOf(bytesUploaded / totalBytes));
                    }
                })
                .getAsOkHttpResponseAndJSONObject(new OkHttpResponseAndJSONObjectRequestListener() {
                    @Override
                    public void onResponse(Response okHttpResponse, JSONObject response) {

                        Log.d("resReg", response.toString());

                        try {
                            if (response.getBoolean("success")) {
                                Utils.showToast(getBaseContext(), getString(R.string.update_successful));
                                Picasso.get()
                                        .load(API.SERVER + response.getString("result"))
                                        .into(userIV);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        indicatorPB.setVisibility(View.GONE);
                    }

                    @Override
                    public void onError(ANError anError) {

                        Log.d("imgErr", anError.getErrorBody());

                        String err = getString(R.string.something_wrong);

                        try {
                            JSONObject errObj = new JSONObject(anError.getErrorBody()).getJSONObject("errors");
                            if (errObj.has("image")){
                                err = errObj.getJSONArray("image").getString(0);
                            }
                            else if (errObj.has("email")){
                                err = errObj.getJSONArray("email").getString(0);
                            }

                            Utils.showToast(getBaseContext(), err);

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        indicatorPB.setVisibility(View.GONE);

                    }
                });
    }

    public boolean isGalleryPermissionGranted() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestGalleryPermission() {
        if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.READ_EXTERNAL_STORAGE)) {
            // You may display a non-blocking explanation here, read more in the documentation:
            // https://developer.android.com/training/permissions/requesting.html
        }
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 15);
    }

    private String getRealPathFromURIPath(Uri contentURI, Activity activity) {
        Cursor cursor = activity.getContentResolver().query(contentURI, null, null, null, null);
        if (cursor == null) {
            return contentURI.getPath();
        } else {
            cursor.moveToFirst();
            int idx = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DATA);
            return cursor.getString(idx);
        }
    }

    private void pickImageFromGallery(int requestCode){
        Intent i = new Intent(Intent.ACTION_PICK);
        i.setType("image/*");
        String[] mimeTypes = {"image/jpeg", "image/png"};
        i.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
        startActivityForResult(i, requestCode);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (data != null && data.getData() != null) {
            Uri uri = data.getData();

            if (requestCode == 111 && resultCode == Activity.RESULT_OK) {
                imgPath = getRealPathFromURIPath(uri, this);

                try {
                    bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), uri);
                } catch (IOException e) {
                    e.printStackTrace();
                }

                File file = new File(imgPath);
                updateProfileImage(file);
            }
        }
    }
}