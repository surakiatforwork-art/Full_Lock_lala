package com.fulllock.app;

public final class PriceComponentDiagnosticsChecks {
    private static int count;
    private static void check(boolean value, String message){
        if(!value)throw new AssertionError(message);
        count++;
    }
    public static void main(String[] args){
        check(PriceComponentDiagnostics.describe("TIP","tip_amt",1000L).contains("ยังไม่ยืนยัน"),"unverified tip always qualified");
        check(PriceComponentDiagnostics.describe("TIP","",1000L).contains("฿10.00"),"1000 minor units displayed as 10.00");
        check(PriceComponentDiagnostics.describe("SERVICE","tip",1000L).startsWith("ค่าเสริม SERVICE"),"non-tip type takes precedence");
        check(PriceComponentDiagnostics.describe("DELIVERY_SERVICE","",500L).startsWith("ค่าเสริม DELIVERY_SERVICE"),"normal charge not mislabelled tip");
        check(PriceComponentDiagnostics.describe("TIP","",-1000L).startsWith("ค่าเสริม TIP"),"negative amount is not asserted tip");
        check(PriceComponentDiagnostics.describe("TIP","",null).isEmpty(),"missing amount stays unavailable");
        check(PriceComponentDiagnostics.describe("TIP","",Double.NaN).isEmpty(),"NaN amount rejected");
        check(PriceComponentDiagnostics.describe("TIP","",1000000001L).isEmpty(),"implausible amount rejected");
        check(PriceComponentDiagnostics.describe("n/a", "",300L).startsWith("ค่าเสริม UNKNOWN"),"invalid category not injected");
        System.out.println("PriceComponentDiagnosticsChecks PASS "+count);
    }
}