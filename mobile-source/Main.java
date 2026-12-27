package dev.raghava.mobile;
import android.app.*;
import android.os.Bundle;
import android.webkit.*;
import android.content.Intent;
import android.net.Uri;
import android.widget.*;
import android.view.*;
public class Main extends Activity {
 WebView web;
 ValueCallback<Uri[]> picker;
 public void onCreate(Bundle state){
  super.onCreate(state);
  String url=getIntentUrl();
  web=new WebView(this);
  FrameLayout frame=new FrameLayout(this);
  frame.setBackgroundColor(0xff17171d);
  frame.addView(web);
  setContentView(frame);
  frame.setOnApplyWindowInsetsListener((v,insets)->{
   v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());return insets;
  });
  WebSettings settings=web.getSettings();
  settings.setJavaScriptEnabled(true);settings.setDomStorageEnabled(true);
  settings.setAllowFileAccess(false);settings.setAllowContentAccess(false);
  web.setWebViewClient(new WebViewClient(){
   int retries=0;
   public void onReceivedError(WebView w,WebResourceRequest request,WebResourceError error){
    if(!request.isForMainFrame() || !"GET".equals(request.getMethod()))return;
    int code=error.getErrorCode();
    if(code!=ERROR_HOST_LOOKUP && code!=ERROR_CONNECT && code!=ERROR_TIMEOUT)return;
    String target=request.getUrl().toString();
    if(retries++<2){
     w.postDelayed(()->{if(!isFinishing()&&!isDestroyed()&&target.equals(w.getUrl()))w.reload();},1800L*retries);
    }else if(!isFinishing()){
     new AlertDialog.Builder(Main.this).setTitle("Connection failed").setMessage("Check your connection and try again.").setPositiveButton("Retry",(d,i)->{retries=0;w.reload();}).setNegativeButton("Cancel",null).show();
    }
   }

   public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest r){
    Uri u=r.getUrl();
    if(u.getPath()!=null && u.getPath().endsWith(".apk")){Toast.makeText(Main.this,"Already using the Android app",Toast.LENGTH_SHORT).show();return true;}
    if("https".equals(u.getScheme()))return false;
    return true;
   }
  });
  settings.setUserAgentString(settings.getUserAgentString()+" RaghavaMobile/2");
  web.setWebChromeClient(new WebChromeClient(){
   public void onPermissionRequest(PermissionRequest req){
    if(!req.getOrigin().getHost().equals(Uri.parse(url).getHost())){req.deny();return;}
    for(String resource:req.getResources()){
     String permission=resource.equals(PermissionRequest.RESOURCE_AUDIO_CAPTURE)?"android.permission.RECORD_AUDIO":resource.equals(PermissionRequest.RESOURCE_VIDEO_CAPTURE)?"android.permission.CAMERA":null;
     if(permission!=null){
      if(checkSelfPermission(permission)==0)req.grant(new String[]{resource});
      else {pending=req;capture=resource;requestPermissions(new String[]{permission},9);}
      return;
     }
    }
    req.deny();
   }
   public void onPermissionRequestCanceled(PermissionRequest req){if(pending==req)pending=null;}
   public void onGeolocationPermissionsShowPrompt(String origin,GeolocationPermissions.Callback cb){
    if(!Uri.parse(url).getHost().equals(Uri.parse(origin).getHost())){cb.invoke(origin,false,false);return;}
    if(checkSelfPermission("android.permission.ACCESS_COARSE_LOCATION")==0)cb.invoke(origin,true,false);
    else {location=cb;site=origin;requestPermissions(new String[]{"android.permission.ACCESS_COARSE_LOCATION"},10);}
   }
   public boolean onShowFileChooser(WebView w,ValueCallback<Uri[]> cb,FileChooserParams params){
    if(picker!=null)picker.onReceiveValue(null);
    picker=cb;
    Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
    if(getPackageName().endsWith("dockerbuddy"))pick.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"application/pdf","application/vnd.openxmlformats-officedocument.wordprocessingml.document","text/plain"});
    try{startActivityForResult(pick,7);}catch(Exception e){picker.onReceiveValue(null);picker=null;}
    return true;
   }
  });
  if(state==null || web.restoreState(state)==null)web.loadUrl(url);
 }
 PermissionRequest pending;String capture,site;GeolocationPermissions.Callback location;
 public void onRequestPermissionsResult(int code,String[] permissions,int[] results){
  super.onRequestPermissionsResult(code,permissions,results);
  boolean yes=results.length>0&&results[0]==0;
  if(code==9&&pending!=null){if(yes)pending.grant(new String[]{capture});else pending.deny();pending=null;}
  if(code==10&&location!=null){location.invoke(site,yes,false);location=null;}
 }
 String getIntentUrl(){return getString(getResources().getIdentifier("site","string",getPackageName()));}
 protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);
  if(request==7 && picker!=null){
   Uri uri=result==RESULT_OK && data!=null?data.getData():null;
   picker.onReceiveValue(uri!=null && "content".equals(uri.getScheme())?new Uri[]{uri}:null);picker=null;
  }
 }
 protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);if(web!=null)web.saveState(b);}
 public void onBackPressed(){if(web!=null && web.canGoBack())web.goBack();else super.onBackPressed();}
}

