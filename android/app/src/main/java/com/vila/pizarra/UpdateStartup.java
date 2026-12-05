package com.vila.pizarra;
import java.util.function.IntPredicate;
/** Pure startup policy; storage is committed before the WebView opens. */
public final class UpdateStartup {
 public static final class Choice { public int active,pending,previous,blocked;public boolean trial,restored; }
 public static Choice choose(int bundled,int active,int pending,int previous,int blocked,boolean trial,IntPredicate exists){
  Choice c=new Choice();c.blocked=blocked;
  if(trial){c.blocked=active;active=previous;pending=0;c.restored=true;}
  if(active<=bundled||!exists.test(active))active=0;
  c.previous=previous;c.active=active;
  if(pending>Math.max(active,bundled)&&pending!=c.blocked&&exists.test(pending)){c.previous=active;c.active=pending;c.trial=true;}
  return c;
 }
}
