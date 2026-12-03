package com.fulllock.app;
public final class DetailVisitBindingChecks {
 static int n;static void check(boolean value){n++;if(!value)throw new AssertionError("check "+n);}
 public static void main(String[] args){
  var b=new DetailVisitBinding<Object>();Object detail=new Object(),intent=new Object(),model=new Object(),route=new Object(),other=new Object();
  check(b.restore(detail,intent)==null);b.remember(detail,intent,model);check(b.restore(detail,intent)==model);
  check(b.restore(route,intent)==null);check(b.restore(detail,intent)==model);
  b.forget(route);check(b.restore(detail,intent)==model);
  // Pausing/drawing teardown does not clear this binding; there is no route-view timeout.
  check(b.restore(detail,intent)==model);
  check(b.restore(detail,new Object())==null);check(b.restore(other,intent)==null);
  b.forget(detail);check(b.restore(detail,intent)==null);
  b.remember(other,intent,model);check(b.restore(detail,intent)==null);check(b.restore(other,intent)==model);
  b.clear();check(b.restore(other,intent)==null);check(b.restore(null,null)==null);
  System.out.println(n+" detail/route return binding checks passed");
 }
}
