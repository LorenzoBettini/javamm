package javamm.tests;

import static org.junit.Assert.fail;

import java.util.Comparator;

import org.eclipse.xtext.resource.XtextResource;
import org.eclipse.xtext.testing.InjectWith;
import org.eclipse.xtext.testing.XtextRunner;
import org.eclipse.xtext.util.ReplaceRegion;
import org.eclipse.xtext.xbase.imports.ImportOrganizer;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.google.inject.Inject;

@RunWith(XtextRunner.class)
@InjectWith(JavammInjectorProvider.class)
public class JavammOrganizeImportsTest extends JavammAbstractTest {
	@Inject
	private ImportOrganizer importOrganizer;

	protected void assertIsOrganizedTo(CharSequence model, CharSequence expected) throws Exception {
		// in our DSL the following would fail for inputs such as
		// "java.io.Serializable s = null;"
		// so we must make sure to have enough leading whitespaces in the input
		var program = parseHelper.parse(model);
		var changes = importOrganizer.getOrganizedImportChanges((XtextResource) program.eResource());
		var sortedChanges = changes.stream().sorted(Comparator.comparingInt(ReplaceRegion::getOffset)).toList();
		ReplaceRegion lastChange = null;
		for (var change : sortedChanges) {
			if (lastChange != null && lastChange.getEndOffset() > change.getOffset()) {
				fail("Overlapping text edits: " + lastChange + " and " + change);
			}
			lastChange = change;
		}

		var result = new StringBuilder(model);
		for (var change : sortedChanges.reversed()) {
			result.replace(change.getOffset(), change.getEndOffset(), change.getText());
		}
		assertEqualsStrings(expected, result);
	}

	@Test
	public void testDefaultPackage() throws Exception {
		assertIsOrganizedTo("""

			\s\s\s\t
			java.io.Serializable s = null;
			""", """
				import java.io.Serializable;

				Serializable s = null;
				""");
	}

	@Test
	public void testDefaultPackages() throws Exception {
		assertIsOrganizedTo("""

			\s\s\s\t
			java.io.Serializable s = null;
			java.util.List l = null;
			""", """
				import java.io.Serializable;
				import java.util.List;

				Serializable s = null;
				List l = null;
				""");
	}

	@Test
	public void testDefaultPackagesSorted() throws Exception {
		assertIsOrganizedTo("""
			import java.util.List;
			import java.io.Serializable;

			Serializable s = null;
			List l = null;
			""", """
				import java.io.Serializable;
				import java.util.List;

				Serializable s = null;
				List l = null;
				""");
	}
}
