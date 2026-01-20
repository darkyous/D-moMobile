package fr.ul.demomobile;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import android.view.Menu;
import android.view.MenuItem;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;




import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.ImageView;


import java.util.Date;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private Button btnPage2;
    private Button btnPhoto;
    private ImageView imagePhoto;
    private static final int CODE_RETOUR_PAGE2 = 2;

    private ActivityResultLauncher<Intent> photoLauncher;
    private ActivityResultLauncher<Intent> page2Launcher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        btnPage2 = findViewById(R.id.btnPage2);
        btnPage2.setOnClickListener(this);

        btnPhoto = findViewById(R.id.BntPhoto);
        btnPhoto.setOnClickListener(this);
        imagePhoto=findViewById(R.id.imagephoto);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        photoLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        int resCode = result.getResultCode();

                        if (resCode != RESULT_OK) {
                            Toast.makeText(MainActivity.this,
                                    "Retour de photo invalide",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        Intent data = result.getData();
                        if (data == null || data.getExtras() == null) {
                            Toast.makeText(MainActivity.this,
                                    "Retour de photo invalide",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        Bitmap photo = (Bitmap) data.getExtras().get("data");
                        if (photo == null) {
                            Toast.makeText(MainActivity.this,
                                    "Retour de photo invalide",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }
                        imagePhoto.setImageBitmap(photo);


                        Toast.makeText(MainActivity.this,
                                "Photo : " + photo.getWidth() + " x " + photo.getHeight(),
                                Toast.LENGTH_LONG).show();
                    }
                }
        );

        page2Launcher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        int resCode = result.getResultCode();

                        if (resCode == CODE_RETOUR_PAGE2) {
                            Intent data = result.getData();
                            if (data != null && data.getExtras() != null) {
                                Date d = (Date) data.getExtras().get("date");
                                if (d != null) {
                                    Toast.makeText(MainActivity.this, d.toString(), Toast.LENGTH_LONG).show();
                                }
                            }
                        }
                    }
                }
        );
    }

    public void onBonjour(View v) {
        String message = "Bonjour";
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        Log.i("BONJOUR", message);
    }

    @Override
    public void onClick(View v) {

        if (v == btnPhoto) {
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            photoLauncher.launch(intent);
        }

        if (v == btnPage2) {
            Intent intent = new Intent(MainActivity.this, Page2.class);
            intent.putExtra("info", "un texte");
            intent.putExtra("val", 123);
            page2Launcher.launch(intent);
        }
    }


    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.item_lang) {

            LocaleListCompat current = AppCompatDelegate.getApplicationLocales();
            String lang = current.toLanguageTags();
            if (lang != null && lang.startsWith("en")) {
                LocaleListCompat appLocale = LocaleListCompat.forLanguageTags("fr");
                AppCompatDelegate.setApplicationLocales(appLocale);


            } else {
                LocaleListCompat appLocale = LocaleListCompat.forLanguageTags("en");
                AppCompatDelegate.setApplicationLocales(appLocale);

            }
            invalidateOptionsMenu();

            return true;

        }
        return super.onOptionsItemSelected(item);






    }





}
