package javamm.tests;

import org.eclipse.xtext.formatting.INodeModelFormatter;
import org.eclipse.xtext.resource.XtextResource;
import org.eclipse.xtext.testing.InjectWith;
import org.eclipse.xtext.testing.XtextRunner;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.google.inject.Inject;

@RunWith(XtextRunner.class)
@InjectWith(JavammInjectorProvider.class)
public class OldJavammFormatterTest extends JavammAbstractTest {

	@Inject
	private INodeModelFormatter nodeModelFormatter;

	@Test
	public void testVariableDeclaration() throws Exception {
		assertFormattedAs("""
			int  i  = 1 ;
			""", "int i = 1;");
	}

	@Test
	public void testMain() throws Exception {
		assertFormattedAs("""
			int  i  = 1 ;int  k  = 1 ;
			""", """
			int i = 1;
			int k = 1;\
			""");
	}

	@Test
	public void testBlock() throws Exception {
		assertFormattedAs("""
			{ int i = 1; boolean b ; }
			""", """
			{
				int i = 1;
				boolean b;
			}\
			""");
	}

	@Test
	public void testMethod() throws Exception {
		assertFormattedAs("""
			void m(  String  s  ,  int  k   ){ int i = 1; boolean b ; }
			""", """
			void m(String s, int k) {
				int i = 1;
				boolean b;
			}\
			""");
	}

	@Test
	public void testMethods() throws Exception {
		assertFormattedAs("""
			void m(  String  s  ,  int  k   ){ int i = 1; boolean b ; }void n(  String  s  ,  int  k   ){ int i = 1; boolean b ; }
			""", """
			void m(String s, int k) {
				int i = 1;
				boolean b;
			} void n(String s, int k) {
				int i = 1;
				boolean b;
			}\
			""");
	}

	@Test
	public void testIfThenElse() throws Exception {
		assertFormattedAs("""
			String s = "";
			if (s != null){ int i = 1; int k = 0; }else{ boolean b; }
			""", """
			String s = "";
			if (s != null) {
				int i = 1;
				int k = 0;
			} else {
				boolean b;
			}\
			""");
	}

	@Test
	public void testWhile() throws Exception {
		assertFormattedAs("""
			String s = "";
			while  ( s == ""  ) {  s+=" ";}
			""", """
			String s = "";
			while (s == "") {
				s += " ";
			}\
			""");
	}

	@Test
	public void testDoWhile() throws Exception {
		assertFormattedAs("""
			String s = "";
			do  {  s+=" ";}  while  ( s == ""  ) ;
			""", """
			String s = "";
			do {
				s += " ";
			} while (s == "");\
			""");
	}

	@Test
	public void testFor() throws Exception {
		assertFormattedAs("""
			for  (  int i = 0  ; i  <  10; i++  ) {  int  k = i;  }
			""", """
			for (int i = 0; i < 10; i++) {
				int k = i;
			}\
			""");
	}

	@Test
	public void testMemberFeatureCall() throws Exception {
		assertFormattedAs("""
			String s = "";
			s.length();
			""", """
			String s = "";
			s.length();\
			""");
	}

	@Test
	public void testMemberFeatureCall2() throws Exception {
		assertFormattedAs("""
			String s = "";
			System.out.println( "s" + s  );
			""", """
			String s = "";
			System.out.println("s" + s);\
			""");
	}

	@Test
	public void testFeatureCall() throws Exception {
		assertFormattedAs("""
			int[] a;
			a [ 1 ] =  a [ 2 ];
			""", """
			int [] a;
			a [ 1 ] = a[2];\
			""");
	}

	@Test
	public void testMultiArrayAccess() throws Exception {
		assertFormattedAs("""
			int[][] a;
			a [ 1 ] =  a [ 2 ] [  1 ];
			""", """
			int [] [] a;
			a [ 1 ] = a[2][ 1 ];\
			""");
	}

	@Test
	public void testPreAndPostfix() throws Exception {
		assertFormattedAs("""
			i++;
			++i;
			""", """
			i++;
			++i;\
			""");
	}

	private void assertFormattedAs(CharSequence input, CharSequence expected) throws Exception {
		var resource = (XtextResource) parseHelper.parse(input).eResource();
		var rootNode = resource.getParseResult().getRootNode();
		assertEqualsStrings(expected, nodeModelFormatter.format(rootNode, 0, input.length()).getFormattedText());
	}
}
