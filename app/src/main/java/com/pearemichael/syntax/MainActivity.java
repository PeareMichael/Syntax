package com.pearemichael.syntax;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.Intent;
import android.net.Uri;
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
import android.webkit.CookieManager;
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
import android.widget.TextView;

public final class MainActivity extends Activity {
 private static final int BG=Color.rgb(16,15,20), SURFACE=Color.rgb(36,33,45);
 private static final int PURPLE=Color.rgb(149,117,205), TEXT=Color.rgb(244,240,250);
 private EditText address;
 private Button back,forward;
 private ProgressBar progress;
 private WebView browser;
 private final java.util.ArrayList<WebView> tabs=new java.util.ArrayList<>();
 private final java.util.ArrayList<String> tabUrls=new java.util.ArrayList<>();
 private final java.util.ArrayList<Boolean> tabLoaded=new java.util.ArrayList<>();
 private final java.util.HashSet<WebView> failedMainFrameLoads=new java.util.HashSet<>();
 private int selectedTab=0;
 private LinearLayout browserContainer;
 private Button tabsButton,reloadButton;
 private final java.util.HashSet<WebView> loadingTabs=new java.util.HashSet<>();
 private static final int REQUEST_SITE_MEDIA=7101, REQUEST_SITE_LOCATION=7102;
 private static final int REQUEST_INSTALL_PERMISSION=7103;
 private static final int REQUEST_UPDATE_INSTALLER=7105;
 private Uri pendingUpdateUri;
 private Thread updateDownloadWorker;
 private long pendingUpdateVersionCode;
 private String pendingUpdateVersionName;
 private android.webkit.ValueCallback<Uri[]> pendingFileChooserCallback;
 private WebView pendingFileChooserWebView;
 private static final int REQUEST_FILE_CHOOSER=7104;
 private android.webkit.PermissionRequest pendingMediaRequest;
 private WebView pendingMediaWebView;
 private AlertDialog pendingMediaDialog;
 private boolean pendingMediaNeedsAudio,pendingMediaNeedsVideo,pendingMediaRuntimePermissionInFlight;
 private android.webkit.GeolocationPermissions.Callback pendingLocationCallback;
 private WebView pendingLocationWebView;
 private AlertDialog pendingLocationDialog;
 private String pendingLocationOrigin;
 private boolean pendingLocationRuntimePermissionInFlight;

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
   int left=insets.getSystemWindowInsetLeft();
   int top=insets.getSystemWindowInsetTop();
   int right=insets.getSystemWindowInsetRight();
   int bottom=insets.getSystemWindowInsetBottom();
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

  // Chrome-inspired compact mobile toolbar: navigation, omnibox, tab switcher and menu.
  LinearLayout toolbar=new LinearLayout(this);
  toolbar.setGravity(Gravity.CENTER_VERTICAL);
  toolbar.setOrientation(LinearLayout.HORIZONTAL);

  back=button("‹",false);
  back.setContentDescription("Back");
  forward=button("›",false);
  forward.setContentDescription("Forward");
  LinearLayout.LayoutParams navButtonParams=new LinearLayout.LayoutParams(dp(38),dp(44));
  navButtonParams.rightMargin=dp(3);
  toolbar.addView(back,navButtonParams);
  LinearLayout.LayoutParams forwardParams=new LinearLayout.LayoutParams(dp(38),dp(44));
  forwardParams.rightMargin=dp(5);
  toolbar.addView(forward,forwardParams);

  address=new EditText(this);
  address.setSingleLine(true);
  address.setTextSize(14);
  address.setTextColor(TEXT);
  address.setHintTextColor(Color.rgb(183,176,194));
  address.setHint(R.string.address_hint);
  address.setContentDescription("Search or enter website");
  address.setImeOptions(EditorInfo.IME_ACTION_GO);
  address.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_URI);
  address.setSelectAllOnFocus(true);
  address.setPadding(dp(13),0,dp(8),0);
  address.setBackground(rounded(SURFACE,dp(24)));
  toolbar.addView(address,new LinearLayout.LayoutParams(0,dp(44),1f));

  reloadButton=button("↻",false);
  reloadButton.setId(R.id.browser_reload);
  reloadButton.setContentDescription("Reload");
  LinearLayout.LayoutParams compactButton=new LinearLayout.LayoutParams(dp(40),dp(44));
  compactButton.leftMargin=dp(4);
  toolbar.addView(reloadButton,compactButton);

  tabsButton=button("▢ 1",false);
  tabsButton.setTextSize(15);
  tabsButton.setContentDescription("Show open tabs");
  LinearLayout.LayoutParams tabsParams=new LinearLayout.LayoutParams(dp(43),dp(44));
  tabsParams.leftMargin=dp(3);
  toolbar.addView(tabsButton,tabsParams);

  Button menuButton=button("⋮",false);
  menuButton.setTextSize(22);
  menuButton.setContentDescription("Browser menu");
  LinearLayout.LayoutParams menuParams=new LinearLayout.LayoutParams(dp(36),dp(44));
  toolbar.addView(menuButton,menuParams);
  root.addView(toolbar);

  progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
  progress.setMax(100);
  progress.setContentDescription("Page loading progress");
  progress.setProgressTintList(android.content.res.ColorStateList.valueOf(PURPLE));
  progress.setVisibility(View.GONE);
  root.addView(progress,new LinearLayout.LayoutParams(-1,dp(3)));

  browserContainer=new LinearLayout(this);
  browserContainer.setOrientation(LinearLayout.VERTICAL);
  root.addView(browserContainer,new LinearLayout.LayoutParams(-1,0,1f));
  setContentView(root);

  address.setOnEditorActionListener((v,id,event)->{
   boolean enter=event!=null&&event.getKeyCode()==KeyEvent.KEYCODE_ENTER
      &&event.getAction()==KeyEvent.ACTION_DOWN;
   if(id==EditorInfo.IME_ACTION_GO||enter){loadAddress();return true;}
   return false;
  });
  back.setOnClickListener(v->{if(browser!=null&&browser.canGoBack())browser.goBack();updateNavigation();});
  forward.setOnClickListener(v->{if(browser!=null&&browser.canGoForward())browser.goForward();updateNavigation();});
  reloadButton.setOnClickListener(v->{
   if(browser==null)return;
   if(loadingTabs.remove(browser)){
    failedMainFrameLoads.add(browser);
    browser.stopLoading();
    progress.setVisibility(View.GONE);
    updateReloadButton(false);
   }else browser.reload();
  });
  tabsButton.setOnClickListener(v->showTabs());
  menuButton.setOnClickListener(v->showBrowserMenu(menuButton));
  BrowserTabSessionStore.Session session=new BrowserTabSessionStore(this)
      .load(BrowserPreferences.getHomePage(this));
  for(int i=0;i<session.urls.size();i++) createTab(session.urls.get(i),false);
  switchTab(session.selectedIndex);
  restoreVerifiedUpdate();
 }

 private void configureBrowser(WebView target){
  WebSettings s=target.getSettings();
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
  CookieManager.getInstance().setAcceptThirdPartyCookies(target,false);
  target.setWebViewClient(new WebViewClient(){
   @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request){
    String scheme=request.getUrl().getScheme();
    if("https".equalsIgnoreCase(scheme)||"http".equalsIgnoreCase(scheme))return false;
    Toast.makeText(MainActivity.this,"Only standard web links are opened in this preview.",Toast.LENGTH_SHORT).show();
    return true;
   }
   @Override public void onPageStarted(WebView view,String url,android.graphics.Bitmap icon){
    cancelPendingFileChooserFor(view);
    failedMainFrameLoads.remove(view);
    loadingTabs.add(view);
    if(view==browser)updateReloadButton(true);
    int tabIndex=tabs.indexOf(view);
    if(tabIndex>=0)tabUrls.set(tabIndex,url);
    if(view==browser){
     address.setText(url);progress.setVisibility(View.VISIBLE);progress.setProgress(0);updateNavigation();
    }
    saveTabSession();
   }
   @Override public void onPageFinished(WebView view,String url){
    int tabIndex=tabs.indexOf(view);
    loadingTabs.remove(view);
    if(tabIndex>=0)tabUrls.set(tabIndex,url);
    if(view==browser){
     address.setText(url);progress.setProgress(100);progress.setVisibility(View.GONE);updateNavigation();updateReloadButton(false);
    }
    if(url!=null&&url.equals(view.getUrl())&&!failedMainFrameLoads.contains(view)){
     HistoryStore history=new HistoryStore(MainActivity.this);
     try{history.recordVisit(view.getTitle(),url);}finally{history.close();}
    }
    failedMainFrameLoads.remove(view);
    saveTabSession();
   }
   @Override public void onReceivedError(WebView view,WebResourceRequest request,WebResourceError error){
    if(request.isForMainFrame()){
     failedMainFrameLoads.add(view);
     loadingTabs.remove(view);
     if(view==browser){
      progress.setVisibility(View.GONE);updateReloadButton(false);
      Toast.makeText(MainActivity.this,"Page could not be loaded.",Toast.LENGTH_SHORT).show();
     }
    }
   }
   @Override public boolean onRenderProcessGone(WebView view,
       android.webkit.RenderProcessGoneDetail detail){
    recoverRenderer(view);
    return true;
   }
  });
  target.setDownloadListener((url,userAgent,contentDisposition,mimeType,contentLength)->{
   BrowserDownloadStore downloads=new BrowserDownloadStore(MainActivity.this);
   long id=downloads.enqueue(url,userAgent,mimeType,contentDisposition);
   Toast.makeText(MainActivity.this,id>0?"Download started.":"This download could not be started.",
       Toast.LENGTH_SHORT).show();
  });
  target.setWebChromeClient(new WebChromeClient(){
   @Override public boolean onShowFileChooser(WebView view,
       android.webkit.ValueCallback<Uri[]> callback,WebChromeClient.FileChooserParams params){
    if(pendingFileChooserCallback!=null){
     pendingFileChooserCallback.onReceiveValue(null);
     pendingFileChooserCallback=null;
     pendingFileChooserWebView=null;
    }
    pendingFileChooserCallback=callback;
    pendingFileChooserWebView=view;
    try{
     Intent picker=new Intent(Intent.ACTION_OPEN_DOCUMENT);
     picker.addCategory(Intent.CATEGORY_OPENABLE);
     String[] accepted=params.getAcceptTypes();
     java.util.ArrayList<String> mimeTypes=new java.util.ArrayList<>();
     if(accepted!=null){
      for(String type:accepted){
       if(type!=null&&!type.trim().isEmpty()&&!mimeTypes.contains(type.trim()))
        mimeTypes.add(type.trim());
      }
     }
     if(mimeTypes.isEmpty())picker.setType("*/*");
     else if(mimeTypes.size()==1)picker.setType(mimeTypes.get(0));
     else{
      picker.setType("*/*");
      picker.putExtra(Intent.EXTRA_MIME_TYPES,mimeTypes.toArray(new String[0]));
     }
     picker.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,
         params.getMode()==WebChromeClient.FileChooserParams.MODE_OPEN_MULTIPLE);
     startActivityForResult(picker,REQUEST_FILE_CHOOSER);
     return true;
    }catch(android.content.ActivityNotFoundException|SecurityException|IllegalArgumentException error){
     pendingFileChooserCallback=null;
     pendingFileChooserWebView=null;
     callback.onReceiveValue(null);
     Toast.makeText(MainActivity.this,"No compatible file picker is available.",
         Toast.LENGTH_SHORT).show();
     return true;
    }
   }
   @Override public void onProgressChanged(WebView view,int value){
    if(view==browser){
     progress.setProgress(value);progress.setVisibility(value>=100?View.GONE:View.VISIBLE);
     if(value>=100){loadingTabs.remove(view);updateReloadButton(false);}
    }
   }
   @Override public void onPermissionRequest(android.webkit.PermissionRequest request){
    runOnUiThread(()->promptMediaPermission(target,request));
   }
   @Override public void onPermissionRequestCanceled(android.webkit.PermissionRequest request){
    if(pendingMediaRequest==request){
     pendingMediaRequest=null;pendingMediaWebView=null;pendingMediaNeedsAudio=false;pendingMediaNeedsVideo=false;
     if(pendingMediaDialog!=null){pendingMediaDialog.dismiss();pendingMediaDialog=null;}
    }
   }
   @Override public void onGeolocationPermissionsShowPrompt(String origin,
       android.webkit.GeolocationPermissions.Callback callback){
    runOnUiThread(()->promptLocationPermission(target,origin,callback));
   }
   @Override public void onGeolocationPermissionsHidePrompt(){
    cancelPendingLocationPromptFor(target);
   }
  });
 }
 private void cancelPendingFileChooserFor(WebView owner){
  if(pendingFileChooserWebView!=owner)return;
  if(pendingFileChooserCallback!=null)pendingFileChooserCallback.onReceiveValue(null);
  pendingFileChooserCallback=null;
  pendingFileChooserWebView=null;
 }
 private boolean isSecurePermissionOrigin(String origin){
  if(origin==null)return false;
  try{
   java.net.URI uri=new java.net.URI(origin);
   int port=uri.getPort();
   return "https".equalsIgnoreCase(uri.getScheme())
       &&uri.getHost()!=null&&uri.getRawAuthority()!=null
       &&!uri.getRawAuthority().endsWith(":")
       &&uri.getUserInfo()==null&&(port==-1||(port>=1&&port<=65535));
  }catch(java.net.URISyntaxException ignored){
   return false;
  }
 }
 private void promptMediaPermission(WebView owner,android.webkit.PermissionRequest request){
  if(pendingMediaRuntimePermissionInFlight){
   request.deny();return;
  }
  if(pendingMediaRequest!=null&&pendingMediaRequest!=request){
   pendingMediaRequest.deny();
   if(pendingMediaDialog!=null){pendingMediaDialog.dismiss();pendingMediaDialog=null;}
  }
  pendingMediaRequest=request;pendingMediaWebView=owner;
  String requestOrigin=request.getOrigin()==null?null:request.getOrigin().toString();
  if(!isSecurePermissionOrigin(requestOrigin)){
   request.deny();clearPendingMediaRequest(request);
   return;
  }
  boolean audio=false,video=false;
  for(String resource:request.getResources()){
   if(android.webkit.PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(resource))audio=true;
   else if(android.webkit.PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(resource))video=true;
   else{request.deny();clearPendingMediaRequest(request);return;}
  }
  if(!audio&&!video){request.deny();clearPendingMediaRequest(request);return;}
  final boolean wantsAudio=audio,wantsVideo=video;
  String origin=request.getOrigin()==null?"":request.getOrigin().toString();
  SitePermissionStore decisions=new SitePermissionStore(this);
  Boolean audioDecision=wantsAudio?decisions.getDecision(origin,SitePermissionStore.MICROPHONE):Boolean.TRUE;
  Boolean videoDecision=wantsVideo?decisions.getDecision(origin,SitePermissionStore.CAMERA):Boolean.TRUE;
  if(Boolean.FALSE.equals(audioDecision)||Boolean.FALSE.equals(videoDecision)){
   request.deny();clearPendingMediaRequest(request);return;
  }
  boolean needsPrompt=(wantsAudio&&audioDecision==null)||(wantsVideo&&videoDecision==null);
  if(!needsPrompt){
   requestMediaRuntimePermission(request,wantsAudio,wantsVideo);
   return;
  }
  String displayOrigin=origin.isEmpty()?"This site":origin;
  String requested=(wantsAudio&&wantsVideo)?"camera and microphone":(wantsAudio?"microphone":"camera");
  android.widget.CheckBox remember=new android.widget.CheckBox(this);
  remember.setText("Remember this decision for this site");
  pendingMediaDialog=new AlertDialog.Builder(this).setTitle("Site permission")
      .setMessage(displayOrigin+" wants to use your "+requested+". Allow this request?")
      .setView(remember)
      .setNegativeButton("Deny",(dialog,which)->{
       pendingMediaDialog=null;
       if(pendingMediaRequest!=request)return;
       if(remember.isChecked()){
        if(wantsAudio)decisions.setDecision(origin,SitePermissionStore.MICROPHONE,false);
        if(wantsVideo)decisions.setDecision(origin,SitePermissionStore.CAMERA,false);
       }
       request.deny();clearPendingMediaRequest(request);
      })
      .setPositiveButton("Allow",(dialog,which)->{
       pendingMediaDialog=null;
       if(pendingMediaRequest!=request)return;
       if(remember.isChecked()){
        if(wantsAudio)decisions.setDecision(origin,SitePermissionStore.MICROPHONE,true);
        if(wantsVideo)decisions.setDecision(origin,SitePermissionStore.CAMERA,true);
       }
       requestMediaRuntimePermission(request,wantsAudio,wantsVideo);
      })
      .setOnCancelListener(dialog->{
       pendingMediaDialog=null;
       if(pendingMediaRequest==request){request.deny();clearPendingMediaRequest(request);}
      }).create();
  pendingMediaDialog.show();
 }
 private void clearPendingMediaRequest(android.webkit.PermissionRequest request){
  if(pendingMediaRequest==request){
   pendingMediaRequest=null;pendingMediaWebView=null;pendingMediaNeedsAudio=false;pendingMediaNeedsVideo=false;
  }
 }
 private void requestMediaRuntimePermission(android.webkit.PermissionRequest request,
     boolean wantsAudio,boolean wantsVideo){
  if(pendingMediaRequest!=null&&pendingMediaRequest!=request)pendingMediaRequest.deny();
  pendingMediaRequest=request;
  pendingMediaNeedsAudio=wantsAudio;
  pendingMediaNeedsVideo=wantsVideo;
  java.util.ArrayList<String> required=new java.util.ArrayList<>();
  if(wantsAudio&&checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)
      !=android.content.pm.PackageManager.PERMISSION_GRANTED)
   required.add(android.Manifest.permission.RECORD_AUDIO);
  if(wantsVideo&&checkSelfPermission(android.Manifest.permission.CAMERA)
      !=android.content.pm.PackageManager.PERMISSION_GRANTED)
   required.add(android.Manifest.permission.CAMERA);
  if(required.isEmpty()){
   request.grant(request.getResources());clearPendingMediaRequest(request);
  }else{
   pendingMediaRuntimePermissionInFlight=true;
   requestPermissions(required.toArray(new String[0]),REQUEST_SITE_MEDIA);
  }
 }
 private void promptLocationPermission(WebView owner,String origin,
     android.webkit.GeolocationPermissions.Callback callback){
  if(!isSecurePermissionOrigin(origin)){
   callback.invoke(origin,false,false);
   return;
  }
  if(pendingLocationRuntimePermissionInFlight){
   callback.invoke(origin,false,false);return;
  }
  if(pendingLocationCallback!=null&&pendingLocationCallback!=callback){
   pendingLocationCallback.invoke(pendingLocationOrigin,false,false);
   clearPendingLocationCallback(pendingLocationCallback);
   if(pendingLocationDialog!=null){pendingLocationDialog.dismiss();pendingLocationDialog=null;}
  }
  pendingLocationCallback=callback;pendingLocationOrigin=origin;pendingLocationWebView=owner;
  SitePermissionStore decisions=new SitePermissionStore(this);
  Boolean decision=decisions.getDecision(origin,SitePermissionStore.LOCATION);
  if(Boolean.FALSE.equals(decision)){
   callback.invoke(origin,false,false);clearPendingLocationCallback(callback);return;
  }
  if(Boolean.TRUE.equals(decision)){
   requestLocationRuntimePermission(origin,callback);return;
  }
  android.widget.CheckBox remember=new android.widget.CheckBox(this);
  remember.setText("Remember this decision for this site");
  pendingLocationDialog=new AlertDialog.Builder(this).setTitle("Location permission")
      .setMessage(origin+" wants to access your device location. Allow this request?")
      .setView(remember)
      .setNegativeButton("Deny",(dialog,which)->{
       pendingLocationDialog=null;
       if(pendingLocationCallback!=callback)return;
       if(remember.isChecked())decisions.setDecision(origin,SitePermissionStore.LOCATION,false);
       callback.invoke(origin,false,false);clearPendingLocationCallback(callback);
      })
      .setPositiveButton("Allow",(dialog,which)->{
       pendingLocationDialog=null;
       if(pendingLocationCallback!=callback)return;
       if(remember.isChecked())decisions.setDecision(origin,SitePermissionStore.LOCATION,true);
       requestLocationRuntimePermission(origin,callback);
      })
      .setOnCancelListener(dialog->{
       pendingLocationDialog=null;
       if(pendingLocationCallback==callback){
        callback.invoke(origin,false,false);clearPendingLocationCallback(callback);
       }
      }).create();
  pendingLocationDialog.show();
 }
 private void clearPendingLocationCallback(
     android.webkit.GeolocationPermissions.Callback callback){
  if(pendingLocationCallback==callback){
   pendingLocationCallback=null;pendingLocationOrigin=null;pendingLocationWebView=null;
  }
 }
 private void cancelPendingLocationPromptFor(WebView owner){
  if(owner!=null&&pendingLocationWebView==owner&&pendingLocationCallback!=null){
   android.webkit.GeolocationPermissions.Callback callback=pendingLocationCallback;
   callback.invoke(pendingLocationOrigin,false,false);
   if(pendingLocationDialog!=null){pendingLocationDialog.dismiss();pendingLocationDialog=null;}
   clearPendingLocationCallback(callback);
  }
 }
 private void cancelPendingSitePermissionsFor(WebView owner){
  if(owner==null)return;
  if(pendingMediaWebView==owner&&pendingMediaRequest!=null){
   android.webkit.PermissionRequest request=pendingMediaRequest;
   request.deny();
   if(pendingMediaDialog!=null){pendingMediaDialog.dismiss();pendingMediaDialog=null;}
   clearPendingMediaRequest(request);
  }
  cancelPendingLocationPromptFor(owner);
 }
 private void requestLocationRuntimePermission(String origin,
     android.webkit.GeolocationPermissions.Callback callback){
  if(pendingLocationCallback!=null&&pendingLocationCallback!=callback){
   pendingLocationCallback.invoke(pendingLocationOrigin,false,false);
   clearPendingLocationCallback(pendingLocationCallback);
   if(pendingLocationDialog!=null){pendingLocationDialog.dismiss();pendingLocationDialog=null;}
  }
  pendingLocationCallback=callback;pendingLocationOrigin=origin;
  boolean alreadyGranted=checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)
      ==android.content.pm.PackageManager.PERMISSION_GRANTED
      ||checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)
      ==android.content.pm.PackageManager.PERMISSION_GRANTED;
  if(alreadyGranted){
   callback.invoke(origin,true,false);
   clearPendingLocationCallback(callback);
  }else{
   pendingLocationRuntimePermissionInFlight=true;
   requestPermissions(new String[]{
       android.Manifest.permission.ACCESS_FINE_LOCATION,
       android.Manifest.permission.ACCESS_COARSE_LOCATION},REQUEST_SITE_LOCATION);
  }
 }
 private void showSitePermissions(){
  SitePermissionStore store=new SitePermissionStore(this);
  java.util.List<SitePermissionStore.Decision> decisions=store.getAll();
  if(decisions.isEmpty()){
   new AlertDialog.Builder(this).setTitle("Site permissions")
       .setMessage("No remembered site permission decisions.")
       .setPositiveButton("OK",null).show();
   return;
  }
  CharSequence[] labels=new CharSequence[decisions.size()];
  for(int i=0;i<decisions.size();i++){
   SitePermissionStore.Decision item=decisions.get(i);
   labels[i]=item.origin+"\n"+item.permission+" — "+(item.allowed?"Allowed":"Blocked");
  }
  new AlertDialog.Builder(this).setTitle("Remembered site permissions")
      .setItems(labels,(dialog,which)->manageSitePermission(decisions.get(which)))
      .setNeutralButton("Clear all",(dialog,which)->confirmClearSitePermissions())
      .setNegativeButton("Close",null).show();
 }
 private void manageSitePermission(SitePermissionStore.Decision decision){
  new AlertDialog.Builder(this).setTitle(decision.origin)
      .setMessage(decision.permission+": "+(decision.allowed?"Allowed":"Blocked")
          +" (remembered decision)")
      .setPositiveButton("Forget decision",(dialog,which)->{
       SitePermissionStore store=new SitePermissionStore(this);
       boolean cleared=store.clearDecision(decision.origin,decision.permission);
       Toast.makeText(this,cleared?"Site decision forgotten.":"Could not update site decision.",
           Toast.LENGTH_SHORT).show();
       showSitePermissions();
      })
      .setNegativeButton("Close",null).show();
 }
 private void confirmClearSitePermissions(){
  new AlertDialog.Builder(this).setTitle("Clear remembered site permissions?")
      .setMessage("This forgets SYNTAX's per-site allow and block choices. Android app-level permissions remain unchanged.")
      .setNegativeButton("Cancel",null)
      .setPositiveButton("Clear",(dialog,which)->{
       boolean cleared=new SitePermissionStore(this).clearAll();
       Toast.makeText(this,cleared?"Remembered site decisions cleared.":"Could not clear site decisions.",
           Toast.LENGTH_SHORT).show();
      }).show();
 }
 private void openAppPermissionSettings(){
  Intent intent=new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
      Uri.parse("package:"+getPackageName()));
  startActivity(intent);
 }
 @Override public void onRequestPermissionsResult(int requestCode,String[] permissions,int[] grantResults){
  super.onRequestPermissionsResult(requestCode,permissions,grantResults);
  if(requestCode==REQUEST_SITE_MEDIA){
   pendingMediaRuntimePermissionInFlight=false;
   if(pendingMediaRequest==null)return;
   android.webkit.PermissionRequest request=pendingMediaRequest;
   boolean granted=(!pendingMediaNeedsAudio
       ||checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)
           ==android.content.pm.PackageManager.PERMISSION_GRANTED)
       &&(!pendingMediaNeedsVideo
       ||checkSelfPermission(android.Manifest.permission.CAMERA)
           ==android.content.pm.PackageManager.PERMISSION_GRANTED);
   if(granted)request.grant(request.getResources());
   else request.deny();
   clearPendingMediaRequest(request);
  }else if(requestCode==REQUEST_SITE_LOCATION){
   pendingLocationRuntimePermissionInFlight=false;
   if(pendingLocationCallback==null)return;
   boolean granted=checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)
       ==android.content.pm.PackageManager.PERMISSION_GRANTED
       ||checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)
       ==android.content.pm.PackageManager.PERMISSION_GRANTED;
   android.webkit.GeolocationPermissions.Callback callback=pendingLocationCallback;
   callback.invoke(pendingLocationOrigin,granted,false);
   clearPendingLocationCallback(callback);
  }
 }
 private void recoverRenderer(WebView crashed){
  int index=tabs.indexOf(crashed);
  if(index<0){crashed.destroy();return;}
  boolean wasActive=index==selectedTab;
  cancelPendingFileChooserFor(crashed);
  int oldId=crashed.getId();
  failedMainFrameLoads.remove(crashed);
  loadingTabs.remove(crashed);
  cancelPendingSitePermissionsFor(crashed);
  browserContainer.removeView(crashed);
  crashed.stopLoading();
  crashed.setWebChromeClient(null);
  crashed.setWebViewClient(null);
  crashed.destroy();

  WebView replacement=new WebView(this);
  replacement.setId(oldId);
  replacement.setBackgroundColor(BG);
  replacement.setOverScrollMode(View.OVER_SCROLL_NEVER);
  configureBrowser(replacement);
  tabs.set(index,replacement);
  tabLoaded.set(index,false);
  browserContainer.addView(replacement,new LinearLayout.LayoutParams(-1,-1));
  if(wasActive){
   switchTab(index);
   Toast.makeText(this,"A page renderer stopped. The tab has been restarted.",
       Toast.LENGTH_LONG).show();
  }else{
   replacement.setVisibility(View.GONE);
  }
  saveTabSession();
 }
 private void createTab(String url,boolean activate){
  String safeUrl=BrowserAddressResolver.resolveWebAddress(url);
  if(safeUrl==null)safeUrl=BrowserPreferences.getHomePage(this);
  if(tabs.size()>=BrowserTabSessionStore.MAX_TABS){
   Toast.makeText(this,"Close a tab before opening another.",Toast.LENGTH_SHORT).show();
   return;
  }
  WebView view=new WebView(this);
  view.setId(tabs.isEmpty()?R.id.browser_view:View.generateViewId());
  view.setBackgroundColor(BG);
  view.setOverScrollMode(View.OVER_SCROLL_NEVER);
  configureBrowser(view);
  tabs.add(view);
  tabUrls.add(safeUrl);
  tabLoaded.add(false);
  browserContainer.addView(view,new LinearLayout.LayoutParams(-1,-1));
  if(activate)switchTab(tabs.size()-1);
  else view.setVisibility(View.GONE);
  updateTabCount();
 }
 private void switchTab(int index){
  if(!BrowserTabSelection.isValidIndex(index,tabs.size()))return;
  selectedTab=index;
  for(int i=0;i<tabs.size();i++)tabs.get(i).setVisibility(i==index?View.VISIBLE:View.GONE);
  browser=tabs.get(index);
  updateReloadButton(loadingTabs.contains(browser));
  if(!tabLoaded.get(index)){
   tabLoaded.set(index,true);
   address.setText(tabUrls.get(index));
   browser.loadUrl(tabUrls.get(index));
  }else{
   address.setText(browser.getUrl()==null?tabUrls.get(index):browser.getUrl());
  }
  int currentProgress=browser.getProgress();
  progress.setProgress(currentProgress);
  progress.setVisibility(currentProgress>=100?View.GONE:View.VISIBLE);
  updateNavigation();
  updateTabCount();
  saveTabSession();
 }
 private void updateReloadButton(boolean loading){
  if(reloadButton==null)return;
  reloadButton.setText(loading?"×":"↻");
  reloadButton.setContentDescription(loading?"Stop loading":"Reload");
 }
 private void updateTabCount(){
  if(tabsButton!=null){
   tabsButton.setText("▢ "+tabs.size());
   tabsButton.setContentDescription("Show "+tabs.size()+" open tabs");
  }
 }
 private void saveTabSession(){
  new BrowserTabSessionStore(this).save(tabUrls,selectedTab);
 }
 private void showBrowserMenu(View anchor){
  android.widget.PopupMenu popup=new android.widget.PopupMenu(this,anchor);
  popup.getMenu().add(0,1,0,"New tab");
  popup.getMenu().add(0,2,1,"Home");
  popup.getMenu().add(0,3,2,"Add bookmark");
  popup.getMenu().add(0,4,3,"Bookmarks");
  popup.getMenu().add(0,5,4,"History");
  popup.getMenu().add(0,6,5,"Downloads");
  popup.getMenu().add(0,7,6,"Settings");
  popup.getMenu().add(0,8,7,"App updates");
  popup.setOnMenuItemClickListener(item->{
   if(browser==null)return false;
   switch(item.getItemId()){
    case 1:createTab(BrowserPreferences.getHomePage(this),true);return true;
    case 2:browser.loadUrl(BrowserPreferences.getHomePage(this));return true;
    case 3:addCurrentBookmark();return true;
    case 4:showBookmarks();return true;
    case 5:showHistory();return true;
    case 6:showDownloads();return true;
    case 7:showSettings();return true;
    case 8:showUpdateSettings();return true;
    default:return false;
   }
  });
  popup.show();
 }
 private void showDownloads(){
  BrowserDownloadStore store=new BrowserDownloadStore(this);
  java.util.List<BrowserDownloadStore.Download> downloads=store.getDownloads();
  if(downloads.isEmpty()){
   new AlertDialog.Builder(this).setTitle("Downloads")
       .setMessage("No downloads started in SYNTAX.")
       .setPositiveButton("OK",null).show();
   return;
  }
  CharSequence[] labels=new CharSequence[downloads.size()];
  for(int i=0;i<downloads.size();i++){
   BrowserDownloadStore.Download item=downloads.get(i);
   labels[i]=item.title+"\n"+downloadStatus(item);
  }
  new AlertDialog.Builder(this).setTitle("Downloads")
      .setItems(labels,(dialog,which)->manageDownload(downloads.get(which)))
      .setNegativeButton("Close",null).show();
 }
 private String downloadStatus(BrowserDownloadStore.Download item){
  if(item.status==DownloadManager.STATUS_SUCCESSFUL)return "Complete";
  if(item.status==DownloadManager.STATUS_FAILED)return "Failed ("+item.reason+")";
  if(item.status==DownloadManager.STATUS_PAUSED)return "Paused";
  if(item.status==DownloadManager.STATUS_PENDING)return "Queued";
  if(item.status==DownloadManager.STATUS_RUNNING){
   if(item.totalBytes>0)return "Downloading "+(item.receivedBytes*100/item.totalBytes)+"%";
   return "Downloading";
  }
  return "Unknown status";
 }
 private void manageDownload(BrowserDownloadStore.Download item){
  BrowserDownloadStore store=new BrowserDownloadStore(this);
  AlertDialog.Builder dialog=new AlertDialog.Builder(this).setTitle(item.title)
      .setMessage(downloadStatus(item));
  if(item.isComplete()){
   dialog.setPositiveButton("Open",(d,w)->{
    android.net.Uri uri=store.getCompletedUri(item.id);
    if(uri==null){
     Toast.makeText(this,"Downloaded file is no longer available.",Toast.LENGTH_SHORT).show();
     return;
    }
    Intent intent=new Intent(Intent.ACTION_VIEW);
    intent.setDataAndType(uri,item.mimeType==null?"*/*":item.mimeType);
    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
    try{startActivity(intent);}
    catch(android.content.ActivityNotFoundException error){
     Toast.makeText(this,"No app can open this file type.",Toast.LENGTH_SHORT).show();
    }
   });
  }else if(item.isActive()){
   dialog.setNeutralButton("Cancel download",(d,w)->{
    boolean cancelled=store.cancel(item.id);
    Toast.makeText(this,cancelled?"Download cancelled.":"Download could not be cancelled.",
        Toast.LENGTH_SHORT).show();
    showDownloads();
   });
  }
  dialog.setNegativeButton("Close",null).show();
 }
 private void showTabs(){
  if(tabs.isEmpty())return;
  CharSequence[] labels=new CharSequence[tabs.size()];
  for(int i=0;i<tabs.size();i++){
   WebView view=tabs.get(i);
   String title=view.getTitle();
   labels[i]=(i==selectedTab?"● ":"")+((title==null||title.trim().isEmpty())?"New tab":title)
       +"\n"+tabUrls.get(i);
  }
  // Selecting a row switches immediately; it must never create another tab.
  new AlertDialog.Builder(this).setTitle("Open tabs")
      .setItems(labels,(dialog,which)->switchTab(which))
      .setPositiveButton("New tab",(dialog,which)->createTab(
          BrowserPreferences.getHomePage(this),true))
      .setNeutralButton("Close current tab",(dialog,which)->closeTab(selectedTab))
      .setNegativeButton("Done",null).show();
 }
 private void closeTab(int index){
  if(index<0||index>=tabs.size())return;
  WebView removed=tabs.remove(index);
  cancelPendingFileChooserFor(removed);
  tabUrls.remove(index);
  tabLoaded.remove(index);
  failedMainFrameLoads.remove(removed);
  loadingTabs.remove(removed);
  cancelPendingSitePermissionsFor(removed);
  removed.stopLoading();
  removed.setWebChromeClient(null);
  removed.setWebViewClient(null);
  browserContainer.removeView(removed);
  removed.destroy();
  if(tabs.isEmpty()){
   browser=null;
   createTab(BrowserPreferences.getHomePage(this),true);
  }else{
   selectedTab=BrowserTabSelection.afterClose(selectedTab,index,tabs.size());
   switchTab(selectedTab);
  }
  updateTabCount();
  saveTabSession();
 }
 private void showSettings(){
  EditText homePage=new EditText(this);
  homePage.setSingleLine(true);
  homePage.setText(BrowserPreferences.getHomePage(this));
  homePage.setHint("https://example.com");
  homePage.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_URI);
  int inset=dp(20);
  LinearLayout container=new LinearLayout(this);
  container.setPadding(inset,dp(4),inset,0);
  container.addView(homePage,new LinearLayout.LayoutParams(-1,dp(52)));
  Button permissions=button("Manage app permissions",false);
  permissions.setTextSize(13);
  permissions.setOnClickListener(v->openAppPermissionSettings());
  container.addView(permissions,new LinearLayout.LayoutParams(-1,dp(48)));
  Button sitePermissions=button("Manage site permissions",false);
  sitePermissions.setTextSize(13);
  sitePermissions.setOnClickListener(v->showSitePermissions());
  container.addView(sitePermissions,new LinearLayout.LayoutParams(-1,dp(42)));
  Button updates=button("Check for updates",false);
  updates.setTextSize(13);
  updates.setOnClickListener(v->checkForUpdates());
  container.addView(updates,new LinearLayout.LayoutParams(-1,dp(42)));
  new AlertDialog.Builder(this)
   .setTitle("Browser settings")
   .setMessage("Home page")
   .setView(container)
   .setNegativeButton("Cancel",null)
   .setPositiveButton("Save",(dialog,which)->{
    if(BrowserPreferences.setHomePage(this,homePage.getText().toString())){
     Toast.makeText(this,"Home page saved.",Toast.LENGTH_SHORT).show();
    }else{
     Toast.makeText(this,"Enter a valid HTTP or HTTPS address.",Toast.LENGTH_LONG).show();
    }
   })
   .setNeutralButton("Clear browsing data",(dialog,which)->confirmClearBrowsingData())
   .show();
 }
 private void showUpdateSettings(){
  LinearLayout panel=new LinearLayout(this);
  panel.setOrientation(LinearLayout.VERTICAL);
  int inset=dp(20);
  panel.setPadding(inset,dp(12),inset,dp(8));
  TextView appName=new TextView(this);
  appName.setText("SYNTAX");
  appName.setTextSize(20);
  appName.setTypeface(null,android.graphics.Typeface.BOLD);
  panel.addView(appName,new LinearLayout.LayoutParams(-1,dp(32)));
  TextView currentVersion=new TextView(this);
  String installedVersion="Installed version";
  try{
   android.content.pm.PackageInfo info=getPackageManager().getPackageInfo(getPackageName(),0);
   installedVersion="Current version: "+info.versionName;
  }catch(android.content.pm.PackageManager.NameNotFoundException ignored){}
  currentVersion.setText(installedVersion);
  currentVersion.setTextSize(14);
  panel.addView(currentVersion,new LinearLayout.LayoutParams(-1,dp(28)));
  TextView explanation=new TextView(this);
  explanation.setText("SYNTAX checks its official GitHub releases automatically from this screen. Updates are verified before Android asks you to confirm installation.");
  explanation.setTextSize(14);
  explanation.setPadding(0,dp(8),0,dp(16));
  panel.addView(explanation,new LinearLayout.LayoutParams(-1,-2));
  Button check=button("CHECK FOR UPDATES",true);
  check.setTextSize(14);
  check.setOnClickListener(v->checkForUpdates());
  panel.addView(check,new LinearLayout.LayoutParams(-1,dp(48)));
  new AlertDialog.Builder(this).setTitle("App updates")
      .setView(panel).setNegativeButton("Close",null).show();
 }
 private void checkForUpdates(){
  AlertDialog waiting=new AlertDialog.Builder(this).setTitle("Checking for updates")
      .setMessage("Checking the official SYNTAX GitHub release and verifying its publisher signature.")
      .setCancelable(false).create();
  waiting.show();
  new Thread(()->{
   BrowserUpdateManifest update=null;
   Exception failure=null;
   try{update=BrowserUpdateChecker.checkForUpdate(getApplicationContext());}
   catch(Exception error){failure=error;}
   final BrowserUpdateManifest result=update;
   final Exception problem=failure;
   runOnUiThread(()->{
    if(waiting.isShowing())waiting.dismiss();
    if(isFinishing()||isDestroyed())return;
    if(problem!=null){
     new AlertDialog.Builder(this).setTitle("Update check unavailable")
         .setMessage(problem.getMessage()==null?"The update could not be verified.":problem.getMessage())
         .setPositiveButton("OK",null).show();
    }else if(result==null){
     new AlertDialog.Builder(this).setTitle("SYNTAX is up to date")
         .setMessage("No newer signed release is available.")
         .setPositiveButton("OK",null).show();
    }else{
     showUpdateAvailable(result);
    }
   });
  },"syntax-update-check").start();
 }
 private void showUpdateAvailable(BrowserUpdateManifest update){
  new AlertDialog.Builder(this).setTitle("SYNTAX update available")
      .setMessage("Version "+update.versionName+" is available. The APK will be downloaded, checked against its signed SHA-256 digest and signing certificate, then handed to Android for your confirmation.")
      .setNegativeButton("Later",null)
      .setPositiveButton("Download and verify",(dialog,which)->downloadAndVerifyUpdate(update))
      .show();
 }
 private void downloadAndVerifyUpdate(BrowserUpdateManifest update){
  android.content.SharedPreferences updateState=getSharedPreferences("syntax_update_state",MODE_PRIVATE);
  if(updateState.getLong("expected_version_code",-1L)>0L){
   Toast.makeText(this,"An update installation is already pending.",Toast.LENGTH_SHORT).show();
   return;
  }
  if(updateDownloadWorker!=null&&updateDownloadWorker.isAlive())return;
  ProgressBar downloadProgress=new ProgressBar(this,null,
      android.R.attr.progressBarStyleHorizontal);
  downloadProgress.setMax(100);
  TextView progressText=new TextView(this);
  progressText.setTextColor(TEXT);
  progressText.setText("Preparing secure download…");
  progressText.setPadding(dp(20),dp(8),dp(20),dp(4));
  LinearLayout progressContent=new LinearLayout(this);
  progressContent.setOrientation(LinearLayout.VERTICAL);
  progressContent.setPadding(dp(20),dp(8),dp(20),dp(4));
  progressContent.addView(progressText,new LinearLayout.LayoutParams(-1,-2));
  progressContent.addView(downloadProgress,new LinearLayout.LayoutParams(-1,dp(8)));
  AlertDialog waiting=new AlertDialog.Builder(this).setTitle("Downloading update")
      .setMessage("The APK will be verified before Android's installer is opened.")
      .setView(progressContent).setCancelable(false)
      .setNegativeButton("Cancel",(dialog,which)->{
       Thread worker=updateDownloadWorker;
       if(worker!=null)worker.interrupt();
      }).create();
  waiting.show();
  Thread worker=new Thread(()->{
   Uri verified=null;
   Exception failure=null;
   try{
    verified=BrowserUpdateInstaller.downloadAndVerify(getApplicationContext(),update,
        new BrowserUpdateInstaller.ProgressListener(){
         @Override public boolean isCancelled(){
          return Thread.currentThread().isInterrupted();
         }
         @Override public void onProgress(long received,long total){
          runOnUiThread(()->{
           if(!waiting.isShowing()||isFinishing()||isDestroyed())return;
           if(total>0){
            int percent=(int)Math.min(100L,(received*100L)/total);
            downloadProgress.setIndeterminate(false);
            downloadProgress.setProgress(percent);
            progressText.setText("Downloaded "+android.text.format.Formatter
                .formatShortFileSize(MainActivity.this,received)+" of "+
                android.text.format.Formatter.formatShortFileSize(MainActivity.this,total));
           }else{
            downloadProgress.setIndeterminate(true);
            progressText.setText("Downloaded "+
                android.text.format.Formatter.formatShortFileSize(MainActivity.this,received));
           }
          });
         }
        });
   }catch(Exception error){failure=error;}
   final Uri result=verified;
   final Exception problem=failure;
   runOnUiThread(()->{
    updateDownloadWorker=null;
    if(waiting.isShowing())waiting.dismiss();
    if(isFinishing()||isDestroyed())return;
    if(problem!=null){
     if(problem instanceof InterruptedException){
      Toast.makeText(this,"Update download cancelled.",Toast.LENGTH_SHORT).show();
     }else{
      new AlertDialog.Builder(this).setTitle("Update verification failed")
          .setMessage(problem.getMessage()==null?"The downloaded APK was rejected.":problem.getMessage())
          .setPositiveButton("OK",null).show();
     }
    }else{
     pendingUpdateUri=result;
     pendingUpdateVersionCode=update.versionCode;
     pendingUpdateVersionName=update.versionName;
     persistVerifiedUpdate();
     showVerifiedUpdateConfirmation();
    }
   });
  },"syntax-update-download");
  updateDownloadWorker=worker;
  worker.start();
 }
 private void persistVerifiedUpdate(){
  if(pendingUpdateUri==null||pendingUpdateVersionCode<=0L||pendingUpdateVersionName==null)return;
  boolean saved=getSharedPreferences("syntax_update_state",MODE_PRIVATE).edit()
      .putString("verified_update_uri",pendingUpdateUri.toString())
      .putLong("verified_update_version_code",pendingUpdateVersionCode)
      .putString("verified_update_version_name",pendingUpdateVersionName)
      .putLong("verified_update_created_at",System.currentTimeMillis()).commit();
  if(!saved){
   clearPendingUpdate();
   Toast.makeText(this,"The verified update could not be saved for recovery.",Toast.LENGTH_LONG).show();
  }
 }
 private void restoreVerifiedUpdate(){
  android.content.SharedPreferences state=getSharedPreferences("syntax_update_state",MODE_PRIVATE);
  String uri=state.getString("verified_update_uri",null);
  long version=state.getLong("verified_update_version_code",0L);
  String name=state.getString("verified_update_version_name",null);
  long created=state.getLong("verified_update_created_at",0L);
  if(uri==null&&version<=0L&&name==null&&created<=0L){clearVerifiedUpdateState();return;}
  if(!BrowserUpdateHandoffState.hasCompleteVerifiedUpdate(uri,version,name,created)){
   if(uri!=null){try{BrowserUpdateInstaller.discardDownloadedUpdate(this,Uri.parse(uri));}catch(RuntimeException ignored){}}
   clearVerifiedUpdateState();
   return;
  }
  if(!BrowserUpdateHandoffState.shouldRestoreVerifiedUpdate(created,System.currentTimeMillis())){
   try{BrowserUpdateInstaller.discardDownloadedUpdate(this,Uri.parse(uri));}catch(RuntimeException ignored){}
   clearVerifiedUpdateState();
   return;
  }
  if(state.getBoolean("waiting_install_permission",false)){
   pendingUpdateUri=Uri.parse(uri);pendingUpdateVersionCode=version;pendingUpdateVersionName=name;
   if(Build.VERSION.SDK_INT<26||getPackageManager().canRequestPackageInstalls()){
    state.edit().remove("waiting_install_permission").apply();
    prepareUpdateInstall();
   }
   return;
  }
  try{pendingUpdateUri=Uri.parse(uri);pendingUpdateVersionCode=version;pendingUpdateVersionName=name;}
  catch(RuntimeException invalid){clearVerifiedUpdateState();return;}
  showVerifiedUpdateConfirmation();
 }
 private void showVerifiedUpdateConfirmation(){
  if(pendingUpdateUri==null||isFinishing()||isDestroyed())return;
  new AlertDialog.Builder(this).setTitle("Update verified")
      .setMessage("The release signature, APK digest, package version and installed signing certificate match. Continue to Android's installer?")
      .setNegativeButton("Cancel",(d,w)->clearPendingUpdate())
      .setPositiveButton("Continue",(d,w)->prepareUpdateInstall())
      .show();
 }
 private void prepareUpdateInstall(){
  if(pendingUpdateUri==null)return;
  if(Build.VERSION.SDK_INT>=26&&!getPackageManager().canRequestPackageInstalls()){
   new AlertDialog.Builder(this).setTitle("Allow update installation")
       .setMessage("Android requires you to allow SYNTAX to request installation of updates. You can change this permission in system settings.")
       .setNegativeButton("Cancel",(dialog,which)->clearPendingUpdate())
       .setPositiveButton("Open settings",(dialog,which)->{
        Intent settings=new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:"+getPackageName()));
        getSharedPreferences("syntax_update_state",MODE_PRIVATE).edit()
            .putBoolean("waiting_install_permission",true).apply();
        try{startActivityForResult(settings,REQUEST_INSTALL_PERMISSION);}
        catch(android.content.ActivityNotFoundException|SecurityException|IllegalArgumentException error){
         clearPendingUpdate();
         Toast.makeText(this,"Android install-permission settings are unavailable.",Toast.LENGTH_LONG).show();
        }
       }).show();
   return;
  }
  launchUpdateInstaller();
 }
 private void launchUpdateInstaller(){
  if(pendingUpdateUri==null)return;
  Intent installer=new Intent(Intent.ACTION_VIEW);
  installer.setDataAndType(pendingUpdateUri,"application/vnd.android.package-archive");
  installer.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
  android.content.SharedPreferences state=getSharedPreferences("syntax_update_state",MODE_PRIVATE);
  long generation=BrowserUpdateHandoffState.nextGeneration(state.getLong("handoff_generation",0L));
  Uri handedOffUri=pendingUpdateUri;
  boolean handoffSaved=state.edit().remove("installer_returned").remove("installer_result").remove("installer_result_generation")
      .putLong("expected_version_code",pendingUpdateVersionCode)
      .putString("expected_version_name",pendingUpdateVersionName)
      .putString("staged_download_uri",pendingUpdateUri.toString())
      .putLong("handoff_time",System.currentTimeMillis()).putLong("handoff_generation",generation)
      .remove("verified_update_uri").remove("verified_update_version_code")
      .remove("verified_update_version_name").remove("verified_update_created_at").commit();
  if(!handoffSaved){
   clearPendingUpdate();
   Toast.makeText(this,"The installer handoff could not be saved safely.",Toast.LENGTH_LONG).show();
   return;
  }
  try{
   startActivityForResult(installer,REQUEST_UPDATE_INSTALLER);
   pendingUpdateUri=null;pendingUpdateVersionCode=0L;pendingUpdateVersionName=null;
  }catch(android.content.ActivityNotFoundException|SecurityException|IllegalArgumentException error){
   state.edit().remove("expected_version_code").remove("expected_version_name")
       .remove("staged_download_uri").remove("handoff_time")
       .remove("installer_returned").remove("installer_result").remove("installer_result_generation").apply();
   pendingUpdateUri=handedOffUri;
   clearPendingUpdate();
   Toast.makeText(this,"Android package installer could not be opened. The verified download was cleaned up.",Toast.LENGTH_LONG).show();
  }
 }
 @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
  super.onActivityResult(requestCode,resultCode,data);
  if(requestCode==REQUEST_FILE_CHOOSER){
   android.webkit.ValueCallback<Uri[]> callback=pendingFileChooserCallback;
   pendingFileChooserCallback=null;
   pendingFileChooserWebView=null;
   if(callback!=null){
    Uri[] results=resultCode==RESULT_OK
        ?WebChromeClient.FileChooserParams.parseResult(resultCode,data):null;
    callback.onReceiveValue(results);
   }
   return;
  }
  if(requestCode==REQUEST_UPDATE_INSTALLER){
   android.content.SharedPreferences state=getSharedPreferences("syntax_update_state",MODE_PRIVATE);
   long generation=state.getLong("handoff_generation",0L);
   state.edit().putBoolean("installer_returned",true).putInt("installer_result",resultCode)
       .putLong("installer_result_generation",generation).apply();
   verifyPendingUpdateResult(generation);
   new android.os.Handler(getMainLooper()).postDelayed(
       ()->verifyPendingUpdateResult(generation),BrowserUpdateInstallState.CANCEL_SETTLE_MS+250L);
   return;
  }
  if(requestCode==REQUEST_INSTALL_PERMISSION&&pendingUpdateUri!=null){
   getSharedPreferences("syntax_update_state",MODE_PRIVATE).edit().remove("waiting_install_permission").apply();
   if(Build.VERSION.SDK_INT>=26&&getPackageManager().canRequestPackageInstalls()){
    prepareUpdateInstall();
   }else{
    clearPendingUpdate();
    Toast.makeText(this,"Update installation permission was not enabled.",Toast.LENGTH_SHORT).show();
   }
  }
 }
 private void confirmClearBrowsingData(){
  new AlertDialog.Builder(this).setTitle("Clear browsing data?")
      .setMessage("This clears browser history, cached files, cookies, website storage and remembered per-site permission decisions. Bookmarks and downloaded files are kept; Android app-level permissions are unchanged.")
      .setNegativeButton("Cancel",null)
      .setPositiveButton("Clear",(dialog,which)->{
       for(WebView tab:tabs){
        tab.clearCache(true);
        tab.clearFormData();
        tab.clearHistory();
       }
       HistoryStore history=new HistoryStore(this);
       int removed;
       try{removed=history.clearHistory();}finally{history.close();}
       new SitePermissionStore(this).clearAll();
       android.webkit.WebStorage.getInstance().deleteAllData();
       CookieManager cookies=CookieManager.getInstance();
       cookies.removeAllCookies(value->{
        cookies.flush();
        Toast.makeText(this,"Browsing data cleared. History records removed: "+removed,
            Toast.LENGTH_LONG).show();
       });
      }).show();
 }
 private void addCurrentBookmark(){
  if(browser==null)return;
  BookmarkStore store=new BookmarkStore(this);
  try{
   long id=store.addBookmark(browser.getTitle(),browser.getUrl());
   Toast.makeText(this,id>0?"Bookmark saved.":"Bookmark already exists or page URL is invalid.",
      Toast.LENGTH_SHORT).show();
  }finally{store.close();}
 }
 private void showBookmarks(){
  BookmarkStore store=new BookmarkStore(this);
  java.util.List<BookmarkStore.Bookmark> bookmarks;
  try{bookmarks=store.getBookmarks();}finally{store.close();}
  if(bookmarks.isEmpty()){
   new AlertDialog.Builder(this).setTitle("Bookmarks")
      .setMessage("No bookmarks saved yet.")
      .setPositiveButton("OK",null).show();
   return;
  }
  CharSequence[] labels=new CharSequence[bookmarks.size()];
  for(int i=0;i<bookmarks.size();i++){
   BookmarkStore.Bookmark item=bookmarks.get(i);
   labels[i]=item.title+"\n"+item.url;
  }
  new AlertDialog.Builder(this).setTitle("Bookmarks")
      .setItems(labels,(dialog,which)->manageBookmark(bookmarks.get(which)))
      .setNegativeButton("Close",null).show();
 }
 private void manageBookmark(BookmarkStore.Bookmark bookmark){
  new AlertDialog.Builder(this).setTitle(bookmark.title)
      .setMessage(bookmark.url)
      .setPositiveButton("Open",(dialog,which)->{
       if(browser!=null)browser.loadUrl(bookmark.url);
      })
      .setNeutralButton("Edit",(dialog,which)->editBookmark(bookmark))
      .setNegativeButton("Delete",(dialog,which)->{
       BookmarkStore store=new BookmarkStore(this);
       boolean deleted;
       try{deleted=store.deleteBookmark(bookmark.id);}finally{store.close();}
       Toast.makeText(this,deleted?"Bookmark deleted.":"Bookmark could not be deleted.",
          Toast.LENGTH_SHORT).show();
       showBookmarks();
      }).show();
 }
 private void editBookmark(BookmarkStore.Bookmark bookmark){
  EditText titleField=new EditText(this);
  titleField.setSingleLine(true);
  titleField.setText(bookmark.title);
  titleField.setHint("Bookmark name");
  EditText urlField=new EditText(this);
  urlField.setSingleLine(true);
  urlField.setText(bookmark.url);
  urlField.setHint("https://example.com");
  urlField.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_URI);
  LinearLayout fields=new LinearLayout(this);
  fields.setOrientation(LinearLayout.VERTICAL);
  fields.setPadding(dp(20),dp(4),dp(20),0);
  fields.addView(titleField,new LinearLayout.LayoutParams(-1,dp(48)));
  fields.addView(urlField,new LinearLayout.LayoutParams(-1,dp(48)));
  new AlertDialog.Builder(this).setTitle("Edit bookmark")
      .setView(fields)
      .setNegativeButton("Cancel",null)
      .setPositiveButton("Save",(dialog,which)->{
       BookmarkStore store=new BookmarkStore(this);
       boolean updated;
       try{updated=store.updateBookmark(bookmark.id,titleField.getText().toString(),
           urlField.getText().toString());}finally{store.close();}
       Toast.makeText(this,updated?"Bookmark updated.":"Invalid address or another bookmark already uses that URL.",
           Toast.LENGTH_LONG).show();
       showBookmarks();
      }).show();
 }
 private void showHistory(){
  HistoryStore store=new HistoryStore(this);
  java.util.List<HistoryStore.Visit> visits;
  try{visits=store.getRecentVisits(100);}finally{store.close();}
  if(visits.isEmpty()){
   new AlertDialog.Builder(this).setTitle("History")
      .setMessage("No browsing history.")
      .setPositiveButton("OK",null).show();
   return;
  }
  CharSequence[] labels=new CharSequence[visits.size()];
  for(int i=0;i<visits.size();i++){
   HistoryStore.Visit visit=visits.get(i);
   labels[i]=visit.title+"\n"+visit.url;
  }
  new AlertDialog.Builder(this).setTitle("History")
      .setItems(labels,(dialog,which)->{
       if(browser!=null)browser.loadUrl(visits.get(which).url);
      })
      .setNeutralButton("Clear history",(dialog,which)->confirmClearHistory())
      .setNegativeButton("Close",null).show();
 }
 private void confirmClearHistory(){
  new AlertDialog.Builder(this).setTitle("Clear browsing history?")
      .setMessage("This removes saved visit records. It does not delete bookmarks or downloaded files.")
      .setNegativeButton("Cancel",null)
      .setPositiveButton("Clear",(dialog,which)->{
       HistoryStore store=new HistoryStore(this);
       int removed;
       try{removed=store.clearHistory();}finally{store.close();}
       Toast.makeText(this,"History cleared ("+removed+").",Toast.LENGTH_SHORT).show();
      }).show();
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
 @Override protected void onPause(){
  saveTabSession();
  super.onPause();
  for(WebView view:tabs)view.onPause();
 }
 @Override protected void onResume(){
  super.onResume();
  android.content.SharedPreferences updateState=getSharedPreferences("syntax_update_state",MODE_PRIVATE);
  resumePendingPermissionFlow(updateState);
  verifyPendingUpdateResult(updateState.getLong("handoff_generation",0L));
  for(WebView view:tabs)view.onResume();
 }
 private void resumePendingPermissionFlow(android.content.SharedPreferences state){
  if(!state.getBoolean("waiting_install_permission",false)||pendingUpdateUri==null)return;
  if(Build.VERSION.SDK_INT>=26&&getPackageManager().canRequestPackageInstalls()){
   state.edit().remove("waiting_install_permission").apply();
   prepareUpdateInstall();
  }
 }
 private void verifyPendingUpdateResult(long generation){
  android.content.SharedPreferences state=getSharedPreferences("syntax_update_state",MODE_PRIVATE);
  if(!BrowserUpdateHandoffState.isCurrentGeneration(generation,state.getLong("handoff_generation",0L)))return;
  long expected=state.getLong("expected_version_code",-1L);
  if(expected<=0L)return;
  String expectedName=state.getString("expected_version_name","");
  String stagedUri=state.getString("staged_download_uri",null);
  long handoffTime=state.getLong("handoff_time",0L);
  long installed;
  try{
   android.content.pm.PackageInfo info=getPackageManager().getPackageInfo(getPackageName(),0);
   installed=Build.VERSION.SDK_INT>=28?info.getLongVersionCode():info.versionCode;
  }catch(android.content.pm.PackageManager.NameNotFoundException error){
   return;
  }
  boolean returned=state.getBoolean("installer_returned",false)
      &&state.getLong("installer_result_generation",-1L)==generation;
  int result=state.getInt("installer_result",RESULT_CANCELED);
  BrowserUpdateInstallState.Outcome outcome=BrowserUpdateInstallState.evaluate(
      expected,installed,returned,result,handoffTime,System.currentTimeMillis());
  if(outcome==BrowserUpdateInstallState.Outcome.WAITING)return;
  state.edit().remove("expected_version_code").remove("expected_version_name")
      .remove("staged_download_uri").remove("handoff_time")
      .remove("installer_returned").remove("installer_result")
      .remove("installer_result_generation").apply();
  if(stagedUri!=null){
   BrowserUpdateInstaller.discardDownloadedUpdate(this,Uri.parse(stagedUri));
  }
  if(outcome==BrowserUpdateInstallState.Outcome.INSTALLED){
   Toast.makeText(this,"SYNTAX updated successfully to "+expectedName+".",Toast.LENGTH_LONG).show();
  }else if(outcome==BrowserUpdateInstallState.Outcome.CANCELLED){
   Toast.makeText(this,"Update installation was cancelled. Your existing SYNTAX version and data remain in place.",
       Toast.LENGTH_LONG).show();
  }else{
   Toast.makeText(this,"The update was not installed. Your existing SYNTAX version and data remain in place.",
       Toast.LENGTH_LONG).show();
  }
 }
 private void clearPendingUpdate(){
  if(pendingUpdateUri!=null)BrowserUpdateInstaller.discardDownloadedUpdate(this,pendingUpdateUri);
  clearVerifiedUpdateState();
  pendingUpdateUri=null;
  pendingUpdateVersionCode=0L;
  pendingUpdateVersionName=null;
 }
 private void clearVerifiedUpdateState(){
  getSharedPreferences("syntax_update_state",MODE_PRIVATE).edit()
      .remove("verified_update_uri").remove("verified_update_version_code")
      .remove("verified_update_version_name").remove("verified_update_created_at")
      .remove("waiting_install_permission").apply();
 }
 @Override protected void onSaveInstanceState(Bundle out){
  saveTabSession();
  super.onSaveInstanceState(out);
 }
 @Override protected void onDestroy(){
  if(updateDownloadWorker!=null){updateDownloadWorker.interrupt();updateDownloadWorker=null;}
  if(pendingFileChooserCallback!=null)pendingFileChooserCallback.onReceiveValue(null);
  pendingFileChooserCallback=null;pendingFileChooserWebView=null;
  if(pendingMediaDialog!=null){pendingMediaDialog.dismiss();pendingMediaDialog=null;}
  if(pendingLocationDialog!=null){pendingLocationDialog.dismiss();pendingLocationDialog=null;}
  if(pendingMediaRequest!=null){pendingMediaRequest.deny();pendingMediaRequest=null;}
  pendingMediaNeedsAudio=false;pendingMediaNeedsVideo=false;
  pendingMediaRuntimePermissionInFlight=false;pendingLocationRuntimePermissionInFlight=false;
  if(pendingLocationCallback!=null){
   pendingLocationCallback.invoke(pendingLocationOrigin,false,false);
   pendingLocationCallback=null;pendingLocationOrigin=null;pendingLocationWebView=null;
  }
  pendingMediaWebView=null;
  for(WebView view:tabs){
   view.stopLoading();view.setWebChromeClient(null);view.setWebViewClient(null);view.destroy();
  }
  tabs.clear();tabUrls.clear();tabLoaded.clear();failedMainFrameLoads.clear();loadingTabs.clear();browser=null;
  super.onDestroy();
 }
}
