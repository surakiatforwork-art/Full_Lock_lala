package com.fulllock.app;
public class ListClickGuardChecks {
 public static void main(String[] args){ListClickGuard g=new ListClickGuard();check(g.ready(0));g.sent(100);check(!g.ready(101));check(!g.ready(449));check(g.ready(450));g.sent(500);g.listLeft();check(g.ready(510));g.sent(600);g.listLeft();check(g.ready(610));g.sent(700);check(g.ready(1050));System.out.println("7 continuous list navigation checks passed; no job-history suppression");}
 private static void check(boolean b){if(!b)throw new AssertionError();}
}
