package com.ossrank.nav;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private WebView web;
    private View splash;
    private TextView refreshBtn;
    private boolean splashHidden = false;
    private boolean manualRefresh = false;
    private long startAt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        web = findViewById(R.id.web);
        splash = findViewById(R.id.splash);
        refreshBtn = findViewById(R.id.refreshBtn);
        startAt = System.currentTimeMillis();

        web.setBackgroundColor(Color.parseColor("#0e1116"));

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(false);
        s.setSupportMultipleWindows(false);
        s.setJavaScriptCanOpenWindowsAutomatically(true);
        s.setMediaPlaybackRequiresUserGesture(true);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri u = request.getUrl();
                if (u == null) return false;
                String scheme = u.getScheme();
                if ("file".equals(scheme)) return false;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, u));
                } catch (Exception ignored) {
                }
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                hideSplash();
                if (manualRefresh) {
                    manualRefresh = false;
                    forceLiveFetch();
                }
            }
        });
        web.setWebChromeClient(new WebChromeClient());

        refreshBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                manualRefresh = true;
                Toast.makeText(MainActivity.this, "正在检查更新…", Toast.LENGTH_SHORT).show();
                web.reload();
            }
        });

        if (savedInstanceState == null) {
            web.loadUrl("file:///android_asset/index.html");
        } else {
            splash.setVisibility(View.GONE);
            splashHidden = true;
        }
    }

    /** 启动页至少展示 1.1 秒，页面加载完成后再淡出 */
    private void hideSplash() {
        if (splashHidden || splash == null) return;
        splashHidden = true;
        long wait = Math.max(0, 1100 - (System.currentTimeMillis() - startAt));
        splash.postDelayed(new Runnable() {
            @Override
            public void run() {
                splash.animate()
                        .alpha(0f)
                        .setDuration(350)
                        .withEndAction(new Runnable() {
                            @Override
                            public void run() {
                                splash.setVisibility(View.GONE);
                            }
                        });
            }
        }, wait);
    }

    /** 触发页面里的「立即抓取」，强制拉一次最新榜单数据 */
    private void forceLiveFetch() {
        String js = "(function(){var b=document.getElementById('liveBtn');if(b){b.click();return 1;}return 0;})()";
        web.evaluateJavascript(js, new ValueCallback<String>() {
            @Override
            public void onReceiveValue(String value) {
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        String probe = "(function(){var s=document.getElementById('liveStatus');return s?s.textContent:'';})()";
                        web.evaluateJavascript(probe, new ValueCallback<String>() {
                            @Override
                            public void onReceiveValue(String status) {
                                String msg = "已检查更新，最新数据见顶部横幅";
                                try {
                                    if (status != null && status.length() > 2) {
                                        Object parsed = new org.json.JSONTokener(status).nextValue();
                                        if (parsed != null && parsed.toString().trim().length() > 0) {
                                            msg = parsed.toString();
                                        }
                                    }
                                } catch (Exception ignored) {
                                }
                                Toast.makeText(MainActivity.this, msg, Toast.LENGTH_LONG).show();
                            }
                        });
                    }
                }, 3200);
            }
        });
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
