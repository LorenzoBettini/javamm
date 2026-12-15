package javamm.tests;

import static org.junit.Assert.assertEquals;

import java.util.stream.Collectors;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.common.types.TypesPackage;
import org.eclipse.xtext.diagnostics.Diagnostic;
import org.eclipse.xtext.diagnostics.Severity;
import org.eclipse.xtext.testing.InjectWith;
import org.eclipse.xtext.testing.XtextRunner;
import org.eclipse.xtext.validation.Issue;
import org.eclipse.xtext.xbase.XbasePackage;
import org.eclipse.xtext.xbase.validation.IssueCodes;
import org.eclipse.xtext.xtype.XtypePackage;
import org.junit.Test;
import org.junit.runner.RunWith;

import javamm.javamm.JavammPackage;
import javamm.validation.JavammValidator;
import jbase.jbase.JbasePackage;
import jbase.validation.JbaseIssueCodes;

@RunWith(XtextRunner.class)
@InjectWith(JavammInjectorProvider.class)
public class JavammValidatorTest extends JavammAbstractTest {
	private JbasePackage jbasePack = JbasePackage.eINSTANCE;

	private JavammPackage javammPack = JavammPackage.eINSTANCE;

	@Test
	public void testArrayIndexNotIntegerLeft() throws Exception {
		assertTypeMismatch(parseHelper.parse("""
			args[true] = 0;
			"""),
			XbasePackage.eINSTANCE.getXBooleanLiteral(),
			"int",
			"boolean");
	}

	@Test
	public void testArrayIndexNotIntegerRight() throws Exception {
		assertTypeMismatch(parseHelper.parse("""
			String s = args[true];
			"""),
			XbasePackage.eINSTANCE.getXBooleanLiteral(),
			"int",
			"boolean");
	}

	@Test
	public void testArrayIndexNotIntegerInArrayConstructorCall() throws Exception {
		assertTypeMismatch(parseHelper.parse("""
			int[] i = new int[true];
			"""),
			XbasePackage.eINSTANCE.getXBooleanLiteral(),
			"int",
			"boolean");
	}

	@Test
	public void testArrayIndexNotIntegerInMemberFeatureCall() throws Exception {
		assertTypeMismatch(parseHelper.parse("""
			int[][] a;
			int l = a[true].length;
			"""),
			XbasePackage.eINSTANCE.getXBooleanLiteral(),
			"int",
			"boolean");
	}

	@Test
	public void testTypeMismatchInArrayDimensionExpression() throws Exception {
		var program = parseHelper.parse("""
			int[] i = new int[] { 1, true, 2};
			int[][] j = new int[][] {{ 1, 2}, { 1, "foo", 2}};
			int[][] j = new int[][] { 1 };
			""");
		assertTypeMismatch(program,
			XbasePackage.eINSTANCE.getXBooleanLiteral(),
			"int",
			"boolean");
		assertTypeMismatch(program,
			XbasePackage.eINSTANCE.getXStringLiteral(),
			"int",
			"String");
		assertTypeMismatch(program,
			XbasePackage.eINSTANCE.getXNumberLiteral(),
			"int[]",
			"int");
	}

	@Test
	public void testArrayConstructorSpecifiesNeitherDimensionExpressionNorInitializer() throws Exception {
		validationTestHelper.assertError(parseHelper.parse("""
			int[] a = new int[];
			"""),
			jbasePack.getXJArrayConstructorCall(),
			JbaseIssueCodes.ARRAY_CONSTRUCTOR_EITHER_DIMENSION_EXPRESSION_OR_INITIALIZER,
			"Constructor must provide either dimension expressions or an array initializer");
	}

	@Test
	public void testArrayConstructorSpecifiesBothDimensionExpressionAndInitializer() throws Exception {
		validationTestHelper.assertError(parseHelper.parse("""
			int[] j = new int[1] {};
			"""),
			jbasePack.getXJArrayConstructorCall(),
			JbaseIssueCodes.ARRAY_CONSTRUCTOR_BOTH_DIMENSION_EXPRESSION_AND_INITIALIZER,
			"Cannot define dimension expressions when an array initializer is provided");
	}

	@Test
	public void testArrayConstructorSpecifiesDimensionExpressionAfterEmptyDimension() throws Exception {
		validationTestHelper.assertError(parseHelper.parse("""
			int[][] j = new int[][0];
			"""),
			XbasePackage.eINSTANCE.getXNumberLiteral(),
			JbaseIssueCodes.ARRAY_CONSTRUCTOR_DIMENSION_EXPRESSION_AFTER_EMPTY_DIMENSION,
			"Cannot specify an array dimension after an empty dimension");
	}

	@Test
	public void testArrayConstructorSpecifiesDimensionExpressionAfterEmptyDimension2() throws Exception {
		validationTestHelper.assertError(parseHelper.parse("""
			int[][][] j = new int[0][][1];
			"""),
			XbasePackage.eINSTANCE.getXNumberLiteral(),
			JbaseIssueCodes.ARRAY_CONSTRUCTOR_DIMENSION_EXPRESSION_AFTER_EMPTY_DIMENSION,
			"Cannot specify an array dimension after an empty dimension");
	}

	@Test
	public void testNotArrayTypeLeft() throws Exception {
		validationTestHelper.assertError(parseHelper.parse("""
			int i;
			i[0] = 0;
			"""),
			jbasePack.getXJAssignment(),
			JbaseIssueCodes.NOT_ARRAY_TYPE,
			"The type of the expression must be an array type but it resolved to int");
	}

	@Test
	public void testNotArrayTypeRight() throws Exception {
		validationTestHelper.assertError(parseHelper.parse("""
			int i;
			i = i[0];
			"""),
			jbasePack.getXJArrayAccessExpression(),
			JbaseIssueCodes.NOT_ARRAY_TYPE,
			"The type of the expression must be an array type but it resolved to int");
	}

	@Test
	public void testNotMultiArrayTypeRight() throws Exception {
		validationTestHelper.assertError(parseHelper.parse("""
			int[] i;
			i = i[0][1];
			"""),
			jbasePack.getXJArrayAccessExpression(),
			JbaseIssueCodes.NOT_ARRAY_TYPE,
			"The type of the expression must be an array type but it resolved to int");
	}

	@Test
	public void testNotMultiArrayTypeLeft() throws Exception {
		validationTestHelper.assertError(parseHelper.parse("""
			int[] i;
			i[0][1] = 1;
			"""),
			jbasePack.getXJAssignment(),
			JbaseIssueCodes.NOT_ARRAY_TYPE,
			"The type of the expression must be an array type but it resolved to int");
	}

	@Test
	public void testWrongMultiArrayConstructor() throws Exception {
		assertTypeMismatch(parseHelper.parse("""
			int[] i = new int[0][1];
			"""),
			jbasePack.getXJArrayConstructorCall(),
			"int[]", "int[][]");
	}

	@Test
	public void testWrongElementInArrayLiteral() throws Exception {
		assertTypeMismatch(parseHelper.parse("""
			int[] i = {0, true};
			"""),
			XbasePackage.eINSTANCE.getXBooleanLiteral(),
			"int",
			"boolean");
	}

	@Test
	public void testStringLiteralAsStatement() throws Exception {
		assertNoSideEffectError(parseHelper.parse("""
			"test";
			"""), XbasePackage.eINSTANCE.getXStringLiteral());
	}

	@Test
	public void testBooleanExpressionAsStatement() throws Exception {
		var program = parseHelper.parse("""
			"test" != "a";
			""");
		assertNoSideEffectError(program, XbasePackage.eINSTANCE.getXBinaryOperation());
		assertErrorsAsStrings(program, "This expression is not allowed in this context, since it doesn't cause any side effects.");
	}

	@Test
	public void testDeadCodeAfterReturn() throws Exception {
		assertUnreachableExpression(parseHelper.parse("""
			void m() {
				return;
				System.out.println("");
			}
			"""), jbasePack.getXJSemicolonStatement());
	}

	@Test
	public void testDeadCodeInForLoopTranslatedToJavaWhileEarlyExit() throws Exception {
		assertUnreachableExpression(parseHelper.parse(javammInputs.forLoopTranslatedToJavaWhileEarlyExit()), XbasePackage.eINSTANCE.getXBinaryOperation());
	}

	@Test
	public void testNoDeadCodeWithAdditionalSemicolons() throws Exception {
		parseAndAssertNoErrors(javammInputs.additionalSemicolons());
	}

	@Test
	public void testDeadCodeAfterReturnWithAdditionalSemicolons() throws Exception {
		assertUnreachableExpression(parseHelper.parse("""
			void m() {
				return;;
			}
			"""), jbasePack.getXJSemicolonStatement());
	}

	@Test
	public void testNoDeadCodeWithBreakInAWhileWithConditionAlwaysTrue() throws Exception {
		parseAndAssertNoErrors("""
			int d = 1;
			while (1 == 1) {
				d++;
				if (d == 3)
					break;
			}
			d = 0;
			""");
	}

	@Test
	public void testDeadCodeWithContinueInAWhileWithConditionAlwaysTrue() throws Exception {
		assertUnreachableExpression(parseHelper.parse("""
			int d = 1;
			while (1 == 1) {
				d++;
				if (d == 3)
					continue;
			}
			d = 0;
			"""), jbasePack.getXJSemicolonStatement());
	}

	@Test
	public void testDeadCodeWithoutInAWhileWithConditionAlwaysTrue() throws Exception {
		assertUnreachableExpression(parseHelper.parse("""
			int d = 1;
			while (1 == 1) {
				d++;
			}
			d = 0;
			"""), jbasePack.getXJSemicolonStatement());
	}

	@Test
	public void testNoDeadCodeWithBreakInADoWhileWithConditionAlwaysTrue() throws Exception {
		parseAndAssertNoErrors("""
			int d = 1;
			do {
				d++;
				if (d == 3)
					break;
			} while (1 == 1);
			d = 0;
			""");
	}

	@Test
	public void testNoDeadCodeWithBreakInSingleIfBranchInADoWhileWithConditionAlwaysTrue() throws Exception {
		parseAndAssertNoErrors("""
			int d = 1;
			do {
				d++;
				if (d == 3)
					break;
				else
					d = 1;
			} while (1 == 1);
			d = 0;
			""");
	}

	@Test
	public void testDeadCodeWithContinueInADoWhileWithConditionAlwaysTrue() throws Exception {
		assertUnreachableExpression(parseHelper.parse("""
			int d = 1;
			do {
				d++;
				if (d == 3)
					continue;
			} while (1 == 1);
			d = 0;
			"""), jbasePack.getXJSemicolonStatement());
	}

	@Test
	public void testNoDeadCodeWithBreakInABasicForLoopWithConditionAlwaysTrue() throws Exception {
		parseAndAssertNoErrors("""
			int d = 1;
			for (;;) {
				d++;
				if (d == 3)
					break;
			}
			d = 0;
			""");
	}

	@Test
	public void testDeadCodeWithContinueInABasicForLoopWithConditionAlwaysTrue() throws Exception {
		assertUnreachableExpression(parseHelper.parse("""
			int d = 1;
			for (;;) {
				d++;
				if (d == 3)
					continue;
			}
			d = 0;
			"""), jbasePack.getXJSemicolonStatement());
	}

	@Test
	public void testInvalidFunctionalType() throws Exception {
		validationTestHelper.assertError(parseHelper.parse("""
			()=>int f = null;
			"""),
			jbasePack.getXJSemicolonStatement(),
			Diagnostic.SYNTAX_DIAGNOSTIC,
			"no viable alternative at input ')'");
	}

	@Test
	public void testNoPrintlnExtensionMethod() throws Exception {
		assertErrorsAsStrings(parseHelper.parse("""
			println("Hello");
			"""), """
				The method println(String) is undefined
				""");
	}

	@Test
	public void testNoAddToCollectionExtensionMethod() throws Exception {
		assertTypeMismatch(parseHelper.parse("""
			java.util.List<String> strings = new java.util.LinkedList<String>();
			strings += "a";
			"""),
			XbasePackage.eINSTANCE.getXBinaryOperation(),
			"List<String>",
			"String");
	}

	@Test
	public void testValidExplicitAddToCollection() throws Exception {
		validationTestHelper.assertNoErrors(parseHelper.parse("""
			java.util.List<String> strings = new java.util.LinkedList<String>();
			strings.add("a");
			"""));
	}

	@Test
	public void testInvalidContinue() throws Exception {
		assertInvalidContinueStatement(parseHelper.parse("""
			void m() {
				if (true)
					continue;
			}
			"""));
	}

	@Test
	public void testInvalidContinue2() throws Exception {
		assertInvalidContinueStatement(parseHelper.parse("""
			if (true)
				continue;
			"""));
	}

	@Test
	public void testInvalidBreak() throws Exception {
		assertInvalidBreakStatement(parseHelper.parse("""
			void m() {
				if (true)
					break;
			}
			"""));
	}

	@Test
	public void testInvalidBreak2() throws Exception {
		assertInvalidBreakStatement(parseHelper.parse("""
			if (true)
				break;
			"""));
	}

	@Test
	public void testInvalidCharAssignment() throws Exception {
		assertTypeMismatch(parseHelper.parse("""
			char c = "c";
			"""),
			XbasePackage.eINSTANCE.getXStringLiteral(),
			"char", "String");
	}

	@Test
	public void testInvalidStringAssignment() throws Exception {
		assertTypeMismatch(parseHelper.parse("""
			String s = 's';
			"""),
			jbasePack.getXJCharLiteral(),
			"String", "char");
	}

	@Test
	public void testInvalidCharLiteralAssignmentToBoolean() throws Exception {
		// https://bugs.eclipse.org/bugs/show_bug.cgi?id=457779
		assertTypeMismatch(parseHelper.parse("""
			boolean b = 's';
			"""),
			jbasePack.getXJCharLiteral(),
			"boolean", "char");
	}

	@Test
	public void testBooleanLiteralAssignableToBoolean() throws Exception {
		parseAndAssertNoErrors("""
			boolean b = true;
			""");
	}

	@Test
	public void testInvalidSwitchExpression() throws Exception {
		validationTestHelper.assertError(parseHelper.parse("""
			switch (return 0) {
				default:\s
					System.out.println("default");
					break;
			}
			"""),
			XbasePackage.eINSTANCE.getXSwitchExpression(),
			Diagnostic.SYNTAX_DIAGNOSTIC,
			"no viable alternative at input 'return'");
	}

	@Test
	public void testInvalidSwitchCaseType() throws Exception {
		assertTypeMismatch(parseHelper.parse("""
			String firstArg = args[0];
			char arg = firstArg.toCharArray()[0];
			switch (arg) {
				case "f" :\s
					System.out.println("0");
					break;
				default:\s
					System.out.println("default");
					break;
			}
			"""),
			XbasePackage.eINSTANCE.getXStringLiteral(),
			"char", "String");
	}

	@Test
	public void testInvalidSwitchReturnType() throws Exception {
		assertTypeMismatch(parseHelper.parse("""
			int move(int p) {
				switch (p) {
					case 0: return "2";
					default: return -1;
				}
			}
			"""),
			XbasePackage.eINSTANCE.getXStringLiteral(),
			"int", "String");
	}

	@Test
	public void testInvalidSwitchReturnType2() throws Exception {
		assertTypeMismatch(parseHelper.parse("""
			int move(int p) {
				switch (p) {
					case 0: System.out.println("0"); break;
					default: return -1;
				}
			}
			"""),
			jbasePack.getXJBreakStatement(),
			"int", "void");
	}

	@Test
	public void testInvalidSwitchWithoutDefault() throws Exception {
		assertErrorsAsStrings(parseHelper.parse("""
			int move(int p) {
				switch (p) {
					case 0: return 1;
				}
			}
			"""), """
				Missing default branch in the presence of expected type int
				Missing return\
				""");
	}

	@Test
	public void testValidSwitchReturnTypeWithFallback() throws Exception {
		validationTestHelper.assertNoErrors(parseHelper.parse("""
			int move(int p) {
				switch (p) {
					case 0: System.out.println("0"); // the default is executed
					default: return -1;
				}
			}
			"""));
	}

	//	}
	//	@Test def void testWarningSwitchMissingDefaultBranchForPrimitiveType() {
	//		'''
	//		void move(int p) {
	//			switch (p) {
	//				case 0: System.out.println("0");
	//			}
	//		}
	//		'''.parse.assertIssuesAsStrings("Missing default branch for switch expression with primitive type")
	//	}

	@Test
	public void testMissingSemicolonInAssignment() throws Exception {
		assertMissingSemicolon(parseHelper.parse("""
			int i = 0;
			i = 1
			"""), XbasePackage.eINSTANCE.getXAssignment());
	}

	@Test
	public void testMissingSemicolonInVariableDeclaration() throws Exception {
		assertMissingSemicolon(parseHelper.parse("""
			int i = 0
			"""), XbasePackage.eINSTANCE.getXVariableDeclaration());
	}

	@Test
	public void testMissingSemicolonInContinue() throws Exception {
		assertMissingSemicolon(parseHelper.parse("""
			continue
			"""), jbasePack.getXJContinueStatement());
	}

	@Test
	public void testMissingSemicolonInBreak() throws Exception {
		assertMissingSemicolon(parseHelper.parse("""
			break
			"""), jbasePack.getXJBreakStatement());
	}

	@Test
	public void testMissingSemicolonInReturn() throws Exception {
		assertMissingSemicolon(parseHelper.parse("""
			void m() {
				return
			}
			"""), XbasePackage.eINSTANCE.getXReturnExpression());
	}

	@Test
	public void testMissingSemicolonInDoWhile() throws Exception {
		assertMissingSemicolon(parseHelper.parse("""
			do {
			\t
			} while (true)
			"""), XbasePackage.eINSTANCE.getXDoWhileExpression());
	}

	@Test
	public void testMissingSemicolonInFeatureCall() throws Exception {
		assertMissingSemicolon(parseHelper.parse("""
			i
			"""), XbasePackage.eINSTANCE.getXFeatureCall());
	}

	@Test
	public void testMissingSemicolonInFeatureCall2() throws Exception {
		assertMissingSemicolon(parseHelper.parse("""
			i()
			"""), XbasePackage.eINSTANCE.getXFeatureCall());
	}

	@Test
	public void testMissingSemicolonInMemberFeatureCall() throws Exception {
		assertMissingSemicolon(parseHelper.parse("""
			System.out.println()
			"""), XbasePackage.eINSTANCE.getXMemberFeatureCall());
	}

	@Test
	public void testMissingSemicolonInImport() throws Exception {
		assertMissingSemicolon(parseHelper.parse("""
			import java.util.List
			"""), XtypePackage.eINSTANCE.getXImportDeclaration());
	}

	@Test
	public void testTwoSemicolonsInImportIsOk() throws Exception {
		parseAndAssertNoErrors("""
			import java.util.List;;
			""");
	}

	@Test
	public void testMissingParenthesesForMemberCall() throws Exception {
		assertMissingParentheses(parseHelper.parse("""
			System.out.println;
			"""), XbasePackage.eINSTANCE.getXMemberFeatureCall());
	}

	@Test
	public void testMissingParenthesesForMemberCall2() throws Exception {
		assertMissingParentheses(parseHelper.parse("""
			System.out.println
			"""), XbasePackage.eINSTANCE.getXMemberFeatureCall());
	}

	@Test
	public void testMissingParenthesesForMethodCall() throws Exception {
		assertMissingParentheses(parseHelper.parse("""
			void m() {}
			m;
			"""), XbasePackage.eINSTANCE.getXFeatureCall());
	}

	@Test
	public void testMissingParenthesesForMethodCall2() throws Exception {
		assertMissingParentheses(parseHelper.parse("""
			void m() {}
			m
			"""), XbasePackage.eINSTANCE.getXFeatureCall());
	}

	@Test
	public void testMissingParenthesesForArrayLengthOK() throws Exception {
		parseAndAssertNoErrors("""
			int i = args.length;
			""");
	}

	@Test
	public void testInvalidXbaseOperator() throws Exception {
		validationTestHelper.assertError(parseHelper.parse("""
			int i;
			System.out.println(i === 0);
			"""),
			XbasePackage.eINSTANCE.getXBinaryOperation(),
			Diagnostic.SYNTAX_DIAGNOSTIC,
			"no viable alternative at input '='");
	}

	@Test
	public void testDuplicateMethods() throws Exception {
		String input = """
			void m() {}
			void n() {}
			int m() { return 0; }
			""";
		var program = parseHelper.parse(input);
		validationTestHelper.assertError(program,
			javammPack.getJavammMethod(),
			IssueCodes.DUPLICATE_METHOD,
			input.indexOf("m"), 1,
			"Duplicate method m()");
		validationTestHelper.assertError(program,
			javammPack.getJavammMethod(),
			IssueCodes.DUPLICATE_METHOD,
			input.lastIndexOf("m"), 1,
			"Duplicate method m()");
		assertEquals(2, validationTestHelper.validate(program).stream()
			.filter(issue -> issue.getSeverity() == Severity.ERROR).count());
	}

	@Test
	public void testDuplicateMethodsWithMain() throws Exception {
		String input = """
			void main(String[] a) {}
			""";
		var program = parseHelper.parse(input);
		validationTestHelper.assertError(program,
			javammPack.getJavammMethod(),
			JavammValidator.DUPLICATE_METHOD,
			input.indexOf("main"), 4,
			"main(java.lang.String[]) is a reserved method");
	}

	@Test
	public void testDuplicateMethodsWithMainWithReturnType() throws Exception {
		String input = """
			int main(String[] a) {}
			""";
		var program = parseHelper.parse(input);
		validationTestHelper.assertError(program,
			javammPack.getJavammMethod(),
			JavammValidator.DUPLICATE_METHOD,
			input.indexOf("main"), 4,
			"main(java.lang.String[]) is a reserved method");
	}

	@Test
	public void testDuplicateMethodsWithMainVarArgs() throws Exception {
		String input = """
			void main(String... a) {}
			""";
		var program = parseHelper.parse(input);
		validationTestHelper.assertError(program,
			javammPack.getJavammMethod(),
			JavammValidator.DUPLICATE_METHOD,
			input.indexOf("main"), 4,
			"main(java.lang.String[]) is a reserved method");
	}

	@Test
	public void testDuplicateMethodsWithTheSameErasedSignature() throws Exception {
		String input = """
			void m(java.util.List<String> l) {}
			void n() {}
			int m(java.util.List<Integer> l2) { return 0; }
			""";
		var program = parseHelper.parse(input);
		validationTestHelper.assertError(program,
			javammPack.getJavammMethod(),
			IssueCodes.DUPLICATE_METHOD,
			input.indexOf("m"), 1,
			"has the same erasure m(java.util.List)");
		validationTestHelper.assertError(program,
			javammPack.getJavammMethod(),
			IssueCodes.DUPLICATE_METHOD,
			input.lastIndexOf("m"), 1,
			"has the same erasure m(java.util.List)");
		assertEquals(2, validationTestHelper.validate(program).stream()
			.filter(issue -> issue.getSeverity() == Severity.ERROR).count());
	}

	@Test
	public void testValidOverloadedMethods() throws Exception {
		String input = """
			void m() {}
			void n() {}
			int m(int i) { return 0; }
			""";
		parseAndAssertNoErrors(input);
	}

	@Test
	public void testDuplicateParameters() throws Exception {
		var input = "void m(int i, boolean b, String i) {}";
		var program = parseHelper.parse(input);
		validationTestHelper.assertError(program, javammPack.getJavammMethod(), IssueCodes.DUPLICATE_PARAMETER_NAME,
			input.indexOf("int i"), "int i".length(), "Duplicate parameter i");
		validationTestHelper.assertError(program, javammPack.getJavammMethod(), IssueCodes.DUPLICATE_PARAMETER_NAME,
			input.indexOf("String i"), "String i".length(), "Duplicate parameter i");
	}

	@Test
	public void testVoidParameter() throws Exception {
		var program = parseHelper.parse("void m(void p) {}");
		validationTestHelper.assertError(program, TypesPackage.Literals.JVM_PARAMETERIZED_TYPE_REFERENCE,
			IssueCodes.INVALID_USE_OF_TYPE, "void is an invalid type for the parameter p of the method m");
	}

	@Test
	public void testWrongVariableDeclarationInSeveralDeclarations() throws Exception {
		assertErrorsAsStrings(parseHelper.parse("""
			int i = 0, j = "a", k = true;
			"""), """
				Type mismatch: cannot convert from String to int
				Type mismatch: cannot convert from boolean to int\
				""");
	}

	@Test
	public void testValidAccessToVariable() throws Exception {
		validationTestHelper.assertNoIssues(parseHelper.parse("""
			int i = 0;

			System.out.println(i);
			"""));
	}

	@Test
	public void testVariableDeclarationsNoUnusedWarningsWhenUsed() throws Exception {
		validationTestHelper.assertNoIssues(parseHelper.parse("""
			int i = 0, j = 0, k = 0;

			System.out.println(i);
			System.out.println(j);
			System.out.println(k);
			"""));
	}

	@Test
	public void testUnusedSeveralVariableDeclarations() throws Exception {
		assertIssuesAsStrings(parseHelper.parse("""
			int i = 0, j = 0, k = 0;
			System.out.println(j);
			"""), """
				The value of the local variable i is not used
				The value of the local variable k is not used
				""");
	}

	@Test
	public void testLocalVariabilesAreUnusedWhenOnlyLeftOperandOfAnAssignmentOperator() throws Exception {
		// local variables are used when they are not used as the left operand of an assignment operator.
		assertIssuesAsStrings(parseHelper.parse("""
			{
				int i = 0;
				i = 1;
			}
			"""), """
				The value of the local variable i is not used
				""");
	}

	@Test
	public void testArrayIsUnusedWhenOnlyLeftOperandOfAnAssignmentOperator() throws Exception {
		assertIssuesAsStrings(parseHelper.parse("""
			{
				int[] i;
				i = new int[] { 0 };
			}
			"""), """
				The value of the local variable i is not used
				""");
	}

	@Test
	public void testArrayUsedWhenAssigningToItsElements() throws Exception {
		parseAndAssertNoIssues("""
			{
				int[] i = { 0 };
				i[0] = 1;
			}
			""");
	}

	@Test
	public void testPostfixOnWrongExpression() throws Exception {
		assertIssuesAsStrings(parseHelper.parse("""
			"a"++;
			"""), """
				++ cannot be resolved.
				""");
	}

	@Test
	public void testWrongPostfixOnMethodCall() throws Exception {
		assertErrorsAsStrings(parseHelper.parse("""
			int m() { return 0; }

			int i = m()++;
			"""), """
				The left-hand side of an assignment must be a variable
				""");
	}

	@Test
	public void testPostfixOnArrayAccess() throws Exception {
		parseAndAssertNoIssues("""

			int i = 0;
			int[] a = {1,2,3,4};
			a[i]++;
			""");
	}

	@Test
	public void testPrefixOnWrongExpression() throws Exception {
		assertIssuesAsStrings(parseHelper.parse("""
			++"a";
			"""), """
				++ cannot be resolved.
				""");
	}

	@Test
	public void testWrongPrefixOnMethodCall() throws Exception {
		assertErrorsAsStrings(parseHelper.parse("""
			int m() { return 0; }

			int i = ++m();
			"""), """
				The left-hand side of an assignment must be a variable
				""");
	}

	@Test
	public void testArrayAccessOnMemberFeatureCallNotAnArray() throws Exception {
		assertErrorsAsStrings(parseHelper.parse("""
			int a;
			int l = a[0].length;
			"""), """
				The method or field length is undefined for the type int
				The type of the expression must be an array type but it resolved to int
				""");
	}

	@Test
	public void testArrayAccessOnMemberFeatureCallAndClone() throws Exception {
		parseAndAssertNoErrors("""
			// clone has a generic type, so the result is inferred
			int[] a = null;
			int[] cl1 = a.clone(); // OK
			""");
	}

	@Test
	public void testArrayAccessOnMemberFeatureCallAndClone2() throws Exception {
		assertErrorsAsStrings(parseHelper.parse("""
			// clone has a generic type, so the result is inferred
			int[] a;
			int cl1 = a[0].clone(); // inferred as Object
			"""), """
				The method clone() is not visible
				Type mismatch: cannot convert from Object to int
				""");
	}

	@Test
	public void testArrayAccessOnMemberFeatureCallAndClone3() throws Exception {
		assertErrorsAsStrings(parseHelper.parse("""
			// clone has a generic type, so the result is inferred
			String[] a;
			String cl1 = a[0].clone();
			"""), """
				The method clone() is not visible
				Type mismatch: cannot convert from Object to String
				""");
	}

	@Test
	public void testArrayAccessOnMemberFeatureCallAndClone4() throws Exception {
		parseAndAssertNoErrors("""
			// clone has a generic type, so the result is inferred
			String[][] a = null;
			String[] cl1 = a[0].clone();
			""");
	}

	@Test
	public void testIntegerCannotBeAssignedToByte() throws Exception {
		assertNumberLiteralTypeMismatch(parseHelper.parse("byte b = 1000;"), "byte", "int");
	}

	@Test
	public void testIntegerCannotBeAssignedToChar() throws Exception {
		assertNumberLiteralTypeMismatch(parseHelper.parse("char c = 100000;"), "char", "int");
	}

	@Test
	public void testIntegerCannotBeAssignedToChar2() throws Exception {
		assertTypeMismatch(parseHelper.parse("char c = -10000;"), XbasePackage.eINSTANCE.getXUnaryOperation(), "char", "int");
	}

	@Test
	public void testMaxValueChar() throws Exception {
		parseAndAssertNoErrors("char c = 65535;");
	}

	@Test
	public void testIntegerCannotBeAssignedToShort() throws Exception {
		assertNumberLiteralTypeMismatch(parseHelper.parse("short s = 100000;"), "short", "int");
	}

	@Test
	public void testNegativeCanBeAssignedToShort() throws Exception {
		// https://github.com/LorenzoBettini/javamm/issues/53
		parseAndAssertNoErrors("short s = -10000;");
	}

	@Test
	public void testDoubleNegativeCanBeAssignedToShort() throws Exception {
		// https://github.com/LorenzoBettini/javamm/issues/53
		parseAndAssertNoErrors("short s = -(-10000);");
	}

	@Test
	public void testNegativePositiveCanBeAssignedToShort() throws Exception {
		// https://github.com/LorenzoBettini/javamm/issues/53
		parseAndAssertNoErrors("short s = -(+10000);");
	}

	@Test
	public void testPositiveCanBeAssignedToChar() throws Exception {
		// https://github.com/LorenzoBettini/javamm/issues/53
		parseAndAssertNoErrors("char c = +10;");
	}

	@Test
	public void testTypeMismatchAfterCast() throws Exception {
		assertTypeMismatch(parseHelper.parse("""
			char c = 'c';
			String r2 = (char) (int) c;
			"""),
			XbasePackage.eINSTANCE.getXCastedExpression(),
			"String", "char");
	}

	@Test
	public void testInvalidCast() throws Exception {
		assertErrorsAsStrings(parseHelper.parse("""
			System.out.println((String) 0);
			"""), "Cannot cast from int or Integer to String");
	}

	@Test
	public void testWarningUnnecessaryCast() throws Exception {
		assertIssuesAsStrings(parseHelper.parse("""
			System.out.println((int) 0);
			"""), "Unnecessary cast from int to int");
	}

	@Test
	public void testTypeMismatchInConditionalExpression() throws Exception {
		assertTypeMismatch(parseHelper.parse("""
			int i = 0;
			int l = i > 0 ? true : 10;
			"""),
			XbasePackage.eINSTANCE.getXBooleanLiteral(),
			"int",
			"boolean");
	}

	@Test
	public void testTypeMismatchInConditionalExpression2() throws Exception {
		assertTypeMismatch(parseHelper.parse("""
			int i = 0;
			int l = i > 0 ? 10 : true;
			"""),
			XbasePackage.eINSTANCE.getXBooleanLiteral(),
			"int",
			"boolean");
	}

	@Test
	public void testTypeMismatchInConditionalExpression3() throws Exception {
		assertTypeMismatch(parseHelper.parse("""
			int i = 0;
			int l = 10 ? 20 : 30;
			"""),
			XbasePackage.eINSTANCE.getXNumberLiteral(),
			"boolean",
			"int");
	}

	@Test
	public void testUseOfThis() throws Exception {
		assertIssuesAsStrings(parseHelper.parse("""
			System.out.println(this);
			"""), "Java-- does not support 'this'");
	}

	@Test
	public void testUseOfSuper() throws Exception {
		assertIssuesAsStrings(parseHelper.parse("""
			System.out.println(super);
			"""), "Java-- does not support 'super'");
	}

	@Test
	public void testTypeMismatchWithGenerics() throws Exception {
		assertIssuesAsStrings(parseHelper.parse("""
			java.util.Vector<String> v = new java.util.Vector<Object>();
			System.out.println(v);
			"""), "Type mismatch: cannot convert from Vector<Object> to Vector<String>");
	}

	@Test
	public void testTypeErrorWithWildcardExtends() throws Exception {
		assertIssuesAsStrings(parseHelper.parse("""
			java.util.Vector<? extends String> v = new java.util.Vector<String>();
			v.add("s");
			"""), "Type mismatch: type String is not applicable at this location");
	}

	@Test
	public void testTypeErrorWithWildcardSuper() throws Exception {
		assertIssuesAsStrings(parseHelper.parse("""
			java.util.Vector<? super String> v = new java.util.Vector<String>();
			String s = v.get(0);
			System.out.println(s);
			"""), "Type mismatch: cannot convert from Object to String");
	}

	@Test
	public void testFinalVariableCanBeAssignedAfterDeclaration() throws Exception {
		parseAndAssertNoIssues("""
			final int i;
			i = 0;
			System.out.println(i);
			""");
	}

	@Test
	public void testAdditionalFinalVariableCanBeAssignedAfterDeclaration() throws Exception {
		parseAndAssertNoIssues("""
			final int i = 0, j;
			j = 1;
			System.out.println(i + j);
			""");
	}

	@Test
	public void testFinalVariableReadBeforeInitialization() throws Exception {
		assertVariableNotInitialized(parseHelper.parse("""
			final int i;
			System.out.println(i);
			"""), "i");
	}

	@Test
	public void testAdditionalFinalVariableReadBeforeInitialization() throws Exception {
		assertVariableNotInitialized(parseHelper.parse("""
			final int i = 0, j;
			System.out.println(j);
			"""), "j");
	}

	@Test
	public void testAssignmentToFinalVariable() throws Exception {
		assertIssuesAsStrings(parseHelper.parse("""
			final int i = 0;
			i = 1;
			// to avoid warning of unused variable
			System.out.println(i);
			"""), "Assignment to final variable");
	}

	@Test
	public void testAssignmentToFinalArrayVariable() throws Exception {
		assertIssuesAsStrings(parseHelper.parse("""
			final int[] i = {0};
			i = {0};
			// to avoid warning of unused variable
			System.out.println(i);
			"""), "Assignment to final variable");
	}

	@Test
	public void testAssignmentToFinalArrayVariableElementOk() throws Exception {
		parseAndAssertNoIssues("""
			final int[] i = {0};
			i[0] = 0;
			""");
	}

	@Test
	public void testAssignmentToFinalVariableAdditional() throws Exception {
		assertErrorsAsStrings(parseHelper.parse("""
			final int i = 0, j = 0;
			j = 1;
			"""), "Assignment to final variable");
	}

	@Test
	public void testAssignmentToFinalParameter() throws Exception {
		assertIssuesAsStrings(parseHelper.parse("""
			void m(final int i) {
				i = 1;
			}
			"""), "Assignment to final parameter");
	}

	@Test
	public void testAssignmentToFinalParameterInForEachLoop() throws Exception {
		assertIssuesAsStrings(parseHelper.parse("""
			java.util.List<String> strings = java.util.List.of("a");
			for (final String s : strings)
				s = "a";
			"""), "Assignment to final parameter");
	}

	@Test
	public void testAssignmentToParameter() throws Exception {
		parseAndAssertNoErrors(javammInputs.assignToParam());
	}

	@Test
	public void testInstanceOfWithoutExplicitCast() throws Exception {
		parseAndAssertNoIssues("""
			import java.util.Date;

			Object d = new Date();
			if (d instanceof Date) {
				System.out.println(((Date)d).getTime());
			}
			""");
	}

	@Test
	public void testInstanceOfWithoutExplicitCastError() throws Exception {
		assertErrorsAsStrings(parseHelper.parse("""
			import java.util.Date;

			Object d = new Date();
			if (d instanceof Date) {
				System.out.println(d.getTime());
			}
			"""), "The method getTime() is undefined for the type Object");
	}

	@Test
	public void testInvalidUseOfVarArgs() throws Exception {
		String input = """
			void m(int... i, String... a) {
			\t
			}
			""";
		validationTestHelper.assertError(parseHelper.parse(input),
			jbasePack.getXJJvmFormalParameter(),
			JbaseIssueCodes.INVALID_USE_OF_VAR_ARGS,
			input.indexOf("..."), 3,
			"A vararg must be the last parameter.");
	}

	@Test
	public void testMissingReturnStatementDueToImplicitReturn() throws Exception {
		// https://github.com/LorenzoBettini/javamm/issues/32
		String input = """
			int m(int i) {
				0;
			}
			""";
		assertMissingReturn(parseHelper.parse(input), XbasePackage.eINSTANCE.getXNumberLiteral());
	}

	@Test
	public void testMissingReturnStatementInEmptyBlock() throws Exception {
		// https://github.com/LorenzoBettini/javamm/issues/32
		String input = """
			int m(int i) {
			}
			""";
		assertMissingReturn(parseHelper.parse(input), XbasePackage.eINSTANCE.getXBlockExpression());
	}

	@Test
	public void testMissingReturnStatement() throws Exception {
		// https://github.com/LorenzoBettini/javamm/issues/32
		String input = """
			int m(int i) {
				if (i < 0) {
					return 0;
				}
			}
			""";
		assertMissingReturn(parseHelper.parse(input), XbasePackage.eINSTANCE.getXIfExpression());
	}

	@Test
	public void testReturnStatementInBothIfBranches() throws Exception {
		String input = """
			int m(int i) {
				if (i < 0) {
					return 0;
				} else {
					return 1;
				}
			}
			""";
		validationTestHelper.assertNoErrors(parseHelper.parse(input));
	}

	@Test
	public void testIncompatibleOperandTypes_Issue_39() throws Exception {
		// note that the error is reported only in the workbench,
		// after the generated Java code is compiled.
		// so in this test no error is detected.
		// In the workbench test the error is correctly detected:
		// see javamm.ui.tests.JavammWorkbenchTest.testErrorInGeneratedJavaCode()
		String input = """
			int a = 2;
			int b = 2;
			int c = 2;
			if (a==b==c==2) {
				System.out.println("TRUE");
			}
			""";
		validationTestHelper.assertNoErrors(parseHelper.parse(input));
	}

	@Test
	public void testInvalidCharacterConstant() throws Exception {
		String input = """
			System.out.println('12');
			""";
		validationTestHelper.assertError(parseHelper.parse(input),
			jbasePack.getXJCharLiteral(),
			JbaseIssueCodes.INVALID_CHARACTER_CONSTANT,
			input.indexOf("'12'"), 4,
			"Invalid character constant");
	}

	@Test
	public void testInvalidCharacterConstantWithBackslash() throws Exception {
		var input = """
			System.out.println('\\at');
			""";
		validationTestHelper.assertError(parseHelper.parse(input), jbasePack.getXJCharLiteral(),
			Diagnostic.SYNTAX_DIAGNOSTIC, input.indexOf("'\\at'"), 5, "Invalid escape sequence");
	}

	@Test
	public void testValidCharacterConstant() throws Exception {
		String input = """
			System.out.println('\\t');
			System.out.println('t');
			""";
		validationTestHelper.assertNoErrors(parseHelper.parse(input));
	}

	@Test
	public void testVariableNotInitializedInMain() throws Exception {
		String input = """
			int i;
			System.out.println(i);
			""";
		assertVariableNotInitialized(parseHelper.parse(input), "i");
	}

	@Test
	public void testVariableNotInitializedInMethod() throws Exception {
		String input = """
			void m() {
				int i;
				System.out.println(i);
			}
			""";
		assertVariableNotInitialized(parseHelper.parse(input), "i");
	}

	@Test
	public void testInvalidExponentiation_Issue_43() throws Exception {
		// https://github.com/LorenzoBettini/javamm/issues/43
		validationTestHelper.assertError(parseHelper.parse("""
			double x = 2 ** 3;
			"""),
			XbasePackage.eINSTANCE.getXBinaryOperation(),
			Diagnostic.SYNTAX_DIAGNOSTIC,
			"no viable alternative at input '*'");
	}

	@Test
	public void testValidMultiplication() throws Exception {
		validationTestHelper.assertNoErrors(parseHelper.parse("""
			double x = 2 * 3;
			"""));
	}

	@Test
	public void testJbaseExpressionArgumentFactory_Issue57() throws Exception {
		// https://github.com/LorenzoBettini/javamm/issues/57
		assertErrorsAsStrings(parseHelper.parse("""
			toString[0] = 0;
			"""), """
				The type of the expression must be an array type but it resolved to String
				Cannot make a static reference to the non-static method toString from the type __synthetic0
				Invalid number of arguments. The method toString() is not applicable for the arguments (int)
				""");
	}

	@Test
	public void testComparisonWithNull_Issue90() throws Exception {
		validationTestHelper.assertNoIssues(parseHelper.parse("""
			String s = "";
			System.out.println(s == null);
			"""));
	}

	private void assertNumberLiteralTypeMismatch(EObject o, String expectedType, String actualType) {
		assertTypeMismatch(o, XbasePackage.eINSTANCE.getXNumberLiteral(), expectedType, actualType);
	}

	private void assertTypeMismatch(EObject o, EClass c, String expectedType, String actualType) {
		validationTestHelper.assertError(o, c, IssueCodes.INCOMPATIBLE_TYPES,
			"Type mismatch: cannot convert from " + actualType + " to " + expectedType);
	}

	private void assertNoSideEffectError(EObject o, EClass c) {
		validationTestHelper.assertError(o, c,
			IssueCodes.INVALID_INNER_EXPRESSION, "This expression is not allowed in this context, since it doesn't cause any side effects.");
	}

	private void assertUnreachableExpression(EObject o, EClass c) {
		validationTestHelper.assertError(o, c,
			IssueCodes.UNREACHABLE_CODE, "Unreachable expression.");
	}

	private void assertInvalidContinueStatement(EObject o) {
		validationTestHelper.assertError(o,
			jbasePack.getXJContinueStatement(),
			JbaseIssueCodes.INVALID_BRANCHING_STATEMENT,
			"continue cannot be used outside of a loop");
	}

	private void assertInvalidBreakStatement(EObject o) {
		validationTestHelper.assertError(o,
			jbasePack.getXJBreakStatement(),
			JbaseIssueCodes.INVALID_BRANCHING_STATEMENT,
			"break cannot be used outside of a loop or a switch");
	}

	private void assertErrorsAsStrings(EObject model, CharSequence expected) {
		var errors = validationTestHelper.validate(model).stream()
			.filter(issue -> issue.getSeverity() == Severity.ERROR)
			.map(Issue::getMessage)
			.collect(Collectors.joining("\n"));
		assertEqualsStrings(expected.toString().trim(), errors);
	}

	private void assertIssuesAsStrings(EObject model, CharSequence expected) {
		var issues = validationTestHelper.validate(model).stream()
			.map(Issue::getMessage)
			.collect(Collectors.joining("\n"));
		assertEqualsStrings(expected.toString().trim(), issues);
	}

	private void assertMissingSemicolon(EObject o, EClass c) {
		validationTestHelper.assertError(o, c,
			JbaseIssueCodes.MISSING_SEMICOLON,
			"Syntax error, insert \";\" to complete Statement");
	}

	private void assertMissingParentheses(EObject o, EClass c) {
		validationTestHelper.assertError(o, c,
			JbaseIssueCodes.MISSING_PARENTHESES,
			"Syntax error, insert \"()\" to complete method call");
	}

	private void assertMissingReturn(EObject o, EClass c) {
		validationTestHelper.assertError(o, c,
			JbaseIssueCodes.MISSING_RETURN,
			"Missing return");
	}

	private void assertVariableNotInitialized(EObject o, String name) {
		validationTestHelper.assertError(o,
			XbasePackage.eINSTANCE.getXFeatureCall(),
			JbaseIssueCodes.NOT_INITIALIZED_VARIABLE,
			(("The local variable " + name) + " may not have been initialized"));
	}
}
