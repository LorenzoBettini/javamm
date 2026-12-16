package javamm.tests;

import org.eclipse.xtext.testing.InjectWith;
import org.eclipse.xtext.testing.XtextRunner;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(XtextRunner.class)
@InjectWith(JavammInjectorProvider.class)
public class JavammSmokeTest extends JavammAbstractTest {
	@Test
	public void testNoDimensionInArrayConstructorCall() throws Exception {
		parseAndValidate("""
			int[] i = new int[
			""");
	}

	@Test
	public void testSwitchWithoutThen() throws Exception {
		parseAndValidate("""
			byte b;
			switch (b) {
				case 10:
			""");
	}

	private void parseAndValidate(CharSequence input) throws Exception {
		validationTestHelper.validate(parseHelper.parse(input));
	}
}
