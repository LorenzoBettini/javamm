package javamm.tests;

import org.eclipse.xtext.testing.InjectWith;
import org.eclipse.xtext.testing.XtextRunner;
import org.eclipse.xtext.testing.formatter.FormatterTestHelper;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.google.inject.Inject;

@RunWith(XtextRunner.class)
@InjectWith(JavammInjectorProvider.class)
public class JavammFormatterTest extends JavammAbstractTest {
	@Inject
	private FormatterTestHelper formatterTestHelper;

	@Test
	public void testProgramSpaces() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				import java.util.List;
				import static java.util.Arrays.*;

				int m() {
					return 0;
				}

				int n() {
					return 0;
				}

				System.out.println(m());

				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""


				import  java.util.List ;
				import static  java.util.Arrays.* ;


				int m() { return 0; }
				int n() { return 0; }


				System.out.println(m());


				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testProgramSpacesWithOnlyMain() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				import java.util.List;
				import static java.util.Arrays.*;

				System.out.println(m());

				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""


				import  java.util.List ;
				import static  java.util.Arrays.* ;




				System.out.println(m());


				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testProgramSpacesWithOnlyImports() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				import java.util.List;
				import static java.util.Arrays.*;

				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""


				import  java.util.List ;
				import static  java.util.Arrays.* ;

				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testFormatImportSection() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				import java.util.List;
				import static java.util.Arrays.*;

				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				import  java.util.List ;
				import static  java.util.Arrays.* ;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testSemicolonInSingleStatements() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				if (s)
					continue;
				if (s)
					System.out.println(s);
				if (s)
					a[0].println();
				if (s)
					a[0];
				if (s)
					int j = 0;
				if (s)
					do {
						int j = 0;
					} while (true);
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				if (s)
					continue ;
				if (s)
					System.out.println(s) ;
				if (s)
					a[0].println() ;
				if (s)
					a [ 0 ] ;
				if (s)
					int  j  =  0  ;
				if (s)
					do { int j = 0; } while  (true);
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testSemicolonInSingleStatements2() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				if (s)
					a[0].println();

				for (String s : strings)
					a[0].println();
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				if (s)
					a   [    0 ].println() ;

				for (String s : strings)
					a   [    0 ].println() ;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testFormatBlock() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				{
					System.out.println("1");
					System.out.println("2");
				}
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				{ System.out.println("1");  System.out.println("2") ;  }
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testMain() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				System.out.println("1");
				System.out.println("2");
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				System.out.println("1");  System.out.println("2") ;\s\s
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testMainAsBlock() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				{
					System.out.println("1");
					System.out.println("2");
				}
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				{   System.out.println("1");  System.out.println("2") ;   }
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testFormatSystemOut() {
		formatterTestHelper.assertFormatted(request -> {
			request.setToBeFormatted("""
				System.out.println("Hello");
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testFormatSystemOut2() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				System.out.println("Hello");
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				System.out.println( "Hello" ) ;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testVariableDeclaration() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				int i;
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				int  i ;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testVariableDeclarationWithInitialization() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				int i = 0;
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				int  i  =   0;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testVariableDeclarations() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				int i, j, k;
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				int  i , j , k ;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testVariableDeclarationsWithInitialization() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				int i = 0, j = 1, k = 2;
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				int  i  =  0  , j  =  1 , k  =  2 ;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testAssignment() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				i = 0;
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				i  =  0   ;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testAssignmentWithArrayAccess() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				i[0] = 0;
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				i [ 0 ]  =  0   ;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testAssignmentWithArrayAccesses() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				i[0][1] = 0;
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				i [ 0 ] [ 1 ] =  0   ;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testArrayAccesses() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				j = i[0][1];
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				j = i [ 0 ] [ 1 ]   ;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testMemberFeatureCallArrayAccess() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				args[0].length;
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				args  [ 0 ]   . length   ;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testMemberFeatureCallArrayAccesses() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				args[0].length;
				args[0][1].length;
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				args  [ 0 ]   . length   ;
				args  [ 0 ] [ 1 ]  . length   ;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testMethod() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				int m(int i, final String s) {
					return 0;
				}
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				int  m ( int  i ,  final  String  s )  {					return 0; 			}
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testMethodWithComment() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				/**
				 * This is a comment
				 */
				int m(int i, final String s) {
					return 0;
				}
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				/**
				 * This is a comment
				 */
				int  m ( int  i ,  final  String  s )  {					return 0; 			}
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testBinaryOperator() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				int j = 2 + 0 * 1;
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				int j  =   2  +0  *  1 ;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testFeatureCall() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				m(1 + 3, 2);
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				m (  1+3  ,   2  )  ;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testPrefixOperator() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				++i;
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				++  i  ;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testPostfixOperator() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				i++;
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				i  ++  ;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testCasted() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				(String) s;
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				(  String  )   s ;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testConstructorCall() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				new List<Integer, String>(1 + 3, 2);
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				new  List  < Integer  ,  String  >  (  1+3  ,   2  )  ;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testArrayConstructorCall() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				new List<Integer, String>[0][1];
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				new  List  < Integer  ,  String  >  [ 0 ] [  1  ]  ;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testArrayConstructorCallWithArrayLiteral() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				new List[1][] {0, 1, 1 + 2};
				new List[1][2] {0, 1, 1 + 2};
				new List[][2] {0, 1, 1 + 2};
				new List[][] {0, 1, 1 + 2};
				new List[][];
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				new  List    [  1  ] [    ]  {0 ,  1  ,  1+2 };
				new  List    [  1  ] [  2  ]  {0 ,  1  ,  1+2 };
				new  List    [    ] [  2  ]  {0 ,  1  ,  1+2 };
				new  List    [    ] [    ]  {0 ,  1  ,  1+2 };
				new  List    [    ] [    ]  ;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testArrayLiteral() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				int[] a = {0, 1, 1 + 2};
				int[][] b = {{0, 1}, 1 + 2};
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				int[] a = { 0 , 1 ,  1  +  2 } ;
				int[][] b = { { 0 ,  1 } , 1 + 2};
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testBasicForLoop() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				for (int i = 0; i < argsNum; i += 1) {
					System.out.println("args[" + i + "] = " + args[i]);
				}
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				for  (int  i  =  0  ; i  <  argsNum ;  i  +=  1 )  {
					System.out.println ( "args[" + i + "] = " + args[i] );
				}
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testForEachLoop() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				for (String s : strings)
					continue;
				for (String s : strings)
					System.out.println(s);
				for (String s : strings) {
					System.out.println(s);
				}
				for (final String s : strings) {
					System.out.println(s);
				}
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				for ( String  s  :  strings )
					continue ;
				for ( String  s  :  strings )
					System.out.println(s) ;
				for  ( String  s  :  strings )  {
					System.out.println ( s ) ;
				}
				for  (  final  String  s  :  strings )  {
					System.out.println ( s ) ;
				}
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testBranchingStatements() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				continue;
				break;
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				continue ;  break   ;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testIfStatements() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				if (args.length() == 0)
					System.out.println("No args");
				else
					System.out.println("Args");
				if (args.length() == 0)
					System.out.println("No args");
				else
					System.out.println("Args");
				if (args.length() == 0) {
					System.out.println("No args");
				} else {
					System.out.println("Args");
				}
				if (args.length() == 0) {
					System.out.println("No args");
				} else if (args.length() == 0) {
					System.out.println("Args");
				}
				if (args.length() == 0) {
					System.out.println("No args");
				}
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				if  ( args.length( )  ==  0 )
					System.out.println ("No args") ;\s
				else 	System.out.println( "Args");
				if  ( args.length( )  ==  0 )
					System.out.println ("No args") ; 	else 	System.out.println( "Args");
				if  ( args.length( )  ==  0 )   {
					System.out.println ("No args");  }
				else 	{System.out.println( "Args"); }
				if  ( args.length( )  ==  0 )   {
					System.out.println ("No args");  }
				else  if  ( args.length( )  ==  0 ) 	{System.out.println( "Args"); }
				if  ( args.length( )  ==  0 )   {
					System.out.println ("No args");  }
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testWhileStatements() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				while (args.length() == 0)
					System.out.println("No args");
				while (args.length() == 0) {
					System.out.println("No args");
				}
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				while  ( args.length( )  ==  0 )
					System.out.println ("No args") ;\s
				while ( args.length( )  ==  0 )   {
					System.out.println ("No args");  }
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testDoWhileStatements() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				do
					System.out.println("No args");
				while (args.length() == 0);
				do {
					System.out.println("No args");
				} while (args.length() == 0);
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				do\s\s
					System.out.println ("No args") ;\s
				while  ( args.length( )  ==  0 ) ;
				do  {
					System.out.println ("No args") ;\s
				}   while  ( args.length( )  ==  0 ) ;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testConditionalExpression() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				int k = 0;
				int i = k > 0 ? 1 : '2';
				int j = ( i > 0 ? 1 : '2' );
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				int k = 0;
				int i =  k  >  0  ?  1  :  '2' ;
				int j =  ( i  >  0  ?  1  :  '2' ) ;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testSwitch() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				switch (argsNum) {
					case 0: System.out.println("0");
					default: System.out.println("default");
				}
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				switch  ( argsNum )  {
					case 0  :  System.out.println("0");
					default  :  System.out.println("default");
				}
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testSwitchWithCascadeCases() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				switch (argsNum) {
					case 0:
					case 1:
					case 2: System.out.println("0");
					break;
					default: System.out.println("default");
				}
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				switch  ( argsNum )  {
					case 0  :
					case 1  :
					case 2  :  System.out.println("0") ;  break;
					default  :  System.out.println("default");
				}
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testWildcard() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				List<? extends List> l;
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				List< ?  extends  List >  l ;
				""".replace("\n", System.lineSeparator()));
		});
	}

	@Test
	public void testInstanceOf() {
		formatterTestHelper.assertFormatted(request -> {
			request.setExpectation("""
				boolean b = d instanceof String;
				""".replace("\n", System.lineSeparator()));
			request.setToBeFormatted("""
				boolean b = d  instanceof  String ;
				""".replace("\n", System.lineSeparator()));
		});
	}
}
