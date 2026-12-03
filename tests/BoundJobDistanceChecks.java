package com.fulllock.app;
import java.util.*;
public class BoundJobDistanceChecks {
 public record Stop(String name){public String getDistrictName(){return name;}}
 public static class Model {
  String id; int fen; double metres;String first,last;
  Model(String id,int fen,double metres,String first,String last){this.id=id;this.fen=fen;this.metres=metres;this.first=first;this.last=last;}
  public String getUuid(){return id;} public int getTotalPriceFen(){return fen;}public double getTotalDistance(){return metres;}
  public List<Stop> getAddrInfo(){return List.of(new Stop(first),new Stop(last));}
 }
 static int count;static void check(boolean b){count++;if(!b)throw new AssertionError("check "+count);}
 static Double read(List<?> models,String price){return BoundJobDistance.metres(models,"ท่าทราย","บางตลาด",price);}
 public static void main(String[] args){
  Model a=new Model("a",4100,4900,"ท่าทราย","บางตลาด");
  check(read(List.of(a),"฿41.00")==4900);check(read(List.of(a),"41.00")==4900);check(read(List.of(a),"41.00 + 5.00")==4900);check(read(List.of(a),"THB 41.00")==4900);
  check(read(List.of(a),"41.00 บาท")==4900);check(read(List.of(a),"50.00")==null);
  check(read(List.of(a,new Model("a",4100,4900,"ท่าทราย","บางตลาด")),"41.00")==4900);
  check(read(List.of(a,new Model("b",4100,4900,"ท่าทราย","บางตลาด")),"41.00")==null);
  check(read(List.of(a,new Model("a",4100,5000,"ท่าทราย","บางตลาด")),"41.00")==null);
  check(read(List.of(new Model("c",4100,4900,"ท่าทราย","อื่น")),"41.00")==null);
  a.metres=0;check(read(List.of(a),"41.00")==null);a.metres=4900;check(read(List.of(a),"41.00")==4900);
  a.metres=Double.NaN;check(read(List.of(a),"41.00")==null);a.metres=-1;check(read(List.of(a),"41.00")==null);
  check(read(List.of(),"41.00")==null);check(read(List.of(new Object()),"41.00")==null);check(read(List.of(a),"xx41.00")==null);
  Model economy=new Model("economy",7500,8000,"ท่าทราย","บางตลาด");check(read(List.of(economy),"฿65.00")==null);
  check(BoundJobDistance.exactItemMetres(List.of(economy),"ท่าทราย","บางตลาด","฿65.00")==8000);
  check(BoundJobDistance.exactItemMetres(List.of(economy),"อื่น","บางตลาด","฿65.00")==null);
  check(BoundJobDistance.exactItemMetres(List.of(economy,new Model("other",7500,8000,"ท่าทราย","บางตลาด")),"ท่าทราย","บางตลาด","฿65.00")==null);
  System.out.println(count+" bound-card distance checks passed");
 }
}
