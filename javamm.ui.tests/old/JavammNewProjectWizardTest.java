package javamm.ui.tests;

import static org.eclipse.xtext.ui.testing.util.IResourcesSetupUtil.root;
import static org.eclipse.xtext.ui.testing.util.IResourcesSetupUtil.waitForBuild;

import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.ui.PlatformUI;
import org.eclipse.xtext.testing.InjectWith;
import org.eclipse.xtext.testing.XtextRunner;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.google.inject.Inject;
import com.google.inject.Provider;

import javamm.tests.utils.ui.JavammTestableNewProjectWizard;
import javamm.tests.utils.ui.PluginProjectHelper;

@RunWith(XtextRunner.class)
@InjectWith(JavammUiInjectorProvider.class)
public class JavammNewProjectWizardTest extends JavammAbstractWizardTest {

	@Inject
	private Provider<JavammTestableNewProjectWizard> wizardProvider;

	@Test
	public void testJavammNewProjectWizard() throws Exception {
		System.out.println("Creating new project wizard...");
		var wizard = wizardProvider.get();
		wizard.init(PlatformUI.getWorkbench(), new StructuredSelection());
		System.out.println("Using wizard...");
		createAndFinishWizardDialog(wizard);
		var project = root().getProject(JavammTestableNewProjectWizard.TEST_PROJECT);
		assertTrue(project.exists());
		System.out.println("Waiting for build...");
		waitForBuild();
		PluginProjectHelper.assertNoErrors();
		System.out.println("No errors in project, OK!");
	}
}
