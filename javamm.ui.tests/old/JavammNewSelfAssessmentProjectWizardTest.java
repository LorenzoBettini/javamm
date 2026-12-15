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

import javamm.selfassessment.builder.builder.JavammSelfAssessmentNature;
import javamm.tests.utils.ui.JavammTestableNewProjectWizard;
import javamm.tests.utils.ui.JavammTestableNewSelfAssessmentProjectWizard;
import javamm.tests.utils.ui.PluginProjectHelper;

@RunWith(XtextRunner.class)
@InjectWith(JavammUiInjectorProvider.class)
public class JavammNewSelfAssessmentProjectWizardTest extends JavammAbstractWizardTest {

	@Inject
	private Provider<JavammTestableNewSelfAssessmentProjectWizard> wizardProvider;

	@Test
	public void testJavammNewProjectWizard() throws Exception {
		System.out.println("Creating new project wizard...");
		var wizard = wizardProvider.get();
		wizard.init(PlatformUI.getWorkbench(), new StructuredSelection());
		System.out.println("Using wizard...");
		createAndFinishWizardDialog(wizard);
		var studentProject = root().getProject(JavammTestableNewProjectWizard.TEST_PROJECT +
			JavammSelfAssessmentNature.STUDENT_PROJECT_SUFFIX);
		assertTrue("student project does not exist", studentProject.exists());
		var teacherProject = root().getProject(JavammTestableNewProjectWizard.TEST_PROJECT +
			JavammSelfAssessmentNature.TEACHER_PROJECT_SUFFIX);
		assertTrue("teacher project does not exist", teacherProject.exists());
		System.out.println("Waiting for build...");
		// we wait for the .class file to be copied in the student's project
		waitForBuild();
		// we wait for the student's project to be recompiled
		waitForBuild();
		PluginProjectHelper.assertNoErrors();
		System.out.println("No errors in project, OK!");
	}
}
