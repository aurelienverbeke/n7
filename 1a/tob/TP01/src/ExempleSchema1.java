public class ExempleSchema1
{
	public static void main(String[] args)
	{
		Point p1 = new Point(3, 2);
		Point p2 = new Point(11, 4);
		Point p3 = new Point(6, 9);

		Segment s12 = new Segment(p1, p2);
		Segment s23 = new Segment(p2, p3);
		Segment s13 = new Segment(p1, p3);

		Point barycentre = new Point((3.+11.+6.)/3., (2.+4.+9.)/3.);

		p1.afficher();
		System.out.println();
		p2.afficher();
		System.out.println();
		p3.afficher();
		System.out.println();
		s12.afficher();
		System.out.println();
		s23.afficher();
		System.out.println();
		s13.afficher();
		System.out.println();
		barycentre.afficher();
		System.out.println();
	}
}
