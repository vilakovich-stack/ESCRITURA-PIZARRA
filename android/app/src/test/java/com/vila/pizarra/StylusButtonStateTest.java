package com.vila.pizarra;
import org.junit.Test;import static org.junit.Assert.*;
public class StylusButtonStateTest {
 @Test public void buttonReleaseIsObservable(){StylusButtonState s=new StylusButtonState();assertFalse(s.isDown());s.update(true);assertTrue(s.isDown());s.update(false);assertFalse(s.isDown());}
 @Test public void repeatedHoverReportsProduceOnePress(){StylusButtonState s=new StylusButtonState();assertFalse(s.update(false));assertTrue(s.update(true));assertFalse(s.update(true));assertFalse(s.update(true));assertFalse(s.update(false));assertTrue(s.update(true));}
}
