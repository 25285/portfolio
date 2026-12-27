import json,os,subprocess as sp,secrets,zipfile
from pathlib import Path as P
os.chdir(P(__file__).parent)
jdk=P(os.environ['JAVA_HOME'])/'bin'
sdk=P(os.environ['ANDROID_HOME'])/'build-tools/35.0.1'
jar=P(os.environ['ANDROID_HOME'])/'platforms/android-35/android.jar'
def run(*args):
 r=sp.run(list(map(str,args)),capture_output=True)
 if r.returncode:print((r.stderr+r.stdout).decode(errors='replace')[:600]);raise SystemExit(1)
def java(tool,*args):run(jdk/'java.exe','-jar',sdk/'lib'/(tool+'.jar'),*args)
key=P(os.environ['ANDROID_SIGNING_STORE']).resolve()
source=P.cwd()
os.chdir(os.environ['BUILD_DIR'])
for folder in ['classes','res/values','res/drawable']:P(folder).mkdir(parents=True,exist_ok=True)
run(jdk/'javac.exe','--release','8','-cp',jar,'-d','classes',source/'Main.java')
run(jdk/'java.exe','-cp',sdk/'lib/d8.jar','com.android.tools.r8.D8','--lib',jar,'--min-api','26',*P('classes').rglob('*.class'))
for i,(name,cat,desc,url,repo,slug) in enumerate(json.load(open(source/'items.json'))):
 apk=P.cwd()/(slug+'.apk')

 if slug not in ('TravelGenie','VibeFit'):
  perm={'Fiesta':'CAMERA','Charigaru':'RECORD_AUDIO','SkyScope':'ACCESS_COARSE_LOCATION','RentNest':'ACCESS_COARSE_LOCATION'}.get(slug)
  extra=f'<uses-permission android:name="android.permission.{perm}"/>' if perm else '' 
  P('AndroidManifest.xml').write_text(f'''<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="dev.raghava.{slug.lower()}" android:versionCode="3" android:versionName="2.1"><uses-sdk android:minSdkVersion="26" android:targetSdkVersion="35"/><uses-permission android:name="android.permission.INTERNET"/><uses-permission android:name="android.permission.ACCESS_NETWORK_STATE"/>{extra}<application android:label="{name}" android:icon="@drawable/icon" android:allowBackup="false" android:usesCleartextTraffic="false" android:theme="@android:style/Theme.Material.Light.NoActionBar"><activity android:name="dev.raghava.mobile.Main" android:exported="true" android:windowSoftInputMode="adjustResize"><intent-filter><action android:name="android.intent.action.MAIN"/><category android:name="android.intent.category.LAUNCHER"/></intent-filter></activity></application></manifest>''')
  P('res/values/sites.xml').write_text(f'<resources><string name="site">https://{url}</string></resources>')
  color=['3569BF','D54B29','282551','13825A','9337BA','000000','BE582F'][i]
  P('res/drawable/icon.xml').write_text(f'<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="64dp" android:height="64dp" android:viewportWidth="64" android:viewportHeight="64"><path android:fillColor="#{color}" android:pathData="M8,0H56Q64,0 64,8V56Q64,64 56,64H8Q0,64 0,56V8Q0,0 8,0Z"/><path android:fillColor="#ffffff" android:pathData="M14,39L38,15H50V27L26,51H14ZM15,15H26V26H15ZM39,39H50V50H39Z"/></vector>')
  run(sdk/'aapt2.exe','compile','--dir','res','-o','compiled.zip')
  run(sdk/'aapt2.exe','link','-I',jar,'--manifest','AndroidManifest.xml','-o','base.apk','compiled.zip')
  with zipfile.ZipFile('base.apk','a') as z:z.write('classes.dex')
  run(sdk/'zipalign.exe','-f','4','base.apk','aligned.apk')
  java('apksigner','sign','--ks',key,'--ks-pass','env:ANDROID_SIGNING_PASSWORD','--out',apk,'aligned.apk')
  P(str(apk)+'.idsig').unlink(missing_ok=True)
 else: continue
 java('apksigner','verify',apk)
 print('Verified',name,flush=True)

