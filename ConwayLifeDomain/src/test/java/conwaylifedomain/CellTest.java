package conwaylifedomain;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

 

public class CellTest {
private ICell c;

	@Before
	public void setup() {
		System.out.println("CellTest | setup");	
	    c = new Cell();
	}
	@After
	public void down() {
		System.out.println("CellTest | down");
	}
	
	@Test
	public void testCellAlive() {
		System.out.println("CellTest | doing alive");
		c.setStatus(true);
		boolean r = c.isAlive();
		assertTrue(r);
		
	}
	
	@Test
	public void testCellDead() {
		System.out.println("CellTest | doing dead");
		c.setStatus(false);
		boolean r = c.isAlive();
		assertTrue( !r);
	}	
}
