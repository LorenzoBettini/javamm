package javamm.tests;

import org.junit.Test;

import javamm.javamm.JavammFactory;
import javamm.jvmmodel.JavammJvmModelInferrer;

public class JavammJvmModelInferrerTest {
	private final JavammJvmModelInferrer inferrer = new JavammJvmModelInferrer();

	@Test
	public void testStandaloneMethodDoesNotInferAType() { // NOSONAR: just ensure it does not throw an exception
		// A detached method has no children and requires no type acceptor.
		inferrer.infer(JavammFactory.eINSTANCE.createJavammMethod(), null, false);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testNullElementIsRejected() {
		inferrer.infer(null, null, false);
	}
}
