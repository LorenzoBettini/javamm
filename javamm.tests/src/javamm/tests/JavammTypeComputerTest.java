package javamm.tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.eclipse.xtext.testing.InjectWith;
import org.eclipse.xtext.testing.XtextRunner;
import org.eclipse.xtext.xbase.XExpression;
import org.eclipse.xtext.xbase.typesystem.IBatchTypeResolver;
import org.eclipse.xtext.xbase.typesystem.references.LightweightTypeReference;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.google.inject.Inject;

import jbase.jbase.XJSemicolonStatement;
import jbase.jbase.XJVariableDeclaration;

@RunWith(XtextRunner.class)
@InjectWith(JavammInjectorProvider.class)
public class JavammTypeComputerTest extends JavammAbstractTest {
	@Inject
	private IBatchTypeResolver typeResolver;

	@Test
	public void testStringLiteral() throws Exception {
		assertActualType("\"a\"", "java.lang.String");
	}

	@Test
	public void testCharLiteral() throws Exception {
		assertActualType("'a'", "char");
	}

	@Test
	public void testCharLiteralWithCharExpectation() throws Exception {
		assertVarExpressionActualType("char c = 'a'", "char");
	}

	@Test
	public void testCharLiteralWithIntExpectation() throws Exception {
		assertVarExpressionActualType("int c = 'a'", "int");
	}

	@Test
	public void testCharLiteralWithStringExpectation() throws Exception {
		assertVarExpressionActualType("String c = 'a'", "char");
	}

	@Test
	public void testCharLiteralWithVoidExpectation() throws Exception {
		assertVarExpressionActualType("void c = 'a'", "char");
	}

	@Test
	public void testCharLiteralWithBooleanExpectation() throws Exception {
		assertVarExpressionActualType("boolean c = 'a'", "char");
	}

	@Test
	public void testNumberLiteral() throws Exception {
		assertActualType("0", "int");
	}

	@Test
	public void testNumberLiteralWithByteExpectation() throws Exception {
		assertVarExpressionActualType("byte b = 0", "byte");
	}

	@Test
	public void testNumberLiteralWithShortExpectation() throws Exception {
		assertVarExpressionActualType("short b = 0", "short");
	}

	@Test
	public void testUnaryOperationWithShortExpectation() throws Exception {
		assertVarExpressionActualType("short b = -1", "short");
	}

	@Test
	public void testDoubleUnaryOperationWithShortExpectation() throws Exception {
		assertVarExpressionActualType("short b = -(+1)", "short");
	}

	@Test
	public void testNumberLiteralWithShortExpectationGreaterThanMaxShort() throws Exception {
		assertVarExpressionActualType("short b = 32768", "int");
	}

	@Test
	public void testNumberLiteralWithCharExpectation() throws Exception {
		assertVarExpressionActualType("char b = 0", "char");
	}

	@Test
	public void testUnaryOperationWithCharExpectation() throws Exception {
		assertVarExpressionActualType("char b = +1", "char");
	}

	@Test
	public void testNegativeUnaryOperationWithCharExpectation() throws Exception {
		assertVarExpressionActualType("char b = -1", "int");
	}

	@Test
	public void testNumberLiteralWithCharExpectationGreaterThanMaxChar() throws Exception {
		assertVarExpressionActualType("char b = 65536", "int");
	}

	@Test
	public void testNumberLiteralWithLongExpectation() throws Exception {
		assertVarExpressionActualType("long b = 65536", "int");
	}

	@Test
	public void testNumberLiteralWithString() throws Exception {
		assertVarExpressionActualType("String b = 65536", "int");
	}

	@Test
	public void testUnaryOperationWithString() throws Exception {
		assertVarExpressionActualType("String b = -65536", "int");
	}

	@Test
	public void testUnaryOperation() throws Exception {
		assertActualType("-1", "int");
	}

	@Test
	public void testVariableDeclaration() throws Exception {
		assertMainLastExpression("int i;",
			expression -> assertActualType(getVariableDeclaration(expression), "void"));
	}

	@Test
	public void testVariableDeclarationAddedToScope() throws Exception {
		assertActualType("""
			int i;
			i;
			""", "int");
	}

	@Test
	public void testAdditionalVars() throws Exception {
		assertMainLastExpression("int i, j, k;", expression -> {
			var declaration = getVariableDeclaration(expression);
			for (var variable : declaration.getAdditionalVariables()) {
				assertActualType(variable, "void");
			}
		});
	}

	@Test
	public void testAdditionalVarsAddedToScope() throws Exception {
		assertActualType("""
			int i, j, k;
			j;
			""", "int");
	}

	@Test
	public void testInstanceOfDoesNotImplyImplicitCast() throws Exception {
		assertMainLastExpression("""
			Object o;
			if (o instanceof java.util.Date)
				o
			""",
			expression -> assertActualType(getIfStatement(expression).getThen(), "java.lang.Object"));
	}

	@Test
	public void testReassignTypeDelegatedToSuper() throws Exception {
		assertMainLastExpression("""
			Object o;
			if (o != null)
				o
			""",
			expression -> assertActualType(getIfStatement(expression).getThen(), "java.lang.Object"));
	}

	@Test
	public void testXAssignment() throws Exception {
		assertActualType("""
			int i;
			i = "a"
			""", "int");
	}

	@Test
	public void testXJAssignment() throws Exception {
		assertActualType("""
			int[] i;
			i[0] = "a"
			""", "int[]");
	}

	@Test
	public void testXJAssignment2() throws Exception {
		assertActualType("""
			int i;
			i[0] = "a"
			""", "int");
	}

	@Test
	public void testXJAssignment3() throws Exception {
		assertActualType("""
			i[0] = "a"
			""", "Object");
	}

	@Test
	public void testSwitch() throws Exception {
		assertMainLastExpression("""
			switch (argsNum) {
				case 0 : System.out.println("0");
				default: System.out.println("default");
			}
			""",
			expression -> assertReturnType(expression, "void"));
	}

	@Test
	public void testSwitchWithoutCase() throws Exception {
		assertMainLastExpression("""
			switch (argsNum) {
				case\s
				default: System.out.println("default");
			}
			""",
			expression -> assertReturnType(expression, "null"));
	}

	@Test
	public void testSwitchWithoutCaseThen() throws Exception {
		assertMainLastExpression("""
			switch (argsNum) {
				case 0 :
				default: System.out.println("default");
			}
			""",
			expression -> assertReturnType(expression, "void"));
	}

	@Test
	public void testSwitchWithReturn() throws Exception {
		assertMainLastExpression("""
			switch (argsNum) {
				case 0 : return "0";
				default: return "1";
			}
			""",
			expression -> assertReturnType(expression, "java.lang.String"));
	}

	@Test
	public void testSwitchWithCaseWithBreak() throws Exception {
		assertMainLastExpression("""
			switch (argsNum) {
				case 0 : System.out.println("0"); break;
				default: return "1";
			}
			""",
			expression -> assertReturnType(expression, "java.lang.String"));
	}

	@Test
	public void testSwitchWithReturnAndExpectation() throws Exception {
		assertMainLastExpression("""
			switch (argsNum) {
				case 0 : return "0";
				default: return "1";
			}
			""",
			expression -> assertReturnType(expression, "java.lang.String"));
	}

	@Test
	public void testSwitchWithReturnAndExpectationWithoutDefault() throws Exception {
		// this is not valid since the default is missing, but there'll
		// be a specific error for that
		assertMainLastExpression("""
			switch (argsNum) {
				case 0 : return "0";
			}
			""",
			expression -> assertReturnType(expression, "java.lang.String"));
	}

	@Test
	public void testSwitchWithoutDefault() throws Exception {
		assertMainLastExpression("""
			switch (argsNum) {
				case 0 : System.out.println("0");
				case 1 : System.out.println("1");
			}
			""",
			expression -> assertReturnType(expression, "null"));
	}

	@Test
	public void testMemberFeatureCallOnArray() throws Exception {
		assertMainLastExpression("""
			i[0].toString();
			""",
			expression -> assertActualType(expression, "Object"));
	}

	@Test
	public void testMemberFeatureCallOnArray2() throws Exception {
		assertMainLastExpression("""
			Integer[] i;
			i[0].toString();
			""",
			expression -> assertActualType(expression, "java.lang.String"));
	}

	@Test
	public void testArrayConstructorCall() throws Exception {
		assertMainLastExpression("""
			new String[1];
			""",
			expression -> assertActualType(expression, "java.lang.String[]"));
	}

	@Test
	public void testArrayConstructorCallWithArrayLiteral() throws Exception {
		assertMainLastExpression("""
			new String[1] { 0 };
			""",
			expression -> assertActualType(expression, "java.lang.String[]"));
	}

	@Test
	public void testBranchingStatement() throws Exception {
		assertMainLastExpression("""
			continue;
			""",
			expression -> assertActualType(expression, "void"));
	}

	@Test
	public void testTypeAsTypeLiteral() throws Exception {
		// this is valid in Xbase
		// we'll have an error for that
		assertMainLastExpression("""
			Class c = String;
			""",
			expression -> assertActualType(getVariableDeclaration(expression).getRight(), "java.lang.Class<java.lang.String>"));
	}

	private void assertActualType(CharSequence input, String expectedTypeName) throws Exception {
		assertMainLastExpression(input,
			expression -> assertActualType(expression, expectedTypeName));
	}

	private void assertVarExpressionActualType(CharSequence input, String expectedTypeName) throws Exception {
		assertMainLastExpression(input,
			expression -> assertActualType(((XJVariableDeclaration) expression).getRight(), expectedTypeName));
	}

	private void assertActualType(XExpression e, String expectedTypeName) {
		LightweightTypeReference typeRef = getActualType(e);
		assertType(e, typeRef, expectedTypeName);
	}

	private void assertReturnType(XExpression e, String expectedTypeName) {
		LightweightTypeReference typeRef = getReturnType(e);
		assertType(e, typeRef, expectedTypeName);
	}

	private void assertType(XExpression expression, LightweightTypeReference type, String expectedTypeName) {
		// the type is assigned to the container semicolon statement
		assertNotNull("type ref was null for " + expression, type);
		assertEquals("expression " + expression.getClass().getSimpleName() + ": " + expression,
			expectedTypeName, type.getIdentifier());
	}

	private LightweightTypeReference getActualType(XExpression expression) {
		if (expression.eContainer() instanceof XJSemicolonStatement statement) {
			return typeResolver.resolveTypes(statement).getActualType(statement);
		}
		return typeResolver.resolveTypes(expression).getActualType(expression);
	}

	private LightweightTypeReference getReturnType(XExpression expression) {
		return typeResolver.resolveTypes(expression).getReturnType(expression);
	}
}
