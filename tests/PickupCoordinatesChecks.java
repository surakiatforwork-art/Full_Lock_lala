import com.fulllock.app.*;import java.util.*;
public class PickupCoordinatesChecks {
 static int n;static void check(boolean value){n++;if(!value)throw new AssertionError("check "+n);}
 public static class Location{double lat,lng;Location(double a,double b){lat=a;lng=b;}public double getLatitude(){return lat;}public double getLongitude(){return lng;}}
 public static class Stop{String area,type;Location point;Stop(String a,String t,double lat,double lng){area=a;type=t;point=new Location(lat,lng);}public String getDistrictName(){return area;}public String getAddressType(){return type;}public Location getLatLng(){return point;}}
 public static class Model{String uuid="test-a";int fare=10000;boolean masked;List<Stop> stops=new ArrayList<>(List.of(new Stop("บางเขน","PICK_UP",13.123456789,100.987654321),new Stop("สีลม","DROP_OFF",14,101)));public String getUuid(){return uuid;}public int getTotalPriceFen(){return fare;}public boolean getMaskedAddress(){return masked;}public List<Stop> getAddrInfo(){return stops;}}
 public static class FieldLocation {public double latitude=13.125678901,longitude=100.125678901;}
 public static class FieldStop {String area,type;FieldStop(String a,String t){area=a;type=t;}public String getDistrictName(){return area;}public String getAddressType(){return type;}public FieldLocation getLatLng(){return new FieldLocation();}}
 public static class FieldModel extends Model {@SuppressWarnings("rawtypes") public List getAddrInfo(){return List.of(new FieldStop("บางเขน","PICK_UP"),new FieldStop("สีลม","DROP_OFF"));}}
 static PickupCoordinates.Point resolve(List<?> m,boolean exact){return PickupCoordinates.resolve(m,"บางเขน","สีลม","฿100.00 + ฿5.00",exact);}
 public static void main(String[] args){Model a=new Model();var p=resolve(List.of(a),false);check(p!=null);check(p.clipboard().equals("13.123456789,100.987654321"));check(PickupCoordinates.point(0,100)!=null);check(PickupCoordinates.point(0,0)==null);check(PickupCoordinates.point(Double.NaN,100)==null);check(PickupCoordinates.point(13,Double.POSITIVE_INFINITY)==null);check(PickupCoordinates.point(91,100)==null);check(PickupCoordinates.point(13,181)==null);
  a.masked=true;check(resolve(List.of(a),false)==null);a.masked=false;a.fare=9000;check(resolve(List.of(a),false)==null);check(resolve(List.of(a),true)!=null);a.fare=10000;check(PickupCoordinates.resolve(List.of(a),"อื่น","สีลม","100",true)==null);check(PickupCoordinates.resolve(List.of(a),"บางเขน","อื่น","100",true)==null);check(PickupCoordinates.resolve(List.of(a),"บางเขน","สีลม","bad",false)==null);
  Model b=new Model();b.uuid="test-b";check(resolve(List.of(a,b),false)==null);b.uuid=a.uuid;b.stops.get(0).point.lat=12;check(resolve(List.of(a,b),false)==null);b.stops.get(0).point.lat=13.123456789;check(resolve(List.of(a,b),false)!=null);a.stops.get(0).point.lat=Double.NaN;check(resolve(List.of(a),false)==null);
  var fields=resolve(List.of(new FieldModel()),false);check(fields!=null);check(fields.clipboard().equals("13.125678901,100.125678901"));
  Model economy=new Model();economy.fare=12500;
  check(PickupCoordinates.resolve(List.of(economy),"บางเขน","สีลม","฿119.00",false)==null);
  check(PickupCoordinates.resolve(List.of(economy),"บางเขน","สีลม","฿119.00",true)!=null);
  Model express=new Model();express.stops.add(1,new Stop("จุดแวะ","DROP_OFF",13.5,100.5));express.stops.add(2,new Stop("จุดแวะสอง","DROP_OFF",13.6,100.6));
  check(PickupCoordinates.resolve(List.of(express),"บางเขน","สีลม","฿100.00",true)!=null);
  check(PickupCoordinates.resolve(List.of(express),"บางเขน","จุดแวะ","฿100.00",true)==null);
  express.masked=true;check(PickupCoordinates.resolve(List.of(express),"บางเขน","สีลม","฿100.00",true)==null);express.masked=false;
  express.stops.get(0).point=null;check(PickupCoordinates.resolve(List.of(express),"บางเขน","สีลม","฿100.00",true)==null);
  System.out.println(n+" coordinate identity/mask/precision/tester checks passed");
 }
}
