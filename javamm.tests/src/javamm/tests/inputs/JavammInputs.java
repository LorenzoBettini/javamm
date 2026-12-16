package javamm.tests.inputs;


public class JavammInputs {
	public String helloWorld() {
		return """
			System.out.println("Hello world!");
			""";
	}

	public String helloWorldMethod() {
		return """
			void sayHelloWorld(String m) {
				System.out.println(m);
			}

			sayHelloWorld("Hello world!");
			""";
	}

	public String javaLikeVariableDeclarations() {
		return """
			boolean foo() {
				int i = 0;
				int j;
				j = 1;
				return (i > 0);
			}

			int i = 0;
			boolean b = false;
			boolean cond = (i > 0);
			""";
	}

	public String simpleArrayAccess() {
		return """
			String[] a;
			a[0] = "test";
			""";
	}

	public String arrayAccess() {
		return """
			int getIndex() {
				return 0;
			}

			String[] a;
			int i = 0;
			int j = 1;
			a[i+j] = "test";
			a[i-getIndex()+1] = "test";
			""";
	}

	public String arrayAssign() {
		return """
			String[] a;
			String[] b = null;
			a = b;
			""";
	}

	public String arrayAssignElementFinalParameter() {
		return """
			void m(int[] a) {
				a[0] = 1;
			}
			""";
	}

	public String arrayAccessInRightHandsideExpression() {
		return """
			int[] a = null;
			int i;
			i = a[0];
			""";
	}

	public String arrayAccessFromFeatureCall() {
		return """
			int[] getArray() {
				return null;
			}

			int i;
			i = getArray()[0];
			""";
	}

	public String arrayAccessFromMemberFeatureCallReceiver() {
		return """
			int[][] arr = null;
			int l;
			l = arr[0].length;
			System.out.println(arr[0].equals(arr[1]));
			System.out.println(arr[0].hashCode());
			""";
	}

	public String arrayAccessFromMemberFeatureCallReceiverClone() {
		return """
			int[][] arr = null;
			int[] cl = arr[0].clone();
			""";
	}

	public String arrayAccessAsArgument() {
		return """
			int getArg(int i) {
				return i;
			}

			int[] j = null;
			getArg(j[0]);
			""";
	}

	public String arrayAccessInForLoop() {
		return """
			int argsNum = args.length();
			for (int i = 0; i < argsNum; i += 1) {
				System.out.println("args[" + i + "] = " + args[i] );
			}
			""";
	}

	public String arrayAccessInBinaryOp() {
		return """
			int[] a = null;
			boolean result = a[1] > a[2];
			""";
	}

	public String arrayAccessInParenthesizedExpression() {
		return """
			int[] a = null;
			int i;
			i = (a)[1];
			""";
	}

	public String multiArrayAccessInRightHandsideExpression() {
		return """
			int[][] a = null;
			int i;
			i = a[0][1+2];
			""";
	}

	public String multiArrayAccessInLeftHandsideExpression() {
		return """
			int[][] a;
			int[][] b = null;
			a[0][1+2] = 1;
			a[0] = b[1];
			a = b;
			""";
	}

	public String arrayConstructorCallInVarDecl() {
		return """
			int[] i = new int[10];
			String[] a = new String[args.length];
			""";
	}

	public String multiArrayConstructorCallInVarDecl() {
		return """
			int[][] i = new int[10][20];
			String[][] a = new String[args.length][args.length+1];
			""";
	}

	public String multiArrayConstructorCallWithArrayLiteral() {
		return """
			int[] i = new int[] {0, 1, 2};
			int[][] j = new int[][] {{0, 1, 2},{3, 4, 5}};
			""";
	}

	public String ifThenElseWithoutBlocks() {
		return """
			if (args.length() == 0)
				System.out.println("No args");
			else
				System.out.println("Args");
			""";
	}

	public String ifThenElseWithBlocks() {
		return """
			if (args.length() == 0) {
				System.out.println("No args");
			} else {
				System.out.println("Args");
			}
			""";
	}

	public String arrayLiteral() {
		return """
			int[] a = { 0, 1, 2 };
			""";
	}

	public String emptyArrayLiteral() {
		return """
			int[] a = {};
			""";
	}

	public String whileWithSemicolon() {
		return """
			int i = 0;
			while (i < 10)
				;
			""";
	}

	public String whileWithoutBlock() {
		return """
			int i = 0;
			while (i < 10)
				i = i + 1;
			""";
	}

	public String whileWithBlock() {
		return """
			int i = 0;
			while (i < 10) {
				i = i + 1;
			}
			""";
	}

	public String doWhileWithoutBlock() {
		return """
			int i = 0;
			do
				i = i + 1;
			while (i < 10);
			""";
	}

	public String doWhileWithBlock() {
		return """
			int i = 0;
			do {
				i = i + 1;
			} while (i < 10);
			""";
	}

	public String additionalSemicolons() {
		return """
			void m() { return; }
			int i = 0;;;
			while (i < 10) {
				i = i + 1;
			};
			""";
	}

	public String assignToParam() {
		return """
			void m(int a) {
				a = 1;
			}
			""";
	}

	public String postIncrement() {
		return """
			int i = 0;
			int j = i++;
			j++;
			""";
	}

	public String preIncrementAndDecrement() {
		return """
			int i = 0;
			int j = ++i;
			j = ++i;
			++j;
			int k = --i;
			k = --i;
			--k;
			""";
	}

	public String multiAssign() {
		return """
			int i = 0;
			i += 2;
			""";
	}

	public String forLoopTranslatedToJavaWhileSingleStatement() {
		return """
			int argsNum = args.length();
			for (int i = 0; i < argsNum; i += 1)
				System.out.println(""+i);
			""";
	}

	public String forLoopTranslatedToJavaWhileInsideIf() {
		return """
			int argsNum = args.length();
			if (argsNum != 0)
				for (int i = 0; i < argsNum; i += 1)
					System.out.println(""+i);
			""";
	}

	public String forLoopTranslatedToJavaWhileNoExpression() {
		return """
			int argsNum = args.length();
			for (int i = 0; ; i += 1)
				System.out.println(""+i);
			""";
	}

	/**
	 * this is not valid input since i += 1 is considered not reachable
	 * we use it only to test the compiler
	 */
	public String forLoopTranslatedToJavaWhileEarlyExit() {
		return """
			int argsNum = args.length();
			for (int i = 0; i < argsNum; i += 1)
				return;
			""";
	}

	public String continueInForLoopTranslatedToJavaFor() {
		return """
			int argsNum = args.length();
			for (int i = 0; i < argsNum; i++) {
				if (argsNum > 0) {
					continue;
				} else {
					System.out.println("");
				}
			}
			""";
	}

	public String continueInForLoopTranslatedToJavaWhile() {
		return """
			int argsNum = args.length();
			for (int i = 0; i < argsNum; i += 1) {
				if (argsNum > 0) {
					continue;
				} else {
					System.out.println("");
				}
			}
			""";
	}

	public String continueInForLoopTranslatedToJavaWhileNoExpression() {
		return """
			int argsNum = args.length();
			for (int i = 0; ; i += 1) {
				if (argsNum > 0) {
					continue;
				} else {
					System.out.println("");
				}
			}
			""";
	}

	public String continueInBothIfBranchesInForLoopTranslatedToJavaWhile() {
		return """
			int argsNum = args.length();
			for (int i = 0; i < argsNum; i += 1) {
				if (argsNum > 0) {
					continue;
				} else {
					continue;
				}
			}
			""";
	}

	public String continueSingleInForLoopTranslatedToJavaWhile() {
		return """
			int argsNum = args.length();
			for (int i = 0; i < argsNum; i += 1)
				continue;
			""";
	}

	public String continueInForLoopTranslatedToJavaWhileAndOtherStatementsAfterLoop() {
		return """
			int argsNum = args.length();
			for (int i = 0; i < argsNum; i += 1) {
				if (argsNum > 0) {
					continue;
				} else {
					System.out.println("");
				}
			}
			int j = 0;
			System.out.println(j);
			""";
	}

	public String continueInWhileLoop() {
		return """
			int argsNum = args.length();
			int i = 0;
			while (i < argsNum) {
				if (argsNum > 0) {
					continue;
				} else {
					System.out.println("");
				}
			}
			""";
	}

	public String continueInBothIfBranchesInWhileLoop() {
		return """
			int argsNum = args.length();
			int i = 0;
			while (i < argsNum) {
				if (argsNum > 0) {
					continue;
				} else {
					continue;
				}
			}
			""";
	}

	public String continueInDoWhileLoop() {
		return """
			int argsNum = args.length();
			int i = 0;
			do {
				if (argsNum > 0) {
					continue;
				} else {
					System.out.println("");
				}
			} while (i < argsNum);
			""";
	}

	public String continueInBothIfBranchesInDoWhileLoop() {
		return """
			int argsNum = args.length();
			int i = 0;
			do {
				if (argsNum > 0) {
					continue;
				} else {
					continue;
				}
			} while (i < argsNum);
			""";
	}

	public String breakInForLoopTranslatedToJavaFor() {
		return """
			int argsNum = args.length();
			for (int i = 0; i < argsNum; i++) {
				if (argsNum > 0) {
					break;
				} else {
					System.out.println("");
				}
			}
			""";
	}

	public String breakInForLoopTranslatedToJavaWhile() {
		return """
			int argsNum = args.length();
			for (int i = 0; i < argsNum; i += 1) {
				if (argsNum > 0) {
					break;
				} else {
					System.out.println("");
				}
			}
			""";
	}

	public String breakInBothIfBranchesInForLoopTranslatedToJavaWhile() {
		return """
			int argsNum = args.length();
			for (int i = 0; i < argsNum; i += 1) {
				if (argsNum > 0) {
					break;
				} else {
					break;
				}
			}
			""";
	}

	public String breakSingleInForLoopTranslatedToJavaWhile() {
		return """
			int argsNum = args.length();
			for (int i = 0; i < argsNum; i += 1)
				break;
			""";
	}

	public String breakInWhileLoop() {
		return """
			int argsNum = args.length();
			int i = 0;
			while (i < argsNum) {
				if (argsNum > 0) {
					break;
				} else {
					System.out.println("");
				}
			}
			""";
	}

	public String breakInBothIfBranchesInWhileLoop() {
		return """
			int argsNum = args.length();
			int i = 0;
			while (i < argsNum) {
				if (argsNum > 0) {
					break;
				} else {
					break;
				}
			}
			""";
	}

	public String breakInDoWhileLoop() {
		return """
			int argsNum = args.length();
			int i = 0;
			do {
				if (argsNum > 0) {
					break;
				} else {
					System.out.println("");
				}
			} while (i < argsNum);
			""";
	}

	public String breakInBothIfBranchesInDoWhileLoop() {
		return """
			int argsNum = args.length();
			int i = 0;
			do {
				if (argsNum > 0) {
					break;
				} else {
					break;
				}
			} while (i < argsNum);
			""";
	}

	public String emptySwitchStatement() {
		return """
			int argsNum = args.length();
			switch (argsNum) {
			\t
			}
			""";
	}

	public String switchStatementWithCaseAndDefault() {
		return """
			int argsNum = args.length();
			switch (argsNum) {
				case 0 : System.out.println("0");
				default: System.out.println("default");
			}
			""";
	}

	public String switchStatementWithCaseAndDefaultMultipleStatements() {
		return """
			int argsNum = args.length();
			int i;
			switch (argsNum) {
				case 0 : i = 0; System.out.println("0");
				default: i = -1; System.out.println("default");
			}
			""";
	}

	public String switchStatementWithBreak() {
		return """
			int argsNum = args.length();
			int i;
			switch (argsNum) {
				case 0 :\s
					i = 0;
					System.out.println("0");
					break;
				default:\s
					i = -1;\s
					System.out.println("default");
					break;
			}
			""";
	}

	/**
	 * This would work only for Java 1.7 so for the moment we'll not deal with that
	 */
	public String switchStatementWithStrings() {
		return """
			int argsNum = args.length();
			String arg = args[0];
			int i;
			switch (arg) {
				case "first" :\s
					i = 0;
					System.out.println("0");
					break;
				default:\s
					i = -1;\s
					System.out.println("default");
					break;
			}
			""";
	}

	public String switchStatementWithChars() {
		return """
			int argsNum = args.length();
			String firstArg = args[0];
			char arg = firstArg.toCharArray()[0];
			// char arg = args[0].toCharArray()[0];
			int i;
			switch (arg) {
				case 'f' :\s
					i = 0;
					System.out.println("0");
					break;
				default:\s
					i = -1;\s
					System.out.println("default");
					break;
			}
			""";
	}

	public String switchStatementWithBytes() {
		return """
			byte b = 0;;
			switch (b) {
				case 10:
					System.out.println("10");
				case 'f' :\s
					System.out.println("f");
					break;
				default:\s
					System.out.println("default");
					break;
			}
			""";
	}

	public String switchStatementReturnType() {
		return """
			int move(int p) {
				switch (p) {
					case 0: return 2;
					case 1: return 1;
					case 2: return 1;
					case 3: return 2;
					case 4: return 1;
					default: return -1;
				}
			}
			""";
	}

	public String varNameSameAsMethodName() {
		return """
			int numOfDigits(int num) {
			  int numOfDigits = 1;
			  while (num/10>0) {
			    numOfDigits = numOfDigits+1;
			    num = num/10;
			  }
			  return numOfDigits;
			}

			System.out.println("numOfDigits(3456): " +numOfDigits(3456));\s
			""";
	}

	public String numberLiterals() {
		return """
			byte b = 100;
			short s = 1000;
			char c = 1000;
			""";
	}

	public String charLiterals() {
		return """
			byte b = 'c';
			short s = 'c';
			char c = 'c';
			int i = 'c';
			long l = 'c';
			double d = 'c';
			float f = 'c';
			""";
	}

	public String bubbleSort() {
		return """
			void bubbleSort(int[] array) {
			    boolean swapped = true;
			    int j = 0;
			    int tmp;
			    while (swapped) {
			        swapped = false;
			        j = j + 1;
			        for (int i = 0; i < array.length - j; i++) {
			            if (array[i] > array[i + 1]) {
			                tmp = array[i];
			                array[i] = array[i + 1];
			                array[i + 1] = tmp;
			                swapped = true;
			            }
			        }
			    }
			}
			""";
	}

	public String sudoku() {
		return """
			/**
			 * Example Sudoku of the book
			 */
			int[] nextCell( int[] c,int[][] s ) {
			  for (int j = c[1] + 1; j < s.length; j++) {
			    if (s[c[0]][j] == 0) {
			      return new int[] { c[0], j };
			    }
			  }
			  for (int i = c[0] + 1; i < s.length; i++) {
			    for (int j = 0; j < s.length; j++) {
			      if (s[i][j] == 0) {
			        return new int[] { i, j };
			      }
			    }
			  }
			  return new int[] { -1, -1 };
			}
			boolean feasible(int d, int[] c, int n, int[][] s) {
			  for (int i = 0; i < n * n; i++) {
			    if (s[c[0]][i] == d) {
			      return false;
			    }
			  }
			  for (int i = 0; i < n * n; i++) {
			    if (s[i][c[1]] == d) {
			      return false;
			    }
			  }
			  int fr = (c[0] / n) * n;
			  int fc = (c[1] / n) * n;
			  for (int i = fr; i < fr + n; i++) {
			    for (int j = fc; j < fc + n; j++) {
			      if (s[i][j] == d) {
			        return false;
			      }
			    }
			  }
			  return true;
			}
			boolean[] feasibleDigits(int[] c, int n, int[][] s) {
			  boolean[] r = new boolean[n * n];
			  for (int d = 1; d <= n * n; d++) {
			    r[d - 1] = feasible(d, c, n, s);
			  }
			  return r;
			}
			boolean solvable(int[] c, int n, int[][] s) {
			  boolean[] a = feasibleDigits(c, n, s);
			  for (int d = 1; d <= n*n; d++) {
			    if (a[d-1]) {
			      s[c[0]][c[1]] = d;
			      int[] nc = nextCell(c, s);
			      if (nc[0] >= 0 && !solvable(nc, n, s)) {
			        s[c[0]][c[1]] = 0;
			      } else {
			        return true;
			      }
			    }
			  }
			  return false;
			}
			void printBoard(int[][] s) {
			  for (int i = 0; i < s.length; i++) {
			    for (int j = 0; j < s.length; j++) {
			      System.out.print(s[i][j] + " ");
			    }
			   System.out.println();
			  }
			}

			void testMe() {
			  int[][] s = { { 4, 0, 0, 0 }, { 0, 0, 0, 3 },\s
			    { 0, 1, 3, 0 },{ 0, 0, 0, 2 } };
			  int n = 2;
			  printBoard( s );
			  int[] p = nextCell(new int[] { 0, -1 }, s);
			  System.out.println(solvable(p, n, s));
			  printBoard( s );
			""";
	}
}
