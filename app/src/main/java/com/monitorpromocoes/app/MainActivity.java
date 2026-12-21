package com.monitorpromocoes.app;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS = "monitor_prefs";
    private static final String KEY_URL = "server_url";

    private SharedPreferences prefs;
    private WebView webView;
    private SwipeRefreshLayout swipeRefresh;
    private LinearLayout errorView;
    private TextView errorMsg;
    private String currentServerUrl = "";

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        currentServerUrl = prefs.getString(KEY_URL, "");

        FrameLayout root = new FrameLayout(this);

        swipeRefresh = new SwipeRefreshLayout(this);
        swipeRefresh.setColorSchemeColors(Color.parseColor("#2563EB"));

        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri target = request.getUrl();
                if (!currentServerUrl.isEmpty()) {
                    Uri serverUri = Uri.parse(currentServerUrl);
                    if (target.getHost() != null && target.getHost().equalsIgnoreCase(serverUri.getHost())) {
                        return false;
                    }
                }
                // Links externos de lojas abrem no navegador padrão do celular
                Intent intent = new Intent(Intent.ACTION_VIEW, target);
                startActivity(intent);
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                swipeRefresh.setRefreshing(false);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    swipeRefresh.setRefreshing(false);
                    showError("Não foi possível conectar em:\n" + currentServerUrl +
                            "\n\nVerifique se o MonitorPromocoes.exe está aberto no PC e se o celular está no mesmo Wi-Fi.");
                }
            }
        });

        swipeRefresh.addView(webView);
        swipeRefresh.setOnRefreshListener(() -> {
            if (!currentServerUrl.isEmpty()) {
                webView.reload();
            } else {
                swipeRefresh.setRefreshing(false);
                promptServerUrl(false);
            }
        });

        errorView = buildErrorView();

        Button settingsBtn = new Button(this);
        settingsBtn.setText("⚙");
        settingsBtn.setTextColor(Color.WHITE);
        settingsBtn.setBackgroundColor(Color.parseColor("#CC2563EB"));
        FrameLayout.LayoutParams btnParams = new FrameLayout.LayoutParams(120, 120, Gravity.BOTTOM | Gravity.END);
        btnParams.setMargins(0, 0, 32, 48);
        settingsBtn.setLayoutParams(btnParams);
        settingsBtn.setOnClickListener(v -> promptServerUrl(true));

        root.addView(swipeRefresh);
        root.addView(errorView);
        root.addView(settingsBtn);
        setContentView(root);

        if (currentServerUrl.isEmpty()) {
            promptServerUrl(false);
        } else {
            loadServer(currentServerUrl);
        }
    }

    private LinearLayout buildErrorView() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(64, 64, 64, 64);
        layout.setBackgroundColor(Color.parseColor("#F4F6FB"));
        layout.setVisibility(View.GONE);

        TextView title = new TextView(this);
        title.setText("Sem conexão com o servidor");
        title.setTextSize(20);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.parseColor("#0F172A"));
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        errorMsg = new TextView(this);
        errorMsg.setTextSize(14);
        errorMsg.setTextColor(Color.parseColor("#475569"));
        errorMsg.setGravity(Gravity.CENTER);
        errorMsg.setPadding(0, 24, 0, 40);
        layout.addView(errorMsg);

        Button retry = new Button(this);
        retry.setText("Tentar novamente");
        retry.setTextColor(Color.WHITE);
        retry.setBackgroundColor(Color.parseColor("#2563EB"));
        retry.setOnClickListener(v -> loadServer(currentServerUrl));
        layout.addView(retry);

        Button change = new Button(this);
        change.setText("Alterar endereço do servidor");
        change.setOnClickListener(v -> promptServerUrl(true));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.topMargin = 20;
        layout.addView(change, lp);

        return layout;
    }

    private void showError(String message) {
        errorMsg.setText(message);
        errorView.setVisibility(View.VISIBLE);
        swipeRefresh.setVisibility(View.GONE);
    }

    private void loadServer(String url) {
        currentServerUrl = normalizeUrl(url);
        errorView.setVisibility(View.GONE);
        swipeRefresh.setVisibility(View.VISIBLE);
        swipeRefresh.setRefreshing(true);
        webView.loadUrl(currentServerUrl);
    }

    private void promptServerUrl(boolean cancelable) {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_TEXT_VARIATION_URI);
        input.setHint("http://192.168.1.10:8080");
        input.setText(currentServerUrl);

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle("Endereço do Monitor")
                .setMessage("Informe o endereço exibido no botão 'Android' do programa no Windows (mesmo Wi-Fi):")
                .setView(input)
                .setCancelable(cancelable)
                .setPositiveButton("Conectar", (dialog, which) -> {
                    String entered = normalizeUrl(input.getText().toString());
                    if (!entered.isEmpty()) {
                        prefs.edit().putString(KEY_URL, entered).apply();
                        loadServer(entered);
                    }
                });
        if (cancelable) {
            builder.setNegativeButton("Cancelar", null);
        }
        builder.show();
    }

    private String normalizeUrl(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        if (s.isEmpty()) return "";
        if (!s.startsWith("http://") && !s.startsWith("https://")) {
            s = "http://" + s;
        }
        return s;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
