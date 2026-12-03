package com.fulllock.app;

import android.app.*;import android.os.*;import com.fulllock.transport.*;

/** QA wire checks. Does not set any real/mock location or enable root automation. */
public final class GpsBridgeChecks extends Instrumentation {
 private int count;private void check(boolean value){count++;if(!value)throw new AssertionError("check "+count);}
 public void onCreate(Bundle args){super.onCreate(args);start();}
 public void onStart(){Bundle result=new Bundle();int status=Activity.RESULT_OK;try{
  if(!getTargetContext().getPackageName().endsWith(".qa"))throw new AssertionError("QA only");
  check(GpsWire.valid("request-1",13.123456789123,100.987654321987,"ต้นทาง"));
  check(!GpsWire.valid("bad id",13,100,""));check(!GpsWire.valid("x",Double.NaN,100,""));check(!GpsWire.valid("x",13,Double.POSITIVE_INFINITY,""));check(!GpsWire.valid("x",91,100,""));check(!GpsWire.valid("x",13,-181,""));check(!GpsWire.valid("x",13,100,"x".repeat(161)));
  final double lat=13.123456789123,lng=100.987654321987;final boolean[] received={false};
  Binder gps=new Binder(){protected boolean onTransact(int code,Parcel data,Parcel reply,int flags){
   check(code==GpsWire.SUBMIT);data.enforceInterface(GpsWire.SESSION);check(data.readInt()==1);check("precision".equals(data.readString()));check(Double.doubleToLongBits(data.readDouble())==Double.doubleToLongBits(lat));check(Double.doubleToLongBits(data.readDouble())==Double.doubleToLongBits(lng));check("ต้นทาง".equals(data.readString()));check(data.readString().isEmpty());ResultReceiver callback=ResultReceiver.CREATOR.createFromParcel(data);check(data.dataAvail()==0);Bundle out=new Bundle();out.putString("request_id","precision");out.putBoolean("applied",true);callback.send(100,out);received[0]=true;reply.writeNoException();return true;
  }};
  java.util.concurrent.CountDownLatch response=new java.util.concurrent.CountDownLatch(1);
  ResultReceiver local=new ResultReceiver(new Handler(Looper.getMainLooper())){protected void onReceiveResult(int code,Bundle data){if(code==100&&data.getBoolean("applied")&&"precision".equals(data.getString("request_id")))response.countDown();}};
  Parcel parcel=Parcel.obtain();ResultReceiver platform;try{local.writeToParcel(parcel,0);parcel.setDataPosition(0);platform=ResultReceiver.CREATOR.createFromParcel(parcel);}finally{parcel.recycle();}
  GpsWire.submit(gps,"precision",lat,lng,"ต้นทาง",platform);check(received[0]);check(response.await(2,java.util.concurrent.TimeUnit.SECONDS));
  try{GpsWire.submit(gps,"bad",Double.NaN,lng,"",platform);throw new AssertionError("Invalid coordinates sent");}catch(IllegalArgumentException expected){count++;}
  Binder unsupported=new Binder();try{GpsWire.submit(unsupported,"x",lat,lng,"",platform);throw new AssertionError("Unsupported GPS accepted");}catch(RemoteException expected){count++;}
  result.putString("result",count+" GPS numeric precision/validation/platform callback/wire checks passed");
 }catch(Throwable error){status=Activity.RESULT_CANCELED;result.putString("failure",error.toString());}finish(status,result);}
}
