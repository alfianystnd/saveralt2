/*  Copyright (C) 2020-2024 Petr Vaněk, Taavi Eomäe

    This file is part of System Integration Department (Savera Mobile).

    Savera is free software: you can redistribute it and/or modify
    it under the terms of the GNU Affero General Public License as published
    by the Free Software Foundation, either version 3 of the License, or
    (at your option) any later version.

    Savera is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU Affero General Public License for more details.

    You should have received a copy of the GNU Affero General Public License
    along with this program.  If not, see <https://www.gnu.org/licenses/>. */
package id.icapps.savera.activities;

import android.os.Bundle;
import android.text.method.LinkMovementMethod;
import android.widget.ImageView;
import android.widget.TextView;

import id.icapps.savera.BuildConfig;
import id.icapps.savera.R;
import id.icapps.savera.util.ScreenTimeReportExporter;

public class AboutActivity extends AbstractGBActivity {
    private static final int SECRET_TAP_REQUIRED = 10;
    private static final long SECRET_TAP_WINDOW_MS = 1500L;
    private int secretTapCount = 0;
    private long lastSecretTapMs = 0L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        TextView about_version = findViewById(R.id.about_version);
        TextView about_hash = findViewById(R.id.about_hash);
        String versionName = BuildConfig.VERSION_NAME;
        String versionHASH = BuildConfig.GIT_HASH_SHORT;
        about_version.setText(String.format(getString(R.string.about_version), versionName));
        about_hash.setText(String.format(getString(R.string.about_hash), versionHASH));

        TextView link1 = findViewById(R.id.links1);
        link1.setMovementMethod(LinkMovementMethod.getInstance());
        TextView link2 = findViewById(R.id.links2);
        link2.setMovementMethod(LinkMovementMethod.getInstance());
        TextView link3 = findViewById(R.id.links3);
        link3.setMovementMethod(LinkMovementMethod.getInstance());

        ImageView iconBg = findViewById(R.id.no_items_bg);
        iconBg.setOnClickListener(v -> handleSecretTap());
    }

    private void handleSecretTap() {
        final long now = System.currentTimeMillis();
        if (now - lastSecretTapMs > SECRET_TAP_WINDOW_MS) {
            secretTapCount = 0;
        }
        lastSecretTapMs = now;
        secretTapCount++;

        if (secretTapCount >= SECRET_TAP_REQUIRED) {
            secretTapCount = 0;
            ScreenTimeReportExporter.exportTodayScreenTimePdf(this);
        }
    }
}
