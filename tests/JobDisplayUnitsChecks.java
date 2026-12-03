package com.fulllock.app;
public class JobDisplayUnitsChecks {
 static void equal(String a,String b){if(!a.equals(b))throw new AssertionError(a+" != "+b);}
 public static void main(String[] args){
 equal(JobDisplayUnits.baht(11300L),"฿113.00");equal(JobDisplayUnits.baht(17100L),"฿171.00");equal(JobDisplayUnits.baht(1L),"฿0.01");
 equal(JobDisplayUnits.kilometres(19900),"19.9 กม.");equal(JobDisplayUnits.kilometres(4000),"4 กม.");equal(JobDisplayUnits.kilometres(1),"0.001 กม.");
 if(JobDisplayUnits.coordinates(0,0)||JobDisplayUnits.coordinates(Double.NaN,100)||JobDisplayUnits.coordinates(91,100)||JobDisplayUnits.coordinates(13,181))throw new AssertionError();
 if(!JobDisplayUnits.coordinates(13,100))throw new AssertionError();
 try{JobDisplayUnits.baht(-1L);throw new AssertionError();}catch(IllegalArgumentException expected){}
 System.out.println("PASS: baht/km exact conversion, invalid money, missing and out-of-range coordinates");
 }
}
