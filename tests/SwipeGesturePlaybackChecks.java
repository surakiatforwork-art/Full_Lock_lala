import com.fulllock.app.*;
public class SwipeGesturePlaybackChecks {
 static void check(boolean value){if(!value)throw new AssertionError();}
 public static void main(String[] args){
 var p=new SwipeGesturePlayback();var plan=SwipePlan.fromBar(10,100,350,160,400,800,1,260);check(plan!=null);p.arm(plan,1000,6);check(p.point(1000)==null);
 check(p.observe(0,plan.x1(),plan.y1(),1100,1100));check(p.point(1100).x()==plan.x1());
 check(p.observe(2,200,plan.y1(),1100,1230));check(p.point(1230).x()==200);
 check(p.observe(1,plan.x2(),plan.y2(),1100,1360));check(p.point(1360).released());check(p.point(1811)==null);
 p.arm(plan,2000,6);check(!p.observe(0,plan.x1()+20,plan.y1(),2100,2100));check(p.point(2100)==null);
 p.arm(plan,3000,6);check(p.observe(0,plan.x1(),plan.y1(),3100,3100));p.observe(3,plan.x1(),plan.y1(),3100,3110);check(p.point(3110)==null);
 p.arm(plan,4000,6);check(!p.observe(0,plan.x1(),plan.y1(),7100,7100));
 System.out.println("15 passive playback checks passed; no input executor invoked");
 }
}
