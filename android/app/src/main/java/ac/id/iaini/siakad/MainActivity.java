package ac.id.iaini.siakad;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.webkit.WebView;

import androidx.activity.OnBackPressedCallback;

import com.getcapacitor.Bridge;
import com.getcapacitor.BridgeActivity;
import com.getcapacitor.BridgeWebViewClient;

public class MainActivity extends BridgeActivity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WebView webView = this.bridge.getWebView();
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

        WebSettings settings = webView.getSettings();
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setSupportZoom(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        webView.setBackgroundColor(android.graphics.Color.parseColor("#F2F6F5"));

        this.bridge.setWebViewClient(new SiakadWebViewClient(this.bridge));

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack();
                    return;
                }

                setEnabled(false);
                getOnBackPressedDispatcher().onBackPressed();
                setEnabled(true);
            }
        });
    }

    private final class SiakadWebViewClient extends BridgeWebViewClient {

        SiakadWebViewClient(Bridge bridge) {
            super(bridge);
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
            Uri uri = Uri.parse(url);
            if ("script.google.com".equalsIgnoreCase(uri.getHost())) {
                view.evaluateJavascript(
                    "(function(){"
                        + "var viewport=document.querySelector('meta[name=\"viewport\"]');"
                        + "if(!viewport){viewport=document.createElement('meta');viewport.name='viewport';document.head.appendChild(viewport);}"
                        + "viewport.content='width=device-width, initial-scale=1.0, minimum-scale=0.5, maximum-scale=5.0, user-scalable=yes';"
                        + "var style=document.getElementById('siakad-webview-layout');"
                        + "if(!style){style=document.createElement('style');style.id='siakad-webview-layout';document.head.appendChild(style);}"
                        + "style.textContent='html, body { margin:0 !important; padding:0 !important; width:100% !important; height:100% !important; overflow:hidden !important; background:#F2F6F5 !important; } #sandboxFrame, iframe { position:fixed !important; top:0 !important; left:0 !important; right:0 !important; bottom:0 !important; width:100% !important; height:100% !important; border:none !important; }';"
                        + "})();",
                    null
                );
            }
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, android.webkit.WebResourceRequest request) {
            Uri uri = request.getUrl();
            if (isExternalLink(uri)) {
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
                return true;
            }
            return super.shouldOverrideUrlLoading(view, request);
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            Uri uri = Uri.parse(url);
            if (isExternalLink(uri)) {
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
                return true;
            }
            return super.shouldOverrideUrlLoading(view, url);
        }

        private boolean isExternalLink(Uri uri) {
            String host = uri.getHost();
            if (host == null) {
                return false;
            }

            boolean externalHost = "zoom.us".equalsIgnoreCase(host)
                || host.toLowerCase(java.util.Locale.ROOT).endsWith(".zoom.us")
                || "meet.google.com".equalsIgnoreCase(host)
                || "wa.me".equalsIgnoreCase(host);
            boolean driveDownload = "drive.google.com".equalsIgnoreCase(host)
                && "/uc".equals(uri.getPath())
                && "download".equalsIgnoreCase(uri.getQueryParameter("export"));
            return externalHost || driveDownload;
        }
    }
}
