package javamm.tests;

import org.eclipse.xtext.serializer.impl.Serializer;
import org.eclipse.xtext.testing.InjectWith;
import org.eclipse.xtext.testing.XtextRunner;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.google.inject.Inject;

@RunWith(XtextRunner.class)
@InjectWith(JavammInjectorProvider.class)
public class JavammSerializerTest extends JavammAbstractTest {
	@Inject
	private Serializer serializer;

	@Test
	public void testAssignmentLeft() throws Exception {
		assertSerialize("""
			i = 1;
			""");
	}

	@Test
	public void testVariableDeclarations() throws Exception {
		assertSerialize("""
			int  i , j , k ;
			""");
	}

	@Test
	public void testMemberFeatureCall() throws Exception {
		assertSerialize("""
			System.out.println("a");
			""");
	}

	@Test
	public void testMemberFeatureCallArrayAccesses() throws Exception {
		assertSerialize("""
			args  [ 0 ]   . length;
			""");
	}

	@Test
	public void testMemberFeatureCallArrayAccesses2() throws Exception {
		assertSerialize("""
			args  [ 0 ] [ 1 ]   . length;
			""");
	}

	@Test
	public void testMemberFeatureCallArrayAccessesWithParenthesis() throws Exception {
		assertSerialize("""
			args  [ 0 ]   . length();
			""");
	}

	@Test
	public void testMemberFeatureCallArrayAccessesWithArguments() throws Exception {
		assertSerialize("""
			args  [ 0 ]   . length(0);
			""");
	}

	@Test
	public void testMemberFeatureCallArrayAccessesWithArguments2() throws Exception {
		assertSerialize("""
			args  [ 0 ]   . length(0,1);
			""");
	}

	@Test
	public void testBinaryOperator() throws Exception {
		assertSerialize("""
			for  (int  i  =  0  ; i  <  argsNum ;  i  +=  1 )  {
			\t
			}
			""");
	}

	@Test
	public void testBinaryOperator2() throws Exception {
		assertSerialize("""
			int j = 1 + 0;
			""");
	}

	@Test
	public void testBreak() throws Exception {
		assertSerialize("""
			while (true) {
				break ;
			}
			""");
	}

	@Test
	public void testBreak2() throws Exception {
		assertSerialize("""
			while (true)
				break ;
			""");
	}

	@Test
	public void testCast() throws Exception {
		assertSerialize("""
			(Object) o;
			""");
	}

	@Test
	public void testConditional() throws Exception {
		assertSerialize("""
			1 > 0 ? true : false;
			""");
	}

	@Test
	public void testArrayDimensions() throws Exception {
		assertSerialize("""
			new List[1][] {0, 1, 1 + 2};
			new List[1][2] {0, 1, 1 + 2};
			""");
	}

	@Test
	public void testArrayDimensions2() throws Exception {
		assertSerialize("""
			new List[][2] {0, 1, 1 + 2};
			new List[][] {0, 1, 1 + 2};
			new List[][];
			""");
	}

	@Test
	public void testArrayDimensions3() throws Exception {
		assertSerialize("""
			new List[][2][][1] {0, 1, 1 + 2};
			""");
	}

	@Test
	public void testBitwiseInclusiveOr() throws Exception {
		assertSerialize("""
			0 | 1;
			""");
	}

	@Test
	public void testBitwiseOperators() throws Exception {
		assertSerialize("""
			0 & 1;
			0 | 1;
			0 ^ 1;
			~1;
			""");
	}

	private void assertSerialize(CharSequence input) throws Exception {
		var program = parseHelper.parse(input);
		assertEqualsStrings(input, serializer.serialize(program));
	}
}
