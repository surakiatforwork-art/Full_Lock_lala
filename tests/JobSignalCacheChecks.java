package com.fulllock.app;
public class JobSignalCacheChecks {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  JobSignalCache c=new JobSignalCache();String a="aaaaaaaaaaaa",b="bbbbbbbbbbbb";
  c.put(a,"A",0);c.signal(b,1);check(c.match(1)==null);
  c.put(b,"B",2);check("B".equals(c.match(2)));c.signal(b,3);check(c.signals()==1);
  check(c.match(120003)==null);check(c.expired(120003));
  c=new JobSignalCache();c.put(a,"before",100);c.signal(a,101);check("before".equals(c.match(101)));
  c.signal("bad",102);check(c.reference().equals(a));
  for(int i=0;i<70;i++)c.put(String.format("%012x",i),"entry",200+i);check(c.size()==60);check(c.snapshots(300).size()==10);check(c.allSnapshots(300).size()==60);
  c=new JobSignalCache();c.put(a,"watch A",100);c.signal(b,101);check(c.snapshots(101).contains("watch A"));
  c.put(a,"watch A updated",102);check(c.match(102)==null);check(c.snapshots(102).contains("watch A updated"));
  c.put(b,"event B",103);check(c.snapshots(103).get(0).equals("event B"));check(c.snapshots(103).contains("watch A updated"));
  c.put(b,"stale replay",99);check(c.match(104).equals("event B"));
  c.put(a,"new watch after event timeout",120105);check(c.expired(120105));check(c.snapshots(120105).contains("new watch after event timeout"));
  System.out.println("PASS: exact-ID join, wait-for-same-ID, deduplication, TTL, arrival-before-signal and bounded cache");
 }
}
