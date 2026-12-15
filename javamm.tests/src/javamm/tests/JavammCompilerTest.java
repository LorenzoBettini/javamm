package javamm.tests;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;

import org.eclipse.xtext.diagnostics.Severity;
import org.eclipse.xtext.testing.InjectWith;
import org.eclipse.xtext.testing.XtextRunner;
import org.eclipse.xtext.validation.Issue;
import org.eclipse.xtext.xbase.testing.CompilationTestHelper;
import org.eclipse.xtext.xbase.testing.TemporaryFolder;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.google.inject.Inject;

@RunWith(XtextRunner.class)
@InjectWith(JavammInjectorProvider.class)
public class JavammCompilerTest extends JavammAbstractTest {
	@Rule
	@Inject
	public TemporaryFolder temporaryFolder;

	@Inject
	private CompilationTestHelper compilationTestHelper;

	@Test
	public void testEmptyProgram() throws Exception {
		checkCompilation("", """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			  }
			}
			""");
	}

	@Test
	public void testEmptyStatement() throws Exception {
		checkCompilation(";", """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {;
			  }
			}
			""");
	}

	@Test
	public void testEmptyStatements() throws Exception {
		checkCompilation(";;", """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {;;
			  }
			}
			""");
	}

	@Test
	public void testHelloWorld() throws Exception {
		checkCompilation(javammInputs.helloWorld(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    System.out.println("Hello world!");
			  }
			}
			""");
	}

	@Test
	public void testMethodJavadoc() throws Exception {
		checkCompilation("""
			/**
			 * Prints a string to the standard output
			 */
			void sayHelloWorld(String m) {
				System.out.println(m);
			}
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  /**
				   * Prints a string to the standard output
				   */
				  public static void sayHelloWorld(String m) {
				    System.out.println(m);
				  }

				  public static void main(String[] args) {
				  }
				}
				""");
	}

	@Test
	public void testHelloWorldMethod() throws Exception {
		checkCompilation(javammInputs.helloWorldMethod(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void sayHelloWorld(String m) {
			    System.out.println(m);
			  }

			  public static void main(String[] args) {
			    MyFile.sayHelloWorld("Hello world!");
			  }
			}
			""");
	}

	@Test
	public void testJavaLikeVariableDeclarations() throws Exception {
		checkCompilation(javammInputs.javaLikeVariableDeclarations(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static boolean foo() {
			    int i = 0;
			    int j = 0;
			    j = 1;
			    return (i > 0);
			  }

			  public static void main(String[] args) {
			    int i = 0;
			    boolean b = false;
			    boolean cond = (i > 0);
			  }
			}
			""");
	}

	@Test
	public void testSimpleAccess() throws Exception {
		checkCompilation("""
			int i;
			i = 0;
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    int i = 0;
				    i = 0;
				  }
				}
				""");
	}

	@Test
	public void testSimpleArrayAccess() throws Exception {
		checkCompilation(javammInputs.simpleArrayAccess(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    String[] a = null;
			    a[0] = "test";
			  }
			}
			""");
	}

	@Test
	public void testArrayAccess() throws Exception {
		checkCompilation(javammInputs.arrayAccess(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static int getIndex() {
			    return 0;
			  }

			  public static void main(String[] args) {
			    String[] a = null;
			    int i = 0;
			    int j = 1;
			    a[(i + j)] = "test";
			    a[((i - MyFile.getIndex()) + 1)] = "test";
			  }
			}
			""");
	}

	@Test
	public void testArrayAssign() throws Exception {
		checkCompilation(javammInputs.arrayAssign(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    String[] a = null;
			    String[] b = null;
			    a = b;
			  }
			}
			""");
	}

	@Test
	public void testArrayAssignElementFinalParameter() throws Exception {
		checkCompilation(javammInputs.arrayAssignElementFinalParameter(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void m(int[] a) {
			    a[0] = 1;
			  }

			  public static void main(String[] args) {
			  }
			}
			""");
	}

	@Test
	public void testArrayAccessInRightHandsideExpression() throws Exception {
		checkCompilation(javammInputs.arrayAccessInRightHandsideExpression(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int[] a = null;
			    int i = 0;
			    i = a[0];
			  }
			}
			""");
	}

	@Test
	public void testArrayAccessFromFeatureCall() throws Exception {
		checkCompilation(javammInputs.arrayAccessFromFeatureCall(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static int[] getArray() {
			    return null;
			  }

			  public static void main(String[] args) {
			    int i = 0;
			    i = MyFile.getArray()[0];
			  }
			}
			""");
	}

	@Test
	public void testArrayAccessFromMemberFeatureCallReceiver() throws Exception {
		checkCompilation(javammInputs.arrayAccessFromMemberFeatureCallReceiver(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int[][] arr = null;
			    int l = 0;
			    l = arr[0].length;
			    System.out.println(arr[0].equals(arr[1]));
			    System.out.println(arr[0].hashCode());
			  }
			}
			""");
	}

	@Test
	public void testArrayAccessFromMemberFeatureCallReceiver2() throws Exception {
		checkCompilation("""
			String firstArg = args[0];
			char arg = args[0].toCharArray()[0];
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    String firstArg = args[0];
				    char arg = args[0].toCharArray()[0];
				  }
				}
				""");
	}

	@Test
	public void testArrayAccessFromMemberFeatureCallReceiverClone() throws Exception {
		checkCompilation(javammInputs.arrayAccessFromMemberFeatureCallReceiverClone(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int[][] arr = null;
			    int[] cl = arr[0].clone();
			  }
			}
			""");
	}

	@Test
	public void testArrayAccessAsArgument() throws Exception {
		checkCompilation(javammInputs.arrayAccessAsArgument(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static int getArg(int i) {
			    return i;
			  }

			  public static void main(String[] args) {
			    int[] j = null;
			    MyFile.getArg(j[0]);
			  }
			}
			""");
	}

	@Test
	public void testArrayAccessInForLoop() throws Exception {
		checkCompilation(javammInputs.arrayAccessInForLoop(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    {
			      int i = 0;
			      boolean _while = (i < argsNum);
			      while (_while) {
			        String _plus = ((("args[" + Integer.valueOf(i)) + "] = ") + args[i]);
			        System.out.println(_plus);
			        int _i = i;
			        i = (_i + 1);
			        _while = (i < argsNum);
			      }
			    }
			  }
			}
			""");
	}

	@Test
	public void testArrayAccessInBinaryOp() throws Exception {
		checkCompilation(javammInputs.arrayAccessInBinaryOp(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int[] a = null;
			    boolean result = (a[1] > a[2]);
			  }
			}
			""");
	}

	@Test
	public void testArrayAccessInParenthesizedExpression() throws Exception {
		checkCompilation(javammInputs.arrayAccessInParenthesizedExpression(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int[] a = null;
			    int i = 0;
			    i = a[1];
			  }
			}
			""");
	}

	@Test
	public void testMultiArrayAccessInRightHandsideExpression() throws Exception {
		checkCompilation(javammInputs.multiArrayAccessInRightHandsideExpression(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int[][] a = null;
			    int i = 0;
			    i = a[0][(1 + 2)];
			  }
			}
			""");
	}

	@Test
	public void testMultiArrayAccessInLeftHandsideExpression() throws Exception {
		checkCompilation(javammInputs.multiArrayAccessInLeftHandsideExpression(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int[][] a = null;
			    int[][] b = null;
			    a[0][(1 + 2)] = 1;
			    a[0] = b[1];
			    a = b;
			  }
			}
			""");
	}

	@Test
	public void testArrayConstructorCallInVarDecl() throws Exception {
		checkCompilation(javammInputs.arrayConstructorCallInVarDecl(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int[] i = new int[10];
			    String[] a = new String[args.length];
			  }
			}
			""");
	}

	@Test
	public void testMultiArrayConstructorCallInVarDecl() throws Exception {
		checkCompilation(javammInputs.multiArrayConstructorCallInVarDecl(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int[][] i = new int[10][20];
			    String[][] a = new String[args.length][(args.length + 1)];
			  }
			}
			""");
	}

	@Test
	public void testMultiArrayConstructorCallWithPartialDimensions() throws Exception {
		checkCompilation("""
			int[][][] a1 = new int[0][][];
			int[][][] a2 = new int[0][1][];
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    int[][][] a1 = new int[0][][];
				    int[][][] a2 = new int[0][1][];
				  }
				}
				""");
	}

	@Test
	public void testMultiArrayConstructorCallWithArrayLiteral() throws Exception {
		checkCompilation(javammInputs.multiArrayConstructorCallWithArrayLiteral(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int[] i = new int[] { 0, 1, 2 };
			    int[][] j = new int[][] { new int[] { 0, 1, 2 }, new int[] { 3, 4, 5 } };
			  }
			}
			""");
	}

	@Test
	public void testIfThenElseWithoutBlocks() throws Exception {
		expectationsForIfThenElse(javammInputs.ifThenElseWithoutBlocks());
	}

	@Test
	public void testIfThenElseWithBlocks() throws Exception {
		expectationsForIfThenElse(javammInputs.ifThenElseWithBlocks());
	}

	/**
	 * Xbase compiles if then else with blocks even if they're not
	 * there in the original program
	 */
	private void expectationsForIfThenElse(CharSequence input) throws Exception {
		checkCompilation(input, """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int _length = args.length;
			    boolean _tripleEquals = (_length == 0);
			    if (_tripleEquals) {
			      System.out.println("No args");
			    } else {
			      System.out.println("Args");
			    }
			  }
			}
			""");
	}

	@Test
	public void testArrayLiteral() throws Exception {
		checkCompilation(javammInputs.arrayLiteral(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int[] a = { 0, 1, 2 };
			  }
			}
			""");
	}

	@Test
	public void testEmptyArrayLiteral() throws Exception {
		checkCompilation(javammInputs.emptyArrayLiteral(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int[] a = {};
			  }
			}
			""");
	}

	@Test
	public void testWhileWithSemicolon() throws Exception {
		checkCompilation(javammInputs.whileWithSemicolon(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int i = 0;
			    while ((i < 10)) {;
			    }
			  }
			}
			""");
	}

	@Test
	public void testWhileWithoutBlock() throws Exception {
		expectationsForWhile(javammInputs.whileWithoutBlock());
	}

	@Test
	public void testWhileWithBlock() throws Exception {
		expectationsForWhile(javammInputs.whileWithBlock());
	}

	/**
	 * Xbase compiles if while with blocks even if they're not
	 * there in the original program
	 */
	private void expectationsForWhile(CharSequence input) throws Exception {
		checkCompilation(input, """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int i = 0;
			    while ((i < 10)) {
			      i = (i + 1);
			    }
			  }
			}
			""");
	}

	@Test
	public void testDoWhileWithoutBlock() throws Exception {
		expectationsForDoWhile(javammInputs.doWhileWithoutBlock());
	}

	@Test
	public void testDoWhileWithBlock() throws Exception {
		expectationsForDoWhile(javammInputs.doWhileWithBlock());
	}

	/**
	 * Xbase compiles if while with blocks even if they're not
	 * there in the original program
	 */
	private void expectationsForDoWhile(CharSequence input) throws Exception {
		checkCompilation(input, """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int i = 0;
			    do {
			      i = (i + 1);
			    } while((i < 10));
			  }
			}
			""");
	}

	@Test
	public void testAdditionalSemicolons() throws Exception {
		checkCompilation(javammInputs.additionalSemicolons(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void m() {
			    return;
			  }

			  public static void main(String[] args) {
			    int i = 0;;;
			    while ((i < 10)) {
			      i = (i + 1);
			    };
			  }
			}
			""");
	}

	@Test
	public void testAssignToParam() throws Exception {
		checkCompilation(javammInputs.assignToParam(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void m(int a) {
			    a = 1;
			  }

			  public static void main(String[] args) {
			  }
			}
			""");
	}

	@Test
	public void testFinalParam() throws Exception {
		checkCompilation("""
			int m(final int i) {
				return i;
			}
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static int m(final int i) {
				    return i;
				  }

				  public static void main(String[] args) {
				  }
				}
				""");
	}

	@Test
	public void testPostIncrement() throws Exception {
		checkCompilation(javammInputs.postIncrement(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int i = 0;
			    int j = i++;
			    j++;
			  }
			}
			""");
	}

	@Test
	public void testPreIncrementAndDecrement() throws Exception {
		checkCompilation(javammInputs.preIncrementAndDecrement(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int i = 0;
			    int j = ++i;
			    int _plusPlus = ++i;
			    j = _plusPlus;
			    ++j;
			    int k = --i;
			    int _minusMinus = --i;
			    k = _minusMinus;
			    --k;
			  }
			}
			""");
	}

	@Test
	public void testMultiAssign() throws Exception {
		checkCompilation(javammInputs.multiAssign(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int i = 0;
			    int _i = i;
			    i = (_i + 2);
			  }
			}
			""");
	}

	@Test
	public void testForLoopTranslatedToJavaWhileSingleStatement() throws Exception {
		checkCompilation(javammInputs.forLoopTranslatedToJavaWhileSingleStatement(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    {
			      int i = 0;
			      boolean _while = (i < argsNum);
			      while (_while) {
			        System.out.println(("" + Integer.valueOf(i)));
			        int _i = i;
			        i = (_i + 1);
			        _while = (i < argsNum);
			      }
			    }
			  }
			}
			""");
	}

	@Test
	public void testForLoopTranslatedToJavaWhileInsideIf() throws Exception {
		checkCompilation(javammInputs.forLoopTranslatedToJavaWhileInsideIf(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    if ((argsNum != 0)) {
			      int i = 0;
			      boolean _while = (i < argsNum);
			      while (_while) {
			        System.out.println(("" + Integer.valueOf(i)));
			        int _i = i;
			        i = (_i + 1);
			        _while = (i < argsNum);
			      }
			    }
			  }
			}
			""");
	}

	@Test
	public void testForLoopTranslatedToJavaWhileNoExpression() throws Exception {
		checkCompilation(javammInputs.forLoopTranslatedToJavaWhileNoExpression(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    {
			      int i = 0;
			      boolean _while = true;
			      while (_while) {
			        System.out.println(("" + Integer.valueOf(i)));
			        int _i = i;
			        i = (_i + 1);
			        _while = true;
			      }
			    }
			  }
			}
			""");
	}

	@Test
	public void testForLoopTranslatedToJavaWhileEarlyExit() throws Exception {
		checkCompilation(javammInputs.forLoopTranslatedToJavaWhileEarlyExit(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    {
			      int i = 0;
			      boolean _while = (i < argsNum);
			      while (_while) {
			        return;
			        int _i = i;
			        i = (_i + 1);
			        _while = (i < argsNum);
			      }
			    }
			  }
			}
			""", false);
		/**
		 * this is not valid input since i += 1 is considered not reachable
		 * we use it only to test the compiler.
		 *
		 * In Xtext 2.9 the body is generated anyway (not valid Java code).
		 *
		 * In Xtext 2.8 the body is not generated, while in Xtext 2.7.3 the body
		 * was generated anyway:
		 *
		 *
package javamm;

@SuppressWarnings("all")
public class MyFile {
  public static void main(String[] args) {
    int argsNum = args.length;
    {
      int i = 0;
      boolean _while = (i < argsNum);
      while (_while) {
        return;
      }
    }
  }
}
		 */
	}

	@Test
	public void testForLoopTranslatedToJavaForNoExpression() throws Exception {
		checkCompilation("""
			int argsNum = args.length();
			for (int i = 0; ; i++)
				System.out.println(""+i);
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    int argsNum = args.length;
				    for (int i = 0;; i++) {
				      System.out.println(("" + Integer.valueOf(i)));
				    }
				  }
				}
				""");
	}

	@Test
	public void testContinueInForLoopTranslatedToJavaFor() throws Exception {
		checkCompilation(javammInputs.continueInForLoopTranslatedToJavaFor(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    for (int i = 0; (i < argsNum); i++) {
			      if ((argsNum > 0)) {
			        continue;
			      } else {
			        System.out.println("");
			      }
			    }
			  }
			}
			""");
	}

	@Test
	public void testContinueInForLoopTranslatedToJavaWhile() throws Exception {
		checkCompilation(javammInputs.continueInForLoopTranslatedToJavaWhile(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    {
			      int i = 0;
			      boolean _while = (i < argsNum);
			      while (_while) {
			        if ((argsNum > 0)) {
			          int _i = i;
			          i = (_i + 1);
			          _while = (i < argsNum);
			          continue;
			        } else {
			          System.out.println("");
			        }
			        int _i_1 = i;
			        i = (_i_1 + 1);
			        _while = (i < argsNum);
			      }
			    }
			  }
			}
			""");
	}

	@Test
	public void testContinueInForLoopTranslatedToJavaWhileNoExpression() throws Exception {
		checkCompilation(javammInputs.continueInForLoopTranslatedToJavaWhileNoExpression(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    {
			      int i = 0;
			      boolean _while = true;
			      while (_while) {
			        if ((argsNum > 0)) {
			          int _i = i;
			          i = (_i + 1);
			          _while = true;
			          continue;
			        } else {
			          System.out.println("");
			        }
			        int _i_1 = i;
			        i = (_i_1 + 1);
			        _while = true;
			      }
			    }
			  }
			}
			""");
	}

	@Test
	public void testContinueInBothIfBranchesInForLoopTranslatedToJavaWhile() throws Exception {
		checkCompilation(javammInputs.continueInBothIfBranchesInForLoopTranslatedToJavaWhile(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    {
			      int i = 0;
			      boolean _while = (i < argsNum);
			      while (_while) {
			        if ((argsNum > 0)) {
			          int _i = i;
			          i = (_i + 1);
			          _while = (i < argsNum);
			          continue;
			        } else {
			          int _i_1 = i;
			          i = (_i_1 + 1);
			          _while = (i < argsNum);
			          continue;
			        }
			      }
			    }
			  }
			}
			""");
	}

	@Test
	public void testContinueSingleInForLoopTranslatedToJavaWhile() throws Exception {
		checkCompilation(javammInputs.continueSingleInForLoopTranslatedToJavaWhile(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    {
			      int i = 0;
			      boolean _while = (i < argsNum);
			      while (_while) {
			        int _i = i;
			        i = (_i + 1);
			        _while = (i < argsNum);
			        continue;
			      }
			    }
			  }
			}
			""");
	}

	@Test
	public void testContinueInForLoopTranslatedToJavaWhileAndOtherStatementsAfterLoop() throws Exception {
		checkCompilation(javammInputs.continueInForLoopTranslatedToJavaWhileAndOtherStatementsAfterLoop(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    {
			      int i = 0;
			      boolean _while = (i < argsNum);
			      while (_while) {
			        if ((argsNum > 0)) {
			          int _i = i;
			          i = (_i + 1);
			          _while = (i < argsNum);
			          continue;
			        } else {
			          System.out.println("");
			        }
			        int _i_1 = i;
			        i = (_i_1 + 1);
			        _while = (i < argsNum);
			      }
			    }
			    int j = 0;
			    System.out.println(j);
			  }
			}
			""");
	}

	@Test
	public void testContinueInWhileLoop() throws Exception {
		checkCompilation(javammInputs.continueInWhileLoop(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    int i = 0;
			    while ((i < argsNum)) {
			      if ((argsNum > 0)) {
			        continue;
			      } else {
			        System.out.println("");
			      }
			    }
			  }
			}
			""");
	}

	@Test
	public void testContinueInBothIfBranchesInWhileLoop() throws Exception {
		checkCompilation(javammInputs.continueInBothIfBranchesInWhileLoop(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    int i = 0;
			    while ((i < argsNum)) {
			      if ((argsNum > 0)) {
			        continue;
			      } else {
			        continue;
			      }
			    }
			  }
			}
			""");
	}

	@Test
	public void testContinueInDoWhileLoop() throws Exception {
		checkCompilation(javammInputs.continueInDoWhileLoop(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    int i = 0;
			    do {
			      if ((argsNum > 0)) {
			        continue;
			      } else {
			        System.out.println("");
			      }
			    } while((i < argsNum));
			  }
			}
			""");
	}

	@Test
	public void testContinueInBothIfBranchesInDoWhileLoop() throws Exception {
		checkCompilation(javammInputs.continueInBothIfBranchesInDoWhileLoop(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    int i = 0;
			    do {
			      if ((argsNum > 0)) {
			        continue;
			      } else {
			        continue;
			      }
			    } while((i < argsNum));
			  }
			}
			""");
	}

	@Test
	public void testBreakInForLoopTranslatedToJavaFor() throws Exception {
		checkCompilation(javammInputs.breakInForLoopTranslatedToJavaFor(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    for (int i = 0; (i < argsNum); i++) {
			      if ((argsNum > 0)) {
			        break;
			      } else {
			        System.out.println("");
			      }
			    }
			  }
			}
			""");
	}

	@Test
	public void testBreakInForLoopTranslatedToJavaWhile() throws Exception {
		checkCompilation(javammInputs.breakInForLoopTranslatedToJavaWhile(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    {
			      int i = 0;
			      boolean _while = (i < argsNum);
			      while (_while) {
			        if ((argsNum > 0)) {
			          break;
			        } else {
			          System.out.println("");
			        }
			        int _i = i;
			        i = (_i + 1);
			        _while = (i < argsNum);
			      }
			    }
			  }
			}
			""");
	}

	@Test
	public void testBreakInBothIfBranchesInForLoopTranslatedToJavaWhile() throws Exception {
		checkCompilation(javammInputs.breakInBothIfBranchesInForLoopTranslatedToJavaWhile(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    {
			      int i = 0;
			      boolean _while = (i < argsNum);
			      while (_while) {
			        if ((argsNum > 0)) {
			          break;
			        } else {
			          break;
			        }
			      }
			    }
			  }
			}
			""");
	}

	@Test
	public void testBreakSingleInForLoopTranslatedToJavaWhile() throws Exception {
		checkCompilation(javammInputs.breakSingleInForLoopTranslatedToJavaWhile(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    {
			      int i = 0;
			      boolean _while = (i < argsNum);
			      while (_while) {
			        break;
			      }
			    }
			  }
			}
			""");
	}

	@Test
	public void testBreakInWhileLoop() throws Exception {
		checkCompilation(javammInputs.breakInWhileLoop(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    int i = 0;
			    while ((i < argsNum)) {
			      if ((argsNum > 0)) {
			        break;
			      } else {
			        System.out.println("");
			      }
			    }
			  }
			}
			""");
	}

	@Test
	public void testBreakInBothIfBranchesInWhileLoop() throws Exception {
		checkCompilation(javammInputs.breakInBothIfBranchesInWhileLoop(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    int i = 0;
			    while ((i < argsNum)) {
			      if ((argsNum > 0)) {
			        break;
			      } else {
			        break;
			      }
			    }
			  }
			}
			""");
	}

	@Test
	public void testBreakInDoWhileLoop() throws Exception {
		checkCompilation(javammInputs.breakInDoWhileLoop(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    int i = 0;
			    do {
			      if ((argsNum > 0)) {
			        break;
			      } else {
			        System.out.println("");
			      }
			    } while((i < argsNum));
			  }
			}
			""");
	}

	@Test
	public void testBreakInBothIfBranchesInDoWhileLoop() throws Exception {
		checkCompilation(javammInputs.breakInBothIfBranchesInDoWhileLoop(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    int i = 0;
			    do {
			      if ((argsNum > 0)) {
			        break;
			      } else {
			        break;
			      }
			    } while((i < argsNum));
			  }
			}
			""");
	}

	@Test
	public void testEmptySwitchStatement() throws Exception {
		checkCompilation(javammInputs.emptySwitchStatement(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    switch (argsNum) {
			    }
			  }
			}
			""");
	}

	@Test
	public void testSwitchStatementWithCaseAndDefault() throws Exception {
		checkCompilation(javammInputs.switchStatementWithCaseAndDefault(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    switch (argsNum) {
			      case 0:
			        System.out.println("0");
			      default:
			        System.out.println("default");
			    }
			  }
			}
			""");
	}

	@Test
	public void testSwitchStatementWithCaseAndDefaultMultipleStatements() throws Exception {
		checkCompilation(javammInputs.switchStatementWithCaseAndDefaultMultipleStatements(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    int i = 0;
			    switch (argsNum) {
			      case 0:
			        i = 0;
			        System.out.println("0");
			      default:
			        {
			          i = -1;
			          System.out.println("default");
			        }
			    }
			  }
			}
			""");
	}

	@Test
	public void testSwitchStatementWithBreak() throws Exception {
		checkCompilation(javammInputs.switchStatementWithBreak(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    int i = 0;
			    switch (argsNum) {
			      case 0:
			        i = 0;
			        System.out.println("0");
			        break;
			      default:
			        {
			          i = -1;
			          System.out.println("default");
			          break;
			        }
			    }
			  }
			}
			""");
	}

	/**
	 * This would work only for Java 1.7 so for the moment we'll not deal with that
	 */
	// @Test
	public void testSwitchStatementWithStrings() throws Exception {
		checkCompilation(javammInputs.switchStatementWithStrings(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    String arg = args[0];
			    int i = 0;
			    switch (arg) {
			      case "first":
			        i = 0;
			        System.out.println("0");
			        break;
			      default:
			        {
			          i = (-1);
			          System.out.println("default");
			          break;
			        }
			    }
			  }
			}
			""");
	}

	@Test
	public void testSwitchStatementWithChars() throws Exception {
		checkCompilation(javammInputs.switchStatementWithChars(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    int argsNum = args.length;
			    String firstArg = args[0];
			    char arg = firstArg.toCharArray()[0];
			    int i = 0;
			    switch (arg) {
			      case 'f':
			        i = 0;
			        System.out.println("0");
			        break;
			      default:
			        {
			          i = -1;
			          System.out.println("default");
			          break;
			        }
			    }
			  }
			}
			""");
	}

	@Test
	public void testSwitchStatementWithBytes() throws Exception {
		checkCompilation(javammInputs.switchStatementWithBytes(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    byte b = 0;;
			    switch (b) {
			      case 10:
			        System.out.println("10");
			      case 'f':
			        System.out.println("f");
			        break;
			      default:
			        {
			          System.out.println("default");
			          break;
			        }
			    }
			  }
			}
			""");
	}

	@Test
	public void testSwitchStatementReturnType() throws Exception {
		checkCompilation(javammInputs.switchStatementReturnType(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static int move(int p) {
			    switch (p) {
			      case 0:
			        return 2;
			      case 1:
			        return 1;
			      case 2:
			        return 1;
			      case 3:
			        return 2;
			      case 4:
			        return 1;
			      default:
			        return -1;
			    }
			  }

			  public static void main(String[] args) {
			  }
			}
			""");
	}

	@Test
	public void testSwitchStatementReturnTypeWithFallback() throws Exception {
		checkCompilation("""
			int move(int p) {
				switch (p) {
					case 0: System.out.println("0"); // the default is executed
					default: return -1;
				}
			}
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static int move(int p) {
				    switch (p) {
				      case 0:
				        System.out.println("0");
				      default:
				        return -1;
				    }
				  }

				  public static void main(String[] args) {
				  }
				}
				""");
	}

	@Test
	public void testVarNameSameAsMethodName() throws Exception {
		checkCompilation(javammInputs.varNameSameAsMethodName(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static int numOfDigits(int num) {
			    int numOfDigits = 1;
			    while (((num / 10) > 0)) {
			      {
			        numOfDigits = (numOfDigits + 1);
			        num = (num / 10);
			      }
			    }
			    return numOfDigits;
			  }

			  public static void main(String[] args) {
			    int _numOfDigits = MyFile.numOfDigits(3456);
			    String _plus = ("numOfDigits(3456): " + Integer.valueOf(_numOfDigits));
			    System.out.println(_plus);
			  }
			}
			""");
	}

	@Test
	public void testCharTranslatedToJavaChar() throws Exception {
		checkCompilation("""
			char c1 = 'c';
			char c2 = '\\n';
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    char c1 = 'c';
				    char c2 = '\\n';
				  }
				}
				""");
	}

	@Test
	public void testEqualsTranslation() throws Exception {
		checkCompilation("""
			boolean b;
			b = 1 == 2;
			b = 1 != 2;
			b = "a" == "b";
			b = "a" != "b";

			String a = new String("a");
			System.out.println("a" == "a"); // true
			System.out.println(a == "a"); // false
			System.out.println("a".equals("a")); // true
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    boolean b = false;
				    b = (1 == 2);
				    b = (1 != 2);
				    b = ("a" == "b");
				    b = ("a" != "b");
				    String a = new String("a");
				    System.out.println(("a" == "a"));
				    System.out.println((a == "a"));
				    System.out.println("a".equals("a"));
				  }
				}
				""");
	}

	@Test
	public void testSeveralUpdatesInForLoop() throws Exception {
		checkCompilation("""
			for (int i = 0, j = 1; i < 0; i++, j++) {
				System.out.println(i);
				System.out.println(j);
			}
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    for (int i = 0, j = 1; (i < 0); i++, j++) {
				      {
				        System.out.println(i);
				        System.out.println(j);
				      }
				    }
				  }
				}
				""");
	}

	@Test
	public void testSeveralVariableDeclarations() throws Exception {
		checkCompilation("""
			int i = 0, j = 1, k = 0;
			System.out.println(i);
			System.out.println(j);
			System.out.println(k);
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    int i = 0;
				    int j = 1;
				    int k = 0;
				    System.out.println(i);
				    System.out.println(j);
				    System.out.println(k);
				  }
				}
				""");
	}

	@Test
	public void testSeveralVariableDeclarationsFinal() throws Exception {
		checkCompilation("""
			final int i = 0, j = 1, k = 2;
			System.out.println(i);
			System.out.println(j);
			System.out.println(k);
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    final int i = 0;
				    final int j = 1;
				    final int k = 2;
				    System.out.println(i);
				    System.out.println(j);
				    System.out.println(k);
				  }
				}
				""");
	}

	@Test
	public void testSeveralVariableDeclarationsInForLoop() throws Exception {
		checkCompilation("""
			for (int i = 0, j = 1, k = 0; i < 0; i++) {
				System.out.println(i);
				System.out.println(j);
				System.out.println(k);
			}
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    for (int i = 0, j = 1, k = 0; (i < 0); i++) {
				      {
				        System.out.println(i);
				        System.out.println(j);
				        System.out.println(k);
				      }
				    }
				  }
				}
				""");
	}

	@Test
	public void testSeveralVariableDeclarationsInForLoopTranslatedToJavaWhile() throws Exception {
		checkCompilation("""
			for (int i = 0, j = 1, k = 0; i < 0; i += 1) {
				System.out.println(i);
				System.out.println(j);
				System.out.println(k);
			}
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    int i = 0;
				    int j = 1;
				    int k = 0;
				    boolean _while = (i < 0);
				    while (_while) {
				      {
				        System.out.println(i);
				        System.out.println(j);
				        System.out.println(k);
				      }
				      int _i = i;
				      i = (_i + 1);
				      _while = (i < 0);
				    }
				  }
				}
				""");
	}

	@Test
	public void testSeveralAssignmentsInForLoop() throws Exception {
		checkCompilation("""
			int i;
			int j;
			int k;
			for (i = 0, j = 1, k = 1; i < 0; i++) {
				System.out.println(i);
				System.out.println(j);
				System.out.println(k);
			}
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    int i = 0;
				    int j = 0;
				    int k = 0;
				    for (i = 0, j = 1, k = 1; (i < 0); i++) {
				      {
				        System.out.println(i);
				        System.out.println(j);
				        System.out.println(k);
				      }
				    }
				  }
				}
				""");
	}

	@Test
	public void testSpecialOperators() throws Exception {
		checkCompilation("""
			int i = 2;
			int j = 3;
			int k = 4;

			i *= j;
			i /= j;
			i %= j;
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    int i = 2;
				    int j = 3;
				    int k = 4;
				    int _i = i;
				    i = (_i * j);
				    int _i_1 = i;
				    i = (_i_1 / j);
				    int _i_2 = i;
				    i = (_i_2 % j);
				  }
				}
				""");
	}

	@Test
	public void testNumberLiterals() throws Exception {
		checkCompilation(javammInputs.numberLiterals(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    byte b = 100;
			    short s = 1000;
			    char c = 1000;
			  }
			}
			""");
	}

	@Test
	public void testNumberLiteralsInBinaryOperations() throws Exception {
		// https://github.com/LorenzoBettini/javamm/issues/34
		checkCompilation("""
			System.out.println(1 + 128);
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    System.out.println((1 + 128));
				  }
				}
				""");
	}

	@Test
	public void testUnaryOperationInBinaryOperations() throws Exception {
		checkCompilation("""
			System.out.println(1 + -128);
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    System.out.println((1 + -128));
				  }
				}
				""");
	}

	@Test
	public void testNumberLiteralsInUnaryOperations() throws Exception {
		// https://github.com/LorenzoBettini/javamm/issues/53
		checkCompilation("""
			byte b = -1;
			short s = -1;
			short s2 = -10000;
			short s3 = -(+10000);
			short s4 = +(-(+10000));
			//short s5 = 1 + -128; // this does not work yet
			char c2 = +1; // OK
			System.out.println(-1);
			System.out.println(+1);
			System.out.println(-(+1));
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    byte b = -1;
				    short s = -1;
				    short s2 = -10000;
				    short s3 = -(+10000);
				    short s4 = +(-(+10000));
				    char c2 = +1;
				    System.out.println(-1);
				    System.out.println(+1);
				    System.out.println(-(+1));
				  }
				}
				""");
	}

	@Test
	public void testCharLiterals() throws Exception {
		checkCompilation(javammInputs.charLiterals(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void main(String[] args) {
			    byte b = 'c';
			    short s = 'c';
			    char c = 'c';
			    int i = 'c';
			    long l = 'c';
			    double d = 'c';
			    float f = 'c';
			  }
			}
			""");
	}

	@Test
	public void testCastedExpression() throws Exception {
		checkCompilation("""
			int m(char c) { return 0; }

			int i;
			char c = 'c';
			i = (int) c;
			char r1 = (char) (int) c;
			char r2 = (char) m((char) 0);
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static int m(char c) {
				    return 0;
				  }

				  public static void main(String[] args) {
				    int i = 0;
				    char c = 'c';
				    i = ((int) c);
				    char r1 = ((char) ((int) c));
				    int _m = MyFile.m(((char) 0));
				    char r2 = ((char) _m);
				  }
				}
				""");
	}

	@Test
	public void testConditionalExpression() throws Exception {
		checkCompilation("""
			int i = 0;
			i = i > 0 ? 1 : 2;
			int j = i > 0 ? 1 : 2;
			Object o = i < 0 ? 1 : "a";
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    int i = 0;
				    int _xjconditionalexpression = (int) 0;
				    if ((i > 0)) {
				      _xjconditionalexpression = 1;
				    } else {
				      _xjconditionalexpression = 2;
				    }
				    i = _xjconditionalexpression;
				    int _xjconditionalexpression_1 = (int) 0;
				    if ((i > 0)) {
				      _xjconditionalexpression_1 = 1;
				    } else {
				      _xjconditionalexpression_1 = 2;
				    }
				    int j = _xjconditionalexpression_1;
				    Object _xjconditionalexpression_2 = null;
				    if ((i < 0)) {
				      _xjconditionalexpression_2 = Integer.valueOf(1);
				    } else {
				      _xjconditionalexpression_2 = "a";
				    }
				    Object o = _xjconditionalexpression_2;
				  }
				}
				""");
	}

	@Test
	public void testConditionalExpression2() throws Exception {
		checkCompilation("""
			int i = 0;
			int n = 0;
			if((i=(i==0?5:7)) > 0) n = 4;
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    int i = 0;
				    int n = 0;
				    int _xjconditionalexpression = (int) 0;
				    if ((i == 0)) {
				      _xjconditionalexpression = 5;
				    } else {
				      _xjconditionalexpression = 7;
				    }
				    int _i = (i = _xjconditionalexpression);
				    boolean _greaterThan = (_i > 0);
				    if (_greaterThan) {
				      n = 4;
				    }
				  }
				}
				""");
	}

	@Test
	public void testVectorWithQualifiedName() throws Exception {
		checkCompilation("""
			java.util.Vector v = new java.util.Vector();
			""", """
				package javamm;

				import java.util.Vector;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    Vector v = new Vector<Object>();
				  }
				}
				""");
	}

	@Test
	public void testVectorWithQualifiedNameAndGeneric() throws Exception {
		checkCompilation("""
			java.util.Vector<Object> v = new java.util.Vector();
			""", """
				package javamm;

				import java.util.Vector;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    Vector<Object> v = new Vector<Object>();
				  }
				}
				""");
	}

	@Test
	public void testVectorWithQualifiedNameAndGenericInConstructor() throws Exception {
		checkCompilation("""
			java.util.Vector<String> v = new java.util.Vector<String>();
			""", """
				package javamm;

				import java.util.Vector;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    Vector<String> v = new Vector<String>();
				  }
				}
				""");
	}

	@Test
	public void testWildcardExtends() throws Exception {
		checkCompilation("""
			java.util.Vector<? extends String> v = new java.util.Vector<String>();
			System.out.println(v.get(0)); // read is allowed
			""", """
				package javamm;

				import java.util.Vector;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    Vector<? extends String> v = new Vector<String>();
				    System.out.println(v.get(0));
				  }
				}
				""");
	}

	@Test
	public void testWildcardSuper() throws Exception {
		checkCompilation("""
			java.util.Vector<? super String> v = new java.util.Vector<String>();
			v.add("s"); // write is allowed
			""", """
				package javamm;

				import java.util.Vector;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    Vector<? super String> v = new Vector<String>();
				    v.add("s");
				  }
				}
				""");
	}

	@Test
	public void testImports() throws Exception {
		checkCompilation("""
			import java.util.List;
			import java.util.LinkedList;
			import java.util.ArrayList;

			List l1 = new LinkedList();
			List l2 = new ArrayList();
			""", """
				package javamm;

				import java.util.ArrayList;
				import java.util.LinkedList;
				import java.util.List;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    List l1 = new LinkedList<Object>();
				    List l2 = new ArrayList<Object>();
				  }
				}
				""");
	}

	@Test
	public void testFinalVariable() throws Exception {
		checkCompilation("""
			final int i = 0;
			System.out.println(i);
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    final int i = 0;
				    System.out.println(i);
				  }
				}
				""");
	}

	@Test
	public void testForEachLoop() throws Exception {
		checkCompilation("""
			import java.util.List;
			import java.util.ArrayList;

			List<String> strings = new ArrayList<String>();
			strings.add("first");
			strings.add("second");

			for (String s : strings)
				System.out.println(s);
			""", """
				package javamm;

				import java.util.ArrayList;
				import java.util.List;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    List<String> strings = new ArrayList<String>();
				    strings.add("first");
				    strings.add("second");
				    for (String s : strings) {
				      System.out.println(s);
				    }
				  }
				}
				""");
	}

	@Test
	public void testForEachLoopBlock() throws Exception {
		checkCompilation("""
			import java.util.List;
			import java.util.ArrayList;

			List<String> strings = new ArrayList<String>();
			strings.add("first");
			strings.add("second");

			for (String s : strings) {
				System.out.println(s);
			}
			""", """
				package javamm;

				import java.util.ArrayList;
				import java.util.List;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    List<String> strings = new ArrayList<String>();
				    strings.add("first");
				    strings.add("second");
				    for (String s : strings) {
				      System.out.println(s);
				    }
				  }
				}
				""");
	}

	@Test
	public void testForEachLoopWithFinalParam() throws Exception {
		checkCompilation("""
			import java.util.List;
			import java.util.ArrayList;

			List<String> strings = new ArrayList<String>();
			strings.add("first");
			strings.add("second");

			for (final String s : strings)
				System.out.println(s);
			""", """
				package javamm;

				import java.util.ArrayList;
				import java.util.List;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    List<String> strings = new ArrayList<String>();
				    strings.add("first");
				    strings.add("second");
				    for (final String s : strings) {
				      System.out.println(s);
				    }
				  }
				}
				""");
	}

	@Test
	public void testInstanceOf() throws Exception {
		checkCompilation("""
			import java.util.Collection;
			import java.util.List;
			import java.util.ArrayList;

			Collection<String> strings = new ArrayList<String>();
			if (strings instanceof List) {
				// get is in List but not in Collection
				System.out.println(((List)strings).get(0));
			}
			""", """
				package javamm;

				import java.util.ArrayList;
				import java.util.Collection;
				import java.util.List;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    Collection<String> strings = new ArrayList<String>();
				    if ((strings instanceof List)) {
				      System.out.println(((List) strings).get(0));
				    }
				  }
				}
				""");
	}

	@Test
	public void testParameterVarArgs() throws Exception {
		checkCompilation("""
			void m(String... a) {
				for (int i = 0; i < a.length; i++)
					System.out.println(a[i]);
			}
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void m(String... a) {
				    for (int i = 0; (i < a.length); i++) {
				      System.out.println(a[i]);
				    }
				  }

				  public static void main(String[] args) {
				  }
				}
				""");
	}

	@Test
	public void testParameterVarArgs2() throws Exception {
		checkCompilation("""
			void m(int l, String... a) {
				for (int i = 0; i < l; i++)
					System.out.println(a[i]);
			}
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void m(int l, String... a) {
				    for (int i = 0; (i < l); i++) {
				      System.out.println(a[i]);
				    }
				  }

				  public static void main(String[] args) {
				  }
				}
				""");
	}

	@Test
	public void testAssignmentToAssignment() throws Exception {
		checkCompilation("""
			int i, j;
			i = j = 0;
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    int i = 0;
				    int j = 0;
				    i = (j = 0);
				  }
				}
				""");
	}

	@Test
	public void testAssignmentToAssignment2() throws Exception {
		checkCompilation("""
			int i = 0;
			int j = 0;
			int n = 0;
			n=i=(j==0 ? 1 : 2);
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    int i = 0;
				    int j = 0;
				    int n = 0;
				    int _xjconditionalexpression = (int) 0;
				    if ((j == 0)) {
				      _xjconditionalexpression = 1;
				    } else {
				      _xjconditionalexpression = 2;
				    }
				    int _i = (i = _xjconditionalexpression);
				    n = _i;
				  }
				}
				""");
	}

	@Test
	public void testAssignmentAsCallArgument() throws Exception {
		checkCompilation("""
			void m(String s) {
				String s1;
				m(s1 = s);
			}
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void m(String s) {
				    String s1 = null;
				    MyFile.m(s1 = s);
				  }

				  public static void main(String[] args) {
				  }
				}
				""");
	}

	@Test
	public void testAssignmentAsCallArgument2() throws Exception {
		checkCompilation("""
			int i = 0;
			Math.max( i = i + 1, i == 1 ? 1 : 2);
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    int i = 0;
				    int _i = i = (i + 1);
				    int _xjconditionalexpression = (int) 0;
				    if ((i == 1)) {
				      _xjconditionalexpression = 1;
				    } else {
				      _xjconditionalexpression = 2;
				    }
				    Math.max(_i, _xjconditionalexpression);
				  }
				}
				""");
	}

	@Test
	public void testMethodOverloading() throws Exception {
		checkCompilation("""
			void m(String s) {
			\t
			}
			void m(String[] a) {
			\t
			}
			m({ "1", "2"});
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void m(String s) {
				  }

				  public static void m(String[] a) {
				  }

				  public static void main(String[] args) {
				    MyFile.m(new String[] { "1", "2" });
				  }
				}
				""");
	}

	@Test
	public void testMethodOverloading2() throws Exception {
		checkCompilation("""
			void m(String s) {
			\t
			}
			int m(String[] a) {
				return 0;
			}
			m({ "1", "2"});
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void m(String s) {
				  }

				  public static int m(String[] a) {
				    return 0;
				  }

				  public static void main(String[] args) {
				    MyFile.m(new String[] { "1", "2" });
				  }
				}
				""");
	}

	@Test
	public void testLoopsWithConditionAlwaysTrue() throws Exception {
		checkCompilation("""
			int d = 1;
			while (1 == 1) {
				d++;
				if (d == 3)
					break;
			}
			d = 0;

			do {
				d++;
				if (d == 3)
					break;
			} while (1 == 1);
			d = 0;

			for (;;) {
				d++;
				if (d == 3)
					break;
			}
			d = 0;
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    int d = 1;
				    while ((1 == 1)) {
				      {
				        d++;
				        if ((d == 3)) {
				          break;
				        }
				      }
				    }
				    d = 0;
				    do {
				      {
				        d++;
				        if ((d == 3)) {
				          break;
				        }
				      }
				    } while((1 == 1));
				    d = 0;
				    for (;;) {
				      {
				        d++;
				        if ((d == 3)) {
				          break;
				        }
				      }
				    }
				    d = 0;
				  }
				}
				""");
	}

	@Test
	public void testBitwiseOperators() throws Exception {
		checkCompilation("""
			int result;
			int i = 1, j = 2;
			result = i & j;
			System.out.println(i & j);
			result = i | j;
			System.out.println(i | j);
			result = i ^ j;
			System.out.println(i ^ j);
			result = ~j;
			System.out.println(~j);

			System.out.println(i << j);
			System.out.println(i >> j);
			System.out.println(i >>> j);
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    int result = 0;
				    int i = 1;
				    int j = 2;
				    result = (i & j);
				    System.out.println((i & j));
				    result = (i | j);
				    System.out.println((i | j));
				    result = (i ^ j);
				    System.out.println((i ^ j));
				    int _bitwiseNot = (~j);
				    result = _bitwiseNot;
				    int _bitwiseNot_1 = (~j);
				    System.out.println(_bitwiseNot_1);
				    System.out.println((i << j));
				    System.out.println((i >> j));
				    System.out.println((i >>> j));
				  }
				}
				""");
	}

	@Test
	public void testBitwiseOperatorsOnLong() throws Exception {
		checkCompilation("""
			long result;
			long i = 1, j = 2;
			result = i & j;
			System.out.println(i & j);
			result = i | j;
			System.out.println(i | j);
			result = i ^ j;
			System.out.println(i ^ j);
			result = ~j;
			System.out.println(~j);
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    long result = 0;
				    long i = 1;
				    long j = 2;
				    result = (i & j);
				    System.out.println((i & j));
				    result = (i | j);
				    System.out.println((i | j));
				    result = (i ^ j);
				    System.out.println((i ^ j));
				    long _bitwiseNot = (~j);
				    result = _bitwiseNot;
				    long _bitwiseNot_1 = (~j);
				    System.out.println(_bitwiseNot_1);
				  }
				}
				""");
	}

	@Test
	public void testBitwiseOperatorsMultiAssign() throws Exception {
		checkCompilation("""
			int result;
			int i = 1, j = 2;
			i &= j;
			System.out.println(i &= j);
			i |= j;
			System.out.println(i |= j);
			i ^= j;
			System.out.println(i ^= j);
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    int result = 0;
				    int i = 1;
				    int j = 2;
				    int _i = i;
				    i = (_i & j);
				    int _i_1 = i;
				    int _bitwiseAnd = i = (_i_1 & j);
				    System.out.println(_bitwiseAnd);
				    int _i_2 = i;
				    i = (_i_2 | j);
				    int _i_3 = i;
				    int _bitwiseOr = i = (_i_3 | j);
				    System.out.println(_bitwiseOr);
				    int _i_4 = i;
				    i = (_i_4 ^ j);
				    int _i_5 = i;
				    int _bitwiseXor = i = (_i_5 ^ j);
				    System.out.println(_bitwiseXor);
				  }
				}
				""");
	}

	@Test
	public void testBitwiseOperatorsMultiAssignOnBooleans() throws Exception {
		checkCompilation("""
			boolean b = true, c = false;
			b &= c;
			System.out.println(b &= c);
			b |= c;
			System.out.println(b |= c);
			b ^= c;
			System.out.println(b ^= c);
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    boolean b = true;
				    boolean c = false;
				    boolean _b = b;
				    b = (_b & c);
				    boolean _b_1 = b;
				    boolean _bitwiseAnd = b = (_b_1 & c);
				    System.out.println(_bitwiseAnd);
				    boolean _b_2 = b;
				    b = (_b_2 | c);
				    boolean _b_3 = b;
				    boolean _bitwiseOr = b = (_b_3 | c);
				    System.out.println(_bitwiseOr);
				    boolean _b_4 = b;
				    b = (_b_4 ^ c);
				    boolean _b_5 = b;
				    boolean _bitwiseXor = b = (_b_5 ^ c);
				    System.out.println(_bitwiseXor);
				  }
				}
				""");
	}

	@Test
	public void testBitwiseOperatorsOnChars() throws Exception {
		checkCompilation("""
			System.out.println('a' & 'b');
			System.out.println('a' | 'b');
			System.out.println('a' ^ 'b');
			System.out.println(~'b');
			System.out.println('a' << 'b');
			System.out.println('a' >> 'b');
			System.out.println('a' >>> 'b');
			""", """
				package javamm;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    System.out.println(('a' & 'b'));
				    System.out.println(('a' | 'b'));
				    System.out.println(('a' ^ 'b'));
				    int _bitwiseNot = (~'b');
				    System.out.println(_bitwiseNot);
				    System.out.println(('a' << 'b'));
				    System.out.println(('a' >> 'b'));
				    System.out.println(('a' >>> 'b'));
				  }
				}
				""");
	}

	@Test
	public void testShortCircuit() throws Exception {
		var input = """
			boolean mTrue() {
				System.out.println("mTrue called");
				return true;
			}

			boolean mFalse() {
				System.out.println("mFalse called");
				return false;
			}

			void testMe() {
				System.out.println("mFalse() && mTrue() = " + (mFalse() && mTrue()));
			}
			""";
		checkCompilation(input, """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static boolean mTrue() {
			    System.out.println("mTrue called");
			    return true;
			  }

			  public static boolean mFalse() {
			    System.out.println("mFalse called");
			    return false;
			  }

			  public static void testMe() {
			    String _plus = ("mFalse() && mTrue() = " + Boolean.valueOf((MyFile.mFalse() && MyFile.mTrue())));
			    System.out.println(_plus);
			  }

			  public static void main(String[] args) {
			  }
			}
			""");
		assertExecuteMain(input, """
			mFalse called
			mFalse() && mTrue() = false
			""");
	}

	@Test
	public void testNotShortCircuitBoolean() throws Exception {
		var input = """
			boolean mTrue() {
				System.out.println("mTrue called");
				return true;
			}

			boolean mFalse() {
				System.out.println("mFalse called");
				return false;
			}

			void testMe() {
				System.out.println("mFalse() ^ mTrue() = " + (mFalse() ^ mTrue()));
				System.out.println("mFalse() & mTrue() = " + (mFalse() & mTrue()));
				System.out.println("mTrue() | mFalse() = " + (mTrue() | mFalse()));
			}
			""";
		checkCompilation(input, """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static boolean mTrue() {
			    System.out.println("mTrue called");
			    return true;
			  }

			  public static boolean mFalse() {
			    System.out.println("mFalse called");
			    return false;
			  }

			  public static void testMe() {
			    boolean _mFalse = MyFile.mFalse();
			    boolean _mTrue = MyFile.mTrue();
			    boolean _bitwiseXor = (_mFalse ^ _mTrue);
			    String _plus = ("mFalse() ^ mTrue() = " + Boolean.valueOf(_bitwiseXor));
			    System.out.println(_plus);
			    boolean _mFalse_1 = MyFile.mFalse();
			    boolean _mTrue_1 = MyFile.mTrue();
			    boolean _bitwiseAnd = (_mFalse_1 & _mTrue_1);
			    String _plus_1 = ("mFalse() & mTrue() = " + Boolean.valueOf(_bitwiseAnd));
			    System.out.println(_plus_1);
			    boolean _mTrue_2 = MyFile.mTrue();
			    boolean _mFalse_2 = MyFile.mFalse();
			    boolean _bitwiseOr = (_mTrue_2 | _mFalse_2);
			    String _plus_2 = ("mTrue() | mFalse() = " + Boolean.valueOf(_bitwiseOr));
			    System.out.println(_plus_2);
			  }

			  public static void main(String[] args) {
			  }
			}
			""");
		assertExecuteMain(input, """
			mFalse called
			mTrue called
			mFalse() ^ mTrue() = true
			mFalse called
			mTrue called
			mFalse() & mTrue() = false
			mTrue called
			mFalse called
			mTrue() | mFalse() = true
			""");
	}

	@Test
	public void testBubbleSort() throws Exception {
		checkCompilation(javammInputs.bubbleSort(), """
			package javamm;

			@SuppressWarnings("all")
			public class MyFile {
			  public static void bubbleSort(int[] array) {
			    boolean swapped = true;
			    int j = 0;
			    int tmp = 0;
			    while (swapped) {
			      {
			        swapped = false;
			        j = (j + 1);
			        for (int i = 0; (i < (array.length - j)); i++) {
			          boolean _greaterThan = (array[i] > array[(i + 1)]);
			          if (_greaterThan) {
			            tmp = array[i];
			            array[i] = array[(i + 1)];
			            array[(i + 1)] = tmp;
			            swapped = true;
			          }
			        }
			      }
			    }
			  }

			  public static void main(String[] args) {
			  }
			}
			""");
	}

	@Test
	public void testSudoku() throws Exception {
		assertExecuteMain(javammInputs.sudoku(), """
			4 0 0 0\s
			0 0 0 3\s
			0 1 3 0\s
			0 0 0 2\s
			true
			4 3 2 1\s
			1 2 4 3\s
			2 1 3 4\s
			3 4 1 2\s
			""");
	}

	@Test
	public void testJavammRuntimeLibrary() throws Exception {
		checkCompilation("""
			import javamm.util.Input;

			Input.getInt("an int");
			""", """
				package javamm;

				import javamm.util.Input;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    Input.getInt("an int");
				  }
				}
				""");
	}

	@Test
	public void testJavammRuntimeLibraryFullyQualified() throws Exception {
		checkCompilation("""
			javamm.util.Input.getInt("an int");
			""", """
				package javamm;

				import javamm.util.Input;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    Input.getInt("an int");
				  }
				}
				""");
	}

	@Test
	public void testJavammRuntimeLibraryWithoutImport() throws Exception {
		checkCompilation("""
			Input.getInt("an int");
			""", """
				package javamm;

				import javamm.util.Input;

				@SuppressWarnings("all")
				public class MyFile {
				  public static void main(String[] args) {
				    Input.getInt("an int");
				  }
				}
				""");
	}

	private void checkCompilation(CharSequence input, CharSequence expectedGeneratedJava) throws Exception {
		checkCompilation(input, expectedGeneratedJava, true);
	}

	private void checkCompilation(CharSequence input, CharSequence expectedGeneratedJava, boolean checkValidationErrors)
			throws Exception {
		compilationTestHelper.compile(input, result -> {
			if (checkValidationErrors) {
				assertNoValidationErrors(result);
			}
			if (expectedGeneratedJava != null) {
				assertEqualsStrings(expectedGeneratedJava, result.getSingleGeneratedCode());
			}
			if (checkValidationErrors) {
				result.getCompiledClass(); // check Java compilation succeeds
			}
		});
	}

	private void assertNoValidationErrors(CompilationTestHelper.Result result) {
		var errors = result.getErrorsAndWarnings().stream()
			.filter(issue -> issue.getSeverity() == Severity.ERROR)
			.map(Issue::toString)
			.toList();
		if (!errors.isEmpty()) {
			throw new IllegalStateException("One or more resources contained errors : " + String.join(",", errors));
		}
	}

	/**
	 * Assumes that the generated Java code has a method testMe to call
	 * and asserts what the run program prints on standard output.
	 */
	private void assertExecuteMain(CharSequence file, CharSequence expectedOutput) throws Exception {
		var classes = new ArrayList<Class<?>>();
		compilationTestHelper.compile(file, result -> classes.add(result.getCompiledClass()));
		var clazz = classes.getFirst();
		var method = Arrays.stream(clazz.getDeclaredMethods())
			.filter(candidate -> candidate.getName().equals("testMe"))
			.findFirst()
			.orElseThrow();
		method.setAccessible(true);

		var output = new ByteArrayOutputStream();
		var originalOut = System.out;
		try (var stream = new PrintStream(output)) {
			System.setOut(stream);
			var instance = clazz.getConstructor().newInstance();
			method.invoke(instance); // just to pass an argument
		} finally {
			System.setOut(originalOut);
		}
		assertEqualsStrings(expectedOutput, output.toString());
	}
}
