package com.vila.pizarra;
import org.junit.Test;import static org.junit.Assert.*;
public class UpdateStartupTest {
 @Test public void completePendingUpdateStartsTrial(){UpdateStartup.Choice c=UpdateStartup.choose(5,6,7,0,0,false,v->true);assertEquals(7,c.active);assertEquals(6,c.previous);assertTrue(c.trial);assertEquals(0,c.pending);}
 @Test public void unconfirmedTrialRollsBackAndBlocksBrokenVersion(){UpdateStartup.Choice c=UpdateStartup.choose(5,7,8,6,0,true,v->true);assertEquals(6,c.active);assertEquals(7,c.blocked);assertTrue(c.restored);assertFalse(c.trial);assertEquals(0,c.pending);}
 @Test public void firstUpdateFailureReturnsToBundledCopy(){UpdateStartup.Choice c=UpdateStartup.choose(5,7,0,0,0,true,v->v==7);assertEquals(0,c.active);assertFalse(c.trial);assertTrue(c.restored);}
 @Test public void missingDownloadIsNeverActivated(){UpdateStartup.Choice c=UpdateStartup.choose(5,6,7,0,0,false,v->v==6);assertEquals(6,c.active);assertFalse(c.trial);}
 @Test public void newApkSupersedesOlderWebBundle(){UpdateStartup.Choice c=UpdateStartup.choose(9,7,8,6,0,false,v->true);assertEquals(0,c.active);assertEquals(0,c.pending);assertFalse(c.trial);}
 @Test public void confirmedVersionIsKeptOffline(){UpdateStartup.Choice c=UpdateStartup.choose(5,7,0,6,0,false,v->v==7);assertEquals(7,c.active);assertFalse(c.trial);}
}
