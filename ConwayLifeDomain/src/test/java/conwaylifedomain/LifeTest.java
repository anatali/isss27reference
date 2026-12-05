package conwaylifedomain;

import org.junit.After;
import org.junit.Before;
import org.junit.Ignore;
 
 
/*
 * TEST PLAN
 */
@Ignore
public class LifeTest {
private LifeInterface lifeModel;

	@Before
	public void setup() {
		System.out.println("LifeTest | setup");	
		lifeModel = null;
	}
	@After
	public void down() {
		System.out.println("LifeTest | down");
	}

}
