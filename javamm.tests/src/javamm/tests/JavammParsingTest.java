package javamm.tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.nodemodel.util.NodeModelUtils;
import org.eclipse.xtext.testing.InjectWith;
import org.eclipse.xtext.testing.XtextRunner;
import org.eclipse.xtext.xbase.XAssignment;
import org.eclipse.xtext.xbase.XBasicForLoopExpression;
import org.eclipse.xtext.xbase.XBinaryOperation;
import org.eclipse.xtext.xbase.XBooleanLiteral;
import org.eclipse.xtext.xbase.XConstructorCall;
import org.eclipse.xtext.xbase.XFeatureCall;
import org.eclipse.xtext.xbase.XListLiteral;
import org.eclipse.xtext.xbase.XMemberFeatureCall;
import org.eclipse.xtext.xbase.XNumberLiteral;
import org.eclipse.xtext.xbase.XPostfixOperation;
import org.eclipse.xtext.xbase.XStringLiteral;
import org.eclipse.xtext.xbase.XVariableDeclaration;
import org.eclipse.xtext.xbase.XWhileExpression;
import org.eclipse.xtext.xbase.XbasePackage;
import org.junit.Test;
import org.junit.runner.RunWith;

import jbase.jbase.XJArrayAccessExpression;
import jbase.jbase.XJArrayConstructorCall;
import jbase.jbase.XJAssignment;
import jbase.jbase.XJCharLiteral;
import jbase.jbase.XJPrefixOperation;
import jbase.jbase.XJSemicolonStatement;
import jbase.jbase.XJVariableDeclaration;
import jbase.util.JbaseNodeModelUtil;

@RunWith(XtextRunner.class)
@InjectWith(JavammInjectorProvider.class)
public class JavammParsingTest extends JavammAbstractTest {
	@Test
	public void testAssignmentLeft() throws Exception {
		assertMainLastExpression("""
			i = 1;
			""",
			expression -> assertTrue(expression instanceof XAssignment));
	}

	@Test
	public void testAssignmentRight() throws Exception {
		assertMainLastExpression("""
			int m() { return null; }
			int i;
			i = m();
			""",
			expression -> assertTrue(expression instanceof XAssignment));
	}

	@Test
	public void testAssignmentRight2() throws Exception {
		assertMainLastExpression("""
			int j;
			int i;
			i = j;
			""",
			expression -> assertTrue(expression instanceof XAssignment));
	}

	@Test
	public void testAssignmentIndex() throws Exception {
		assertMainLastExpression("""
			i[0] = 1;
			""", expression -> {
			var first = ((XJAssignment) expression).getIndexes().getFirst();
			assertTrue(first instanceof XNumberLiteral);
		});
	}

	//	@Test def void testFeatureCallIndex() {
	//		'''
	//		int[] m() { return null; }
	//		m()[0] = 1;
	//		'''.parse => [
	//			assertTrue((main.expressions.head as JavammXAssignment).index instanceof XNumberLiteral)
	//		]
	//	}

	@Test
	public void testFeatureCallIndex2() throws Exception {
		assertMainLastExpression("""
			int[] m() { return null; }
			int i;
			i = m()[0];
			""", expression -> {
			var value = ((XAssignment) expression).getValue();
			var first = ((XJArrayAccessExpression) value).getIndexes().getFirst();
			assertTrue(first instanceof XNumberLiteral);
		});
	}

	@Test
	public void testArrayAccessInParenthesizedExpression() throws Exception {
		assertMainLastExpression(javammInputs.arrayAccessInParenthesizedExpression(), expression -> {
			var value = ((XAssignment) expression).getValue();
			var first = ((XJArrayAccessExpression) value).getIndexes().getFirst();
			assertTrue(first instanceof XNumberLiteral);
		});
	}

	@Test
	public void testMultiArrayAccessInRightHandsideExpression() throws Exception {
		assertMainLastExpression(javammInputs.multiArrayAccessInRightHandsideExpression(), expression -> {
			var value = ((XAssignment) expression).getValue();
			var indexes = ((XJArrayAccessExpression) value).getIndexes();
			var first = indexes.getFirst();
			assertTrue(first instanceof XNumberLiteral);
			var last = indexes.getLast();
			assertTrue(last instanceof XBinaryOperation);
		});
	}

	@Test
	public void testMultiArrayAccessInLeftHandsideExpression() throws Exception {
		assertMainLastExpression("""
			int[][] a;
			a[0][1+2] = 1;
			""", expression -> {
			var indexes = ((XJAssignment) expression).getIndexes();
			var first = indexes.getFirst();
			assertTrue(first instanceof XNumberLiteral);
			var last = indexes.getLast();
			assertTrue(last instanceof XBinaryOperation);
		});
	}

	@Test
	public void testSystemOut() throws Exception {
		assertMainLastExpression("""
			System.out;
			""",
			expression -> assertTrue(expression instanceof XMemberFeatureCall));
	}

	@Test
	public void testSystemOutPrintln() throws Exception {
		assertMainLastExpression("""
			System.out.println("a");
			""", expression -> {
			// the whole call
			var memberCall = (XMemberFeatureCall) expression;
			// System.out
			assertNotNull(memberCall.getMemberCallTarget());
			// the argument
			assertEquals(1, memberCall.getMemberCallArguments().size());
		});
	}

	@Test
	public void testConstructorCall() throws Exception {
		assertMainLastExpression("""
			new String();
			""",
			expression -> assertTrue(expression instanceof XConstructorCall));
	}

	@Test
	public void testArrayConstructorCall() throws Exception {
		assertMainLastExpression("""
			int[] a = new int[0];
			""", expression -> {
			var right = ((XVariableDeclaration) expression).getRight();
			var first = ((XJArrayConstructorCall) right).getIndexes().getFirst();
			assertTrue(first instanceof XNumberLiteral);
		});
	}

	@Test
	public void testMultiArrayConstructorCall() throws Exception {
		assertMainLastExpression("""
			// of course true is not a valid array index
			// but we only test parsing here
			int[][] a = new int[0][true];
			""", expression -> {
			var indexes = getVariableDeclarationRightAsArrayConstructorCall(expression).getIndexes();
			var first = indexes.getFirst();
			assertTrue(first instanceof XNumberLiteral);
			var last = indexes.getLast();
			assertTrue(last instanceof XBooleanLiteral);
		});
	}

	@Test
	public void testIncompleteArrayConstructorCall() throws Exception {
		assertMainLastExpression("""
			int[] a = new int[
			""",
			expression -> assertTrue(getVariableDeclarationRightAsArrayConstructorCall(expression).getIndexes().isEmpty()));
	}

	@Test
	public void testIncompleteArrayConstructorCall2() throws Exception {
		assertMainLastExpression("""
			int[] a = new int[][
			""", expression -> {
			var arrayConstructor = getVariableDeclarationRightAsArrayConstructorCall(expression);
			assertTrue(arrayConstructor.getIndexes().isEmpty());
			// the second dimension is parsed
			assertEquals(2, arrayConstructor.getDimensions().size());
		});
	}

	@Test
	public void testArrayConstructorCallWithDimensionsAndNoIndexes() throws Exception {
		assertMainLastExpression("""
			int[] a = new int[][][];
			""", expression -> {
			var arrayConstructor = getVariableDeclarationRightAsArrayConstructorCall(expression);
			assertTrue(arrayConstructor.getIndexes().isEmpty());
			assertEquals(3, arrayConstructor.getDimensions().size());
		});
	}

	@Test
	public void testArrayConstructorCallWithDimensionsAndIndexes() throws Exception {
		assertMainLastExpression("""
			int[] a = new int[0][0][0];
			""", expression -> {
			var arrayConstructor = getVariableDeclarationRightAsArrayConstructorCall(expression);
			assertEquals(3, arrayConstructor.getIndexes().size());
			assertEquals(3, arrayConstructor.getDimensions().size());
		});
	}

	@Test
	public void testArrayConstructorCallWithDimensionsAndSomeIndexes() throws Exception {
		assertMainLastExpression("""
			int[] a = new int[0][][0];
			""", expression -> {
			var arrayConstructor = getVariableDeclarationRightAsArrayConstructorCall(expression);
			assertEquals(2, arrayConstructor.getIndexes().size());
			assertEquals(3, arrayConstructor.getDimensions().size());
		});
	}

	@Test
	public void testArrayConstructorCallWithDimensionsAndArrayLiteral() throws Exception {
		assertMainLastExpression("""
			int[] a = new int[][][] {};
			""", expression -> {
			var arrayConstructor = getVariableDeclarationRightAsArrayConstructorCall(expression);
			assertEquals(3, arrayConstructor.getDimensions().size());
			assertNotNull(arrayConstructor.getArrayLiteral());
		});
	}

	@Test
	public void testArrayConstructorCallWithDimensionsAndIncompleteArrayLiteral() throws Exception {
		assertMainLastExpression("""
			int[] a = new int[][][] {
			""",
			expression -> getArrayLiteral(expression));
	}

	@Test
	public void testFeatureCallIndexAsArg() throws Exception {
		assertMainLastExpression(javammInputs.arrayAccessAsArgument(), expression -> {
			var first = ((XFeatureCall) expression).getActualArguments().getFirst();
			var firstIndex = ((XJArrayAccessExpression) first).getIndexes().getFirst();
			assertTrue(
				(firstIndex instanceof XNumberLiteral));
		});
	}

	@Test
	public void testArrayLiteral() throws Exception {
		assertMainLastExpression(javammInputs.arrayLiteral(), expression -> {
			var right = ((XJVariableDeclaration) expression).getRight();
			assertEquals(
				3,
				((XListLiteral) right).getElements().size());
		});
	}

	@Test
	public void testStringLiteral() throws Exception {
		assertMainLastExpression("""
			"a";
			""",
			expression -> assertEquals(1, ((XStringLiteral) expression).getValue().length()));
	}

	@Test
	public void testCharLiteral() throws Exception {
		assertMainLastExpression("""
			'a';
			""",
			expression -> assertEquals(1, ((XJCharLiteral) expression).getValue().length()));
	}

	@Test
	public void testVariableDeclaration() throws Exception {
		assertMainLastExpression("""
			int i = a;
			""", expression -> {
			var declaration = getVariableDeclaration(expression);
			assertEquals("i", declaration.getIdentifier());
			assertNotNull(declaration.getRight());
		});
	}

	@Test
	public void testIncompleteVariableDeclaration() throws Exception {
		assertMainLastExpression("""
			int i = a
			""",
			expression -> assertNotNull(getVariableDeclarationRight(expression)));
	}

	@Test
	public void testIncompleteVariableDeclaration2() throws Exception {
		assertMainLastExpression("""
			int i =
			""",
			expression -> assertNull(getVariableDeclarationRight(expression)));
	}

	@Test
	public void testIncompleteVariableDeclaration3() throws Exception {
		assertMainLastExpression("""
			int i = ;
			""",
			expression -> assertNull(getVariableDeclarationRight(expression)));
	}

	@Test
	public void testIncompleteMethodDefinition() throws Exception {
		assertNotNull(parseHelper.parse("""
			int i(
			""").getJavammMethods().getLast());
	}

	@Test
	public void testIncompleteFeatureCall() throws Exception {
		assertMainLastExpression("""
			void myMeth() {}
			my
			""",
			expression -> assertNull(((XFeatureCall) expression).getActualReceiver()));
	}

	@Test
	public void testIncompleteFeatureCall2() throws Exception {
		assertMainLastExpression("""
			my
			""",
			expression -> assertNull(((XFeatureCall) expression).getActualReceiver()));
	}

	@Test
	public void testIncompleteMemberCall() throws Exception {
		assertMainLastExpression("""
			String s = "";
			s.m
			""",
			expression -> assertNotNull(((XMemberFeatureCall) expression).getActualReceiver()));
	}

	@Test
	public void testIncompleteMemberCall2() throws Exception {
		assertMainLastExpression("""
			s.m
			""",
			expression -> assertNotNull(((XMemberFeatureCall) expression).getActualReceiver()));
	}

	@Test
	public void testIncompleteMemberCall3() throws Exception {
		assertLastMethodLastExpression("""
			void m() {
				s.
			}
			""",
			expression -> assertNotNull(((XMemberFeatureCall) expression).getActualReceiver()));
	}

	@Test
	public void testIncompleteMemberCall4() throws Exception {
		assertMainLastExpression("""
			s.
			""",
			expression -> assertNotNull(((XMemberFeatureCall) expression).getActualReceiver()));
	}

	@Test
	public void testWhileWithBlocks() throws Exception {
		assertMainLastExpression("""
			while (i < 10) {
				i = i + 1;
			}
			""",
			expression -> assertNotNull(((XWhileExpression) expression).getPredicate()));
	}

	@Test
	public void testSeveralVariableDeclarations() throws Exception {
		assertMainLastExpression("""
			int i, j = 0, k;
			""", expression -> {
			var declaration = ((XJVariableDeclaration) expression);
			assertNotNull(declaration.getType());
			var additionalVariables = declaration.getAdditionalVariables();
			assertEquals(2, additionalVariables.size());
			assertNotNull(additionalVariables.get(0).getRight());
			assertNull(additionalVariables.get(1).getRight());
		});
	}

	@Test
	public void testSeveralVariableDeclarationsInForLoop() throws Exception {
		assertMainLastExpression("""
			for (int i, j = 0, k; i < 0; i++) {}
			""", expression -> {
			var first = ((XBasicForLoopExpression) expression).getInitExpressions().getFirst();
			var declaration = ((XJVariableDeclaration) first);
			assertNotNull(declaration.getType());
			var additionalVariables = declaration.getAdditionalVariables();
			assertEquals(2, additionalVariables.size());
			assertNotNull(additionalVariables.get(0).getRight());
			assertNull(additionalVariables.get(1).getRight());
		});
	}

	@Test
	public void testSeveralAssignmentsInForLoop() throws Exception {
		assertMainLastExpression("""
			int i;
			int j;
			int k;
			for (i = 0, j = 0, k = 0; i < 0; i++) {}
			""",
			expression -> assertEquals(3, ((XBasicForLoopExpression) expression).getInitExpressions().size()));
	}

	@Test
	public void testPostfixOperation() throws Exception {
		assertMainLastExpression("""
			int i = 0;
			i++;
			""", expression -> {
			var operand = ((XPostfixOperation) expression).getOperand();
			assertTrue(operand instanceof XFeatureCall);
		});
	}

	@Test
	public void testPrefixOperation() throws Exception {
		assertMainLastExpression("""
			int i = 0;
			++i;
			""", expression -> {
			var operand = ((XJPrefixOperation) expression).getOperand();
			assertTrue(operand instanceof XFeatureCall);
		});
	}

	@Test
	public void testMemberFeatureCallIndex() throws Exception {
		assertMainLastExpression("""
			int[][] arr;
			arr[0].length;
			""",
			expression -> assertFalse(getMemberCallTargetArrayAccess(expression).getIndexes().isEmpty()));
	}

	@Test
	public void testIncompleteMemberFeatureCallIndex() throws Exception {
		assertMainLastExpression("""
			int[][] arr;
			arr[0].;
			""",
			expression -> assertFalse(getMemberCallTargetArrayAccess(expression).getIndexes().isEmpty()));
	}

	@Test
	public void testMemberCallTargetOfJavammMemberFeatureCallIsArrayAccessExpression() throws Exception {
		assertMainLastExpression("""
			int[][] arr;
			arr[0].length;
			""",
			expression -> getMemberCallTargetArrayAccess(expression));
	}

	@Test
	public void testCastedExpression() throws Exception {
		assertMainLastExpression("""
			(int) 10;
			""", expression -> {
			var cast = getCasted(expression);
			assertEquals("int", cast.getType().getSimpleName());
			var target = cast.getTarget();
			assertTrue(target instanceof XNumberLiteral);
		});
	}

	@Test
	public void testIncompleteCastedExpressionParsedAsParenthesizedExpression() throws Exception {
		assertMainLastExpression("""
			(int) ;
			""",
			expression -> getFeatureCall(expression));
	}

	@Test
	public void testCastedExpressionWithParenthesis() throws Exception {
		assertMainLastExpression("""
			(char) ((int) 10);
			""", expression -> {
			var cast = getCasted(expression);
			assertEquals("char", cast.getType().getSimpleName());
			var innerCast = getCasted(cast.getTarget());
			assertEquals("int", innerCast.getType().getSimpleName());
			var target = innerCast.getTarget();
			assertTrue(target instanceof XNumberLiteral);
		});
	}

	@Test
	public void testCastedExpressionRightAssociativity() throws Exception {
		assertMainLastExpression("""
			(char) (int) 10; // equivalent to (char) ((int) 10)
			""", expression -> {
			var cast = getCasted(expression);
			assertEquals("char", cast.getType().getSimpleName());
			var innerCast = getCasted(cast.getTarget());
			assertEquals("int", innerCast.getType().getSimpleName());
			var target = innerCast.getTarget();
			assertTrue(target instanceof XNumberLiteral);
		});
	}

	@Test
	public void testConditionalExpression() throws Exception {
		assertMainLastExpression("""
			int j = 0;
			int i = j > 0 ? 1 : '2';
			""", expression -> {
			var conditional = getConditional(getVariableDeclarationRight(expression));
			var thenExpression = conditional.getThen();
			assertTrue(thenExpression instanceof XNumberLiteral);
			var elseExpression = conditional.getElse();
			assertTrue(elseExpression instanceof XStringLiteral);
		});
	}

	@Test
	public void testIncompleteConditionalExpression() throws Exception {
		assertMainLastExpression("""
			int j = 0;
			int i = j > 0 ?\s
			""", expression -> {
			var conditional = getConditional(getVariableDeclarationRight(expression));
			assertNull(conditional.getThen());
		});
	}

	@Test
	public void testIncompleteConditionalExpression2() throws Exception {
		assertMainLastExpression("""
			int j = 0;
			int i = j > 0 ? 1
			""", expression -> {
			var conditional = getConditional(getVariableDeclarationRight(expression));
			var thenExpression = conditional.getThen();
			assertTrue(thenExpression instanceof XNumberLiteral);
			assertNull(conditional.getElse());
		});
	}

	@Test
	public void testIncompleteConditionalExpression3() throws Exception {
		assertMainLastExpression("""
			int j = 0;
			int i = j > 0 ? 1 :
			""", expression -> {
			var conditional = getConditional(getVariableDeclarationRight(expression));
			var thenExpression = conditional.getThen();
			assertTrue(thenExpression instanceof XNumberLiteral);
			assertNull(conditional.getElse());
		});
	}

	@Test
	public void testInstanceOf() throws Exception {
		assertMainLastExpression("""
			String s;
			boolean b = s instanceof String;
			""", expression -> {
			var instanceOf = getInstanceOf(getVariableDeclarationRight(expression));
			assertTrue(instanceOf.getExpression() instanceof XFeatureCall);
		});
	}

	@Test
	public void testIncompleteInstanceOf() throws Exception {
		assertMainLastExpression("""
			String s;
			boolean b = s instanceof\s
			""", expression -> {
			var instanceOf = getInstanceOf(getVariableDeclarationRight(expression));
			assertTrue(instanceOf.getExpression() instanceof XFeatureCall);
		});
	}

	@Test
	public void testNoQuestionMarkParsedAsBinaryExpression() throws Exception {
		assertMainLastExpression("""
			int j = 0;
			boolean b = j > 0;
			""", expression -> {
			var initializer = getVariableDeclarationRight(expression);
			assertTrue(initializer instanceof XBinaryOperation);
		});
	}

	@Test
	public void testImportSection() throws Exception {
		parseAndAssertNoErrors("""
			import java.util.List;
			import java.io.IOException;

			List<String> l;
			""");
	}

	@Test
	public void testImportSectionWithWildcards() throws Exception {
		parseAndAssertNoErrors("""
			import java.util.*;
			import java.io.IOException;

			List<String> l;
			""");
	}

	@Test
	public void testImportSectionWithStaticImport() throws Exception {
		parseAndAssertNoErrors("""
			import static java.util.Arrays.asList;

			asList(null);
			""");
	}

	@Test
	public void testImportSectionWithStaticImportAndWildcard() throws Exception {
		parseAndAssertNoErrors("""
			import static java.util.Arrays.*;

			asList(null);
			""");
	}

	@Test
	public void testEmptyStatement() throws Exception {
		var lastExpression = getMainLastExpression("""
			;
			""");
		assertNull(((XJSemicolonStatement) lastExpression).getExpression());
	}

	@Test
	public void testEmptyStatementNoErrors() throws Exception {
		parseAndAssertNoErrors("""
			;
			""");
	}

	@Test
	public void testMainXBlockExpression() throws Exception {
		var mainBlock = getMainBlock("""
			int i;
			int j;
			""");
		assertEquals(2, mainBlock.getExpressions().size());
	}

	@Test
	public void testBooleanAnd() throws Exception {
		assertBinaryOperation("""
			true && false;
			""",
			"org.eclipse.xtext.xbase.lib.BooleanExtensions.operator_and(boolean,boolean)");
	}

	@Test
	public void testBitwiseAnd() throws Exception {
		assertBinaryOperation("""
			0 & 1;
			""", "org.eclipse.xtext.xbase.lib.IntegerExtensions.bitwiseAnd(int,int)");
	}

	@Test
	public void testBooleanOr() throws Exception {
		assertBinaryOperation("""
			true || false;
			""", "org.eclipse.xtext.xbase.lib.BooleanExtensions.operator_or(boolean,boolean)");
	}

	@Test
	public void testBitwiseOr() throws Exception {
		assertBinaryOperation("""
			0 | 1;
			""", "org.eclipse.xtext.xbase.lib.IntegerExtensions.bitwiseOr(int,int)");
	}

	@Test
	public void testBitwiseXor() throws Exception {
		assertBinaryOperation("""
			0 ^ 1;
			""", "org.eclipse.xtext.xbase.lib.IntegerExtensions.bitwiseXor(int,int)");
	}

	@Test
	public void testBitwiseNot() throws Exception {
		assertUnaryOperation("""
			~1;
			""", "org.eclipse.xtext.xbase.lib.IntegerExtensions.bitwiseNot(int)");
	}

	@Test
	public void testLeftShift() throws Exception {
		assertBinaryOperation("""
			1 << 2;
			""", "org.eclipse.xtext.xbase.lib.IntegerExtensions.operator_doubleLessThan(int,int)");
	}

	@Test
	public void testRightShift() throws Exception {
		assertBinaryOperation("""
			1 >> 2;
			""", "org.eclipse.xtext.xbase.lib.IntegerExtensions.operator_doubleGreaterThan(int,int)");
	}

	@Test
	public void testUnsignedRightShift() throws Exception {
		assertBinaryOperation("""
			1 >>> 2;
			""", "org.eclipse.xtext.xbase.lib.IntegerExtensions.operator_tripleGreaterThan(int,int)");
	}

	@Test
	public void testBitwiseOnChar() throws Exception {
		assertBinaryOperation("""
			'a' >>> 'b';
			""", "org.eclipse.xtext.xbase.lib.IntegerExtensions.operator_tripleGreaterThan(int,int)");
	}

	@Test
	public void testAndOrPrecedence() throws Exception {
		assertPrecedence("""
			1 && 2 || 3 && 4
			""", """
				((1 && 2) || (3 && 4))
				""");
	}

	@Test
	public void testBitwisePrecedenceAnd() throws Exception {
		assertPrecedence("""
			1 && 2 & 3
			""", """
				(1 && (2 & 3))
				""");
	}

	@Test
	public void testBitwisePrecedenceAndOr() throws Exception {
		assertPrecedence("""
			1 | 2 && 3
			""", """
				((1 | 2) && 3)
				""");
	}

	@Test
	public void testBitwisePrecedence() throws Exception {
		assertPrecedence("""
			1 && 2 & 3 ^ 4
			""", """
				(1 && ((2 & 3) ^ 4))
				""");
	}

	@Test
	public void testBooleanBitwiseXor() throws Exception {
		assertBinaryOperation("""
			true ^ false;
			""", "jbase.lib.JbaseBooleanExtensions.bitwiseXor(boolean,boolean)");
	}

	@Test
	public void testBooleanBitwiseAnd() throws Exception {
		assertBinaryOperation("""
			true & false;
			""", "jbase.lib.JbaseBooleanExtensions.bitwiseAnd(boolean,boolean)");
	}

	@Test
	public void testBooleanBitwiseOr() throws Exception {
		assertBinaryOperation("""
			true | false;
			""", "jbase.lib.JbaseBooleanExtensions.bitwiseOr(boolean,boolean)");
	}

	private void assertBinaryOperation(CharSequence input, String expectedResolvedFeature) throws Exception {
		assertMainLastExpression(input, expression -> {
			var operation = getXBinaryOperation(expression);
			assertEquals(expectedResolvedFeature, operation.getFeature().getIdentifier());
		});
	}

	private void assertUnaryOperation(CharSequence input, String expectedResolvedFeature) throws Exception {
		assertMainLastExpression(input, expression -> {
			var operation = getXUnaryOperation(expression);
			assertEquals(expectedResolvedFeature, operation.getFeature().getIdentifier());
		});
	}

	private void assertPrecedence(CharSequence input, CharSequence expected) throws Exception {
		assertMainLastExpression(input,
			expression -> assertEquals(expected.toString().trim(), stringRepr(expression)));
	}

	private String stringRepr(EObject model) {
		if (model instanceof XBinaryOperation operation) {
			var feature = XbasePackage.eINSTANCE.getXAbstractFeatureCall_Feature();
			var operator = NodeModelUtils.getTokenText(NodeModelUtils.findNodesForFeature(model, feature).getFirst());
			return "(" + stringRepr(operation.getLeftOperand()) + " " + operator + " "
				+ stringRepr(operation.getRightOperand()) + ")";
		}
		return new JbaseNodeModelUtil().getProgramText(model);
	}
}
