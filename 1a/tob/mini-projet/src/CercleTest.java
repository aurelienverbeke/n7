import java.awt.Color;
import org.junit.*;
import static org.junit.Assert.*;

public class CercleTest
{
	private Cercle A;

	public final static double EPSILON = 0.000001;

	@Test
	public void testConstructeurDiametre()
	{
		A = new Cercle(new Point(2, 3), new Point(2, 6));
		Point centre = A.getCentre();
		assertEquals(2., centre.getX(), EPSILON);
		assertEquals(4.5, centre.getY(), EPSILON);
		assertEquals(A.getCouleur(), Color.BLUE);
		
		A = new Cercle(new Point(1, 1), new Point(4, 4));
		centre = A.getCentre();
		assertEquals(2.5, centre.getX(), EPSILON);
		assertEquals(2.5, centre.getY(), EPSILON);
		assertEquals(A.getCouleur(), Color.BLUE);
	}

	@Test
	public void testConstructeurDiametreCouleur()
	{
		A = new Cercle(new Point(2, 3), new Point(2, 6), Color.ORANGE);
		Point centre = A.getCentre();
		assertEquals(2., centre.getX(), EPSILON);
		assertEquals(4.5, centre.getY(), EPSILON);
		assertEquals(A.getCouleur(), Color.ORANGE);
		
		A = new Cercle(new Point(1, 1), new Point(4, 4), Color.YELLOW);
		centre = A.getCentre();
		assertEquals(2.5, centre.getX(), EPSILON);
		assertEquals(2.5, centre.getY(), EPSILON);
		assertEquals(A.getCouleur(), Color.YELLOW);
	}

	@Test
	public void testCreerCercle()
	{
		A = Cercle.creerCercle(new Point(-1, -1), new Point(1, 1));
		Point centre = A.getCentre();
		assertEquals(-1., centre.getX(), EPSILON);
		assertEquals(-1., centre.getY(), EPSILON);
		assertEquals(2*java.lang.Math.sqrt(2), A.getRayon(), EPSILON);
		assertEquals(A.getCouleur(), Color.BLUE);
		
		A = Cercle.creerCercle(new Point(1, 2), new Point(4, 4));
		centre = A.getCentre();
		assertEquals(1., centre.getX(), EPSILON);
		assertEquals(2., centre.getY(), EPSILON);
		assertEquals(java.lang.Math.sqrt(13), A.getRayon(), EPSILON);
		assertEquals(A.getCouleur(), Color.BLUE);
	}
}
