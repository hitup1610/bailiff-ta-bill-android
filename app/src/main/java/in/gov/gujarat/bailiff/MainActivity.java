package in.gov.gujarat.bailiff;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.Message;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;
import android.print.PrintManager;
import android.util.Base64;
import android.view.ViewGroup;
import android.webkit.DownloadListener;
import android.webkit.JavascriptInterface;
import android.webkit.JsPromptResult;
import android.webkit.JsResult;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.webkit.WebViewAssetLoader;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String APP_HOST = "appassets.androidplatform.net";
    private static final String APP_URL = "https://" + APP_HOST + "/assets/www/index.html";

    private WebView webView;
    private WebViewAssetLoader assetLoader;

    @SuppressLint({"SetJavaScriptEnabled", "JavascriptInterface"})
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        root.setBackgroundColor(0xFF0F172A);

        webView = new WebView(this);
        webView.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        root.addView(webView);
        setContentView(root);

        // Apply system bar insets so header never overlaps status bar (Android 15+)
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime()
            );
            v.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        assetLoader = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadWithOverviewMode(false);
        settings.setUseWideViewPort(true);
        settings.setTextZoom(100);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setSupportZoom(true);
        settings.setSupportMultipleWindows(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        webView.setInitialScale(0);

        webView.addJavascriptInterface(new AndroidBridge(), "AndroidBridge");

        webView.setWebViewClient(new WebViewClient() {
            @Nullable
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return assetLoader.shouldInterceptRequest(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (uri != null && APP_HOST.equalsIgnoreCase(uri.getHost())) {
                    return false;
                }
                openExternalUri(uri);
                return true;
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onJsAlert(WebView view, String url, String message, JsResult result) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle(R.string.app_name)
                        .setMessage(message)
                        .setPositiveButton("ઓકે", (dialog, which) -> result.confirm())
                        .setOnCancelListener(dialog -> result.cancel())
                        .show();
                return true;
            }

            @Override
            public boolean onJsConfirm(WebView view, String url, String message, JsResult result) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle(R.string.app_name)
                        .setMessage(message)
                        .setPositiveButton("હા", (dialog, which) -> result.confirm())
                        .setNegativeButton("ના", (dialog, which) -> result.cancel())
                        .setOnCancelListener(dialog -> result.cancel())
                        .show();
                return true;
            }

            @Override
            public boolean onJsPrompt(WebView view, String url, String message, String defaultValue, JsPromptResult result) {
                final EditText input = new EditText(MainActivity.this);
                input.setText(defaultValue);
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle(R.string.app_name)
                        .setMessage(message)
                        .setView(input)
                        .setPositiveButton("ઓકે", (dialog, which) -> result.confirm(input.getText().toString()))
                        .setNegativeButton("રદ કરો", (dialog, which) -> result.cancel())
                        .setOnCancelListener(dialog -> result.cancel())
                        .show();
                return true;
            }

            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
                WebView tempWebView = new WebView(MainActivity.this);
                tempWebView.setWebViewClient(new WebViewClient() {
                    @Override
                    public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req) {
                        openExternalUri(req.getUrl());
                        v.destroy();
                        return true;
                    }
                });
                WebView.WebViewTransport transport = (WebView.WebViewTransport) resultMsg.obj;
                transport.setWebView(tempWebView);
                resultMsg.sendToTarget();
                return true;
            }
        });

        webView.setDownloadListener(new DownloadListener() {
            @Override
            public void onDownloadStart(String url, String userAgent, String contentDisposition,
                                        String mimetype, long contentLength) {
                if (url != null && (url.startsWith("http://") || url.startsWith("https://"))) {
                    openExternalUri(Uri.parse(url));
                }
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView != null && webView.canGoBack()) {
                    webView.goBack();
                } else {
                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle(R.string.app_name)
                            .setMessage("શું તમે એપ બંધ કરવા માંગો છો?")
                            .setPositiveButton("હા", (d, w) -> finish())
                            .setNegativeButton("ના", null)
                            .show();
                }
            }
        });

        webView.loadUrl(APP_URL);
    }

    private void openExternalUri(@Nullable Uri uri) {
        if (uri == null) return;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "લિંક ખોલી શકાઈ નથી.", Toast.LENGTH_SHORT).show();
        }
    }

    private File writePdfToCache(String base64, String fileName) throws IOException {
        String safeName = (fileName == null || fileName.trim().isEmpty())
                ? "Bailiff_TA_Bill.pdf"
                : fileName.replaceAll("[\\\\/:*?\"<>|]", "_");
        if (!safeName.toLowerCase().endsWith(".pdf")) {
            safeName = safeName + ".pdf";
        }
        File dir = new File(getCacheDir(), "shared_pdfs");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("PDF ફોલ્ડર બની શક્યું નથી.");
        }
        File outFile = new File(dir, safeName);
        byte[] pdfBytes = Base64.decode(base64, Base64.DEFAULT);
        try (FileOutputStream fos = new FileOutputStream(outFile)) {
            fos.write(pdfBytes);
            fos.flush();
        }
        return outFile;
    }

    public class AndroidBridge {

        @JavascriptInterface
        public void printWebView(final String jobName, final boolean landscape) {
            runOnUiThread(() -> {
                try {
                    PrintManager printManager = (PrintManager) getSystemService(Context.PRINT_SERVICE);
                    if (printManager == null) {
                        Toast.makeText(MainActivity.this, "પ્રિન્ટ સર્વિસ ઉપલબ્ધ નથી.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String name = (jobName == null || jobName.trim().isEmpty()) ? "Bailiff_TA_Bill" : jobName;
                    PrintDocumentAdapter adapter = webView.createPrintDocumentAdapter(name);
                    PrintAttributes.MediaSize mediaSize = landscape
                            ? PrintAttributes.MediaSize.ISO_A4.asLandscape()
                            : PrintAttributes.MediaSize.ISO_A4.asPortrait();
                    PrintAttributes attrs = new PrintAttributes.Builder()
                            .setMediaSize(mediaSize)
                            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                            .build();
                    printManager.print(name, adapter, attrs);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "પ્રિન્ટ કરવામાં ભૂલ: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }

        @JavascriptInterface
        public void printPdfBase64(final String base64, final String fileName) {
            runOnUiThread(() -> {
                try {
                    final byte[] pdfBytes = Base64.decode(base64, Base64.DEFAULT);
                    final String jobName = (fileName == null || fileName.trim().isEmpty())
                            ? "Bailiff_TA_Bill.pdf"
                            : fileName;
                    PrintManager printManager = (PrintManager) getSystemService(Context.PRINT_SERVICE);
                    if (printManager == null) {
                        Toast.makeText(MainActivity.this, "પ્રિન્ટ સર્વિસ ઉપલબ્ધ નથી.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    PrintDocumentAdapter adapter = new PrintDocumentAdapter() {
                        @Override
                        public void onLayout(PrintAttributes oldAttributes,
                                             PrintAttributes newAttributes,
                                             CancellationSignal cancellationSignal,
                                             LayoutResultCallback callback,
                                             Bundle extras) {
                            if (cancellationSignal.isCanceled()) {
                                callback.onLayoutCancelled();
                                return;
                            }
                            PrintDocumentInfo info = new PrintDocumentInfo.Builder(jobName)
                                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                                    .build();
                            callback.onLayoutFinished(info, true);
                        }

                        @Override
                        public void onWrite(PageRange[] pages,
                                            ParcelFileDescriptor destination,
                                            CancellationSignal cancellationSignal,
                                            WriteResultCallback callback) {
                            try (FileOutputStream fos = new FileOutputStream(destination.getFileDescriptor())) {
                                fos.write(pdfBytes);
                                fos.flush();
                                callback.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES});
                            } catch (Exception e) {
                                callback.onWriteFailed(e.getMessage());
                            }
                        }
                    };
                    PrintAttributes attrs = new PrintAttributes.Builder()
                            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                            .build();
                    printManager.print(jobName, adapter, attrs);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "PDF પ્રિન્ટ કરવામાં ભૂલ: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }

        @JavascriptInterface
        public void pickDate(final String dayId, final String currentDate) {
            runOnUiThread(() -> {
                try {
                    Calendar cal = Calendar.getInstance();
                    int year = cal.get(Calendar.YEAR);
                    int month = cal.get(Calendar.MONTH);
                    int day = cal.get(Calendar.DAY_OF_MONTH);
                    if (currentDate != null && currentDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
                        String[] parts = currentDate.split("-");
                        year = Integer.parseInt(parts[0]);
                        month = Integer.parseInt(parts[1]) - 1;
                        day = Integer.parseInt(parts[2]);
                    }
                    final String safeDayId = (dayId == null ? "" : dayId).replaceAll("[^a-zA-Z0-9_-]", "");
                    DatePickerDialog dialog = new DatePickerDialog(
                            MainActivity.this,
                            android.R.style.Theme_DeviceDefault_Light_Dialog_Alert,
                            (view, y, m, d) -> {
                                String picked = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d);
                                if (webView != null) {
                                    webView.evaluateJavascript(
                                            "window.onNativeDatePicked && window.onNativeDatePicked('" + safeDayId + "','" + picked + "');",
                                            null
                                    );
                                }
                            },
                            year, month, day
                    );
                    dialog.setTitle("તારીખ પસંદ કરો");
                    dialog.setOnShowListener(d -> {
                        Button okBtn = dialog.getButton(DatePickerDialog.BUTTON_POSITIVE);
                        Button cancelBtn = dialog.getButton(DatePickerDialog.BUTTON_NEGATIVE);
                        if (okBtn != null) {
                            okBtn.setText("ઓકે");
                            okBtn.setTextColor(Color.parseColor("#0369A1"));
                            okBtn.setBackgroundColor(Color.TRANSPARENT);
                            okBtn.setAllCaps(false);
                        }
                        if (cancelBtn != null) {
                            cancelBtn.setText("રદ કરો");
                            cancelBtn.setTextColor(Color.parseColor("#475569"));
                            cancelBtn.setBackgroundColor(Color.TRANSPARENT);
                            cancelBtn.setAllCaps(false);
                        }
                    });
                    dialog.show();
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "તારીખ પસંદ કરવામાં ભૂલ: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }

        @JavascriptInterface
        public void sharePdfBase64(final String base64, final String fileName) {
            runOnUiThread(() -> {
                try {
                    File pdfFile = writePdfToCache(base64, fileName);
                    Uri contentUri = FileProvider.getUriForFile(
                            MainActivity.this,
                            getPackageName() + ".fileprovider",
                            pdfFile
                    );
                    Intent shareIntent = new Intent(Intent.ACTION_SEND);
                    shareIntent.setType("application/pdf");
                    shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
                    shareIntent.putExtra(Intent.EXTRA_SUBJECT, pdfFile.getName());
                    shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivity(Intent.createChooser(shareIntent, "PDF શેર કરો / સેવ કરો"));
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "PDF શેર કરવામાં ભૂલ: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
