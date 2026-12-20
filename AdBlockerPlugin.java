package com.adkiller.app;

import android.view.View;
import android.view.ViewGroup;
import android.webkit.*;
import android.widget.FrameLayout;
import com.getcapacitor.*;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@CapacitorPlugin(name = "AdBlocker")
public class AdBlockerPlugin extends Plugin {
    private WebView web;
    private int blocked = 0;

    private static final Set<String> BLOCK = new HashSet<>(Arrays.asList(
        "doubleclick.net","googlesyndication.com","googleadservices.com","adservice.google.com",
        "pagead2.googlesyndication.com","googletagservices.com","google-analytics.com","googletagmanager.com",
        "adnxs.com","adsrvr.org","taboola.com","outbrain.com","criteo.com","criteo.net","pubmatic.com",
        "rubiconproject.com","openx.net","casalemedia.com","advertising.com","amazon-adsystem.com",
        "media.net","moatads.com","scorecardresearch.com","quantserve.com","adform.net","smartadserver.com",
        "popads.net","popcash.net","propellerads.com","exoclick.com","juicyads.com","trafficjunky.com",
        "adsterra.com","hilltopads.net","mgid.com","revcontent.com","zedo.com","yieldmo.com","teads.tv",
        "adcolony.com","applovin.com","unityads.unity3d.com","ads.mopub.com","inmobi.com","chartboost.com",
        "facebook.net","ads.twitter.com","ads.linkedin.com","analytics.tiktok.com","hotjar.com",
        "adroll.com","bidswitch.net","sharethrough.com","3lift.com","contextweb.com","lijit.com",
        "ad.doubleclick.net","adsafeprotected.com","serving-sys.com","bluekai.com","krxd.net"
    ));

    private static final String CSS =
        "ins.adsbygoogle,[id^='google_ads'],[id*='ad-container'],[class*='ad-banner'],[class*='advert']," +
        "[class*='sponsored'],[id^='div-gpt-ad'],iframe[src*='doubleclick'],iframe[src*='googlesyndication']," +
        "[aria-label='Advertisement'],.ytd-ad-slot-renderer,.ytp-ad-module,#player-ads,.ad-showing .video-ads" +
        "{display:none!important;visibility:hidden!important;height:0!important}";

    private boolean isAd(String host) {
        if (host == null) return false;
        String h = host.toLowerCase();
        while (true) {
            if (BLOCK.contains(h)) return true;
            int i = h.indexOf('.');
            if (i < 0) return false;
            h = h.substring(i + 1);
        }
    }

    @PluginMethod
    public void open(final PluginCall call) {
        final String url = call.getString("url", "https://duckduckgo.com");
        final int top = call.getInt("top", 0);
        getActivity().runOnUiThread(() -> {
            if (web == null) {
                web = new WebView(getContext());
                WebSettings s = web.getSettings();
                s.setJavaScriptEnabled(true);
                s.setDomStorageEnabled(true);
                s.setSupportMultipleWindows(false);
                s.setJavaScriptCanOpenWindowsAutomatically(false);
                web.setWebChromeClient(new WebChromeClient() {
                    @Override
                    public boolean onCreateWindow(WebView v, boolean d, boolean g, android.os.Message m) {
                        return false; // kill popups
                    }
                });
                web.setWebViewClient(new WebViewClient() {
                    @Override
                    public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                        if (isAd(r.getUrl().getHost())) {
                            blocked++;
                            JSObject o = new JSObject();
                            o.put("count", blocked);
                            notifyListeners("blocked", o);
                            return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream(new byte[0]));
                        }
                        return null;
                    }
                    @Override
                    public void onPageFinished(WebView v, String u) {
                        String js = "(function(){var s=document.createElement('style');s.textContent=\"" + CSS +
                            "\";document.documentElement.appendChild(s);})();";
                        v.evaluateJavascript(js, null);
                        JSObject o = new JSObject();
                        o.put("url", u);
                        notifyListeners("loaded", o);
                    }
                });
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                float d = getContext().getResources().getDisplayMetrics().density;
                lp.topMargin = (int) (top * d);
                getActivity().addContentView(web, lp);
            }
            web.setVisibility(View.VISIBLE);
            web.bringToFront();
            web.loadUrl(url);
            call.resolve();
        });
    }

    @PluginMethod
    public void back(PluginCall call) {
        getActivity().runOnUiThread(() -> {
            if (web != null && web.canGoBack()) web.goBack();
            call.resolve();
        });
    }

    @PluginMethod
    public void close(PluginCall call) {
        getActivity().runOnUiThread(() -> {
            if (web != null) web.setVisibility(View.GONE);
            call.resolve();
        });
    }
}
