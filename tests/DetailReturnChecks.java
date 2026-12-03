import com.fulllock.app.*;
public final class DetailReturnChecks {
 static int n;static void check(boolean b){n++;if(!b)throw new AssertionError("check "+n);}
 public static void main(String[] args){
  var a=JobParser.parse("[ขนส่งสินค้า] บางเขน > สีลม","ขนส่งทันที ฿100 + ฿5");
  var b=JobParser.parse("[ขนส่งสินค้า] บางเขน > บางรัก","ขนส่งทันที ฿100 + ฿5");
  var g=new DetailReturnGuard();check(!g.evaluate(a,"a",true,true,true,100));
  g.arm(a,100);check(!g.evaluate(a,"a",true,true,true,100));check(!g.evaluate(a,"a",true,true,true,3099));check(g.evaluate(a,"a",true,true,true,3100));
  g.consume();check(!g.evaluate(a,"a",true,true,true,5000));
  g.arm(a,100);check(!g.evaluate(b,"a",true,true,true,4000));check(!g.evaluate(a,"a",true,true,true,4001));
  check(!g.evaluate(a,"a",false,true,true,6000));check(!g.evaluate(a,"a",true,true,true,7000));check(!g.evaluate(a,"a",true,true,true,9999));check(g.evaluate(a,"a",true,true,true,10000));
  check(!g.evaluate(a,"a",true,false,true,10001));check(!g.evaluate(a,"a",true,true,true,11000));check(g.evaluate(a,"a",true,true,true,14000));
  g.arm(a,100);check(!g.evaluate(a,"a",true,true,false,4000));check(!g.evaluate(a,"a",true,true,true,5000));g.left();check(!g.evaluate(a,"a",true,true,true,9000));
  g.arm(a,100);g.evaluate(a,"a",true,true,true,100);check(!g.evaluate(a,"b",true,true,true,4000));check(!g.evaluate(a,"a",true,true,true,8000));
  g.arm(a,100);check(!g.evaluate(a,"a",true,true,true,20101));g.arm(a,100);g.evaluate(a,"a",true,true,true,100);check(!g.evaluate(a,"a",true,true,true,120101));
  g.arm(a,100);g.left();check(!g.evaluate(a,"a",true,true,true,1000));g.resetWait();check(!g.evaluate(a,"a",true,true,true,4000));check(g.evaluate(a,"a",true,true,true,7000));
  System.out.println("DetailReturnChecks: "+n+" passed");
 }
}
