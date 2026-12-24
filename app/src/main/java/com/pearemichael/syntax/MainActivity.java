package com.pearemichael.syntax;
import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Build;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.net.http.SslError;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.SslErrorHandler;
import android.webkit.WebBackForwardList;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

public final class MainActivity extends Activity {
 private static final int BG=Color.rgb(16,15,20), SURFACE=Color.rgb(36,33,45);
 private static final int PURPLE=Color.rgb(149,117,205), TEXT=Color.rgb(244,240,250);
 private EditText address;
 private Button back,forward;
 private ProgressBar progress;
 private WebView browser;
 private boolean recoveringFromRendererExit;

 @Override protected void onCreate(Bundle state) {
  super.onCreate(state);
  if(Build.VERSION.SDK_INT>=35){
   getWindow().setStatusBarColor(Color.TRANSPARENT);
   getWindow().setNavigationBarColor(Color.TRANSPARENT);
  }else{
   getWindow().setStatusBarColor(BG);
   getWindow().setNavigationBarColor(BG);
  }
  LinearLayout root=new LinearLayout(this);
  root.setOrientation(LinearLayout.VERTICAL);
  root.setBackgroundColor(BG);
  root.setPadding(dp(10),dp(8),dp(10),dp(4));
  root.setOnApplyWindowInsetsListener((view,insets)->{
   int left,top,right,bottom;
   if(Build.VERSION.SDK_INT>=30){
    android.graphics.Insets bars=insets.getInsets(android.view.WindowInsets.Type.systemBars());
    left=bars.left;top=bars.top;right=bars.right;bottom=bars.bottom;
   }else{
    left=insets.getSystemWindowInsetLeft();
    top=insets.getSystemWindowInsetTop();
    right=insets.getSystemWindowInsetRight();
    bottom=insets.getSystemWindowInsetBottom();
   }
   if(Build.VERSION.SDK_INT>=28&&insets.getDisplayCutout()!=null){
    android.view.DisplayCutout cutout=insets.getDisplayCutout();
    left=Math.max(left,cutout.getSafeInsetLeft());
    top=Math.max(top,cutout.getSafeInsetTop());
    right=Math.max(right,cutout.getSafeInsetRight());
    bottom=Math.max(bottom,cutout.getSafeInsetBottom());
   }
   view.setPadding(dp(10)+left,dp(8)+top,dp(10)+right,dp(4)+bottom);
   return insets;
  });

  LinearLayout addressRow=new LinearLayout(this);
  addressRow.setGravity(Gravity.CENTER_VERTICAL);
  address=new EditText(this);
  address.setId(R.id.browser_address);
  address.setSingleLine(true);
  address.setTextSize(15);
  address.setTextColor(TEXT);
  address.setHintTextColor(Color.rgb(183,176,194));
  address.setHint(R.string.address_hint);
  address.setImeOptions(EditorInfo.IME_ACTION_GO);
  address.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_URI);
  address.setSelectAllOnFocus(true);
  address.setPadding(dp(14),0,dp(10),0);
  address.setBackground(rounded(SURFACE,dp(14)));
  addressRow.addView(address,new LinearLayout.LayoutParams(0,dp(48),1f));
  Button go=button("Go",true);
  LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(dp(58),dp(48));
  gp.leftMargin=dp(8);
  addressRow.addView(go,gp);
  root.addView(addressRow);

  LinearLayout nav=new LinearLayout(this);
  nav.setGravity(Gravity.CENTER_VERTICAL);
  nav.setPadding(0,dp(7),0,dp(7));
  back=button("‹",false); back.setId(R.id.browser_back); back.setContentDescription("Back");
  forward=button("›",false); forward.setId(R.id.browser_forward); forward.setContentDescription("Forward");
  Button reload=button("↻",false); reload.setId(R.id.browser_reload); reload.setContentDescription("Reload");
  Button home=button("⌂",false); home.setId(R.id.browser_home); home.setContentDescription("Home");
  addNav(nav,back); addNav(nav,forward); addNav(nav,reload); addNav(nav,home);
  root.addView(nav);

  progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
  progress.setMax(100);
  progress.setProgressTintList(android.content.res.ColorStateList.valueOf(PURPLE));
  progress.setVisibility(View.GONE);
  root.addView(progress,new LinearLayout.LayoutParams(-1,dp(3)));

  browser=new WebView(this);
  browser.setId(R.id.browser_view);
  browser.setBackgroundColor(BG);
  browser.setOverScrollMode(View.OVER_SCROLL_NEVER);
  configureBrowser();
  root.addView(browser,new LinearLayout.LayoutParams(-1,0,1f));
  setContentView(root);

  go.setOnClickListener(v->loadAddress());
  address.setOnEditorActionListener((v,id,event)->{
   boolean enter=event!=null&&event.getKeyCode()==KeyEvent.KEYCODE_ENTER
      &&event.getAction()==KeyEvent.ACTION_DOWN;
   if(id==EditorInfo.IME_ACTION_GO||enter){loadAddress();return true;}
   return false;
  });
  back.setOnClickListener(v->{if(browser.canGoBack())browser.goBack();updateNavigation();});
  forward.setOnClickListener(v->{if(browser.canGoForward())browser.goForward();updateNavigation();});
  reload.setOnClickListener(v->browser.reload());
  home.setOnClickListener(v->browser.loadUrl(BrowserAddressResolver.HOME_URL));
  updateNavigation();
  Bundle saved=state==null?null:state.getBundle("syntax.web_state");
  if(!restoreBrowserState(saved)) browser.loadUrl(BrowserAddressResolver.HOME_URL);
 }

 private void configureBrowser(){
  WebSettings s=browser.getSettings();
  s.setJavaScriptEnabled(true);
  s.setDomStorageEnabled(true);
  s.setAllowFileAccess(false);
  s.setAllowContentAccess(false);
  s.setAllowFileAccessFromFileURLs(false);
  s.setAllowUniversalAccessFromFileURLs(false);
  s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
  s.setSafeBrowsingEnabled(true);
  s.setJavaScriptCanOpenWindowsAutomatically(false);
  s.setSupportMultipleWindows(false);
  s.setSupportZoom(true);
  CookieManager.getInstance().setAcceptThirdPartyCookies(browser,false);
  browser.setWebViewClient(new WebViewClient(){
   @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request){
    if(BrowserNavigationPolicy.isAllowed(request.getUrl().toString()))return false;
    Toast.makeText(MainActivity.this,"Only secure HTTPS pages are supported.",Toast.LENGTH_SHORT).show();
    return true;
   }
   @Override public void onPageStarted(WebView view,String url,android.graphics.Bitmap icon){
    address.setText(url);progress.setVisibility(View.VISIBLE);progress.setProgress(0);updateNavigation();
   }
   @Override public void onPageFinished(WebView view,String url){
    address.setText(url);progress.setProgress(100);progress.setVisibility(View.GONE);syncBrowserChrome();
   }
   @Override public void onReceivedError(WebView view,WebResourceRequest request,WebResourceError error){
    if(request.isForMainFrame())Toast.makeText(MainActivity.this,"Page could not be loaded.",Toast.LENGTH_SHORT).show();
   }
   @Override public void onReceivedSslError(WebView view,SslErrorHandler handler,SslError error){
    handler.cancel();
    Toast.makeText(MainActivity.this,"Secure connection could not be verified.",Toast.LENGTH_SHORT).show();
   }
   @Override public boolean onRenderProcessGone(WebView view,RenderProcessGoneDetail detail){
    recoverFromRendererExit(view);
    return true;
   }
  });
  browser.setWebChromeClient(new WebChromeClient(){
   @Override public void onProgressChanged(WebView view,int value){
    progress.setProgress(value);progress.setVisibility(value>=100?View.GONE:View.VISIBLE);
   }
  });
 }
 private void recoverFromRendererExit(WebView failedView){
  if(failedView==null||recoveringFromRendererExit)return;
  recoveringFromRendererExit=true;
  if(failedView.getParent() instanceof ViewGroup){
   ((ViewGroup)failedView.getParent()).removeView(failedView);
  }
  if(browser==failedView)browser=null;
  failedView.destroy();
  Toast.makeText(this,"The page stopped unexpectedly. Reloading the browser.",Toast.LENGTH_LONG).show();
  recreate();
 }
 private boolean restoreBrowserState(Bundle saved){
  if(saved==null)return false;
  WebBackForwardList restored=browser.restoreState(saved);
  if(restored==null)return false;
  syncBrowserChrome();
  return true;
 }
 void syncBrowserChrome(){
  if(browser==null)return;
  String current=browser.getUrl();
  if(current!=null)address.setText(current);
  updateNavigation();
 }
 private void loadAddress(){
  String url=BrowserAddressResolver.resolve(address.getText().toString());
  address.setText(url);browser.loadUrl(url);address.clearFocus();
  InputMethodManager imm=(InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
  if(imm!=null)imm.hideSoftInputFromWindow(address.getWindowToken(),0);
 }
 private void updateNavigation(){
  if(browser==null||back==null||forward==null)return;
  boolean b=browser.canGoBack(),f=browser.canGoForward();
  back.setEnabled(b);forward.setEnabled(f);back.setAlpha(b?1f:.38f);forward.setAlpha(f?1f:.38f);
 }
 private Button button(String label,boolean primary){
  Button b=new Button(this);b.setText(label);b.setTextColor(TEXT);
  b.setTextSize(primary?14:22);b.setTypeface(Typeface.DEFAULT,primary?Typeface.BOLD:Typeface.NORMAL);
  b.setAllCaps(false);b.setMinHeight(0);b.setMinimumHeight(0);b.setMinWidth(0);b.setMinimumWidth(0);
  b.setPadding(dp(8),0,dp(8),0);b.setBackground(rounded(primary?PURPLE:SURFACE,dp(13)));
  return b;
 }
 private void addNav(LinearLayout row,Button b){
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(48),1f);p.rightMargin=dp(6);row.addView(b,p);
 }
 private GradientDrawable rounded(int color,int radius){
  GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);return d;
 }
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 @Override public void onBackPressed(){
  if(browser!=null&&browser.canGoBack())browser.goBack();else super.onBackPressed();
 }
 @Override protected void onSaveInstanceState(Bundle out){
  if(browser!=null){Bundle b=new Bundle();browser.saveState(b);out.putBundle("syntax.web_state",b);}
  super.onSaveInstanceState(out);
 }
 @Override protected void onDestroy(){
  if(browser!=null){browser.stopLoading();browser.setWebChromeClient(null);browser.setWebViewClient(null);browser.destroy();browser=null;}
  super.onDestroy();
 }
}
