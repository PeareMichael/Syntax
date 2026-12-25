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
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

public final class MainActivity extends Activity {
 private static final int BG=Color.rgb(0,0,0), SURFACE=Color.rgb(8,14,9);
 private static final int GREEN=Color.rgb(57,255,20), GREEN_DARK=Color.rgb(13,92,27), TEXT=Color.rgb(220,255,214);
 private EditText address;
 private Button back,forward; // Retained as navigation state references; no main-screen navigation buttons are shown.
 private ProgressBar progress;
 private WebView browser;
 private final java.util.ArrayList<WebView> tabs=new java.util.ArrayList<>();
 private final java.util.ArrayList<String> tabUrls=new java.util.ArrayList<>();
 private final java.util.ArrayList<Boolean> tabLoaded=new java.util.ArrayList<>();
 private final java.util.HashSet<WebView> failedMainFrameLoads=new java.util.HashSet<>();
 private int selectedTab=0;
 private LinearLayout browserContainer;
 private Button tabsButton,downloadsButton,reloadButton;
 private AlertDialog tabDialog;
 private final java.util.HashSet<WebView> loadingTabs=new java.util.HashSet<>();
 private static final int REQUEST_SITE_MEDIA=7101, REQUEST_SITE_LOCATION=7102;
 private static final int REQUEST_INSTALL_PERMISSION=7103;
 private static final int REQUEST_UPDATE_INSTALL_RESULT=7105;
 private Uri pendingUpdateUri;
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
  if(state!=null){String pending=state.getString("syntax.pendingUpdateUri");if(pending!=null)pendingUpdateUri=Uri.parse(pending);pendingUpdateVersionCode=state.getLong("syntax.pendingUpdateVersionCode",0L);pendingUpdateVersionName=state.getString("syntax.pendingUpdateVersionName");}
  if(Build.VERSION.SDK_INT>=35){
   getWindow().setStatusBarColor(Color.TRANSPARENT);
   getWindow().setNavigationBarColor(Color.TRANSPARENT);
  }else{
   getWindow().setStatusBarColor(BG);
   getWindow().setNavigationBarColor(BG);
  }
  if(Build.VERSION.SDK_INT>=23)getWindow().getDecorView().setSystemUiVisibility(0);
  LinearLayout root=new LinearLayout(this);
  root.setOrientation(LinearLayout.VERTICAL);
  root.setBackgroundColor(BG);
  root.setPadding(dp(14),dp(10),dp(14),dp(6));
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
   view.setPadding(dp(14)+left,dp(10)+top,dp(14)+right,dp(6)+bottom);
   return insets;
  });

  LinearLayout addressRow=new LinearLayout(this);
  addressRow.setGravity(Gravity.CENTER_VERTICAL);
  addressRow.setPadding(dp(8),dp(4),dp(6),dp(4));
  GradientDrawable addressFrame=rounded(SURFACE,dp(24));
  addressFrame.setStroke(dp(1),GREEN);
  addressRow.setBackground(addressFrame);

  ImageView logo=new ImageView(this);
  logo.setImageResource(R.drawable.syntax_logo_mark);
  logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
  logo.setContentDescription("SYNTAX logo");
  addressRow.addView(logo,new LinearLayout.LayoutParams(dp(58),dp(38)));

  View logoDivider=new View(this);
  logoDivider.setBackgroundColor(GREEN_DARK);
  LinearLayout.LayoutParams dividerParams=new LinearLayout.LayoutParams(dp(1),dp(28));
  dividerParams.leftMargin=dp(6);
  dividerParams.rightMargin=dp(8);
  addressRow.addView(logoDivider,dividerParams);

  address=new EditText(this);
  address.setSingleLine(true);
  address.setTextSize(16);
  address.setTextColor(TEXT);
  address.setHintTextColor(Color.rgb(112,154,105));
  address.setHint(R.string.address_hint);
  address.setContentDescription("Search or enter website");
  address.setImeOptions(EditorInfo.IME_ACTION_GO);
  address.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_URI);
  address.setSelectAllOnFocus(true);
  address.setPadding(dp(4),0,dp(6),0);
  address.setBackgroundColor(Color.TRANSPARENT);
  addressRow.addView(address,new LinearLayout.LayoutParams(0,dp(46),1f));

  View menuDivider=new View(this);
  menuDivider.setBackgroundColor(GREEN_DARK);
  LinearLayout.LayoutParams menuDividerParams=new LinearLayout.LayoutParams(dp(1),dp(28));
  menuDividerParams.leftMargin=dp(4);
  menuDividerParams.rightMargin=dp(4);
  addressRow.addView(menuDivider,menuDividerParams);
  Button menu=button("⋮",false);
  menu.setTextSize(27);
  menu.setContentDescription("More browser options");
  addressRow.addView(menu,new LinearLayout.LayoutParams(dp(42),dp(42)));
  root.addView(addressRow);

  LinearLayout tabControls=new LinearLayout(this);
  tabControls.setGravity(Gravity.CENTER_VERTICAL);
  tabControls.setPadding(0,dp(8),0,dp(6));
  tabsButton=button("New Tab 1",false);
  tabsButton.setContentDescription("Show open tabs");
  Button newTab=button("+  New Tab",false);
  newTab.setContentDescription("Open a new tab");
  tabControls.addView(tabsButton,new LinearLayout.LayoutParams(0,dp(44),1f));
  LinearLayout.LayoutParams newTabParams=new LinearLayout.LayoutParams(0,dp(44),1f);
  newTabParams.leftMargin=dp(6);
  tabControls.addView(newTab,newTabParams);
  root.addView(tabControls);

  progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
  progress.setMax(100);
  progress.setContentDescription("Page loading progress");
  progress.setProgressTintList(android.content.res.ColorStateList.valueOf(GREEN));
  progress.setVisibility(View.GONE);
  root.addView(progress,new LinearLayout.LayoutParams(-1,dp(3)));

  browserContainer=new LinearLayout(this);
  browserContainer.setOrientation(LinearLayout.VERTICAL);
  root.addView(browserContainer,new LinearLayout.LayoutParams(-1,0,1f));
  setContentView(root);

  menu.setOnClickListener(v->showOverflowMenu());
  address.setOnEditorActionListener((v,id,event)->{
   boolean enter=event!=null&&event.getKeyCode()==KeyEvent.KEYCODE_ENTER
      &&event.getAction()==KeyEvent.ACTION_DOWN;
   if(id==EditorInfo.IME_ACTION_GO||enter){loadAddress();return true;}
   return false;
  });
  tabsButton.setOnClickListener(v->showTabs());
  newTab.setOnClickListener(v->createTab(BrowserPreferences.getHomePage(this),true));
  BrowserTabSessionStore.Session session=new BrowserTabSessionStore(this)
      .load(BrowserPreferences.getHomePage(this));
  for(int i=0;i<session.urls.size();i++) createTab(session.urls.get(i),false);
  switchTab(session.selectedIndex);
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
  index=BrowserTabSelection.normalize(index,tabs.size());
  if(index<0)return;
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
  // Loading state is reflected by the Refresh action in the overflow menu.
 }
 private void updateTabCount(){
  if(tabsButton!=null){
   tabsButton.setText("New Tab "+(selectedTab+1));
   tabsButton.setContentDescription("Show "+tabs.size()+" open tabs");
  }
 }
 private void saveTabSession(){
  new BrowserTabSessionStore(this).save(tabUrls,selectedTab);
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
  LinearLayout list=new LinearLayout(this);
  list.setOrientation(LinearLayout.VERTICAL);
  int inset=dp(12);
  list.setPadding(inset,dp(4),inset,dp(4));
  for(int i=0;i<tabs.size();i++){
   final int tabIndex=i;
   WebView view=tabs.get(i);
   String title=view.getTitle();
   String label=((i==selectedTab)?"● ":"")+((title==null||title.trim().isEmpty())?"New tab":title)
       +"\n"+tabUrls.get(i);
   LinearLayout row=new LinearLayout(this);
   row.setGravity(Gravity.CENTER_VERTICAL);
   Button select=button(label,i==selectedTab);
   select.setTextSize(12);
   select.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);
   select.setMaxLines(2);
   select.setContentDescription("Switch to tab "+(i+1)+": "+tabUrls.get(i));
   row.addView(select,new LinearLayout.LayoutParams(0,dp(58),1f));
   Button close=button("×",false);
   close.setTextSize(20);
   close.setContentDescription("Close tab "+(i+1));
   LinearLayout.LayoutParams closeParams=new LinearLayout.LayoutParams(dp(48),dp(48));
   closeParams.leftMargin=dp(8);
   row.addView(close,closeParams);
   select.setOnClickListener(v->{
    if(tabIndex<tabs.size())switchTab(tabIndex);
    if(tabDialog!=null)tabDialog.dismiss();
   });
   close.setOnClickListener(v->{
    if(tabDialog!=null)tabDialog.dismiss();
    closeTab(tabIndex);
    if(!tabs.isEmpty())showTabs();
   });
   LinearLayout.LayoutParams rowParams=new LinearLayout.LayoutParams(-1,-2);
   rowParams.bottomMargin=dp(6);
   list.addView(row,rowParams);
  }
  android.widget.ScrollView scroll=new android.widget.ScrollView(this);
  scroll.addView(list);
  tabDialog=new AlertDialog.Builder(this).setTitle("Open tabs ("+tabs.size()+")")
      .setView(scroll)
      .setPositiveButton("New tab",(dialog,which)->createTab(
          BrowserPreferences.getHomePage(this),true))
      .setNegativeButton("Done",null).create();
  tabDialog.show();
 }
 private void manageTab(int index){
  if(index<0||index>=tabs.size())return;
  new AlertDialog.Builder(this).setTitle("Tab "+(index+1))
      .setMessage(tabUrls.get(index))
      .setPositiveButton("Switch",(dialog,which)->switchTab(index))
      .setNeutralButton("Close tab",(dialog,which)->closeTab(index))
      .setNegativeButton("Cancel",null).show();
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
 private void showOverflowMenu(){
  LinearLayout panel=new LinearLayout(this);
  panel.setOrientation(LinearLayout.VERTICAL);
  panel.setPadding(dp(12),dp(4),dp(12),dp(4));
  AlertDialog dialog=new AlertDialog.Builder(this)
      .setTitle("SYNTAX MENU")
      .setView(panel)
      .setNegativeButton("Close",null)
      .create();
  String[] actions={"Back","Forward","Refresh","New Tab","Bookmarks","History","Downloads","Installer & Updates","Settings","Browser Privacy","Exit"};
  for(String action:actions){
   Button item=button(action,false);
   item.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);
   item.setTextSize(16);
   LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(44));
   p.topMargin=dp(3);p.bottomMargin=dp(3);
   panel.addView(item,p);
   item.setOnClickListener(v->{dialog.dismiss();runOverflowAction(action);});
  }
  dialog.show();
 }
 private void runOverflowAction(String action){
  if("Back".equals(action)){if(browser!=null&&browser.canGoBack())browser.goBack();return;}
  if("Forward".equals(action)){if(browser!=null&&browser.canGoForward())browser.goForward();return;}
  if("Refresh".equals(action)){
   if(browser==null)return;
   if(loadingTabs.remove(browser)){failedMainFrameLoads.add(browser);browser.stopLoading();progress.setVisibility(View.GONE);updateReloadButton(false);}
   else browser.reload();
   return;
  }
  if("New Tab".equals(action)){createTab(BrowserPreferences.getHomePage(this),true);return;}
  if("Bookmarks".equals(action)){showBookmarks();return;}
  if("History".equals(action)){showHistory();return;}
  if("Downloads".equals(action)){showDownloads();return;}
  if("Installer & Updates".equals(action)){startActivity(new Intent(this,InstallerActivity.class));return;}
  if("Settings".equals(action)){showSettings();return;}
  if("Browser Privacy".equals(action)){showPrivacyOptions();return;}
  if("Exit".equals(action)){finish();}
 }
 private void showPrivacyOptions(){
  String[] options={"Manage site permissions","Manage app permissions","Clear browsing data"};
  new AlertDialog.Builder(this).setTitle("Browser Privacy").setItems(options,(d,which)->{
   if(which==0)showSitePermissions();
   else if(which==1)openAppPermissionSettings();
   else confirmClearBrowsingData();
  }).setNegativeButton("Close",null).show();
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
  Button updates=button("Installer & Updates",false);
  updates.setTextSize(13);
  updates.setOnClickListener(v->startActivity(new Intent(this,InstallerActivity.class)));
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
  AlertDialog waiting=new AlertDialog.Builder(this).setTitle("Downloading update")
      .setMessage("Android DownloadManager is downloading the APK. SYNTAX will verify it before opening the installer.")
      .setCancelable(false).create();
  waiting.show();
  new Thread(()->{
   Uri verified=null;
   Exception failure=null;
   try{verified=BrowserUpdateInstaller.downloadAndVerify(getApplicationContext(),update);}
   catch(Exception error){failure=error;}
   final Uri result=verified;
   final Exception problem=failure;
   runOnUiThread(()->{
    if(waiting.isShowing())waiting.dismiss();
    if(isFinishing()||isDestroyed())return;
    if(problem!=null){
     new AlertDialog.Builder(this).setTitle("Update verification failed")
         .setMessage(problem.getMessage()==null?"The downloaded APK was rejected.":problem.getMessage())
         .setPositiveButton("OK",null).show();
    }else{
     pendingUpdateUri=result;
     pendingUpdateVersionCode=update.versionCode;
     pendingUpdateVersionName=update.versionName;
     new AlertDialog.Builder(this).setTitle("Update verified")
         .setMessage("The release signature, APK digest, package version and installed signing certificate match. Continue to Android's installer?")
         .setNegativeButton("Cancel",null)
         .setPositiveButton("Continue",(d,w)->prepareUpdateInstall())
         .show();
    }
   });
  },"syntax-update-download").start();
 }
 private void prepareUpdateInstall(){
  if(pendingUpdateUri==null)return;
  if(Build.VERSION.SDK_INT>=26&&!getPackageManager().canRequestPackageInstalls()){
   new AlertDialog.Builder(this).setTitle("Allow update installation")
       .setMessage("Android requires you to allow SYNTAX to request installation of updates. You can change this permission in system settings.")
       .setNegativeButton("Cancel",null)
       .setPositiveButton("Open settings",(dialog,which)->{
        Intent settings=new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:"+getPackageName()));
        startActivityForResult(settings,REQUEST_INSTALL_PERMISSION);
       }).show();
   return;
  }
  launchUpdateInstaller();
 }
 private void launchUpdateInstaller(){
  if(pendingUpdateUri==null)return;
  Intent installer=new Intent(Intent.ACTION_INSTALL_PACKAGE);
  installer.setDataAndType(pendingUpdateUri,"application/vnd.android.package-archive");
  installer.putExtra(Intent.EXTRA_RETURN_RESULT,true);
  installer.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
  try{startActivityForResult(installer,REQUEST_UPDATE_INSTALL_RESULT);}
  catch(android.content.ActivityNotFoundException|SecurityException error){
   Toast.makeText(this,"Android package installer could not be opened. The verified update is retained for retry.",Toast.LENGTH_LONG).show();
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
  if(requestCode==REQUEST_INSTALL_PERMISSION&&pendingUpdateUri!=null){
   if(Build.VERSION.SDK_INT>=26&&getPackageManager().canRequestPackageInstalls()){
    prepareUpdateInstall();
   }else{
    Toast.makeText(this,"Update installation permission was not enabled. The verified update is retained.",Toast.LENGTH_SHORT).show();
   }
   return;
  }
  if(requestCode==REQUEST_UPDATE_INSTALL_RESULT){
   handleUpdateInstallResult(resultCode,data);
  }
 }
 private void handleUpdateInstallResult(int resultCode,Intent data){
  if(pendingUpdateUri==null||pendingUpdateVersionCode<=0L||pendingUpdateVersionName==null)return;
  long installedVersionCode=-1L;
  String installedVersionName=null;
  try{
   android.content.pm.PackageInfo installed;
   if(Build.VERSION.SDK_INT>=33){
    installed=getPackageManager().getPackageInfo(getPackageName(),
        android.content.pm.PackageManager.PackageInfoFlags.of(0));
   }else{
    //noinspection deprecation
    installed=getPackageManager().getPackageInfo(getPackageName(),0);
   }
   installedVersionCode=Build.VERSION.SDK_INT>=28?installed.getLongVersionCode():installed.versionCode;
   installedVersionName=installed.versionName;
  }catch(android.content.pm.PackageManager.NameNotFoundException ignored){
   // A missing installed package is never treated as a successful update.
  }
  BrowserUpdateInstallResult.Outcome outcome=BrowserUpdateInstallResult.classify(
      pendingUpdateVersionCode,pendingUpdateVersionName,installedVersionCode,installedVersionName);
  if(outcome==BrowserUpdateInstallResult.Outcome.INSTALLED
      ||outcome==BrowserUpdateInstallResult.Outcome.NEWER_VERSION_PRESENT){
   String message=outcome==BrowserUpdateInstallResult.Outcome.INSTALLED
       ?"SYNTAX update installed and verified."
       :"A newer SYNTAX version is already installed. The requested update is no longer needed.";
   pendingUpdateUri=null;pendingUpdateVersionCode=0L;pendingUpdateVersionName=null;
   Toast.makeText(this,message,Toast.LENGTH_LONG).show();
   return;
  }
  String detail=resultCode==RESULT_CANCELED
      ?"Android installer was cancelled or the update was not installed."
      :"Android installer returned without the requested version being present.";
  new AlertDialog.Builder(this).setTitle("Update not confirmed")
      .setMessage(detail+" The verified APK is retained privately so you can retry.")
      .setPositiveButton("Retry installation",(dialog,which)->prepareUpdateInstall())
      .setNegativeButton("Discard update",(dialog,which)->{
       pendingUpdateUri=null;pendingUpdateVersionCode=0L;pendingUpdateVersionName=null;
      }).show();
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
  // Navigation actions are intentionally kept in the three-dot menu only.
 }
 private Button button(String label,boolean primary){
  Button b=new Button(this);b.setText(label);b.setTextColor(primary?Color.BLACK:GREEN);
  b.setTextSize(primary?14:16);b.setTypeface(primary?Typeface.DEFAULT_BOLD:Typeface.create("sans-serif-medium",Typeface.NORMAL));
  b.setAllCaps(false);b.setMinHeight(0);b.setMinimumHeight(0);b.setMinWidth(0);b.setMinimumWidth(0);
  b.setPadding(dp(10),0,dp(10),0);
  GradientDrawable shape=rounded(primary?GREEN:SURFACE,dp(primary?22:14));
  if(!primary)shape.setStroke(dp(1),GREEN_DARK);
  b.setBackground(shape);
  if(!primary)b.setStateListAnimator(null);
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
  for(WebView view:tabs)view.onResume();
 }
 @Override protected void onSaveInstanceState(Bundle out){
  saveTabSession();
  if(pendingUpdateUri!=null)out.putString("syntax.pendingUpdateUri",pendingUpdateUri.toString());
  out.putLong("syntax.pendingUpdateVersionCode",pendingUpdateVersionCode);
  if(pendingUpdateVersionName!=null)out.putString("syntax.pendingUpdateVersionName",pendingUpdateVersionName);
  super.onSaveInstanceState(out);
 }
 @Override protected void onDestroy(){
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
