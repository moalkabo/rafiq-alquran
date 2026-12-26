package com.mohamedgomaa.rafiq;
import android.content.*;import android.content.pm.PackageInstaller;import android.widget.Toast;
public class InstallReceiver extends BroadcastReceiver{
 public void onReceive(Context c,Intent i){int status=i.getIntExtra(PackageInstaller.EXTRA_STATUS,-1);
  if(status==PackageInstaller.STATUS_PENDING_USER_ACTION){Intent confirm=i.getParcelableExtra(Intent.EXTRA_INTENT);if(confirm!=null){confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);c.startActivity(confirm);}}
  else if(status==PackageInstaller.STATUS_SUCCESS){Toast.makeText(c,"تم تثبيت تحديث رفيق القرآن بنجاح",Toast.LENGTH_LONG).show();}
  else{String msg=i.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);Toast.makeText(c,"لم يكتمل التثبيت"+(msg!=null?": "+msg:""),Toast.LENGTH_LONG).show();}}}
