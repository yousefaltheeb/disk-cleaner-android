package com.yuhack.diskcleaner;

import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.app.Activity;
import java.io.File;

public class Main extends Activity {

    TextView tvStorage, tvResult;
    Button btnClean;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(40, 40, 40, 40);

        tvStorage = new TextView(this);
        tvStorage.setTextSize(18);
        tvStorage.setTextColor(0xFF000000);

        tvResult = new TextView(this);
        tvResult.setTextSize(18);
        tvResult.setTextColor(0xFF000000);

        btnClean = new Button(this);
        btnClean.setText("نظف الآن");

        root.addView(tvStorage);
        root.addView(tvResult);
        root.addView(btnClean);

        setContentView(root);

        showStorage();

        btnClean.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cleanCache();
            }
        });
    }

    void showStorage() {
        StatFs stat = new StatFs(Environment.getExternalStorageDirectory().getPath());
        long total = stat.getBlockCountLong() * stat.getBlockSizeLong();
        long available = stat.getAvailableBlocksLong() * stat.getBlockSizeLong();
        long used = total - available;

        tvStorage.setText("المساحة الإجمالية: " + formatSize(total) + "\n" +
                          "المتاحة: " + formatSize(available) + "\n" +
                          "المستخدمة: " + formatSize(used));
    }

    void cleanCache() {
        long freed = deleteDir(getCacheDir());
        File[] externalCacheDirs = getExternalCacheDirs();
        if (externalCacheDirs != null) {
            for (File dir : externalCacheDirs) {
                if (dir != null) freed += deleteDir(dir);
            }
        }
        tvResult.setText("تم توفير: " + formatSize(freed));
        showStorage();
    }

    long deleteDir(File dir) {
        long size = 0;
        if (dir != null && dir.isDirectory()) {
            File[] children = dir.listFiles();
            if (children != null) {
                for (File child : children) {
                    if (child.isDirectory()) size += deleteDir(child);
                    else {
                        size += child.length();
                        child.delete();
                    }
                }
            }
        }
        return size;
    }

    String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " بايت";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        String[] units = {"كيلوبايت", "ميجابايت", "جيجابايت", "تيرابايت"};
        return String.format("%.2f %s", bytes / Math.pow(1024, exp), units[exp - 1]);
    }
}