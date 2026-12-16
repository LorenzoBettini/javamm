package javamm.ui.tests;

import static org.eclipse.xtext.ui.testing.util.IResourcesSetupUtil.waitForBuild;

import org.eclipse.core.resources.IProject;
import org.eclipse.core.runtime.IPath;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.ui.PlatformUI;
import org.eclipse.xtext.testing.InjectWith;
import org.eclipse.xtext.testing.XtextRunner;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.google.inject.Inject;
import com.google.inject.Provider;

import javamm.tests.utils.ui.JavammTestableNewFileWizard;
import javamm.tests.utils.ui.PluginProjectHelper;
import javamm.tests.utils.ui.ProjectImportUtil;

@RunWith(XtextRunner.class)
@InjectWith(JavammUiInjectorProvider.class)
public class JavammNewFileWizardTest extends JavammAbstractWizardTest {

	@Inject
	private Provider<JavammTestableNewFileWizard> fileWizardProvider;

	private static final String TEST_PROJECT = "javamm.ui.tests.project";

	private IProject project;

	@Before
	public void importProject() throws Exception {
		project = ProjectImportUtil.importProject(TEST_PROJECT);
		waitForBuild();
	}

	@Test
	public void testJavammNewFileWizard() throws Exception {
		var srcFolder = project.getFolder("src");
		assertTrue(srcFolder.exists());
		var wizard = fileWizardProvider.get();
		wizard.init(PlatformUI.getWorkbench(), new StructuredSelection(srcFolder));
		System.out.println("Using new file wizard...");
		createAndFinishWizardDialog(wizard);
		var filePath = IPath.fromPortableString("src")
			.append(TEST_PROJECT.replace('.', '/'))
			.append(JavammTestableNewFileWizard.TEST_FILE + ".javamm");
		var file = project.getFile(filePath);
		assertTrue(file.exists());
		System.out.println("Waiting for build...");
		waitForBuild();
		PluginProjectHelper.assertNoErrors();
		System.out.println("Waiting for build...");
		waitForBuild();
		var srcGenFolder = project.getFolder("src-gen/javamm");
		assertTrue("src-gen/javamm does not exist", srcGenFolder.exists());
		var genfile = srcGenFolder.getFile(JavammTestableNewFileWizard.TEST_FILE + ".java");
		assertTrue(JavammTestableNewFileWizard.TEST_FILE + ".java does not exist", genfile.exists());
		PluginProjectHelper.assertNoErrors();
		System.out.println("No errors in project, OK!");
	}
}
